package au.com.stemmechanics.workshopplots;

import com.plotsquared.core.PlotSquared;
import com.plotsquared.core.player.PlotPlayer;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.logging.Level;
import net.kyori.adventure.text.Component;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.event.server.ServerLoadEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

public final class WorkshopPlotsPlugin extends JavaPlugin implements Listener {
    private static final String BYPASS = "stemcraftworkshopplots.bypass";
    private static final long CLAIM_GUARD_TICKS = 200;
    private final Map<UUID, BukkitTask> joining = new HashMap<>();
    private final Map<UUID, BukkitTask> arriving = new HashMap<>();
    private final Map<UUID, BukkitTask> claiming = new HashMap<>();
    private String world;
    private long quietTicks;
    private String existingMessage;

    @Override public void onEnable() {
        saveDefaultConfig();
        world = getConfig().getString("world", "world").trim();
        if (world.isEmpty()) {
            getLogger().severe("Set 'world' in plugins/STEMCraftWorkshopPlots/config.yml to a non-empty PlotSquared world name.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        quietTicks = Math.clamp(getConfig().getInt("join-quiet-seconds", 3), 1, 30) * 20L;
        existingMessage = getConfig().getString("existing-plot-message", "Use /plot home to visit your plot.");
        getServer().getPluginManager().registerEvents(this, this);
    }

    @Override public void onDisable() {
        for (var tasks : java.util.List.of(joining, arriving, claiming)) {
            tasks.values().forEach(BukkitTask::cancel);
            tasks.clear();
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onServerLoad(ServerLoadEvent event) {
        // Validate after world and plugin startup, not during onEnable.
        WorldConfiguration.warning(world, getServer().getWorld(world) != null,
            () -> PlotSquared.get().getPlotAreaManager().hasPlotArea(world))
            .ifPresent(getLogger()::warning);
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        cancel(arriving, player.getUniqueId());
        cancel(claiming, player.getUniqueId());
        if (!player.hasPermission(BYPASS)) startQuietWindow(player);
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onQuit(PlayerQuitEvent event) {
        UUID id = event.getPlayer().getUniqueId();
        cancel(joining, id);
        cancel(arriving, id);
        cancel(claiming, id);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onTeleport(PlayerTeleportEvent event) {
        Player player = event.getPlayer();
        UUID id = player.getUniqueId();
        Location destination = event.getTo();
        if (destination == null || player.hasPermission(BYPASS)) return;
        World target = destination.getWorld();
        var action = ArrivalPolicy.teleport(joining.containsKey(id), claiming.containsKey(id),
            target != null && world.equals(target.getName()));
        if (action == ArrivalPolicy.TeleportAction.RESET_JOIN_WINDOW) {
            startQuietWindow(player);
            return;
        }
        cancel(arriving, id);
        if (action != ArrivalPolicy.TeleportAction.CHECK_ARRIVAL) return;
        // A teleport event is emitted before the player's location is updated.
        arriving.put(id, getServer().getScheduler().runTask(this, () -> {
            arriving.remove(id);
            if (!event.isCancelled() && !joining.containsKey(id)) checkPlot(player);
        }));
    }

    private void startQuietWindow(Player player) {
        UUID id = player.getUniqueId();
        cancel(joining, id);
        joining.put(id, getServer().getScheduler().runTaskLater(this, () -> {
            joining.remove(id);
            checkPlot(player);
        }, quietTicks));
    }

    private void checkPlot(Player player) {
        UUID id = player.getUniqueId();
        if (!player.isOnline() || player.hasPermission(BYPASS)
                || !world.equals(player.getWorld().getName()) || claiming.containsKey(id)) return;
        try {
            PlotPlayer<Player> plotPlayer = PlotPlayer.from(player);
            // Avoid /plot auto falling back to an area outside the configured world.
            if (plotPlayer.getPlotAreaAbs() == null) return;
            if (!plotPlayer.getPlots(world).isEmpty()) {
                if (!existingMessage.isBlank()) player.sendMessage(Component.text(existingMessage));
                return;
            }
            // PlotSquared owns claim persistence, permissions and the first-claim teleport.
            // Suppress its resulting teleport event and duplicate arrivals while the claim settles.
            claiming.put(id, getServer().getScheduler().runTaskLater(this,
                () -> claiming.remove(id), CLAIM_GUARD_TICKS));
            if (!getServer().dispatchCommand(player, "plotsquared:plots auto")) cancel(claiming, id);
        } catch (RuntimeException ex) {
            cancel(claiming, id);
            getLogger().log(Level.WARNING, "Could not complete workshop plot placement.", ex);
        }
    }

    private static void cancel(Map<UUID, BukkitTask> tasks, UUID id) {
        BukkitTask task = tasks.remove(id);
        if (task != null) task.cancel();
    }
}
