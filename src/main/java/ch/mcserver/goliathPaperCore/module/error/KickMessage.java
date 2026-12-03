package ch.mcserver.goliathPaperCore.module.error;

import net.kyori.adventure.text.Component;

import java.util.UUID;

public record KickMessage(UUID playerUuid, String reason) {
}
