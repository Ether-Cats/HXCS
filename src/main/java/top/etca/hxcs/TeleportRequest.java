package top.etca.hxcs;

import org.bukkit.scheduler.BukkitTask;
import java.util.UUID;

public record TeleportRequest(
        UUID sender,
        UUID target,
        RequestType type,
        long expireTime,
        BukkitTask timeoutTask
) {
    public enum RequestType {
        TPA,      // 发送者传送到目标
        TPAHERE   // 目标传送到发送者
    }
}