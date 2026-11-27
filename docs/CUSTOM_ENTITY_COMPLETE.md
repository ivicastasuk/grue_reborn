# Custom Grue entity - rc.5

The Enderman runtime body has been removed.

Implemented:

- registered `grue_reborn:grue` entity type;
- dedicated `GrueEntity` with no vanilla goals;
- 0.72 x 2.95 block collision box and 2.58 block eye height;
- registered monster attributes;
- server-authoritative hunt controller now operates directly on `GrueEntity`;
- apparitions use the same entity with synchronized `apparition` state;
- custom tall humanoid `GrueModel`;
- dedicated `GrueRenderer` and texture;
- shadow/ash particles remain an atmospheric layer around the actual model;
- spawn and locomotion clearance checks require three vertical air blocks;
- no Enderman runtime dependency remains.

The gameplay algorithms (darkness timer, gaze freeze, stalking, rush, profiles,
adaptation, anti-cheese, multiplayer pressure and capture sequence) are retained.
