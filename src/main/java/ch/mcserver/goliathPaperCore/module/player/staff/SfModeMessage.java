package ch.mcserver.goliathPaperCore.module.player.staff;

import java.util.UUID;

public record SfModeMessage(UUID playerUuid, boolean enabled) {
}