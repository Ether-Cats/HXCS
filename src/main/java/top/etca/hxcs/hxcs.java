package top.etca.hxcs;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;

public final class hxcs extends JavaPlugin implements CommandExecutor {

    private GuiManager guiManager;
    private TeleportManager teleportManager;

    @Override
    public void onEnable() {
        // Plugin startup logic
        this.guiManager = new GuiManager(this);
        this.teleportManager = new TeleportManager(this);

        // 注册事件
        getServer().getPluginManager().registerEvents(guiManager, this);

        // 注册命令
        if (getCommand("hxcs") != null) getCommand("hxcs").setExecutor(this);
        if (getCommand("hxcsaccept") != null) getCommand("hxcsaccept").setExecutor(this);
        if (getCommand("hxcsdeny") != null) getCommand("hxcsdeny").setExecutor(this);

        getLogger().info("hxcs 互相传送插件已启用！");
    }

    @Override
    public void onDisable() {
        // Plugin shutdown logic
        getLogger().info("hxcs 互相传送插件已卸载！");
    }

    public TeleportManager getTeleportManager() {
        return teleportManager;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("该指令只能由玩家执行！");
            return true;
        }

        switch (command.getName().toLowerCase()) {
            case "hxcs":
                // 打开菜单，页码从 0 开始
                guiManager.openGui(player, 0);
                return true;

            case "hxcsaccept":
                if (args.length == 1) {
                    teleportManager.handleAccept(player, args[0]);
                }
                return true;

            case "hxcsdeny":
                if (args.length == 1) {
                    teleportManager.handleDeny(player, args[0]);
                }
                return true;
        }
        return false;
    }
}