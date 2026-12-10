package ch.mcserver.goliathPaperCore.module.player.settings;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.format.NamedTextColor;

public enum LimitedAudience {
    FRIENDS_AND_FOLLOWED(Component.text("Friends/Followed", NamedTextColor.YELLOW)),
    OFF(Component.text("OFF", NamedTextColor.RED));

    private final Component displayName;

    LimitedAudience(Component displayName) {
        this.displayName = displayName;
    }

    public Component getDisplayName() {
        return displayName;
    }
}
