# Devices: Expanded View Parameter

A native (Bitwig or Nitro) device that has a parameter with the id `EXPANDED_VIEW` gets that parameter set to
**On** while the device's expanded view is open and **Off** when it closes. A device's DSP has no other way to know
whether its expanded view is shown, so this lets it skip display work nobody sees.

Devices without an `EXPANDED_VIEW` parameter are not touched.

How it works: Bitwig keeps the open state in the device's `is_maximized_panel_shown` field. The mod runs after that
field changes and sets the parameter without adding an undo step.

Built against Bitwig 6.1.4 (macOS). Patchbay's map packs translate it to the other builds they cover (offline preparation checked on macOS 6.1.4 and 6.1.7; tested live on macOS 6.1.7).
