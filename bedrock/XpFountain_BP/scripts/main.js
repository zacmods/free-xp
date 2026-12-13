// XP Fountain for Bedrock Edition, by ZacMods.
//
// While the block gets a redstone signal it throws a Bottle o' Enchanting out of its front
// twice a second. Each bottle shatters and gives 3 to 11 XP, the same as one thrown by hand.
// With no signal it does nothing. It never needs filling.

import { system } from "@minecraft/server";

const POWERED = "xpfountain:powered";
const FACING = "minecraft:facing_direction";

// The front points away from the player who placed it: the opposite of the way they were looking.
const FRONT = {
    north: { x: 0, y: 0, z: 1 },
    south: { x: 0, y: 0, z: -1 },
    east: { x: -1, y: 0, z: 0 },
    west: { x: 1, y: 0, z: 0 },
    down: { x: 0, y: 1, z: 0 },
    up: { x: 0, y: -1, z: 0 },
};

// Bedrock orbs don't join together like Java's, so a fountain left running with nobody
// collecting would pile up orbs. It waits while this many are lying close by.
const MAX_NEARBY_ORBS = 40;

function setPowered(block, powered) {
    const value = powered ? "on" : "off";
    if (block.permutation.getState(POWERED) !== value) {
        block.setPermutation(block.permutation.withState(POWERED, value));
    }
}

function isPowered(block) {
    const power = block.getRedstonePower();
    if (typeof power === "number") {
        return power > 0;
    }
    // Power can't be read here: trust the last redstone update.
    return block.permutation.getState(POWERED) === "on";
}

function throwBottle(block) {
    const dir = FRONT[block.permutation.getState(FACING)] ?? FRONT.north;
    const centre = { x: block.location.x + 0.5, y: block.location.y + 0.5, z: block.location.z + 0.5 };
    const start = {
        x: centre.x + dir.x * 0.75,
        y: centre.y + dir.y * 0.75 - 0.1,
        z: centre.z + dir.z * 0.75,
    };
    const dimension = block.dimension;

    const orbs = dimension.getEntities({ type: "minecraft:xp_orb", location: centre, maxDistance: 5 });
    if (orbs.length >= MAX_NEARBY_ORBS) {
        return;
    }

    const bottle = dimension.spawnEntity("minecraft:xp_bottle", start);
    // A gentle lob out of the front, so it lands and shatters a block or so away.
    const velocity = dir.y === 0
        ? { x: dir.x * 0.25 + (Math.random() - 0.5) * 0.05, y: 0.15, z: dir.z * 0.25 + (Math.random() - 0.5) * 0.05 }
        : { x: (Math.random() - 0.5) * 0.08, y: dir.y * 0.3, z: (Math.random() - 0.5) * 0.08 };
    const projectile = bottle.getComponent("minecraft:projectile");
    if (projectile) {
        projectile.shoot(velocity);
    } else {
        bottle.applyImpulse(velocity);
    }
    dimension.playSound("random.click", start, { volume: 0.4, pitch: 1.6 });
}

system.beforeEvents.startup.subscribe((event) => {
    event.blockComponentRegistry.registerCustomComponent("xpfountain:fountain", {
        // A signal turned on or off: light up or go dark straight away.
        onRedstoneUpdate(e) {
            setPowered(e.block, e.powerLevel > 0);
        },
        // Every half second: check the signal, then throw a bottle if it's on.
        onTick(e) {
            const block = e.block;
            const powered = isPowered(block);
            setPowered(block, powered);
            if (powered) {
                throwBottle(block);
            }
        },
    });
});
