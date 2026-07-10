package dev.pexus.pvpai.security;

import dev.pexus.pvpai.config.ModConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ServerInfo;

import java.util.List;
import java.util.Locale;

/**
 * Restricts activation to integrated worlds and explicitly allowlisted
 * private server addresses.
 *
 * <p>This guard fails closed: when server information is unavailable or
 * malformed, activation is denied.</p>
 */
public final class PrivateUseGuard {

    private final ModConfig config;

    /**
     * Creates the private-use guard.
     *
     * @param config mod configuration
     */
    public PrivateUseGuard(ModConfig config) {
        this.config = config;
    }

    /**
     * Checks whether automation may run in the current environment.
     *
     * @param client active Minecraft client
     * @return {@code true} when activation is permitted
     */
    public boolean isAllowed(MinecraftClient client) {
        if (!config.privateUseOnly) {
            return true;
        }

        /*
         * Integrated single-player worlds are always considered local
         * testing environments.
         */
        if (client.isInSingleplayer()) {
            return true;
        }

        ServerInfo serverInfo =
                client.getCurrentServerEntry();

        if (serverInfo == null
                || serverInfo.address == null
                || serverInfo.address.isBlank()) {
            return false;
        }

        List<String> allowedServers =
                config.allowedServers;

        if (allowedServers == null
                || allowedServers.isEmpty()) {
            return false;
        }

        String currentHost = normalizeAddress(
                serverInfo.address
        );

        for (String allowedAddress : allowedServers) {
            if (allowedAddress == null
                    || allowedAddress.isBlank()) {
                continue;
            }

            String allowedHost =
                    normalizeAddress(allowedAddress);

            if (currentHost.equals(allowedHost)) {
                return true;
            }
        }

        return false;
    }

    /**
     * Returns a short explanation of why activation is allowed or denied.
     *
     * @param client active Minecraft client
     * @return human-readable status
     */
    public String describe(MinecraftClient client) {
        if (!config.privateUseOnly) {
            return "Private-use guard disabled in configuration";
        }

        if (client.isInSingleplayer()) {
            return "Integrated single-player world";
        }

        ServerInfo serverInfo =
                client.getCurrentServerEntry();

        if (serverInfo == null
                || serverInfo.address == null) {
            return "No recognized server address";
        }

        if (isAllowed(client)) {
            return "Allowlisted private server: "
                    + normalizeAddress(serverInfo.address);
        }

        return "Server is not in allowedServers: "
                + normalizeAddress(serverInfo.address);
    }

    /**
     * Removes a port from ordinary hostnames and normalizes case.
     *
     * <p>Bracketed IPv6 addresses such as {@code [::1]:25565} are handled
     * separately so their internal colons are preserved.</p>
     */
    private static String normalizeAddress(
            String address
    ) {
        String value = address
                .trim()
                .toLowerCase(Locale.ROOT);

        if (value.startsWith("[")) {
            int closingBracket =
                    value.indexOf(']');

            if (closingBracket > 0) {
                return value.substring(
                        1,
                        closingBracket
                );
            }

            return value;
        }

        int finalColon =
                value.lastIndexOf(':');

        boolean containsSingleColon =
                finalColon > 0
                        && value.indexOf(':') == finalColon;

        if (containsSingleColon) {
            return value.substring(
                    0,
                    finalColon
            );
        }

        return value;
    }
}