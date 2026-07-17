# Magical Horizon foundation

The project currently keeps `magical_horizon` as its persisted mod namespace.
Changing it after worlds or add-ons exist will require an explicit migration.

## First invariant: aspect definitions

Aspect identifiers are `ResourceLocation` values loaded from
`data/<namespace>/aspects/*.json`. They never depend on numeric IDs or load
order. A definition is either primal (zero components) or compound (two
components).

Aspect quantities use the separate immutable `AspectList` value object. It
rejects zero and negative entries, detects integer overflow, keeps stable key
ordering, and never exposes mutable maps. Recipes, object tags, essentia and vis
must share this type rather than introduce subsystem-specific amount maps.

The server data pack is authoritative. A reload is parsed and validated into a
new immutable snapshot; the active snapshot changes only if the entire reload
succeeds. Forge's data-pack synchronization event sends that snapshot to each
client on login and after `/reload`.

Validation rejects:

- duplicate identifiers;
- colors outside 24-bit RGB;
- definitions with one or more than two components;
- missing component references;
- direct or indirect component cycles.

`MagicalHorizonApi` exposes read-only server and client views. Future gameplay
systems must consume that API instead of holding mutable aspect instances.

## Next vertical slice

The next layer is object-aspect resolution: explicit item/block/entity rules,
Forge tags, recipe-derived fallback, deterministic caching, and cycle-safe
recipe traversal. Player scanning and knowledge storage will build on that
resolver.
