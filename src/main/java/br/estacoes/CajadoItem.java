package br.estacoes;

import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.NbtComponent;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

public class CajadoItem extends Item {
    private static final String[] MODOS = {"Primavera", "Verão", "Outono", "Inverno", "Supremo"};

    public CajadoItem(Settings settings) {
        super(settings);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (world.isClient) return TypedActionResult.success(stack);

        int modo = stack.getOrDefault(DataComponentTypes.CUSTOM_DATA, NbtComponent.DEFAULT)
                .copyNbt().getInt("modo");

        if (user.isSneaking()) {
            int novo = (modo + 1) % MODOS.length;
            NbtComponent.set(DataComponentTypes.CUSTOM_DATA, stack, nbt -> nbt.putInt("modo", novo));
            user.sendMessage(Text.literal("Estação: " + MODOS[novo]), true);
            return TypedActionResult.success(stack);
        }

        boolean tudo = modo == 4;
        ServerWorld server = (ServerWorld) world;

        if (modo == 0 || tudo) {
            user.heal(8.0f);
            user.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 100, 1));
            server.spawnParticles(ParticleTypes.HAPPY_VILLAGER, user.getX(), user.getY() + 1, user.getZ(),
                    30, 1, 1, 1, 0);
        }

        for (HostileEntity alvo : world.getEntitiesByClass(HostileEntity.class,
                user.getBoundingBox().expand(8), e -> e.isAlive())) {
            if (modo == 1 || tudo) {
                alvo.setOnFireFor(6);
                server.spawnParticles(ParticleTypes.FLAME, alvo.getX(), alvo.getY() + 1, alvo.getZ(),
                        20, 0.4, 0.6, 0.4, 0.02);
            }
            if (modo == 2 || tudo) {
                alvo.takeKnockback(2.0, user.getX() - alvo.getX(), user.getZ() - alvo.getZ());
                alvo.velocityModified = true;
            }
            if (modo == 3 || tudo) {
                alvo.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 120, 3));
                server.spawnParticles(ParticleTypes.SNOWFLAKE, alvo.getX(), alvo.getY() + 1, alvo.getZ(),
                        20, 0.4, 0.6, 0.4, 0.02);
            }
            alvo.damage(user.getDamageSources().indirectMagic(user, user), tudo ? 12.0f : 4.0f);
        }

        user.getItemCooldownManager().set(this, tudo ? 600 : 100);
        return TypedActionResult.success(stack);
    }
}
