package io.github.dogeiscut.inventory_spirits.content.inventory_spirit;

import dev.ryanhcode.sable.mixinterface.entity.entities_stick_sublevels.EntityStickExtension;
import io.github.dogeiscut.inventory_spirits.registry.ISConfig;
import io.github.dogeiscut.inventory_spirits.registry.ISEntities;
import io.github.dogeiscut.inventory_spirits.registry.ISParticles;
import io.github.dogeiscut.inventory_spirits.registry.ISSoundEvents;
import io.github.dogeiscut.inventory_spirits.util.ExperienceHelper;
import io.github.dogeiscut.inventory_spirits.util.InventoryRestoreHelper;
import lain.mods.cos.api.CosArmorAPI;
import lain.mods.cos.api.inventory.CAStacksBase;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.fml.ModList;
import org.jetbrains.annotations.Nullable;
import top.theillusivec4.curios.api.CuriosApi;

import java.util.*;

public class InventorySpiritEntity extends Entity {

    // TODO (Next Release): Config option
    private static final float MAX_DAMAGE = 3.0f;
    private static final float DAMAGE_DECAY_PER_TICK = MAX_DAMAGE / 40.0f;
    // TODO (Next Release): Config option
    private static final double FLOAT_ACCELERATION = 0.005d;
    // TODO (Next Release): Config option
    private static final double MAX_FLOAT_SPEED = 3.0d;
    // TODO (Next Release): Config option
    private static final double FRICTION = 0.70d;
    // TODO (Next Release): Config option
    private static final int VERTICAL_SAFETY_MARGIN = 1;
    // TODO (Next Release): Config option
    private static final double MAX_VOID_RISE_SPEED = 1.0d;
    // TODO (Next Release): Config option
    private static final float INTERACTION_SIZE = 1.0f;

    private static final EntityDataAccessor<Optional<UUID>> DATA_OWNER_UUID =
            SynchedEntityData.defineId(InventorySpiritEntity.class, EntityDataSerializers.OPTIONAL_UUID);

    private final List<StoredItemRecord> storedItems = new ArrayList<>();
    private int totalExperience;

    private float accumulatedDamage = 0.0f;
    private boolean spawnEffectsPlayed = false;

    // These are for some future config!!
    private long deathTime;
    private double deathX, deathY, deathZ;
    private float deathYRot, deathXRot;
    private String deathReasonId = "";
    private String deathReasonText = "";

    private int lerpSteps = 0;
    private double lerpX, lerpY, lerpZ;
    private float lerpYRot, lerpXRot;

    public InventorySpiritEntity(EntityType<?> entityType, Level level) {
        super(entityType, level);
        this.totalExperience = 0;
    }

    @Nullable
    public static InventorySpiritEntity fromPlayer(Player player, boolean clearPlayer, @Nullable DamageSource damageSource) {
        InventorySpiritEntity entity = new InventorySpiritEntity(ISEntities.INVENTORY_SPIRIT.get(), player.level());

        entity.setOwner(player.getUUID());

        entity.deathTime = System.currentTimeMillis();
        entity.deathX = player.getX();
        entity.deathY = player.getY();
        entity.deathZ = player.getZ();
        entity.deathYRot = player.getYRot();
        entity.deathXRot = player.getXRot();
        if (damageSource != null) {
            entity.deathReasonId = damageSource.getMsgId();
            entity.deathReasonText = damageSource.getLocalizedDeathMessage(player).getString();
        }

        int points = ExperienceHelper.getPlayerExperiencePoints(player);
        ISConfig.ExperienceMode mode = ISConfig.Server.EXPERIENCE_MODE.get();

        int stored = switch (mode) {
            case ISConfig.ExperienceMode.FULL -> points;
            case ISConfig.ExperienceMode.VANILLA -> ExperienceHelper.getVanillaDeathExperience(points);
            case ISConfig.ExperienceMode.DROP -> 0;
        };
        stored = (int) ((long) stored * ISConfig.Server.EXPERIENCE_PERCENT.get() / 100);
        entity.setTotalExperience(stored);

        if (clearPlayer && mode != ISConfig.ExperienceMode.DROP) {
            player.totalExperience = 0;
            player.experienceLevel = 0;
            player.experienceProgress = 0.0f;
        }

        for (int i = 0; i < player.getInventory().items.size(); i++) {
            ItemStack stack = player.getInventory().items.get(i);
            if (!stack.isEmpty()) {
                entity.storeItem(stack, StoredItemRecord.Category.INVENTORY, i, "items");
                if (clearPlayer) player.getInventory().items.set(i, ItemStack.EMPTY);
            }
        }

        for (int i = 0; i < player.getInventory().armor.size(); i++) {
            ItemStack stack = player.getInventory().armor.get(i);
            if (!stack.isEmpty()) {
                entity.storeItem(stack, StoredItemRecord.Category.INVENTORY, i, "armor");
                if (clearPlayer) player.getInventory().armor.set(i, ItemStack.EMPTY);
            }
        }

        for (int i = 0; i < player.getInventory().offhand.size(); i++) {
            ItemStack stack = player.getInventory().offhand.get(i);
            if (!stack.isEmpty()) {
                entity.storeItem(stack, StoredItemRecord.Category.INVENTORY, i, "offhand");
                if (clearPlayer) player.getInventory().offhand.set(i, ItemStack.EMPTY);
            }
        }

        if (ModList.get().isLoaded("curios") && !ISConfig.Server.DISABLE_CURIOS_SUPPORT.get()) {
            CuriosApi.getCuriosInventory(player).ifPresent(handler -> {
                handler.getCurios().forEach((identifier, stacksHandler) -> {
                    var stacks = stacksHandler.getStacks();
                    for (int i = 0; i < stacks.getSlots(); i++) {
                        ItemStack stack = stacks.getStackInSlot(i);
                        if (!stack.isEmpty()) {
                            entity.storeItem(stack, StoredItemRecord.Category.CURIOS, i, identifier);
                            if (clearPlayer) stacks.setStackInSlot(i, ItemStack.EMPTY);
                        }
                    }
                });
            });
        }

        if (ModList.get().isLoaded("cosmeticarmorreworked") && !ISConfig.Server.DISABLE_COSMETIC_ARMOR_REWORKED_SUPPORT.get()) {
            CAStacksBase cosArmor = CosArmorAPI.getCAStacks(player.getUUID());
            for (int i = 0; i < cosArmor.getSlots(); i++) {
                ItemStack stack = cosArmor.getStackInSlot(i);
                if (!stack.isEmpty()) {
                    entity.storeItem(stack, StoredItemRecord.Category.COSMETIC_ARMOR, i, "armor");
                    if (clearPlayer) cosArmor.setStackInSlot(i, ItemStack.EMPTY);
                }
            }
        }

        if (!ISConfig.Server.CREATE_FOR_EMPTY.get()
                && entity.getTotalExperience() == 0 && entity.getStoredItems().isEmpty()) {
            return null;
        }

        entity.setGlowingTag(ISConfig.Server.GLOWING.get());

        return entity;
    }

    private boolean canAccess(Player player) {
        return ISConfig.Server.ALLOW_STEALING.get() || getOwner() == null
                || player.getUUID().equals(getOwner());
    }

    public void drop() {
        if (this.isRemoved()) return;

        for (StoredItemRecord storedItem : storedItems) {
            this.spawnAtLocation(storedItem.stack().copy(), getBbHeight() / 2.0f);
        }
        if (this.totalExperience > 0 && this.level() instanceof ServerLevel serverLevel) {
            ExperienceOrb.award(serverLevel, this.position(), this.totalExperience);
            this.totalExperience = 0;
        }
        playDestroyEffects();
        this.remove(RemovalReason.KILLED);
    }

    public void collect(Player player) {
        if (this.level().isClientSide() || this.isRemoved()) return;

        for (StoredItemRecord record : storedItems) {
            InventoryRestoreHelper.restoreItem(player, record);
        }
        storedItems.clear();

        if (this.totalExperience > 0) {
            player.giveExperiencePoints(this.totalExperience);
            this.totalExperience = 0;
        }

        player.displayClientMessage(Component.translatable("entity.inventory_spirits.inventory_spirit.collected"), false);
        playCollectEffects();
        this.discard();
    }

    public void storeItem(ItemStack stack, StoredItemRecord.Category category, int originalSlot, String subType) {
        if (!stack.isEmpty()) {
            this.storedItems.add(new StoredItemRecord(stack.copy(), category, originalSlot, subType));
        }
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        if (!this.level().isClientSide()) {
            if (this.isRemoved()) return InteractionResult.PASS;

            if (canAccess(player)) {
                if (!ISConfig.Server.REQUIRE_SHIFT.get() || player.isShiftKeyDown()) {
                    this.collect(player);
                } else {
                    player.displayClientMessage(Component.translatable("entity.inventory_spirits.inventory_spirit.hint"), true);
                    ClientboundSoundPacket packet = new ClientboundSoundPacket(
                            ISSoundEvents.SPIRIT_REJECT,
                            SoundSource.NEUTRAL,
                            player.getX(),
                            player.getY(),
                            player.getZ(),
                            1.0f,
                            1.0f,
                            player.getRandom().nextLong()
                    );
                    ((ServerPlayer) player).connection.send(packet);
                }
            } else {
                player.displayClientMessage(Component.translatable("entity.inventory_spirits.inventory_spirit.steal"), true);
                ClientboundSoundPacket packet = new ClientboundSoundPacket(
                        ISSoundEvents.SPIRIT_REJECT,
                        SoundSource.NEUTRAL,
                        player.getX(),
                        player.getY(),
                        player.getZ(),
                        1.0f,
                        1.0f,
                        player.getRandom().nextLong()
                );
                ((ServerPlayer) player).connection.send(packet);
            }
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.CONSUME;
    }

    @Override
    public boolean isPickable() {
        return true;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (this.level().isClientSide() || this.isRemoved() || this.isInvulnerableTo(source)) {
            return false;
        }

        if (!ISConfig.Server.PUNCHABLE.get()) return false;
        if (source.getEntity() instanceof Player p && !canAccess(p)) return false;

        // TODO (Next Release): Additional config for handling stealing with breaking

        this.markHurt();
        this.accumulatedDamage += amount;

        if (this.accumulatedDamage > MAX_DAMAGE) {
            if (!ISConfig.Server.PUNCH_DROPS_ITEMS.get() && source.getEntity() instanceof Player p) {
                this.collect(p);
            } else {
                this.drop();
            }
        } else if (this.level() instanceof ServerLevel serverLevel) {
            playHitEffects();
        }

        return true;
    }

    @Override
    public boolean isInvulnerableTo(DamageSource damageSource) {
        // TODO (Next Release): Config option
        return !damageSource.is(DamageTypes.PLAYER_ATTACK);
    }

    @Override
    public void lerpTo(double x, double y, double z, float yRot, float xRot, int steps) {
        this.lerpX = x;
        this.lerpY = y;
        this.lerpZ = z;
        this.lerpYRot = yRot;
        this.lerpXRot = xRot;
        this.lerpSteps = steps;
    }

    public List<StoredItemRecord> getStoredItems() {
        return Collections.unmodifiableList(this.storedItems);
    }

    @Nullable
    public UUID getOwner() {
        return this.entityData.get(DATA_OWNER_UUID).orElse(null);
    }

    public void setOwner(@Nullable UUID owner) {
        this.entityData.set(DATA_OWNER_UUID, Optional.ofNullable(owner));
    }

    public int getTotalExperience() {
        return totalExperience;
    }

    public void setTotalExperience(int totalExperience) {
        this.totalExperience = totalExperience;
    }

    public long getDeathTime() {
        return deathTime;
    }

    public Vec3 getDeathLocation() {
        return new Vec3(deathX, deathY, deathZ);
    }

    public float getDeathYRot() {
        return deathYRot;
    }

    public float getDeathXRot() {
        return deathXRot;
    }

    public String getDeathReasonId() {
        return deathReasonId;
    }

    public String getDeathReasonText() {
        return deathReasonText;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(DATA_OWNER_UUID, Optional.empty());
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag compoundTag) {
        this.storedItems.clear();
        if (compoundTag.contains("StoredItemsList", ListTag.TAG_LIST)) {
            ListTag list = compoundTag.getList("StoredItemsList", ListTag.TAG_COMPOUND);
            HolderLookup.Provider registries = this.registryAccess();
            for (int i = 0; i < list.size(); i++) {
                CompoundTag tag = list.getCompound(i);
                this.storedItems.add(StoredItemRecord.load(tag, registries));
            }
        }
        if (compoundTag.hasUUID("Owner")) this.setOwner(compoundTag.getUUID("Owner"));
        if (compoundTag.contains("TotalExperience")) this.totalExperience = compoundTag.getInt("TotalExperience");
        if (compoundTag.contains("AccumulatedDamage"))
            this.accumulatedDamage = compoundTag.getFloat("AccumulatedDamage");
        if (compoundTag.contains("SpawnEffectsPlayed"))
            this.spawnEffectsPlayed = compoundTag.getBoolean("SpawnEffectsPlayed");
        if (compoundTag.contains("DeathTime")) this.deathTime = compoundTag.getLong("DeathTime");
        if (compoundTag.contains("DeathX")) this.deathX = compoundTag.getDouble("DeathX");
        if (compoundTag.contains("DeathY")) this.deathY = compoundTag.getDouble("DeathY");
        if (compoundTag.contains("DeathZ")) this.deathZ = compoundTag.getDouble("DeathZ");
        if (compoundTag.contains("DeathYRot")) this.deathYRot = compoundTag.getFloat("DeathYRot");
        if (compoundTag.contains("DeathXRot")) this.deathXRot = compoundTag.getFloat("DeathXRot");
        if (compoundTag.contains("DeathReasonId")) this.deathReasonId = compoundTag.getString("DeathReasonId");
        if (compoundTag.contains("DeathReasonText")) this.deathReasonText = compoundTag.getString("DeathReasonText");
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag compoundTag) {
        ListTag list = new ListTag();
        HolderLookup.Provider registries = this.registryAccess();
        for (StoredItemRecord record : this.storedItems) {
            list.add(record.save(registries));
        }
        compoundTag.put("StoredItemsList", list);
        UUID owner = this.getOwner();
        if (owner != null) compoundTag.putUUID("Owner", owner);
        compoundTag.putInt("TotalExperience", this.totalExperience);
        compoundTag.putFloat("AccumulatedDamage", this.accumulatedDamage);
        compoundTag.putBoolean("SpawnEffectsPlayed", this.spawnEffectsPlayed);
        compoundTag.putLong("DeathTime", this.deathTime);
        compoundTag.putDouble("DeathX", this.deathX);
        compoundTag.putDouble("DeathY", this.deathY);
        compoundTag.putDouble("DeathZ", this.deathZ);
        compoundTag.putFloat("DeathYRot", this.deathYRot);
        compoundTag.putFloat("DeathXRot", this.deathXRot);
        compoundTag.putString("DeathReasonId", this.deathReasonId);
        compoundTag.putString("DeathReasonText", this.deathReasonText);
    }

    @Override
    public void tick() {
        super.tick();

        this.setOldPosAndRot();

        if (this.level().isClientSide()) {
            if (this.lerpSteps > 0) {
                double nextX = Mth.lerp(1.0d / this.lerpSteps, this.getX(), this.lerpX);
                double nextY = Mth.lerp(1.0d / this.lerpSteps, this.getY(), this.lerpY);
                double nextZ = Mth.lerp(1.0d / this.lerpSteps, this.getZ(), this.lerpZ);
                float nextYRot = (float) Mth.lerp(1.0d / this.lerpSteps, this.getYRot(), this.lerpYRot);
                float nextXRot = (float) Mth.lerp(1.0d / this.lerpSteps, this.getXRot(), this.lerpXRot);
                this.lerpSteps--;
                this.setPos(nextX, nextY, nextZ);
                this.setRot(nextYRot, nextXRot);
            }

            if (ISConfig.Client.PARTICLES.get() && this.tickCount % 5 == 0) {
                double offsetX = (this.random.nextDouble() - 0.5d) * 0.25d;
                double offsetY = getBbHeight() / 2.0f - (this.random.nextDouble() - 0.5d) * 0.25d;
                double offsetZ = (this.random.nextDouble() - 0.5d) * 0.25d;

                double speedX = (this.random.nextDouble() - 0.5d) * 0.05d;
                double speedY = 0.066d - ((this.random.nextDouble() - 0.5d) * 0.033);
                double speedZ = (this.random.nextDouble() - 0.5d) * 0.05d;
                this.level().addParticle(
                        ISParticles.INVENTORY_SPIRIT_DUST.get(),
                        this.getX() + offsetX,
                        this.getY() + offsetY,
                        this.getZ() + offsetZ,
                        speedX, speedY, speedZ
                );
            }
            return;
        }

        if (!this.spawnEffectsPlayed) {
            this.spawnEffectsPlayed = true;
            playSpawnEffects();
        }

        if (this.accumulatedDamage > 0.0f) {
            this.accumulatedDamage = Math.max(0.0f, this.accumulatedDamage - DAMAGE_DECAY_PER_TICK);
        }

        applyFloatPhysics();
        playAmbientSounds();
    }

    private void applyFloatPhysics() {
        if (!(this.level() instanceof ServerLevel serverLevel)) return;

        if (ModList.get().isLoaded("sable") && ((EntityStickExtension) this).sable$getPlotPosition() != null) {
            this.setDeltaMovement(Vec3.ZERO);
            return;
        }

        this.noPhysics = !this.level().noCollision(this, this.getBoundingBox().deflate(1.0E-7));
        if (this.noPhysics) {
            this.moveTowardsClosestSpace(this.getX(), (this.getBoundingBox().minY + this.getBoundingBox().maxY) / 2.0d, this.getZ());
        }

        Vec3 motion = this.getDeltaMovement();
        double dx = motion.x;
        double dy = motion.y;
        double dz = motion.z;

        ProjectileUtil.rotateTowardsMovement(this, 0.2F);

        int minY = serverLevel.getMinBuildHeight();
        int maxY = serverLevel.getMaxBuildHeight();
        double y = this.getY();

        BlockPos pos = this.blockPosition();
        FluidState fluidState = this.level().getFluidState(pos);
        boolean floating = (ISConfig.Server.FLOAT_IN_LAVA.get() && fluidState.is(FluidTags.LAVA))
                || (ISConfig.Server.FLOAT_IN_WATER.get() && fluidState.is(FluidTags.WATER));
        double surfaceY = pos.getY() + fluidState.getHeight(this.level(), pos);

        double lowerBound = minY + VERTICAL_SAFETY_MARGIN;
        double upperBound = maxY - VERTICAL_SAFETY_MARGIN;

        boolean belowVoidBoundary = y < lowerBound;

        if (belowVoidBoundary) {
            dy += FLOAT_ACCELERATION * (1.0d + (lowerBound - y) * 0.05d);
        } else if (floating) {
            double depthBelowSurface = Math.max(surfaceY - y, 0.0d);
            dy += FLOAT_ACCELERATION * (1.0d + depthBelowSurface * 0.05d);
        } else if (y > upperBound) {
            dy -= FLOAT_ACCELERATION * (1.0d + (y - upperBound) * 0.05d);
        } else {
            dy *= FRICTION;
        }

        dx *= FRICTION;
        dz *= FRICTION;

        double verticalSpeedCap = belowVoidBoundary ? MAX_VOID_RISE_SPEED : MAX_FLOAT_SPEED;

        dx = Mth.clamp(dx, -MAX_FLOAT_SPEED, MAX_FLOAT_SPEED);
        dy = Mth.clamp(dy, -verticalSpeedCap, verticalSpeedCap);
        dz = Mth.clamp(dz, -MAX_FLOAT_SPEED, MAX_FLOAT_SPEED);

        this.setDeltaMovement(dx, dy, dz);
        this.move(MoverType.SELF, this.getDeltaMovement());
    }

    @Override
    protected void onBelowWorld() {
        // TODO (Next Release): Config option
    }

    // TODO (Next Release): figure out how wind charges make ONLY their interaction/hit bounds bigger
//    @Override
//    protected AABB makeBoundingBox() {
//        float f = INTERACTION_SIZE / 2.0F;
//        return new AABB(this.position().x - (double)f, this.position().y, this.position().z - (double)f, this.position().x + (double)f, this.position().y + (double) INTERACTION_SIZE, this.position().z + (double)f);
//    }

    private void playSpawnEffects() {
        if (!(this.level() instanceof ServerLevel serverLevel)) return;
        float randomPitch = 0.8F + random.nextFloat() * 0.4F;
        playSound(ISSoundEvents.SPIRIT_SPAWN.get(), 1.0f, randomPitch);
        serverLevel.sendParticles(ParticleTypes.POOF,
                this.getX(), this.getY() + this.getBbHeight() * 0.5d, this.getZ(),
                12, 0.25d, 0.25d, 0.25d, 0.01d);
    }

    private void playAmbientSounds() {
        if (!ISConfig.Server.AMBIENT_SOUNDS.get()) {
            return;
        }
        if (!(this.level() instanceof ServerLevel serverLevel)) return;
        float randomPitch = 0.8F + random.nextFloat() * 0.4F;
        if (this.tickCount % 33 == 0 && this.random.nextFloat() < 0.35f) {
            playSound(ISSoundEvents.SPIRIT_AMBIENT.get(), 1.0f, randomPitch);
        }
    }

    private void playCollectEffects() {
        if (!(this.level() instanceof ServerLevel serverLevel)) return;
        float randomPitch = 0.8F + random.nextFloat() * 0.4F;
        serverLevel.playSound(null, this.getX(), this.getY(), this.getZ(),
                ISSoundEvents.SPIRIT_COLLECT.get(), SoundSource.PLAYERS, 1.0f, randomPitch);
        serverLevel.sendParticles(ISParticles.INVENTORY_SPIRIT_DUST.get(),
                this.getX(), this.getY() + this.getBbHeight() * 0.5d, this.getZ(),
                32, 0.3d, 0.3d, 0.3d, 0.05d);
    }

    private void playDestroyEffects() {
        if (!(this.level() instanceof ServerLevel serverLevel)) return;
        float randomPitch = 0.8F + random.nextFloat() * 0.4F;
        serverLevel.playSound(null, this.getX(), this.getY(), this.getZ(),
                ISSoundEvents.SPIRIT_BREAK.get(), SoundSource.NEUTRAL, 1.0f, randomPitch);
        serverLevel.sendParticles(ParticleTypes.POOF,
                this.getX(), this.getY() + this.getBbHeight() * 0.5d, this.getZ(),
                14, 0.3d, 0.3d, 0.3d, 0.03d);
        serverLevel.sendParticles(ISParticles.INVENTORY_SPIRIT_DUST.get(),
                this.getX(), this.getY() + this.getBbHeight() * 0.5d, this.getZ(),
                14, 0.1d, 0.1d, 0.1d, 0.15d);
    }

    private void playHitEffects() {
        if (!(this.level() instanceof ServerLevel serverLevel)) return;
        float randomPitch = 0.8F + random.nextFloat() * 0.4F;
        serverLevel.playSound(null, this.getX(), this.getY(), this.getZ(),
                ISSoundEvents.SPIRIT_HIT.get(), SoundSource.NEUTRAL, 1.0f, randomPitch);
        serverLevel.sendParticles(ISParticles.INVENTORY_SPIRIT_DUST.get(),
                this.getX(), this.getY() + this.getBbHeight() * 0.5d, this.getZ(),
                4, 0.1d, 0.1d, 0.1d, 0.15d);
    }
}