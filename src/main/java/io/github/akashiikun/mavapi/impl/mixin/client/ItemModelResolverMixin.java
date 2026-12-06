// Copyright (c) 2026 Jab125. All rights reserved.
// This file is part of More Axolotl Variants API.
// More Axolotl Variants API is free software: you can redistribute it and/or modify it under the terms of the GNU Lesser General Public License as published by the Free Software Foundation, either version 3 of the License, or (at your option) any later version.
// More Axolotl Variants API distributed in the hope that it will be useful, but WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the GNU Lesser General Public License for more details.
// You should have received a copy of the GNU Lesser General Public License along with More Axolotl Variants API. If not, see <https://www.gnu.org/licenses/>.
package io.github.akashiikun.mavapi.impl.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.akashiikun.mavapi.api.v2.AxolotlVariant;
import io.github.akashiikun.mavapi.api.v2.AxolotlVariants;
import io.github.akashiikun.mavapi.impl.MavApiInit;
import io.github.akashiikun.mavapi.impl.MultiversionHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.MissingItemModel;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ItemModelResolver.class)
public class ItemModelResolverMixin {
	@Unique
	private static final Identifier BABY_AXOLOTL_BUCKET = Identifier.fromNamespaceAndPath(MavApiInit.MOD_ID, "baby_axolotl_bucket");

	@SuppressWarnings("MixinAnnotationTarget") // IDE doesn't like wildcards apparently
	@WrapOperation(method = "*", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;get(Lnet/minecraft/core/component/DataComponentType;)Ljava/lang/Object;"))
	private <T> T get(ItemStack stack, DataComponentType<T> dataComponentType, Operation<T> original) {
		Holder<AxolotlVariant> axolotlVariantHolder;
		if (dataComponentType == DataComponents.ITEM_MODEL && stack.is(Items.AXOLOTL_BUCKET) && !stack.hasNonDefault(DataComponents.ITEM_MODEL) && AxolotlVariants.hasAxolotlVariantComponent(stack) && (axolotlVariantHolder = AxolotlVariants.getBucketVariant(Minecraft.getInstance().level.registryAccess(), stack).orElse(null)) != null) {
			Identifier variant = axolotlVariantHolder.unwrapKey().map(MultiversionHelper::toIdentifier).orElse(Identifier.withDefaultNamespace("missingno"));
			boolean baby = isBaby(stack);
			Identifier identifier;
			if (baby && hasModel(identifier = variant.withSuffix("_baby_axolotl_bucket")) || hasModel(identifier = variant.withSuffix("_axolotl_bucket"))) {
				//noinspection unchecked
				return (T) identifier;
			}
			if (baby) {
				//noinspection unchecked
				return (T) BABY_AXOLOTL_BUCKET;
			}
		}
		return original.call(stack, dataComponentType);
	}

	@Unique
	private static boolean hasModel(Identifier identifier) {
		return !(Minecraft.getInstance().getModelManager().getItemModel(identifier) instanceof MissingItemModel);
	}

	@Unique
	private static boolean isBaby(ItemStack stack) {
		CustomData customData = stack.get(DataComponents.BUCKET_ENTITY_DATA);
		return customData != null && customData.copyTag().getInt("Age").orElse(0) < 0;
	}
}
