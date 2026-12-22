package bigwater.mixin;

import bigwater.BigWater;
import bigwater.access.FluidRendererAccess;
import bigwater.util.Pair;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.renderer.block.FluidRenderer;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector2d;
import org.joml.Vector3fc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import static bigwater.BigWater.getTexPos;
import static bigwater.BigWater.reboundCoord;

@Mixin(FluidRenderer.class)
abstract class FluidRendererRedirect {
	@Redirect(
			at = @At(
					value = "INVOKE",
					target = "Lnet/minecraft/client/renderer/block/FluidRenderer;addFace(Lnet/minecraft/client/renderer/chunk/ChunkSectionLayer;Lnet/minecraft/client/renderer/block/FluidRenderer$Output;FFFLorg/joml/Vector3fc;FFLorg/joml/Vector3fc;FFLorg/joml/Vector3fc;FFLorg/joml/Vector3fc;FFIIILnet/minecraft/core/Direction;Z)V",
					ordinal = 0
			),
			method = "Lnet/minecraft/client/renderer/block/FluidRenderer;tesselate(Lnet/minecraft/client/renderer/block/BlockAndTintGetter;Lnet/minecraft/core/BlockPos;Lnet/minecraft/client/renderer/block/FluidRenderer$Output;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/material/FluidState;)V"
	)
	private void addTopFaceRedirect(FluidRenderer instance, ChunkSectionLayer layer, FluidRenderer.Output output, float fx, float fy, float fz, Vector3fc cornerPos0, float u0, float v0, Vector3fc cornerPos1, float u1, float v1, Vector3fc cornerPos2, float u2, float v2, Vector3fc cornerPos3, float u3, float v3, int color, int brightness, int lightCoords, Direction faceDir, boolean addBackFace) {
		FluidModel sprites = ((FluidRendererAccess)instance).bigwater$getSprites();
		Pair<Integer, Float> scaleData;
		int textureScale;
		BlockPos pos = ((FluidRendererAccess)instance).bigwater$getPos();
		boolean mirrorU = false;
		boolean mirrorV = false;
		Vec3 flow = ((FluidRendererAccess)instance).bigwater$getFlow();
		int uPos;
		int vPos;
		boolean flowing = flow.x != 0.0d || flow.z != 0.0d;
		if (flowing) { // Flowing
			mirrorU = flow.x == 0.0d;
			mirrorV = false;
			scaleData = BigWater.getTextureScale(sprites.flowingMaterial().sprite().contents().name().toString());
		} else { // Still
			mirrorU = true;
			scaleData = BigWater.getTextureScale(sprites.stillMaterial().sprite().contents().name().toString());
		}

		textureScale = scaleData.getA();
		if (flowing) { // Flowing
			TextureAtlasSprite flowingSprite = BigWater.getTexture(sprites.flowingMaterial().sprite().contents().name().toString());
			boolean orthogonal = Math.abs(flow.x) == 0.0d || Math.abs(flow.z) == 0.0d;
			if (orthogonal){
				bigwater$addFlowFace(layer, output, fx, fy, fz, cornerPos0, cornerPos1, cornerPos2, cornerPos3, color, brightness, lightCoords, Direction.UP, addBackFace, pos, flow.x, flow.z, flowingSprite, scaleData);
			} else {
				if ((Math.signum(flow.x) != Math.signum(flow.z))) {
					bigwater$addFlowFace(layer, output, fx, fy, fz, cornerPos0, cornerPos1, cornerPos2, cornerPos3, color, brightness, lightCoords, Direction.UP, addBackFace, pos, flow.z, flow.x, flowingSprite, scaleData);
				} else {
					bigwater$addFlowFace(layer, output, fx, fy, fz, cornerPos0, cornerPos1, cornerPos2, cornerPos3, color, brightness, lightCoords, Direction.UP, addBackFace, pos, flow.x, flow.z, flowingSprite, scaleData);
				}
			}
		} else { // Still
			uPos = pos.getX();
			vPos = pos.getZ();
			bigwater$addFaceMod(instance, layer, output, fx, fy, fz, cornerPos0, u0, v0, cornerPos1, u1, v1, cornerPos2, u2, v2, cornerPos3, u3, v3, color, brightness, lightCoords, Direction.UP, addBackFace, getTexPos(uPos, textureScale, true ^ mirrorU), getTexPos(vPos, textureScale, false ^ mirrorV), scaleData);
		}
	}

	@Redirect(
			at = @At(
					value = "INVOKE",
					target = "Lnet/minecraft/client/renderer/block/FluidRenderer;addFace(Lnet/minecraft/client/renderer/chunk/ChunkSectionLayer;Lnet/minecraft/client/renderer/block/FluidRenderer$Output;FFFLorg/joml/Vector3fc;FFLorg/joml/Vector3fc;FFLorg/joml/Vector3fc;FFLorg/joml/Vector3fc;FFIIILnet/minecraft/core/Direction;Z)V",
					ordinal = 1
			),
			method = "Lnet/minecraft/client/renderer/block/FluidRenderer;tesselate(Lnet/minecraft/client/renderer/block/BlockAndTintGetter;Lnet/minecraft/core/BlockPos;Lnet/minecraft/client/renderer/block/FluidRenderer$Output;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/material/FluidState;)V"
	)
	private void addBottomFaceRedirect(FluidRenderer instance, ChunkSectionLayer layer, FluidRenderer.Output output, float fx, float fy, float fz, Vector3fc cornerPos0, float u0, float v0, Vector3fc cornerPos1, float u1, float v1, Vector3fc cornerPos2, float u2, float v2, Vector3fc cornerPos3, float u3, float v3, int color, int brightness, int lightCoords, Direction faceDir, boolean addBackFace) {
		FluidModel sprites = ((FluidRendererAccess)instance).bigwater$getSprites();
		Pair<Integer, Float> scaleData = BigWater.getTextureScale(sprites.stillMaterial().sprite().contents().name().toString());
		int textureScale = scaleData.getA();
		BlockPos pos = ((FluidRendererAccess)instance).bigwater$getPos();
		//addFaceMod(instance, builder, x0, y0, z0, u0, v0, x1, y1, z1, u1, v1, x2, y2, z2, u2, v2, x3, y3, z3, u3, v3, color, lightCoords, addBackFace, getTexPos(pos.getX(), textureScale, false), getTexPos(pos.getZ(), textureScale, true), scaleData);
		bigwater$addFaceMod(instance, layer, output, fx, fy, fz, cornerPos0, u0, v0, cornerPos1, u1, v1, cornerPos2, u2, v2, cornerPos3, u3, v3, color, brightness, lightCoords, Direction.DOWN, addBackFace, getTexPos(pos.getX(), textureScale, false), getTexPos(pos.getZ(), textureScale, true), scaleData);
	}


	@Redirect(
			at = @At(
					value = "INVOKE",
					target = "Lnet/minecraft/client/renderer/block/FluidRenderer;addFace(Lnet/minecraft/client/renderer/chunk/ChunkSectionLayer;Lnet/minecraft/client/renderer/block/FluidRenderer$Output;FFFLorg/joml/Vector3fc;FFLorg/joml/Vector3fc;FFLorg/joml/Vector3fc;FFLorg/joml/Vector3fc;FFIIILnet/minecraft/core/Direction;Z)V",
					ordinal = 2
			),
			method = "Lnet/minecraft/client/renderer/block/FluidRenderer;tesselate(Lnet/minecraft/client/renderer/block/BlockAndTintGetter;Lnet/minecraft/core/BlockPos;Lnet/minecraft/client/renderer/block/FluidRenderer$Output;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/material/FluidState;)V"
	)
	private void writeSideQuadRedirect(FluidRenderer instance, ChunkSectionLayer layer, FluidRenderer.Output output, float fx, float fy, float fz, Vector3fc cornerPos0, float u0, float v0, Vector3fc cornerPos1, float u1, float v1, Vector3fc cornerPos2, float u2, float v2, Vector3fc cornerPos3, float u3, float v3, int color, int brightness, int lightCoords, Direction faceDir, boolean addBackFace) {
		FluidRendererAccess accessor = ((FluidRendererAccess)instance);
		Direction dir = accessor.bigwater$getDirection();
		FluidModel sprites = ((FluidRendererAccess)instance).bigwater$getSprites();
		Pair<Integer, Float> scaleData = BigWater.getTextureScale(sprites.flowingMaterial().sprite().contents().name().toString());
		int textureScale = scaleData.getA();
		BlockPos pos = accessor.bigwater$getPos();
		int uPos = 0;
		int vPos = 0;
		switch (dir){
			case Direction.NORTH:
				uPos = getTexPos(pos.getX(), textureScale, false);
				vPos = getTexPos(pos.getY(), textureScale, true);
				break;
			case Direction.SOUTH:
				uPos = getTexPos(pos.getX(), textureScale, true);
				vPos = getTexPos(pos.getY(), textureScale, true);
				break;
			case Direction.EAST:
				uPos = getTexPos(pos.getZ(), textureScale, false);
				vPos = getTexPos(pos.getY(), textureScale, true);
				break;
			case Direction.WEST:
				uPos = getTexPos(pos.getZ(), textureScale, true);
				vPos = getTexPos(pos.getY(), textureScale, true);
				break;
			default:
				BigWater.LOGGER.info("Invalid Direction: " + dir);
				break;
		}
		//addFaceMod(instance, builder, x0, y0, z0, u0, v0, x1, y1, z1, u1, v1, x2, y2, z2, u2, v2, x3, y3, z3, u3, v3, color, lightCoords, addBackFace, uPos, vPos, scaleData);
		bigwater$addFaceMod(instance, layer, output, fx, fy, fz, cornerPos0, u0, v0, cornerPos1, u1, v1, cornerPos2, u2, v2, cornerPos3, u3, v3, color, brightness, lightCoords, Direction.UP, addBackFace, uPos, vPos, scaleData);
	}





	@Unique
    private void bigwater$addFaceMod(FluidRenderer instance, ChunkSectionLayer layer, FluidRenderer.Output output, float fx, float fy, float fz, Vector3fc x0, float u0, float v0, Vector3fc x1, float u1, float v1, Vector3fc x2, float u2, float v2, Vector3fc x3, float u3, float v3, int color, int brightness, int lightCoords, Direction faceDir, boolean addBackFace, int uPos, int vPos, Pair<Integer, Float> scaleData) {
		float scalant = scaleData.getB();
		float uMin = u0;
		float vMin = v0;
		float uMax = u2;
		float vMax = v2;
		float width = uMax - uMin;
		float height = vMax - vMin;
		u0 = BigWater.modCoord(u0,uPos,uMin,width,scalant);
		v0 = BigWater.modCoord(v0,vPos,vMin,height,scalant);
		u1 = BigWater.modCoord(u1,uPos,uMin,width,scalant);
		v1 = BigWater.modCoord(v1,vPos,vMin,height,scalant);
		u2 = BigWater.modCoord(u2,uPos,uMin,width,scalant);
		v2 = BigWater.modCoord(v2,vPos,vMin,height,scalant);
		u3 = BigWater.modCoord(u3,uPos,uMin,width,scalant);
		v3 = BigWater.modCoord(v3,vPos,vMin,height,scalant);

		addFace(layer, output, fx, fy, fz, x0, u0, v0, x1, u1, v1, x2, u2, v2, x3, u3, v3, color, brightness, lightCoords, faceDir, addBackFace);
	}

	@Unique
	private void bigwater$addFlowFace(ChunkSectionLayer layer, FluidRenderer.Output output, float fx, float fy, float fz, Vector3fc x0, Vector3fc x1, Vector3fc x2, Vector3fc x3, int color, int brightness, int lightCoords, Direction faceDir, boolean addBackFace, BlockPos blockPos, double flowX, double flowZ, TextureAtlasSprite sprite, Pair<Integer, Float> scaleData) {
		float dir = (float) Mth.atan2(flowZ, flowX) - ((float)Math.PI / 2F);
		boolean orthogonal = Math.abs(flowX) == 0.0d || Math.abs(flowZ) == 0.0d;
		boolean flowsInX = Math.abs(flowX) > 0.0d;
		if (orthogonal){
			if (flowsInX) dir += Math.PI;
		}

		Vector2d pos = new Vector2d(blockPos.getX(), blockPos.getZ());
		if (!orthogonal) {
			if (Math.signum(flowX) != Math.signum(flowZ)) {
				dir += Math.PI / 2;
			} else {
				dir = -dir;
			}
		}

		Vector2d posRot = pos.rotate(dir);
		Vector2d xRot = new Vector2d(1,0).rotate(dir);
		Vector2d yRot = new Vector2d(0,1).rotate(dir);

		int scale = scaleData.getA();
		float scalant = scaleData.getB() / 2;
		float texOffset = 0.25f / scalant;

		double u = getTexPos(posRot.x, scale, false) + texOffset;
		double v = getTexPos(posRot.y, scale, false) + texOffset;

		u = reboundCoord(u, xRot.x, yRot.x, scale);
		v = reboundCoord(v, xRot.y, yRot.y, scale);

		float u0 = sprite.getU((float) ((u) * scalant));
		float v0 = sprite.getV((float) ((v) * scalant));
		float u1 = sprite.getU((float) ((u + yRot.x) * scalant));
		float v1 = sprite.getV((float) ((v + yRot.y) * scalant));
		float u2 = sprite.getU((float) ((u + xRot.x + yRot.x) * scalant));
		float v2 = sprite.getV((float) ((v + xRot.y + yRot.y) * scalant));
		float u3 = sprite.getU((float) ((u + xRot.x) * scalant));
		float v3 = sprite.getV((float) ((v + xRot.y) * scalant));
		addFace(layer, output, fx, fy, fz, x0, u0, v0, x1, u1, v1, x2, u2, v2, x3, u3, v3, color, brightness, lightCoords, faceDir, addBackFace);
	}

	@Shadow
	private void addFace(ChunkSectionLayer layer, FluidRenderer.Output output, float fx, float fy, float fz, Vector3fc x0, float u0, float v0, Vector3fc x1, float u1, float v1, Vector3fc x2, float u2, float v2, Vector3fc x3, float u3, float v3, int color, int brightness, int lightCoords, Direction faceDir, boolean addBackFace){}
}