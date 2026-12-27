package net.signfinder.mixin;

import com.mojang.blaze3d.resource.GraphicsResourceAllocator;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import net.signfinder.SignFinderMod;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelRenderer.class)
public abstract class WorldRendererMixin implements AutoCloseable
{
	@Shadow
	@Final
	private LevelRenderState levelRenderState;
	
	@Inject(at = @At("RETURN"),
		method = "render(Lcom/mojang/blaze3d/resource/GraphicsResourceAllocator;ZLnet/minecraft/client/renderer/state/level/CameraRenderState;Lcom/mojang/renderpearl/api/buffers/GpuBufferSlice;Lorg/joml/Vector4f;ZZ)V")
	private void onRender(GraphicsResourceAllocator allocator,
		boolean renderBlockOutline, CameraRenderState cameraState,
		GpuBufferSlice gpuBufferSlice, org.joml.Vector4f vector4f,
		boolean shouldRenderSky, boolean consistentDepthRequired,
		CallbackInfo ci)
	{
		PoseStack matrixStack = new PoseStack();
		matrixStack.mulPose(cameraState.viewRotationMatrix);
		float tickProgress = levelRenderState.worldPartialTicks;
		
		SignFinderMod signFinder = SignFinderMod.getInstance();
		if(signFinder != null && signFinder.isEnabled())
			signFinder.onRender(matrixStack, tickProgress);
	}
}
