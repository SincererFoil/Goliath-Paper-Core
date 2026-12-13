package ch.mcserver.goliathPaperCore;

import ch.mcserver.goliathPaperCore.common.database.mongodb.ErrorLogRepository;
import ch.mcserver.goliathPaperCore.common.service.*;
import ch.mcserver.goliathPaperCore.common.database.mongodb.ChatLogRepository;
import ch.mcserver.goliathPaperCore.common.database.mongodb.HistoryRepository;
import ch.mcserver.goliathPaperCore.common.database.mongodb.MongoDBManager;
import ch.mcserver.goliathPaperCore.common.database.mysql.*;
import ch.mcserver.goliathPaperCore.common.network.RedisHeartbeatService;
import ch.mcserver.goliathPaperCore.common.network.ServerStatus;
import ch.mcserver.goliathPaperCore.common.pluginmessage.CommandUpdateMessenger;
import ch.mcserver.goliathPaperCore.common.pluginmessage.GoliathTeleportMessenger;
import ch.mcserver.goliathPaperCore.common.pluginmessage.HistorySnapshotMessenger;
import ch.mcserver.goliathPaperCore.common.pluginmessage.LocationMessenger;
import ch.mcserver.goliathPaperCore.module.anticheat.AnticheatListener;
import ch.mcserver.goliathPaperCore.module.anticheat.data.AnticheatStateService;
import ch.mcserver.goliathPaperCore.module.anticheat.data.player.PlayerDataManager;
import ch.mcserver.goliathPaperCore.module.anticheat.data.player.playerdata.PlayerData;
import ch.mcserver.goliathPaperCore.module.anticheat.flag.FlagManager;
import ch.mcserver.goliathPaperCore.module.anticheat.modguard.ModGuardPacketListener;
import ch.mcserver.goliathPaperCore.module.anticheat.modguard.ModGuardScanService;
import ch.mcserver.goliathPaperCore.module.chat.GoliathChat;
import ch.mcserver.goliathPaperCore.module.death.DeathManager;
import ch.mcserver.goliathPaperCore.module.enderchest.EnderchestListener;
import ch.mcserver.goliathPaperCore.module.enderchest.EnderchestService;
import ch.mcserver.goliathPaperCore.module.enderchest.PlayerEnderchestRepository;
import ch.mcserver.goliathPaperCore.module.enderchest.command.GoliathEnderchestCommand;
import ch.mcserver.goliathPaperCore.module.enderchest.command.GoliathEnderchestViewListener;
import ch.mcserver.goliathPaperCore.module.enderchest.command.ShowGoliathEnderchest;
import ch.mcserver.goliathPaperCore.module.error.ErrorService;
import ch.mcserver.goliathPaperCore.module.history.gui.HistoryGuiListener;
import ch.mcserver.goliathPaperCore.module.history.gui.ShowHistory;
import ch.mcserver.goliathPaperCore.module.history.gui.inventory.HistoryInventoryGuiListener;
import ch.mcserver.goliathPaperCore.module.history.gui.specific.SpecificHistoryGuiListener;
import ch.mcserver.goliathPaperCore.module.history.snapshot.HistorySnapshot;
import ch.mcserver.goliathPaperCore.module.history.snapshot.PlayerInventorySnapshotRepository;
import ch.mcserver.goliathPaperCore.module.inventory.InventoryListener;
import ch.mcserver.goliathPaperCore.module.inventory.PlayerInventoryRepository;
import ch.mcserver.goliathPaperCore.module.player.settings.PlayerSettingsService;
import ch.mcserver.goliathPaperCore.module.player.settings.SettingsCommand;
import ch.mcserver.goliathPaperCore.module.player.settings.gui.SettingsGuiListener;
import ch.mcserver.goliathPaperCore.module.player.staff.GmspCommand;
import ch.mcserver.goliathPaperCore.module.player.staff.SfModeSubscriber;
import ch.mcserver.goliathPaperCore.module.player.location.PlayerLocationManager;
import ch.mcserver.goliathPaperCore.module.player.PlayerObjectManager;
import ch.mcserver.goliathPaperCore.module.randomteleport.RandomTeleportCommand;
import ch.mcserver.goliathPaperCore.module.randomteleport.RandomTeleportGUIListener;
import ch.mcserver.goliathPaperCore.module.randomteleport.RandomTeleportService;
import ch.mcserver.goliathPaperCore.module.randomteleport.RandomTeleportTabCompleter;
import ch.mcserver.goliathPaperCore.module.sector.*;
import ch.mcserver.goliathPaperCore.module.spawn.DoubleJumpBoostListener;
import ch.mcserver.goliathPaperCore.module.spawn.SpawnListener;
import ch.mcserver.goliathPaperCore.module.spawnplayer.SpawnPlayerCommand;
import ch.mcserver.goliathPaperCore.module.spawnstash.SpawnStashCommand;
import ch.mcserver.goliathPaperCore.module.spawnstash.SpawnStashTabCompleter;
import com.github.retrooper.packetevents.PacketEvents;
import com.mongodb.client.MongoCollection;
import org.bson.Document;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

public class PluginRegister {

    private final GoliathPaperCore plugin;
    private final MongoDBManager mongoManager;
    private final MySQLManager mySQLManager;

    private MongoCollection<Document> enderchestCollection;
    private PlayerEnderchestRepository enderchestRepository;

    private MongoCollection<Document> errorLogCollection;
    private ErrorLogRepository errorLogRepository;
    private ErrorService errorService;


    private EnderchestService enderchestService;

    private MongoCollection<Document> inventoryCollection;
    private PlayerInventoryRepository playerInventoryRepository;

    private MongoCollection<Document> historyCollection;
    private MongoCollection<Document> chatLogCollection;
    private HistoryRepository historyRepository;
    private ChatLogRepository chatLogRepository;

    private MongoCollection<Document> historyPlayerInventoryCollection;
    private PlayerInventorySnapshotRepository playerInventorySnapshotRepository;
    private PlayerSettingsRepository playerSettingsRepository;

    private SectorRepository sectorRepository;

    private PlayerLocationRepository playerLocationRepository;
    private PlayerLocationManager playerLocationManager;

    private ModGuardScanService modGuardScanService;

    private GoliathChat goliathChat;
    private SfModeSubscriber sfModeSubscriber;

    private PlayerDataManager playerDataManager;
    private AnticheatRepository anticheatRepository;
    private AnticheatStateService anticheatStateService;
    private AnticheatListener anticheatListener;

    private ModGuardPacketListener modGuardPacketListener;

    private SectorMoveListener sectorMoveListener;

    private SectorTransferListener sectorTransferListener;

    private RedisHeartbeatService redisHeartbeatService;

    private SectorRegistry sectorRegistry;

    private SectorResolver sectorResolver;

    private SectorTransferService sectorTransferService;

    private PlayerSettingsService playerSettingsService;

    private ShutdownService shutdownService;

    private FlagManager flagManager;

    private DeathManager deathManager;

    private PlayerObjectManager playerObjectManager;

    private TimerUtil timerUtil;

    private FakePlayerUtil fakePlayerUtil;

    private final String region = GoliathPaperCore.config.node("world-system", "region").getString("NA_EAST");

    private final String dimension = GoliathPaperCore.config.node("world-system", "dimension").getString("OVERWORLD");

    private RandomTeleportService randomTeleportService;

    private HistorySnapshot historySnapshot;

    public PluginRegister(GoliathPaperCore plugin, MongoDBManager mongoManager, MySQLManager mySQLManager) {
        this.plugin = plugin;
        this.mongoManager = mongoManager;
        this.mySQLManager = mySQLManager;
    }

    public void registerAll() {
        registerManagers();
        registerCommands();
        registerListeners();
        registerPluginMessaging();
        registerSchedulers();
    }

    public ShutdownService getShutdownService() {
        return shutdownService;
    }


    private void registerManagers() {
        this.redisHeartbeatService = new RedisHeartbeatService(plugin.getRedisManager(), plugin, region, dimension);
        this.redisHeartbeatService.start();
        this.inventoryCollection = this.mongoManager.getMongoCollection("player_inventory");
        this.playerInventoryRepository = new PlayerInventoryRepository(inventoryCollection, plugin, plugin.getRedisManager());

        this.chatLogCollection = this.mongoManager.getMongoCollection("chat_log");
        this.chatLogRepository = new ChatLogRepository(chatLogCollection);
        GoliathPaperCore.chatLogRepository = this.chatLogRepository;

        this.enderchestCollection = this.mongoManager.getMongoCollection("player_enderchest");
        this.enderchestRepository = new PlayerEnderchestRepository(enderchestCollection);

        this.errorLogCollection = this.mongoManager.getMongoCollection("error_logs");
        this.errorLogRepository = new ErrorLogRepository(errorLogCollection);
        this.errorService = new ErrorService(errorLogRepository, plugin.getRedisManager());



        this.historyCollection = this.mongoManager.getMongoCollection("history_events");
        this.historyRepository = new HistoryRepository(historyCollection);
        GoliathPaperCore.historyRepository = this.historyRepository;


        this.historyPlayerInventoryCollection = this.mongoManager.getMongoCollection("history_player_inventory_snapshot");
        this.playerInventorySnapshotRepository = new PlayerInventorySnapshotRepository(historyPlayerInventoryCollection);
        GoliathPaperCore.playerInventorySnapshotRepository = this.playerInventorySnapshotRepository;
        historySnapshot = new HistorySnapshot(playerInventorySnapshotRepository);

        playerObjectManager = new PlayerObjectManager(errorService, historySnapshot);
        this.enderchestService = new EnderchestService(enderchestRepository, errorService);



        this.sectorRepository = new SectorRepository(mySQLManager);
        this.sectorRegistry = new SectorRegistry(sectorRepository, plugin.getRedisManager());
        if (plugin.config.node("sector", "enabled").getBoolean(false)) {
            sectorRegistry.initialize();
        }

        this.timerUtil = new TimerUtil(plugin);
        this.fakePlayerUtil = new FakePlayerUtil(plugin);

        this.randomTeleportService = new RandomTeleportService(
                plugin.getRedisManager(),
                sectorRepository,
                plugin,
                timerUtil
        );

        this.sfModeSubscriber = new SfModeSubscriber(plugin, plugin.getRedisManager(), playerObjectManager, errorService);

        this.randomTeleportService.startSubscriber();
        this.sfModeSubscriber.start();

        this.sectorResolver = new SectorResolver(sectorRepository);
        this.sectorTransferService = new SectorTransferService(plugin.getRedisManager());


        this.playerLocationRepository = new PlayerLocationRepository(mySQLManager);
        this.playerSettingsRepository = new PlayerSettingsRepository(mySQLManager);

        this.goliathChat = new GoliathChat(plugin);
        String serverName = GoliathPaperCore.config.node("server", "name").getString("unknown");

        this.playerLocationManager = new PlayerLocationManager(plugin, playerLocationRepository, serverName);

        this.shutdownService = new ShutdownService(this.plugin.getLogger(), this.mongoManager, this.enderchestService, this.playerInventoryRepository);

        this.flagManager = new FlagManager(plugin, plugin.getRedisManager());

        this.playerDataManager = new PlayerDataManager(flagManager, fakePlayerUtil);
        this.playerSettingsService = new PlayerSettingsService(errorService, playerSettingsRepository, playerObjectManager);

        this.anticheatRepository = new AnticheatRepository(mySQLManager);

        this.anticheatStateService = new AnticheatStateService(plugin, anticheatRepository, playerDataManager);

        this.anticheatListener = new AnticheatListener(plugin, playerDataManager, anticheatStateService);

        this.modGuardScanService = new ModGuardScanService(plugin, plugin.getRedisManager(), errorService);
        this.modGuardPacketListener = new ModGuardPacketListener(modGuardScanService, plugin);
        this.redisHeartbeatService.setServerStatus(ServerStatus.ONLINE);



        if (plugin.config.node("sector", "enabled").getBoolean(false)) {
            this.sectorMoveListener = new SectorMoveListener(sectorRegistry, sectorResolver, sectorTransferService, plugin);
            this.sectorTransferListener = new SectorTransferListener(plugin, plugin.getRedisManager());
        }


    }

    public void onDisable() {
        sfModeSubscriber.shutdown();
        anticheatStateService.shutdown();
    }


    private void registerCommands() {
        plugin.getCommand("spawnstash").setExecutor(new SpawnStashCommand(playerObjectManager));
        plugin.getCommand("spawnstash").setTabCompleter(new SpawnStashTabCompleter());

        plugin.getCommand("spawnplayer").setExecutor(new SpawnPlayerCommand(fakePlayerUtil));

        ShowGoliathEnderchest showGoliathEnderchest = new ShowGoliathEnderchest(enderchestRepository);
        plugin.getCommand("echest").setExecutor(new GoliathEnderchestCommand(showGoliathEnderchest));
        plugin.getCommand("history").setExecutor(new ShowHistory());

        plugin.getCommand("rtp").setExecutor(new RandomTeleportCommand(randomTeleportService));
        plugin.getCommand("rtp").setTabCompleter(new RandomTeleportTabCompleter());

        plugin.getCommand("gmsp").setExecutor(new GmspCommand(playerObjectManager, errorService));
        plugin.getCommand("settings").setExecutor(new SettingsCommand(playerObjectManager, errorService, playerSettingsService));
    }

    private void registerListeners() {
        boolean isSpawn = GoliathPaperCore.config
                .node("server", "isSpawn")
                .getBoolean(false);

        if (isSpawn) {
            plugin.getServer().getPluginManager()
                    .registerEvents(new SpawnListener(), plugin);

            plugin.getServer().getPluginManager()
                    .registerEvents(new DoubleJumpBoostListener(plugin), plugin);
        }

        plugin.getServer().getPluginManager()
                .registerEvents(goliathChat, plugin);

        goliathChat.startChatSubscriber();

        plugin.getServer().getPluginManager()
                .registerEvents(new CommandErrorService(), plugin);

        plugin.getServer().getPluginManager()
                .registerEvents(new EnderchestListener(enderchestService, enderchestRepository, errorService), plugin);

        plugin.getServer().getPluginManager()
                .registerEvents(new GoliathEnderchestViewListener(enderchestRepository), plugin);

        plugin.getServer().getPluginManager()
                .registerEvents(new InventoryListener(playerInventoryRepository), plugin);

        plugin.getServer().getPluginManager()
                .registerEvents(new SpawnerService(), plugin);

        plugin.getServer().getPluginManager()
                .registerEvents(new HistoryGuiListener(), plugin);

        plugin.getServer().getPluginManager()
                .registerEvents(playerObjectManager, plugin);

        plugin.getServer().getPluginManager()
                .registerEvents(new SpecificHistoryGuiListener(), plugin);

        plugin.getServer().getPluginManager()
                .registerEvents(new HistoryInventoryGuiListener(), plugin);

        plugin.getServer().getPluginManager()
                .registerEvents(anticheatListener, plugin);

        plugin.getServer().getPluginManager()
                        .registerEvents(modGuardPacketListener, plugin);

        plugin.getServer().getPluginManager()
                        .registerEvents(new RandomTeleportGUIListener(plugin, randomTeleportService), plugin);

        plugin.getServer().getPluginManager()
                .registerEvents(timerUtil, plugin);

        plugin.getServer().getPluginManager()
                        .registerEvents(new SettingsGuiListener(playerSettingsService, playerObjectManager), plugin);

        PacketEvents.getAPI().getEventManager()
                .registerListener(anticheatListener);

        PacketEvents.getAPI().getEventManager()
                .registerListener(modGuardPacketListener);

        if (sectorMoveListener != null && sectorTransferListener != null) {
            plugin.getServer().getPluginManager()
                    .registerEvents(sectorMoveListener, plugin);

            plugin.getServer().getPluginManager().
                    registerEvents(sectorTransferListener, plugin);
        }

        deathManager = new DeathManager(randomTeleportService);

        plugin.getServer().getPluginManager()
                .registerEvents(deathManager, plugin);



    }

    private void registerPluginMessaging() {
        plugin.getServer().getMessenger().registerIncomingPluginChannel(
                plugin,
                "goliath:gtp",
                new GoliathTeleportMessenger(playerLocationRepository)
        );

        plugin.getServer().getMessenger().registerIncomingPluginChannel(
                plugin,
                "goliath:updatecommands",
                new CommandUpdateMessenger()
        );

        plugin.getServer().getMessenger().registerIncomingPluginChannel(
                plugin,
                "goliath:history",
                new HistorySnapshotMessenger(historySnapshot)
        );

        new LocationMessenger(plugin);

    }

    private void registerSchedulers() {
        Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            for (PlayerData data : playerDataManager.getAll()) {
                synchronized (data) {
                Player player = Bukkit.getPlayer(data.getUuid());

                if (player != null) {
                    data.setGliding(player.isGliding());
                    data.setHeldItem(player.getInventory().getItemInMainHand().clone());
                    data.setOffHandItem(player.getInventory().getItemInOffHand().clone());
                }



                data.setCurrentTick(Bukkit.getCurrentTick());
                data.tick();
                }
            }
        }, 1L, 1L);

        Bukkit.getScheduler().runTaskTimer( plugin, () -> {
                    if (playerInventoryRepository == null) {
                        return;
                    }

                    for (Player player : Bukkit.getOnlinePlayers()) {
                        playerInventoryRepository.saveInventory(player.getUniqueId(), false);
                    }
                }, 20L * 60 * 5, 20L * 60 * 5
        );


        Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            anticheatStateService.saveAll();
        }, 20L * 60, 20L * 60
        );
    }

    public RedisHeartbeatService getRedisHeartbeatService() {
        return redisHeartbeatService;
    }



}