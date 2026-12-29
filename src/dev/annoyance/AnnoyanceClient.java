package dev.annoyance;

import net.fabricmc.api.ClientModInitializer;

public class AnnoyanceClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        Annoyance.loadConfig();
    }
}
