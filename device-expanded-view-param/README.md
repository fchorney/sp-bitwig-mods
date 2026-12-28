# Devices: Expanded View Parameter

A native (Bitwig or Nitro) device that has a parameter with the id `EXPANDED_VIEW` gets that parameter set to
**On** while the device's expanded view is open and **Off** when it closes. A device's DSP has no other way to know
whether its expanded view is shown, so this lets it skip display work nobody sees.

Devices without an `EXPANDED_VIEW` parameter are not touched.

How it works: Bitwig keeps the open state in the device's `is_maximized_panel_shown` field. The mod runs after that
field changes, and when a device has loaded, and sets the parameter to match without adding an undo step. (Bitwig
reopens a project with the expanded view closed, whatever it was when saved.)

Built against Bitwig 6.1.4 (macOS). Patchbay's map packs translate it to the other builds they cover (offline preparation checked on macOS 6.1.4 and 6.1.7; tested live on macOS 6.1.7).
