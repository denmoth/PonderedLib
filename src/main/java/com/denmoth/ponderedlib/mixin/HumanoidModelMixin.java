package com.denmoth.ponderedlib.mixin;

import com.denmoth.ponderedlib.PlayerActor;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Late, so that the poses other mods give to held items come first. */
@Mixin(value = HumanoidModel.class, priority = 2000)
public class HumanoidModelMixin {
	@Inject(method = "setupAnim(Lnet/minecraft/world/entity/LivingEntity;FFFFF)V", at = @At("TAIL"))
	private void ponderedlib$pose(LivingEntity entity, float limbSwing, float limbSwingAmount, float age, float headYaw,
								  float headPitch, CallbackInfo info) {
		if (entity instanceof PlayerActor player)
			player.actor.pose((HumanoidModel<?>) (Object) this, age - Mth.floor(age));
	}
}
