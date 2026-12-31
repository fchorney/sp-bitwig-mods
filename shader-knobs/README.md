# Devices: Shader Displays From Knobs

> **Built against**: Bitwig 6.1.4 (macOS, universal)
>
> **Will map to**: the Bitwig builds Patchbay's map packs translate macOS 6.1.4 to
>
> **Mod ID**: shader-knobs

A native device's shader display gets its numbers from the sound engine, which may send none until a note plays. This
mod draws it from the knob values until then. It works for any shader that names its knobs in comment lines.

Used by the Sawmill instrument in [SP Bitwig Devices](https://github.com/fchorney/sp-bitwig-devices).

## For device authors

```
// @knob audioLow.x = pow10(A)     parameter key, optionally through pow10() and log2(); or a fixed number
// @alive audioLow.x               the engine's numbers count once this one is above 0 (default: the first @knob)
```

Slots: `audioLow`, `audioMedium`, `audioHigh`, `ctl` (`.x .y .z .w`).

- The engine must send the same meaning in each slot as the comment says, so put display math in the shader and send
  plain values from the sound code.
- Only the device's top-level parameters. Modulation shows once the engine's numbers arrive.
- A project or preset keeps its own copy of a shader: one saved without these lines stays blank until a note.

## Tested

| Date | Bitwig | Patchbay | Result |
|---|---|---|---|
| 2026-12-30 | 6.1.4 macOS | BML 0.36.0-dev.17 | 0.1.0-dev.4: Sawmill's four displays draw before the first note. |
| 2026-12-30 | 6.1.7 macOS (mapped by Patchbay) | BML 0.36.0-dev.17 | Same result. |
