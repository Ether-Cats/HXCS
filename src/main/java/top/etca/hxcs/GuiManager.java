package top.etca.hxcs;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

public class GuiManager implements Listener {

    private final hxcs plugin;
    private static final int PAGE_SIZE = 45;

    public GuiManager(hxcs plugin) {
        this.plugin = plugin;
    }

    public void openGui(Player player, int page) {
        List<Player> players = new ArrayList<>(Bukkit.getOnlinePlayers());
        players.remove(player); // 排除自己

        int totalPages = Math.max(1, (int) Math.ceil((double) players.size() / PAGE_SIZE));
        if (page < 0) page = 0;
        if (page >= totalPages) page = totalPages - 1;

        TeleportGuiHolder holder = new TeleportGuiHolder(page, totalPages);
        Inventory inv = Bukkit.createInventory(holder, 54, Component.text("§8玩家互传菜单 - 页码 " + (page + 1) + "/" + totalPages));
        holder.setInventory(inv);

        // 填充玩家头颅
        int startIndex = page * PAGE_SIZE;
        int endIndex = Math.min(startIndex + PAGE_SIZE, players.size());
        for (int i = startIndex; i < endIndex; i++) {
            Player target = players.get(i);
            ItemStack skull = new ItemStack(Material.PLAYER_HEAD);
            SkullMeta meta = (SkullMeta) skull.getItemMeta();
            meta.setOwningPlayer(target);
            meta.displayName(Component.text(target.getName(), NamedTextColor.YELLOW).decoration(TextDecoration.ITALIC, false));

            List<Component> lore = new ArrayList<>();
            lore.add(Component.text(""));
            lore.add(Component.text("▶ 左键: ", NamedTextColor.GRAY).append(Component.text("请求传送到该玩家", NamedTextColor.GREEN)));
            lore.add(Component.text("▶ 右键: ", NamedTextColor.GRAY).append(Component.text("请求将该玩家传送过来", NamedTextColor.AQUA)));
            meta.lore(lore);
            skull.setItemMeta(meta);
            inv.setItem(i - startIndex, skull);
        }

        // 底部装饰与控制按钮
        ItemStack glass = new ItemStack(Material.GRAY_STAINED_GLASS_PANE);
        ItemMeta glassMeta = glass.getItemMeta();
        glassMeta.displayName(Component.text(" "));
        glass.setItemMeta(glassMeta);

        for (int i = 45; i < 54; i++) {
            inv.setItem(i, glass);
        }

        // 上一页按钮
        if (page > 0) {
            ItemStack prev = new ItemStack(Material.BOW);
            ItemMeta prevMeta = prev.getItemMeta();
            prevMeta.displayName(Component.text("← 上一页", NamedTextColor.GREEN).decoration(TextDecoration.ITALIC, false));
            prev.setItemMeta(prevMeta);
            inv.setItem(45, prev);
        }

        // 下一页按钮
        if (page < totalPages - 1) {
            ItemStack next = new ItemStack(Material.BOW);
            ItemMeta nextMeta = next.getItemMeta();
            nextMeta.displayName(Component.text("下一页 →", NamedTextColor.GREEN).decoration(TextDecoration.ITALIC, false));
            next.setItemMeta(nextMeta);
            inv.setItem(53, next);
        }

        player.openInventory(inv);
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getInventory().getHolder() instanceof TeleportGuiHolder holder)) return;
        event.setCancelled(true);

        if (!(event.getWhoClicked() instanceof Player player)) return;

        ItemStack clickedItem = event.getCurrentItem();
        if (clickedItem == null || clickedItem.getType() == Material.AIR) return;

        int slot = event.getRawSlot();

        // 处理翻页
        if (slot == 45 && clickedItem.getType() == Material.BOW) {
            openGui(player, holder.getPage() - 1);
            return;
        } else if (slot == 53 && clickedItem.getType() == Material.BOW) {
            openGui(player, holder.getPage() + 1);
            return;
        }

        // 处理点击玩家头颅
        if (slot < 45 && clickedItem.getType() == Material.PLAYER_HEAD) {
            SkullMeta meta = (SkullMeta) clickedItem.getItemMeta();
            if (meta.getOwningPlayer() != null && meta.getOwningPlayer().isOnline()) {
                Player target = meta.getOwningPlayer().getPlayer();

                if (event.isLeftClick()) {
                    plugin.getTeleportManager().sendRequest(player, target, TeleportRequest.RequestType.TPA);
                } else if (event.isRightClick()) {
                    plugin.getTeleportManager().sendRequest(player, target, TeleportRequest.RequestType.TPAHERE);
                }
                player.closeInventory();
            } else {
                player.sendMessage(Component.text("目标玩家已离线！", NamedTextColor.RED));
                player.closeInventory();
            }
        }
    }

    // 自定义 InventoryHolder 用于识别 GUI
    private static class TeleportGuiHolder implements InventoryHolder {
        private final int page;
        private final int totalPages;
        private Inventory inventory;

        public TeleportGuiHolder(int page, int totalPages) {
            this.page = page;
            this.totalPages = totalPages;
        }

        public void setInventory(Inventory inventory) { this.inventory = inventory; }
        public int getPage() { return page; }
        @Override public @NotNull Inventory getInventory() { return inventory; }
    }
}