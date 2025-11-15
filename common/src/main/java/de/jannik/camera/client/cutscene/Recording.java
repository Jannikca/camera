package de.jannik.camera.client.cutscene;

import java.util.List;

public class Recording {
    public final String name;
    public final List<CutsceneFrame> frames;

    public Recording(String name, List<CutsceneFrame> frames) {
        this.name = name;
        this.frames = frames;
    }
}

