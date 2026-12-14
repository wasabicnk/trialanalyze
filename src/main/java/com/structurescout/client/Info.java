package com.structurescout.client;

import java.util.List;

/** Data shown on the HUD. */
public final class Info {
    public final List<String> structures;   // names of the structures the player is standing in
    public final boolean exact;             // true = taken from the integrated server (singleplayer)
    public final boolean trial;             // whether a trial chamber is present
    public final int spawners, ominousSpawners, vaults, ominousVaults;
    public final boolean complete;          // false = some chunks are not loaded, counts may be incomplete

    public Info(List<String> structures, boolean exact, boolean trial,
                int spawners, int ominousSpawners, int vaults, int ominousVaults, boolean complete) {
        this.structures = structures; this.exact = exact; this.trial = trial;
        this.spawners = spawners; this.ominousSpawners = ominousSpawners;
        this.vaults = vaults; this.ominousVaults = ominousVaults; this.complete = complete;
    }
}
