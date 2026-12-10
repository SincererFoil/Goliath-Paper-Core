package ch.mcserver.goliathPaperCore.module.player.settings.gui;

import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;

import java.util.UUID;

public class SettingsHolder implements InventoryHolder {

    private final UUID owner;

    public SettingsHolder(UUID owner) {
        this.owner = owner;
    }

    public UUID getOwner() {
        return owner;
    }

    @Override
    public Inventory getInventory() {
        return null;
    }
}
