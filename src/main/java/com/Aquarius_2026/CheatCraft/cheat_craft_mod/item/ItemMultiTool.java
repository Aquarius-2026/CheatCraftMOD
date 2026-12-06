package com.Aquarius_2026.CheatCraft.cheat_craft_mod.item;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import javax.annotation.Nonnull;

public class ItemMultiTool extends Item {
    // 起動時にクラッシュの原因になっていた DiggerItem や BlockTags の読み込みを完全に排除しました
    public ItemMultiTool() {
        super(new Item.Properties()
                .fireResistant()
                .rarity(Rarity.EPIC)
        );
    }

    // ★【ツルハシ＋斧の融合】ブロックに対する採掘適正をチェックするメソッド
    @Override
    public boolean isCorrectToolForDrops(@Nonnull BlockState state) {
        // ツルハシで掘れるブロック、または斧で掘れるブロックであれば適正ツール（ドロップ対象）とする
        return state.is(BlockTags.MINEABLE_WITH_PICKAXE) || state.is(BlockTags.MINEABLE_WITH_AXE);
    }

    // ★【ツルハシ＋斧の融合】採掘速度を計算するメソッド
    @Override
    public float getDestroySpeed(@Nonnull ItemStack stack, @Nonnull BlockState state) {
        // ツルハシ、または斧の適正ブロックなら超高速（ネザライトのスピード 9.0F）で掘れる
        if (state.is(BlockTags.MINEABLE_WITH_PICKAXE) || state.is(BlockTags.MINEABLE_WITH_AXE)) {
            return 9.0F;
        }
        return super.getDestroySpeed(stack, state);
    }

    // アイテムが使用されても耐久値が絶対に減らないようにする設定
    @Override
    public boolean isDamageable(ItemStack stack) {
        return false;
    }

    // ★【右クリックで自分の座標を中心に3×3×3を採掘】
    @Nonnull
    @Override
    public InteractionResultHolder<ItemStack> use(@Nonnull Level level, @Nonnull Player player, @Nonnull InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        if (!level.isClientSide) {
            // プレイヤーの足元の座標（中心）を取得
            BlockPos centerPos = player.blockPosition();

            // 中心から半径1の範囲（＝3×3×3の立方体）をループ処理
            for (int x = -1; x <= 1; x++) {
                for (int y = 0; y <= 2; y++) {
                    for (int z = -1; z <= 1; z++) {
                        BlockPos targetPos = centerPos.offset(x, y, z);
                        BlockState targetState = level.getBlockState(targetPos);

                        // 空気ブロックや基盤岩（岩盤）でなければ破壊する
                        if (!targetState.isAir() && targetState.getDestroySpeed(level, targetPos) >= 0) {
                            // ブロックを破壊し、アイテムをその場にドロップさせる
                            level.destroyBlock(targetPos, true, player);
                        }
                    }
                }
            }
        }

        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }
}
