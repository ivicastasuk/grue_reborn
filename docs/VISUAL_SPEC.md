# Grue visual specification

## Approved direction

The Grue is not a conventional monster with readable skin, clothing or anatomy. It should look like darkness temporarily assuming a humanoid shape.

### Silhouette

- Apparent height: about 3 blocks.
- Very narrow torso.
- Long arms reaching well below the hips.
- Slight forward hunch while stalking.
- Fingers/claws should read as elongated shadow strands rather than solid blades.
- Outline must remain irregular and unstable.

### Head and face

- No visible mouth, nose or normal facial planes.
- Two small cold-white eyes are the only consistently readable feature.
- Eyes may flicker or disappear for a frame/beat; they must not look like lamps.

### Surface

- Near-black, with no normal material highlights.
- Edges dissolve into smoke/ash wisps.
- In near-total darkness the player should often perceive only the eyes and a slight disturbance in the background.
- Partial light reveals more of the silhouette but simultaneously destabilizes it.

### Light response

- Safe light does not make the Grue burn like a zombie.
- It loses cohesion, sheds dark wisps and dissolves.
- The transition should be supernatural, quiet and quick rather than fiery.

### Motion

- Idle: almost perfectly still, with only edge movement.
- Stalk: slow and deliberate.
- Approach: increasingly direct, minimal lateral wandering.
- Attack: sudden forward reach/lunge rather than a conventional punch animation.

## Current prototype and 1.21.1 renderer target

The current implementation uses an invisible server entity plus vanilla smoke/ash/end-rod particles as a temporary presentation layer.

Because Grue Reborn now targets Minecraft 1.21.1 exclusively, the final renderer can be implemented directly against the 1.21.1 entity rendering API without cross-version renderer adapters. The final renderer should preserve this specification and replace only the presentation layer.
