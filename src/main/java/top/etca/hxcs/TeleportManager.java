package top.etca.hxcs;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class TeleportManager {

    private final hxcs plugin;
    // 存储形式: 目标UUID -> 发送者UUID -> 请求
    private final Map<UUID, Map<UUID, TeleportRequest>> pendingRequests = new ConcurrentHashMap<>();

    public TeleportManager(hxcs plugin) {
        this.plugin = plugin;
    }

    public void sendRequest(Player sender, Player target, TeleportRequest.RequestType type) {
        if (sender.equals(target)) {
            sender.sendMessage(Component.text("你不能向自己发送传送请求！", NamedTextColor.RED));
            return;
        }

        // 配置超时任务 (60秒 = 1200 ticks)
        BukkitTask timeoutTask = Bukkit.getScheduler().runTaskLater(plugin, () -> {
            Map<UUID, TeleportRequest> targetRequests = pendingRequests.get(target.getUniqueId());
            if (targetRequests != null && targetRequests.remove(sender.getUniqueId()) != null) {
                sender.sendMessage(Component.text("你发送给 " + target.getName() + " 的传送请求已过期。", NamedTextColor.GRAY));
                target.sendMessage(Component.text(sender.getName() + " 的传送请求已过期。", NamedTextColor.GRAY));
            }
        }, 60 * 20L);

        TeleportRequest request = new TeleportRequest(
                sender.getUniqueId(),
                target.getUniqueId(),
                type,
                System.currentTimeMillis() + 60000L,
                timeoutTask
        );

        pendingRequests.computeIfAbsent(target.getUniqueId(), k -> new ConcurrentHashMap<>())
                .put(sender.getUniqueId(), request);

        // 发送给请求者的消息
        String actionName = type == TeleportRequest.RequestType.TPA ? "传送到TA" : "将TA传送过来";
        sender.sendMessage(Component.text("已向 ", NamedTextColor.GREEN)
                .append(Component.text(target.getName(), NamedTextColor.YELLOW))
                .append(Component.text(" 发送请求 (" + actionName + ")，等待对方同意...", NamedTextColor.GREEN)));

        // 构建可点击的 Adventure 组件发送给目标玩家
        Component actionText = type == TeleportRequest.RequestType.TPA
                ? Component.text("想要传送到你这里", NamedTextColor.AQUA)
                : Component.text("想要将你传送过去", NamedTextColor.AQUA);

        Component acceptBtn = Component.text("[✔ 同意]")
                .color(NamedTextColor.GREEN).decorate(TextDecoration.BOLD)
                .hoverEvent(HoverEvent.showText(Component.text("点击同意请求", NamedTextColor.GREEN)))
                .clickEvent(ClickEvent.runCommand("/hxcsaccept " + sender.getName()));

        Component denyBtn = Component.text("[✖ 拒绝]")
                .color(NamedTextColor.RED).decorate(TextDecoration.BOLD)
                .hoverEvent(HoverEvent.showText(Component.text("点击拒绝请求", NamedTextColor.RED)))
                .clickEvent(ClickEvent.runCommand("/hxcsdeny " + sender.getName()));

        target.sendMessage(Component.text("\n-------------------------", NamedTextColor.DARK_GRAY));
        target.sendMessage(Component.text(sender.getName(), NamedTextColor.YELLOW)
                .append(Component.text(" ")).append(actionText));
        target.sendMessage(Component.text("请在60秒内做出选择: ", NamedTextColor.GRAY)
                .append(acceptBtn).append(Component.text("  ")).append(denyBtn));
        target.sendMessage(Component.text("-------------------------\n", NamedTextColor.DARK_GRAY));

        // 播放提示音效
        target.playSound(target.getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 1.0f, 1.0f);
    }

    public void handleAccept(Player target, String senderName) {
        Player sender = Bukkit.getPlayerExact(senderName);
        if (sender == null) {
            target.sendMessage(Component.text("玩家不在线或请求不存在！", NamedTextColor.RED));
            return;
        }

        Map<UUID, TeleportRequest> targetReqs = pendingRequests.get(target.getUniqueId());
        if (targetReqs == null || !targetReqs.containsKey(sender.getUniqueId())) {
            target.sendMessage(Component.text("没有找到来自该玩家的有效请求。", NamedTextColor.RED));
            return;
        }

        TeleportRequest req = targetReqs.remove(sender.getUniqueId());
        req.timeoutTask().cancel(); // 取消超时任务

        target.sendMessage(Component.text("你同意了 ", NamedTextColor.GREEN)
                .append(Component.text(sender.getName(), NamedTextColor.YELLOW)).append(Component.text(" 的传送请求。")));
        sender.sendMessage(Component.text(target.getName(), NamedTextColor.YELLOW)
                .append(Component.text(" 同意了你的传送请求！", NamedTextColor.GREEN)));

        // 根据请求类型进行平滑的异步传送
        if (req.type() == TeleportRequest.RequestType.TPA) {
            sender.teleportAsync(target.getLocation()).thenAccept(success -> {
                if (success) playSuccessSound(sender, target);
            });
        } else {
            target.teleportAsync(sender.getLocation()).thenAccept(success -> {
                if (success) playSuccessSound(target, sender);
            });
        }
    }

    public void handleDeny(Player target, String senderName) {
        Player sender = Bukkit.getPlayerExact(senderName);
        if (sender == null) {
            target.sendMessage(Component.text("玩家不在线或请求不存在！", NamedTextColor.RED));
            return;
        }

        Map<UUID, TeleportRequest> targetReqs = pendingRequests.get(target.getUniqueId());
        if (targetReqs == null || !targetReqs.containsKey(sender.getUniqueId())) {
            target.sendMessage(Component.text("没有找到来自该玩家的有效请求。", NamedTextColor.RED));
            return;
        }

        TeleportRequest req = targetReqs.remove(sender.getUniqueId());
        req.timeoutTask().cancel(); // 取消超时任务

        target.sendMessage(Component.text("你拒绝了 ", NamedTextColor.YELLOW)
                .append(Component.text(sender.getName(), NamedTextColor.YELLOW)).append(Component.text(" 的请求。", NamedTextColor.YELLOW)));

        // 拒绝后的失败提示与音效
        sender.sendMessage(Component.text(target.getName(), NamedTextColor.YELLOW)
                .append(Component.text(" 拒绝了你的传送请求。", NamedTextColor.RED)));
        sender.playSound(sender.getLocation(), Sound.ENTITY_VILLAGER_NO, 1.0f, 1.0f);
    }

    private void playSuccessSound(Player p1, Player p2) {
        Sound sound = Sound.ENTITY_PLAYER_TELEPORT;
        p1.playSound(p1.getLocation(), sound, 1.0f, 1.0f);
        p2.playSound(p2.getLocation(), sound, 1.0f, 1.0f);
    }
}