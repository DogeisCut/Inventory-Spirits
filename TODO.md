# Initial Release

- [X] Curios Support
- [X] Cosmetic Armor Reworked Support
- [X] Aeronautics support (just need the proper entity tags so they attach to sublevels)
- [X] Punch to destroy and drop items (now takes a few hits instead of one, minecart/boat-style)
- [X] Right click to collect into inventory
- [X] custom sounds (one for breaking, hitting, collecting, spawning, and ambient)
- [X] solid block handling
    - yeah i ended up just relying on mc to do it for me
- [X] void handling
- [X] Lava handling
    - [X] Take into account the lava level when pushing the spirits out of lava
- [X] Jade support
    - [X] make it look cooler
    - [X] add owner
- [X] make it not crash if you dont have curios (and make sure the same doesnt happen for Cosmetic Armor Reworked)
- [X] make them not spawn if you dont have litterally anything
- [X] Make the spirits regen health like minecarts and boats
- [X] Store date of death, death location/rotation, and death reason on the entity for future config options
- [X] maybe make spirits do what items do where they pop up if they are inside of a block
- [X] fix spirits being erased by aeronautics if one is spawned at a sublevel but you are too far away from it when you
  died
    - might want to just rethink how im doing sable support at this point, it'd probably just be easier to fix the
      lerping bugs and
      forgoe the whole retaining in sublevels thing
- [X] Testing, (with friends!!)
    - [ ] BUG: spirit will be invisible if it was made outside of a client's loaded chunks
        - [ ] And rareley just randomly????
        - Cant reproduce, saving for next release
          will come back if you leave the area and come back.
    - [X] BUG(?): potential dupe with main armor slots and curios? Seemingly was a fluke/friend not paying attention
      though.
        - [X] Unable to reproduce, worth adding some additional dupe precautions though
    - [X] CONSIDERATION: spirits come out really fast from the void, it's kind of jarring how high they end up from a
      void hole...
    - [X] BUG: Spirits tracking a sub-level build up velocity below the void/in lava (they should just ignore it)
- [ ] make spirits unable to leave sub-level bounds while attached/inside to one (or prevent movement at all)
    - Current code was written for tracking, which spirits dont do anymore
    - im too lazy to fix this ATM im just gonna release the mod...

# Next Releases 

- [ ] Cool spawn animation, like synced with player death or smth
- [ ] (more) custom particles (one for breaking and maybe other stuff)
- [ ] Fix weird lerping delay for spirits teacking sub-levels
- [ ] Give spirits a bigger hitbox when attacked/interacted with?
    - Wind charges do it but I can't figure out how even when looking at their code...
- [ ] Config Options
    - [X] Create on void death (default: true)
    - [X] Create for creative players (default: true)
    - [X] Create for empty inventories (default: false)
    - [X] Allow stealing (default: true)
    - [ ] Max spirits per player (drops oldest) (default: Infinity)
    - [X] Store Behavior on death (default: store experience and items) (options: store experience and drop items, store
      experience and items, drop experience and store items)
    - [X] Experience returns on collect (default: whatever minecraft does)
    - [X] Punch drops items (default: true) (false would make this act like right-clicking)
    - [X] Float in lava (default: true)
    - [X] Float in water (default: false)
    - [X] Glow Effect on spirits (default: false)
    - [ ] Auto-destroy timer (default: Infinity)
    - [ ] Destroy behavior (drop, disappear) (default: drop)
    - [X] Destroy/punchable spirits (default: true)
    - [ ] Drop overflowing items (default: true) (false would make the spirit stick around, only giving what it can fit
      until you clear your inventory)
    - [ ] Retain inventory layout (default: true)
    - [ ] Drop existing inventory on collect (default: false)
    - [ ] Void death height offset (default: 0 blocks)
    - [ ] Cap void death to minimum block height (default: true)
    - [ ] Enable /dropspirits command (default: false)
    - [ ] Remove spirit on collection (default: true)
    - [ ] Show GUI on interact (default: false) (just auto collects instead)
    - [ ] Moveable spirits (default: false)
    - [ ] Solid spirits (default: false)
    - [ ] Pushable spirits (default: false)
    - [ ] Leashable spirits (default: false)
    - [X] Push spirits out of these blocks (default: bedrock, void_air, end_portal_frame, end_portal, end_gateway,
      nether_portal) (this is redundant since i just made spirits solid, though that could be config too)
    - [ ] Spirits go through portals (default: false)
    - [ ] Auto collect distance (default: disabled) (is normally a radius)
    - [ ] Spirit ambient noises (default: true)
    - [ ] Spirit particles (default: true)
    - [ ] Show spirit owner on hover (default: false) (will be done through fancy outlined text rather than a nametag)
    - [ ] Require shift right click to collect (default: false)
    - [ ] Allow spirits to pick up items (default: false)
    - [ ] Allow spirits to pick up experience (default: false)
    - [ ] Mob inventory spirit drop behavior (default: never) (options: always, when holding player items, never)
    - [ ] Spirits retain potion effects option
    - [ ] Spirit copy locator bar color (plus backport support for if you bar color is changed)
    - Some of these are mutually exclusive and need to be merged accordingly
    - Also a lot of these are ideas and havent been updated with me developing the mod so they probably don't make sense
