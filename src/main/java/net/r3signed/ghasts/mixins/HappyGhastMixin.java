package net.r3signed.ghasts.mixins;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.happyghast.HappyGhast;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.r3signed.ghasts.GhastActions;
import net.r3signed.ghasts.SpeedyHappyGhasts;
import net.r3signed.ghasts.mc.extensions.HappyGhastExt;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(HappyGhast.class)
public class HappyGhastMixin implements HappyGhastExt {
    @Unique
    private HappyGhast SELF;
    @Unique
    private int speedyGhasts$cakes;
    @Unique
    private int speedyGhasts$speedTier;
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

    @Inject(
            method = "<init>",
            at = @At("TAIL")
    )
    private void speedyHappyGhasts$afterInit(EntityType<? extends HappyGhast> type, Level level, CallbackInfo ci) {
        SELF = (HappyGhast) (Object) this;
    }

    /**
     * Resets the speed whenever nobody holding a Warped Fungus on a Stick is
     * driving. Covers dismounting, switching, dropping or moving the stick,
     * and stale speed loaded from disk.
     */
    @Inject(
            method = "tick",
            at = @At("TAIL")
    )
    private void speedyHappyGhasts$onTick(CallbackInfo ci) {
        if (!SELF.level().isClientSide() && getSpeedTier() > 0 && !isDrivenWithStick()) {
            removeSpeed();
        }
    }

    /**
     * Uses the first passenger instead of getControllingPassenger(), which is
     * null for a few ticks after any passenger dismounts.
     */
    @Unique
    private boolean isDrivenWithStick() {
        return SELF.isWearingBodyArmor()
                && SELF.getFirstPassenger() instanceof Player player
                && (player.getMainHandItem().is(Items.WARPED_FUNGUS_ON_A_STICK)
                || player.getOffhandItem().is(Items.WARPED_FUNGUS_ON_A_STICK));
    }

    /**
     * Apply the current speed modifier to the Happy Ghast.
     */
    @Unique
    private void applySpeed() {
        if (!isDrivenWithStick()) {
            return;
        }

        AttributeInstance flySpeed = SELF.getAttribute(Attributes.FLYING_SPEED);
        if (flySpeed == null) {
            return;
        }

        flySpeed.removeModifier(MODIFIER_ID);
        // Vanilla applies FLYING_SPEED twice for ridden ghasts (getRiddenInput and
        // travel), so speed grows with its square.
        double delta = Math.sqrt(getSpeedMultiplier()) - 1.0;
        AttributeModifier modifier = new AttributeModifier(MODIFIER_ID, delta, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
        flySpeed.addPermanentModifier(modifier);
    }

    @Unique
    private static SoundEvent speedChangeSound() {
        // Looked up by ID because the SoundEvents field changed type in 26.4
        return BuiltInRegistries.SOUND_EVENT.getValue(Identifier.withDefaultNamespace("entity.breeze.wind_burst"));
    }

    @Override
    public void cycleSpeed() {
        int cakes = getCakesFed();
        if (cakes <= 0) {
            return;
        }

        int tier = getSpeedTier() + 1;
        int maxTier = SPEED_TIERS[cakes - 1].length;

        if (tier > maxTier) {
            tier = 0;
        }

        speedyGhasts$speedTier = tier;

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
                        speedChangeSound(),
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
                        speedChangeSound(),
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
        speedyGhasts$speedTier = 0;
    }

    @Override
    public boolean feedCake() {
        int currentCakes = getCakesFed();
        if (currentCakes < SPEED_TIERS.length) {
            speedyGhasts$cakes = currentCakes + 1;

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

    @Override
    public int getCakesFed() {
        return speedyGhasts$cakes;
    }

    @Override
    public int getSpeedTier() {
        return speedyGhasts$speedTier;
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

    /**
     * Feeds cake to the ghast. The client only reports success.
     */
    @Inject(method = "mobInteract", at = @At("HEAD"), cancellable = true)
    private void speedyHappyGhasts$onInteract(
            Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResult> cir
    ) {
        ItemStack stack = player.getItemInHand(hand);
        if (stack.is(Items.CAKE)) {
            if (!SELF.level().isClientSide()) {
                GhastActions.feedCake(player, SELF, stack);
            }
            cir.setReturnValue(InteractionResult.SUCCESS);
        }
    }

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void speedyHappyGhasts$save(ValueOutput out, CallbackInfo ci) {
        out.putInt("speedy_happy_ghasts.cakes", speedyGhasts$cakes);
        out.putInt("speedy_happy_ghasts.speed_tier", speedyGhasts$speedTier);
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void speedyHappyGhasts$load(ValueInput in, CallbackInfo ci) {
        speedyGhasts$cakes = Math.clamp(in.getIntOr("speedy_happy_ghasts.cakes", 0), 0, SPEED_TIERS.length);
        speedyGhasts$speedTier = speedyGhasts$cakes == 0 ? 0
                : Math.clamp(in.getIntOr("speedy_happy_ghasts.speed_tier", 0), 0, SPEED_TIERS[speedyGhasts$cakes - 1].length);
    }
}
