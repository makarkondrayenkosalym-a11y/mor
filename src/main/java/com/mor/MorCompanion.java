package com.mor;

import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.level.Level;

public class MorCompanion extends Zombie {
    private UUID owner;
    private int trust = 70;
    private int leaveTicks;

    public MorCompanion(EntityType<? extends Zombie> type, Level level) {
        super(type, level);
        setCanPickUpLoot(false);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Zombie.createAttributes().add(Attributes.MAX_HEALTH, 24.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.27D).add(Attributes.FOLLOW_RANGE, 32.0D);
    }

    @Override protected void registerGoals() {
        goalSelector.addGoal(0, new net.minecraft.world.entity.ai.goal.FloatGoal(this));
        goalSelector.addGoal(2, new FollowOwnerGoal(this));
        goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.7D));
        goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
        goalSelector.addGoal(7, new RandomLookAroundGoal(this));
        targetSelector.getAvailableGoals().clear();
    }

    @Override public InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (hand != InteractionHand.MAIN_HAND) return InteractionResult.PASS;
        if (level().isClientSide) return InteractionResult.SUCCESS;
        if (owner == null) {
            owner = player.getUUID();
            player.sendSystemMessage(Component.literal("МОР: Ладно. Пожалуй, побуду с тобой."));
        } else if (owner.equals(player.getUUID())) {
            trust = Math.min(100, trust + 4);
            player.sendSystemMessage(Component.literal("МОР — доверие: " + trust + "/100. " + trustLine()));
        } else {
            player.sendSystemMessage(Component.literal("МОР пока не хочет идти с тобой."));
        }
        return InteractionResult.CONSUME;
    }

    @Override public boolean hurt(DamageSource source, float amount) {
        boolean hurt = super.hurt(source, amount);
        if (hurt && !level().isClientSide && source.getEntity() instanceof Player player) {
            trust = Math.max(0, trust - 20);
            player.sendSystemMessage(Component.literal("МОР: Зачем ты это сделал?.. Доверие: " + trust + "/100"));
            if (trust <= 20) leaveTicks = 20 * 45;
        }
        return hurt;
    }

    @Override public void tick() {
        super.tick();
        if (!level().isClientSide && leaveTicks > 0) leaveTicks--;
    }

    private String trustLine() {
        if (trust >= 80) return "Мне с тобой спокойно.";
        if (trust >= 45) return "Посмотрим, как пойдёт.";
        return "Я пока тебе не доверяю.";
    }

    public boolean isFollowingAllowed() { return trust > 20 && leaveTicks <= 0; }

    @Override public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("MorTrust", trust);
        tag.putInt("MorLeaveTicks", leaveTicks);
        if (owner != null) tag.putUUID("MorOwner", owner);
    }

    @Override public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        trust = tag.contains("MorTrust") ? tag.getInt("MorTrust") : 70;
        leaveTicks = tag.getInt("MorLeaveTicks");
        owner = tag.hasUUID("MorOwner") ? tag.getUUID("MorOwner") : null;
    }

    private static class FollowOwnerGoal extends Goal {
        private final MorCompanion companion;
        private ServerPlayer target;
        private FollowOwnerGoal(MorCompanion companion) { this.companion = companion; }

        @Override public boolean canUse() {
            if (!companion.isFollowingAllowed() || companion.owner == null
                    || !(companion.level() instanceof ServerLevel server)) return false;
            target = server.getServer().getPlayerList().getPlayer(companion.owner);
            return target != null && target.isAlive() && companion.distanceToSqr(target) > 9.0D;
        }

        @Override public boolean canContinueToUse() {
            return target != null && target.isAlive() && companion.isFollowingAllowed()
                    && companion.distanceToSqr(target) > 6.25D;
        }

        @Override public void tick() {
            if (target != null) companion.getNavigation().moveTo(target, 1.05D);
        }

        @Override public void stop() {
            target = null;
            companion.getNavigation().stop();
        }
    }
}
