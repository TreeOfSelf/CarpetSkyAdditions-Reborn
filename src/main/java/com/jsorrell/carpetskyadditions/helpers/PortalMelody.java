package com.jsorrell.carpetskyadditions.helpers;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;

/**
 * A melody played on Note Blocks, one tone after the other.
 *
 * @param tones the tones which must be played in order
 * @param timeLimit the max number of ticks from the first to the last tone
 */
public record PortalMelody(List<Tone> tones, int timeLimit) {
    /** The tune which makes the Ancient City portal malfunction, from Mojang's Dungeons II ARG. Change it here. */
    public static final PortalMelody ANCIENT_CITY = new PortalMelody(
            List.of(
                    new Tone(NoteBlockInstrument.HARP, 4, 0), // Bb3
                    new Tone(NoteBlockInstrument.HARP, 9, 0), // D#4
                    new Tone(NoteBlockInstrument.HARP, 13, -0.5f), // G4, a quarter tone flat in the original
                    new Tone(NoteBlockInstrument.HARP, 14, 0), // G#4
                    new Tone(NoteBlockInstrument.HARP, 8, -0.5f), // D4, a quarter tone flat in the original
                    new Tone(NoteBlockInstrument.HARP, 7, 0), // C#4
                    new Tone(NoteBlockInstrument.HARP, 10, 0), // E4
                    new Tone(NoteBlockInstrument.HARP, 15, 0)), // A4
            15 * 20);

    /**
     * @param note the Note Block's note value, 0-24
     * @param detune the difference in semitones between the Note Block's note and the original tone. Only used when the
     *     portal plays the melody, since Note Blocks can't play quarter tones.
     */
    public record Tone(NoteBlockInstrument instrument, int note, float detune) {
        /** The exact pitch of the original tone */
        public float pitch() {
            return (float) Math.pow(2, (note + detune - 12) / 12.0);
        }
    }

    private record PlayedTone(NoteBlockInstrument instrument, int note, long time) {
        boolean matches(Tone tone) {
            return instrument == tone.instrument && note == tone.note;
        }
    }

    /** Remembers the last played tones, as many as there are in the melody. */
    public static class Listener {
        private final PortalMelody melody;
        private final Deque<PlayedTone> lastTones = new ArrayDeque<>();

        public Listener(PortalMelody melody) {
            this.melody = melody;
        }

        /**
         * Registers a tone.
         *
         * @return whether this tone completed the melody. The played tones are then forgotten.
         */
        public boolean play(NoteBlockInstrument instrument, int note, long time) {
            lastTones.addLast(new PlayedTone(instrument, note, time));
            if (lastTones.size() > melody.tones.size()) lastTones.removeFirst();
            if (!isMelodyPlayed()) return false;
            lastTones.clear();
            return true;
        }

        private boolean isMelodyPlayed() {
            if (lastTones.size() < melody.tones.size()) return false;
            if (lastTones.getLast().time - lastTones.getFirst().time > melody.timeLimit) return false;
            int i = 0;
            for (PlayedTone playedTone : lastTones) {
                if (!playedTone.matches(melody.tones.get(i++))) return false;
            }
            return true;
        }
    }
}
