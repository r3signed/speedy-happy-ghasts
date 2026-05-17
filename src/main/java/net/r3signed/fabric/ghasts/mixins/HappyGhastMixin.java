package net.r3signed.fabric.ghasts.mixins;

import com.mojang.serialization.Codec;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.happyghast.HappyGhast;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.r3signed.fabric.ghasts.SpeedyHappyGhasts;
import net.r3signed.fabric.ghasts.mc.extensions.HappyGhastExt;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HappyGhast.class)
public class HappyGhastMixin implements HappyGhastExt {
    @Unique
    private HappyGhast SELF;
    @Unique
    private static final AttachmentType<Integer> NBT_CAKES = AttachmentRegistry.createPersistent(
            Identifier.fromNamespaceAndPath(SpeedyHappyGhasts.MOD_ID, "cakes"),
            Codec.INT
    );
    @Unique
    private static final AttachmentType<Integer> NBT_SPEED_TIER = AttachmentRegistry.createPersistent(
            Identifier.fromNamespaceAndPath(SpeedyHappyGhasts.MOD_ID, "speed_tier"),
            Codec.INT
    );
    @Unique
    private static final Identifier MODIFIER_ID = Identifier.fromNamespaceAndPath(SpeedyHappyGhasts.MOD_ID, "flying_speed");
    @Unique
    private static final float[][] SPEED_TIERS = {
            // 1 Cake
            { 1.10F, 1.20F, 1.30F },
            // 2 Cakes
            { 1.20F, 1.50F, 1.80F },
            // 3 Cakes
            { 1.40F, 1.80F, 2.30F },
            // 4 Cakes
            { 1.50F, 2.30F, 3.00F },
    };

    /**
     * Removes speed on entity load, if applicable.
     */
    @Inject(
            method = "<init>",
            at = @At("TAIL")
    )
    private void speedyHappyGhasts$afterInit(EntityType<? extends HappyGhast> type, Level level, CallbackInfo ci) {
        SELF = (HappyGhast) (Object) this;
        if (!SELF.isVehicle() || !(SELF.getControllingPassenger() instanceof Player)) {
            removeSpeed();
        }
    }

    /**
     * Apply the current speed modifier to the Happy Ghast.
     */
    @Unique
    private void applySpeed() {
        if (
                !(SELF.getControllingPassenger() instanceof Player player)
                || (!player.getMainHandItem().is(Items.WARPED_FUNGUS_ON_A_STICK)
                && !player.getOffhandItem().is(Items.WARPED_FUNGUS_ON_A_STICK))
        ) {
            return;
        }

        AttributeInstance flySpeed = SELF.getAttribute(Attributes.FLYING_SPEED);
        if (flySpeed == null) {
            return;
        }

        flySpeed.removeModifier(MODIFIER_ID);
        float multiplier = getSpeedMultiplier();
        float delta = multiplier - 1.0F;
        AttributeModifier modifier = new AttributeModifier(MODIFIER_ID, delta, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
        flySpeed.addPermanentModifier(modifier);
    }

    @Override
    public void cycleSpeed() {
        int tier = getSpeedTier() + 1;
        int maxTier = SPEED_TIERS[getCakesFed() - 1].length;

        if (tier > maxTier) {
            tier = 0;
        }

        SELF.setAttached(NBT_SPEED_TIER, tier);

        if (SELF.level() instanceof ServerLevel level) {
            double x = SELF.getX();
            double y = SELF.getY() + SELF.getBbHeight() / 2.0;
            double z = SELF.getZ();

            if (tier == 0) {
                level.sendParticles(
                        ParticleTypes.SNOWFLAKE,
                        x, y, z,
                        20,
                        SELF.getBbWidth() * 0.8,
                        SELF.getBbHeight() * 0.4,
                        SELF.getBbWidth() * 0.8,
                        0.1
                );

                level.playSound(
                        null,
                        SELF.blockPosition(),
                        SoundEvents.BREEZE_WIND_CHARGE_BURST.value(),
                        SoundSource.NEUTRAL,
                        0.5F,
                        0.3F
                );
            } else {
                level.sendParticles(
                        ParticleTypes.FLAME,
                        x, y, z,
                        20,
                        SELF.getBbWidth() * 0.8,
                        SELF.getBbHeight() * 0.4,
                        SELF.getBbWidth() * 0.8,
                        0.2
                );

                level.playSound(
                        null,
                        SELF.blockPosition(),
                        SoundEvents.BREEZE_WIND_CHARGE_BURST.value(),
                        SoundSource.NEUTRAL,
                        0.5F,
                        1.3F
                );
            }
        }

        applySpeed();
    }

    @Override
    public void removeSpeed() {
        AttributeInstance flySpeed = SELF.getAttribute(Attributes.FLYING_SPEED);
        if (flySpeed == null) {
            return;
        }

        flySpeed.removeModifier(MODIFIER_ID);
        SELF.setAttached(NBT_SPEED_TIER, 0);
    }

    @Override
    public boolean feedCake() {
        int currentCakes = getCakesFed();
        if (currentCakes < SPEED_TIERS.length) {
            SELF.setAttached(NBT_CAKES, currentCakes + 1);

            double x = SELF.getX();
            double y = SELF.getY() + SELF.getBbHeight() / 2.0;
            double z = SELF.getZ();

            if (SELF.level() instanceof ServerLevel level) {
                level.sendParticles(
                        ParticleTypes.HAPPY_VILLAGER,
                        x, y, z,
                        24,
                        SELF.getBbWidth() * 0.8,
                        SELF.getBbHeight() * 0.4,
                        SELF.getBbWidth() * 0.8,
                        0.1
                );

                level.playSound(
                        null,
                        SELF.blockPosition(),
                        SoundEvents.EXPERIENCE_ORB_PICKUP,
                        SoundSource.NEUTRAL,
                        0.5F,
                        1.4F
                );
            }

            applySpeed();
            return true;
        }

        return false;
    }

    /**
     * Removes any flight speed from the Happy Ghast when the controlling entity
     * is no longer a player.
     */
    @Inject(
            method = "removePassenger",
            at = @At("TAIL")
    )
    private void speedyHappyGhasts$onRemovePassenger(Entity passenger, CallbackInfo ci) {
        if (
                !SELF.isVehicle()
                || !(SELF.getControllingPassenger() instanceof Player player)
                || (!player.getMainHandItem().is(Items.WARPED_FUNGUS_ON_A_STICK) && !player.getMainHandItem().is(Items.WARPED_FUNGUS_ON_A_STICK))
        ) {
            removeSpeed();
        }
    }

    @Override
    public int getCakesFed() {
        return SELF.getAttachedOrElse(NBT_CAKES, 0);
    }

    @Override
    public int getSpeedTier() {
        return SELF.getAttachedOrElse(NBT_SPEED_TIER, 0);
    }

    @Override
    public float getSpeedMultiplier() {
        int cakes = getCakesFed();
        if (cakes <= 0) {
            return 1.0F;
        }

        int speedTier = getSpeedTier();
        if (speedTier <= 0) {
            return 1.0F;
        }

        return SPEED_TIERS[cakes - 1][speedTier - 1];
    }
}
