# XP Fountain for Bedrock Edition

The Bedrock Edition add-on: the same XP Fountain as the Java mod, built with add-on packs and the Script API
instead of Fabric.

- **Minecraft:** Bedrock Edition 1.26.60 or newer
- **Version:** 1.0.0
- **Packs:** `XpFountain_BP` (behavior: the block, recipe and script) and `XpFountain_RP` (resources: textures
  and text). Each needs the other.

## How it works

- Craft it and place it. The front faces you.
- Give it a redstone signal: a lever on the block, a redstone torch, a block of redstone, redstone dust, a pressure
  plate or a button.
  - **On:** the front lights up and it throws a Bottle o' Enchanting out of the front twice a second. Each bottle
    shatters and gives 3 to 11 XP, the same as one thrown by hand.
  - **Off:** nothing comes out.
- Mine it to pick it up again (a pickaxe is quickest).

## Recipe

| | | |
|---|---|---|
| Block of Gold | Block of Diamond | Block of Gold |
| Lapis Lazuli Block | Dispenser | Lapis Lazuli Block |
| Block of Gold | Block of Redstone | Block of Gold |

## How it differs from the Java mod

| | Java | Bedrock |
|---|---|---|
| What comes out | XP orbs | Bottles o' Enchanting that shatter into XP orbs |
| Orbs piling up | Orbs join together, so they never pile up | It pauses while 40 or more orbs are lying close by, and carries on once they're collected |
| Achievements | Unaffected | Off in any world that uses a non-Marketplace add-on (a Bedrock rule) |

## Packaging

Every push builds the `.mcaddon`. Pushes to the `bedrock` and `main` branches also put it on the
**XP Fountain Bedrock 1.0.0** release.

To make one by hand, from this folder:

```sh
zip -r XpFountain-1.0.0.mcaddon XpFountain_BP XpFountain_RP
```
