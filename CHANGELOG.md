# Changelog

## 0.2.4-1.7.10

- Default key binding removed: no key is bound to the settings screen out of the box. The Mods-list config button remains available, and a key can still be bound manually under Options -> Controls -> Smooth Hotbar.

## 0.2.3-1.7.10

- Adaptive speed for fast scrolling: estimates scrolling speed and shortens the slide time constant so the selection frame keeps up instead of lagging behind.

## 0.2.2-1.7.10

- Wrap-around only for edge-to-edge moves (slot 0 <-> slot 8); other moves slide straight through intervening slots.
- Snap frame position to physical device pixels and only enable scissor clipping during wrap-around, fixing shimmer and tearing at high GUI scales.

## 0.2.1-1.7.10

- In-game settings screen reachable from the Forge Mods list (`guiFactory`), with live slider preview.

## 0.1.x-1.7.10

- Initial 1.7.10 port: Mixin hook on `GuiIngameForge.renderHotbar` redirecting the selection frame draw to an animated renderer.
