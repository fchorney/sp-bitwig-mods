# Plan: don't lose devices or settings when a device is missing

Status: planned, not started. Written 2026-12-15.

## The problem

With 0.1.0-dev.1, a project whose device can't be found opens with the **Missing Device**
placeholder. Saving in that state writes the placeholder into the project, and putting the device
back afterwards does not fully undo it.

Observed once (Windows, Bitwig 6.1.10, 2026-12-15), in a project saved while several framework
devices were missing and reopened with them present:

- the saved instances still carried the name "Missing Device" next to the real device's UUID;
- an affected device kept processing audio, but its bypass button didn't stop it, and its displays
  drew nothing;
- a freshly added copy of the same device worked;
- an auto-backup from before the save opened correctly.

Not known: why the devices were missing on that launch, and exactly which parts of an instance the
save changes.

## Decisions

- DECIDED 2026-12-15: cache every device that loads, and use the cached copy when the lookup fails,
  because a project that opens with the real device has nothing to damage on save.
- DECIDED 2026-12-15: warn on project open, with an on-screen notification (adds a dependency on
  Notifications Framework), because the damage happened without anything showing it.
- DECIDED 2026-12-15: preserve the settings of a never-cached device through a save, if that turns
  out to be possible.
- DECIDED 2026-12-15: build on the Mac (the source is in 6.1.4 macOS names and the build script
  assumes a Unix shell), then test on Windows as well.

## Lookup order

1. The real device file, when Bitwig or the framework finds it. Copy it into the cache.
2. Otherwise the cached copy.
3. Otherwise the placeholder.

## Stages

### 1. Investigate

- Find a method that sees the final result of the lookup, whoever supplied it. Framework: Nitro
  Devices answers for its registered devices with a `REPLACE_CALL` hook on the package lookup used
  by project recall (`iJW.cfM(UUID)` calling `Xa.MRY(UUID)` in its 6.1.4 Windows build; macOS
  names to be worked out). Our current hook is only on the fallback underneath (`TL.cfM` inside
  `TL.MRY`, 6.1.4 macOS names).
- By hand, give Bitwig a cached file for an unregistered UUID. Check: does the panel show the lock
  icon, does audio run, do parameters, displays and bypass work, is the project unchanged after a
  save and a reopen with the device back. **If this fails, the cache design has to change.**
- Also check the case where the framework mod itself is off.
- Check whether any other caller of `TL.MRY` relies on the exception (see `PROPOSAL.md`).

### 2. Cache

- Copy non-stock device files (not from Bitwig's own Library) to `data/cache/<uuid>.bwdevice`.
- Refresh a cached copy when the source file has changed.
- A failure to copy must never stop the device loading.

### 3. Fallback

- On a failed lookup, return the cached file if there is one, else the placeholder. Log which.
- A way to clear the cache, so a device removed on purpose can be made to go away.

### 4. Warning

- On project open, list the devices that came from the cache and those that are placeholders.
- For placeholders, say not to save.

### 5. Settings of never-cached devices

Unexplored. First compare a saved instance before and after a placeholder save, to see what is
lost. Candidate approaches, none checked:

- keep the loaded instance data and write it back on save;
- build the placeholder from the instance data in the project, with the same parameters and ports;
- if neither works, stop Save from overwriting the file while placeholders are loaded.

This stage may change or be dropped after the comparison. Stages 1 to 4 don't depend on it.

### 6. Test

For each: open, save, restore the device, reopen. Settings, bypass, routing and displays should
match the original.

- a cached device removed from its folder;
- a never-cached device;
- the framework mod turned off;
- macOS and Windows.

## Limits

A device that was never loaded on the machine can't be served from the cache. Until stage 5 is
solved, the warning is its only protection.
