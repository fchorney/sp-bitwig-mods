package dev.sp.shaderknobs;

import bml.api.At;
import bml.api.Arg;
import bml.api.Hook;
import bml.api.This;

import java.lang.foreign.Arena;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.ValueLayout;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Draws a device's shader displays from its knob values while the sound engine has sent nothing (before the first note).
 * Works for any shader that says where its numbers come from, in comment lines (see Spec). The shader widget (aPA)
 * paints from an 82-byte block of numbers; we give it a block of our own.
 */
public final class Displays {
    private Displays() {}

    private static final int BLOCK = 82;
    /** Where the numbers start in the block: audioLow, audioMedium, audioHigh, ctl (16 floats, to the end of the block). */
    private static final int VALUES = 18;
    private static final ValueLayout.OfFloat FLOAT = ValueLayout.JAVA_FLOAT_UNALIGNED;
    private static final Map<bitwig.obf.aPA, Ours> widgets = new WeakHashMap<>();
    private static final Map<String, Spec> specs = new java.util.HashMap<>();
    private static boolean loggedFail;

    /** Our block in place of the engine's: the drawing code only asks a WG for its address and size. */
    private static final class Block extends com.bitwig.base.platform.Vzt {
        final MemorySegment data = Arena.global().allocate(BLOCK, 8);
        Block() { super(BLOCK, 0, false); }
        @Override public long IwV() { return data.address(); }
        @Override public void TMF() {}
        @Override public void lYc() {}
        @Override public void UNj() {}
        @Override public void cfM(com.bitwig.base.platform.RYd w) {}
        @Override public void MRY(com.bitwig.base.platform.RYd w) {}
    }

    private static final class Ours {
        final Block block = new Block();
        bitwig.obf.foS values;
        bitwig.obf.aTw painter;
    }

    @Hook(id = "shader-values-before-note", target = bitwig.obf.aPA.class, method = "cfM(Lcom/bitwig/graphics/SYo;)V",
          at = At.BEFORE_RETURN, allReturns = true)
    public static void paint(@This bitwig.obf.aPA widget, @Arg(0) com.bitwig.graphics.SYo g) {
        try {
            bitwig.obf.DQl atom = widget.TD2();
            if (atom == null) return;
            String source = atom.TgI();
            if (source == null) return;
            Spec spec = specs.computeIfAbsent(source, Spec::parse);
            if (spec == Spec.NONE) return;
            com.bitwig.graphics.sal ctx = g.cfM();
            bitwig.obf.foS live = atom.MRY(ctx);
            boolean empty = live == null
                || MemorySegment.ofAddress(live.FzB().IwV()).reinterpret(BLOCK).get(FLOAT, VALUES + 4L * spec.alive) <= 0f;
            if (!empty) return;
            com.bitwig.flt.document.core.master.device.AxS device =
                (com.bitwig.flt.document.core.master.device.AxS) atom.IwV(com.bitwig.flt.document.core.master.device.AxS.class);
            if (device == null) return;
            Ours o = widgets.computeIfAbsent(widget, k -> new Ours());
            float[] floats = spec.values(device);
            // header as the engine writes it: flag, (tempo and beat time, unused by this shader), then 4 and 4
            o.block.data.set(ValueLayout.JAVA_BYTE, 0, (byte) 1);
            o.block.data.set(ValueLayout.JAVA_BYTE, 16, (byte) 4);
            o.block.data.set(ValueLayout.JAVA_BYTE, 17, (byte) 4);
            for (int i = 0; i < floats.length; i++) o.block.data.set(FLOAT, VALUES + i * 4L, floats[i]);
            if (o.painter == null) {
                o.painter = new bitwig.obf.aTw();
                o.values = atom.cfM(ctx, o.block);
            }
            o.painter.cfM(ctx);
            o.painter.cfM(source);
            o.painter.cfM(g, o.values, (int) widget.Sxo(), (int) widget.yiX());
        } catch (Throwable t) {
            if (!loggedFail) {
                loggedFail = true;
                System.err.println("[shader-knobs] paint failed: " + t);
                t.printStackTrace();
            }
        }
    }
}
