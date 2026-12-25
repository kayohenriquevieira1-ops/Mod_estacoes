package br.estacoes;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.*;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.boss.BossBar;
import net.minecraft.entity.boss.ServerBossBar;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class RelojoeiroEntity extends HostileEntity {
    private final ServerBossBar barra;

    public RelojoeiroEntity(EntityType<? extends HostileEntity> type, World world) {
        super(type, world);
        this.barra = new ServerBossBar(type.getName(), BossBar.Color.YELLOW, BossBar.Style.NOTCHED_10);
        this.experiencePoints = 100;
    }

    public static DefaultAttributeContainer.Builder createAttributes() {
        return HostileEntity.createHostileAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 200.0)
                .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 8.0)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.28)
                .add(EntityAttributes.GENERIC_ARMOR, 6.0)
                .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 32.0)
                .add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 0.6);
    }

    @Override
    protected void initGoals() {
        goalSelector.add(0, new SwimGoal(this));
        goalSelector.add(2, new MeleeAttackGoal(this, 1.0, false));
        goalSelector.add(5, new WanderAroundFarGoal(this, 0.8));
        goalSelector.add(6, new LookAtEntityGoal(this, PlayerEntity.class, 16.0f));
        targetSelector.add(1, new RevengeGoal(this));
        targetSelector.add(2, new ActiveTargetGoal<>(this, PlayerEntity.class, true));
    }

    @Override
    protected void mobTick() {
        super.mobTick();
        barra.setPercent(getHealth() / getMaxHealth());

        // aura: o tempo passa mais devagar perto dele
        if (age % 20 == 0) {
            for (PlayerEntity p : getWorld().getPlayers()) {
                if (squaredDistanceTo(p) < 64 && !p.isCreative() && !p.isSpectator()) {
                    p.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 30, 0));
                }
            }
            if (getHealth() < getMaxHealth() / 2) {
                addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 30, 1));
            }
        }

        // salto no tempo: aparece atrás do alvo
        if (age % 160 == 0 && getTarget() != null) {
            Vec3d olhar = getTarget().getRotationVector().multiply(1, 0, 1).normalize();
            Vec3d destino = getTarget().getPos().subtract(olhar.multiply(2));
            if (getWorld().isSpaceEmpty(this, getBoundingBox().offset(destino.subtract(getPos())))) {
                requestTeleport(destino.x, destino.y, destino.z);
                playSound(SoundEvents.BLOCK_BELL_USE, 1.5f, 0.6f);
            }
        }
    }

    @Override
    public void onStartedTrackingBy(ServerPlayerEntity player) {
        super.onStartedTrackingBy(player);
        barra.addPlayer(player);
    }

    @Override
    public void onStoppedTrackingBy(ServerPlayerEntity player) {
        super.onStoppedTrackingBy(player);
        barra.removePlayer(player);
    }

    @Override
    public boolean canImmediatelyDespawn(double distanceSquared) {
        return false;
    }
}
