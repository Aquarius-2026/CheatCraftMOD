package com.Aquarius_2026.CheatCraft.cheat_craft_mod.item;

import net.minecraft.tags.ItemTags;
import net.minecraft.resources.ResourceLocation;
import com.Aquarius_2026.CheatCraft.cheat_craft_mod.regi.cheat_craft_mod_sounds;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nonnull;

public class ItemGun extends Item {
    public ItemGun() {
        super(new Item.Properties()
                .fireResistant()
                .rarity(Rarity.EPIC)
                .durability(61)
        );
    }

    @Nonnull
    @Override
    public InteractionResultHolder<ItemStack> use(@Nonnull Level level, @Nonnull Player player, @Nonnull InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);


    // 〜（中略）〜
    // 【リロード処理】メインハンドに「nuggets(塊)タグ」のアイテム、オフハンドにこの銃を持っている場合
    // ★ .is(Items.IRON_NUGGET) だった部分を、タグチェックに書き換えました
    if (hand == InteractionHand.OFF_HAND && player.getMainHandItem().is(ItemTags.create(new ResourceLocation("forge", "nuggets")))) {
        if (stack.getDamageValue() > 0) {
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    cheat_craft_mod_sounds.GUN_RELOAD.get(), SoundSource.PLAYERS, 1.0F, 1.0F);

            if (!level.isClientSide) {
                player.getMainHandItem().shrink(1);
                stack.setDamageValue(0);
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
        }
    }


        // 【発射処理】メインハンドで右クリックした場合
        if (hand == InteractionHand.MAIN_HAND) {
            // 残弾チェック（耐久値が6に達している＝残り耐久1なのでこれ以上撃てない）
            if (stack.getDamageValue() >= 60) {
                // 不発時はバニラの「火打石の不発音（カチッ）」を少し高めのピッチで鳴らします
                level.playSound(null, player.getX(), player.getY(), player.getZ(),
                        SoundEvents.FLINTANDSTEEL_USE, SoundSource.PLAYERS, 1.0F, 2.0F);
                return InteractionResultHolder.fail(stack);
            }

            // カスタム発砲音を再生！
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    cheat_craft_mod_sounds.GUN_FIRE.get(), SoundSource.PLAYERS, 1.0F, 1.0F);

            if (!level.isClientSide && level instanceof ServerLevel serverLevel) {
                stack.setDamageValue(stack.getDamageValue() + 1);

                // --- レイキャスト（直線ダメージ＆パーティクル）の計算 ---
                Vec3 eyePosition = player.getEyePosition(1.0F);
                Vec3 lookVector = player.getLookAngle();
                double maxDistance = 256.0;
                Vec3 traceEnd = eyePosition.add(lookVector.scale(maxDistance));

                BlockHitResult blockHit = level.clip(new ClipContext(
                        eyePosition, traceEnd, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
                Vec3 actualEnd = blockHit.getLocation();

                EntityHitResult entityHit = ProjectileUtil.getEntityHitResult(
                        level, player, eyePosition, actualEnd,
                        player.getBoundingBox().expandTowards(lookVector.scale(maxDistance)).inflate(1.0D),
                        entity -> !entity.isSpectator() && entity.isPickable());

                if (entityHit != null) {
                    actualEnd = entityHit.getLocation();
                    if (entityHit.getEntity() instanceof LivingEntity target) {
                        target.hurt(level.damageSources().playerAttack(player), 20.0F);
                    }
                }

                double distance = eyePosition.distanceTo(actualEnd);
                int particleCount = (int) (distance * 2);
                for (int i = 0; i < particleCount; i++) {
                    double delta = (double) i / particleCount;
                    Vec3 particlePos = eyePosition.lerp(actualEnd, delta);
                    serverLevel.sendParticles(ParticleTypes.CRIT, particlePos.x, particlePos.y, particlePos.z, 1, 0, 0, 0, 0.0D);
                    serverLevel.sendParticles(ParticleTypes.SMOKE, particlePos.x, particlePos.y, particlePos.z, 1, 0, 0, 0, 0.0D);
                }
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
        }

        return InteractionResultHolder.pass(stack);
    }
    // ★アイテムがクラフト台から取り出された瞬間に発動するマイクラの標準メソッド
    @Override
    public void onCraftedBy(ItemStack stack, net.minecraft.world.level.Level level, net.minecraft.world.entity.player.Player player) {
        super.onCraftedBy(stack, level, player);
        // クラフト直後に60ダメージを与えて、残弾数ゼロ（残り耐久1）の状態にする！
        stack.setDamageValue(60);
    }
}
