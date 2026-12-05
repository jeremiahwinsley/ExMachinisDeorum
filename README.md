# Ex Machinis: Divitiae Deorum
Automation addon for Ex Deorum.

### Licensing
Java code in the repo is licensed under MIT, full text can be found in `/LICENSE.code`.

Textures are all rights reserved.

Sieve and hammer textures and models made by Cesar Zorak.

### Minecraft 26.1.2 port (branch `26.1.2`)
An unofficial port to Minecraft 26.1.2 / NeoForge 26.1.2 (Java 25), for use with Ex Deorum 4.0.

- Ex Deorum 4.0 for 26.1.2 has no published Maven artifact, so the build compiles against a local jar:
  `../ExDeorum/build/libs/exdeorum-4.0.jar` by default, or `-Pexdeorum_jar=<path>`.
- The data generators are not ported yet (`net/permutated/exmachinis/data` is excluded from the build).
  The JSON in `src/generated/resources` was converted to the 26.1 formats by hand.
- Item storage still uses the legacy `ItemStackHandler`, exposed to other mods through the new transfer API
  (`Capabilities.Item.BLOCK`) by `ItemHandlerResourceAdapter`.
