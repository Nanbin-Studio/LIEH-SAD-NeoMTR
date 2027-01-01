package top.mcmtr.mod;

import com.mojang.serialization.Codec;
import mtr.RegistryObject;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponentType;

public interface DataComponentTypes {

	RegistryObject<DataComponentType<BlockPos>> SELECTED_POS = new RegistryObject<>(() -> DataComponentType.<BlockPos>builder().persistent(BlockPos.CODEC).build());
	RegistryObject<DataComponentType<Integer>> HOLD_NUM = new RegistryObject<>(() -> DataComponentType.<Integer>builder().persistent(Codec.INT).build());
}
