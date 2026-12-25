# ShulkerInventoryViewer — ViaFabricPlus legacy-data fix (source)

Minecraft 26.2 / Fabric. This build attempts to reconstruct shulker previews from the original
legacy NBT retained by ViaFabricPlus/ViaVersion.

## Why this build exists
The supplied `latest.log` shows that `minecraft:custom_data` contains
`BlockEntityTag.Items` with the original 1.12-style `id`, `Count`, `Damage`, and `Slot` fields.
For example, `minecraft:stone` with `Damage:5` means andesite, while the modern
`minecraft:container` component may already have the translated/wrong stack list.

The reader now detects legacy `Count`/`Damage` item tags, maps common 1.12 ids and metadata
variants to modern item ids (stone variants, logs, planks, wool/colors, dirt, sandstone, etc.),
and selects the most populated candidate inventory. This is a targeted workaround, not a complete
mapping of every item in Minecraft 1.12.2. Unknown ids fall back to the modern codec or same-name item.

## Build
Requires Java 25 and Gradle. Run `gradle build`; the mod JAR is written to `build/libs/`.
This ZIP contains source, not a precompiled JAR. Test in a copy of the instance first.

## Compatibility

- Compatible with Minecraft 1.12.2 servers via ViaFabricPlus on a Minecraft 26.2 client.
