package com.Aquarius_2026.CheatCraft.cheat_craft_mod.item;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

import javax.annotation.Nonnull;
import java.util.List;
import java.util.Random;

public class ItemCheatSword extends SwordItem {
    private final Random random = new Random();

    // 基礎攻撃力を 8 (ネザライトの基準値にプラスして調整)
    // 攻撃速度を 100.0F にしてクールダウンを完全に撤廃（超高速連打可能）
    public ItemCheatSword() {
        super(Tiers.NETHERITE, 5, 100.0F, new Item.Properties()
                .fireResistant()
                .rarity(Rarity.EPIC)
        );
    }

    // ★【攻撃速度100の裏付け】バニラの補正を無視して、常に攻撃力8を保証する設定
    @Override
    public float getDamage() {
        return 8.0F;
    }

    // ★【耐久無限】
    @Override
    public boolean isDamageable(ItemStack stack) {
        return false;
    }

    // ★【通常攻撃：火属性（10秒間炎上）＆ド派手な火花】
    @Override
    public boolean hurtEnemy(@Nonnull ItemStack stack, @Nonnull LivingEntity target, @Nonnull LivingEntity attacker) {
        target.setSecondsOnFire(10); // 10秒間炎上

        if (attacker.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.ENCHANTED_HIT, target.getX(), target.getY() + 1.0D, target.getZ(), 20, 0.2, 0.2, 0.2, 0.1);
        }

        return super.hurtEnemy(stack, target, attacker);
    }

    // ★【右クリック：周囲の全員に雷を落とす（ダメージ乱数0〜8）】
    @Nonnull
    @Override
    public InteractionResultHolder<ItemStack> use(@Nonnull Level level, @Nonnull Player player, @Nonnull InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        if (!level.isClientSide && level instanceof ServerLevel serverLevel) {
            // プレイヤーを中心に半径10ブロックの正方形の範囲を作成
            AABB area = player.getBoundingBox().inflate(10.0D);
            // 範囲内にいるすべての「叩けるエンティティ（Mob）」を取得
            List<LivingEntity> enemies = level.getEntitiesOfClass(LivingEntity.class, area,
                    entity -> entity != player && !entity.isSpectator() && entity.isPickable());

            for (LivingEntity enemy : enemies) {
                // 1. 本物の雷（LightningBolt）を生成してMobの座標に召喚
                LightningBolt lightning = EntityType.LIGHTNING_BOLT.create(level);
                if (lightning != null) {
                    lightning.moveTo(enemy.getX(), enemy.getY(), enemy.getZ());
                    // 雷による余計なブロック炎上や周囲へのダメージを防ぐため、ダミー（視覚のみ）として召喚
                    lightning.setVisualOnly(true);
                    level.addFreshEntity(lightning);
                }

                // 2. 0から8までのランダムなダメージを計算 (0, 1, 2, 3, 4, 5, 6, 7, 8)
                float randomDamage = (float) random.nextInt(9);

                // 3. 算出したランダムダメージをMobに与える
                enemy.hurt(level.damageSources().playerAttack(player), randomDamage);
            }

            // スキル発動時、プレイヤーの足元に小さな爆発エフェクトを出す
            serverLevel.sendParticles(ParticleTypes.EXPLOSION, player.getX(), player.getY(), player.getZ(), 1, 0, 0, 0, 0.0D);
        }

        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }
}
