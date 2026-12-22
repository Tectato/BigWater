package bigwater.mixin;

import bigwater.BigWater;
import bigwater.access.FluidRendererAccess;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.caffeinemc.mods.sodium.client.model.quad.ModelQuadView;
import net.caffeinemc.mods.sodium.client.model.quad.ModelQuadViewMutable;
import net.caffeinemc.mods.sodium.client.model.quad.properties.ModelQuadFacing;
import net.caffeinemc.mods.sodium.client.render.chunk.compile.buffers.ChunkModelBuilder;
import net.caffeinemc.mods.sodium.client.render.chunk.compile.pipeline.DefaultFluidRenderer;
import net.caffeinemc.mods.sodium.client.render.chunk.terrain.material.Material;
import net.caffeinemc.mods.sodium.client.render.chunk.translucent_sorting.TranslucentGeometryCollector;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.renderer.block.FluidRenderer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Tuple;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix2d;
import org.joml.Vector2d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;

import static bigwater.BigWater.getTexPos;
import static bigwater.BigWater.reboundCoord;

@Mixin(DefaultFluidRenderer.class)
abstract class SodiumFluidRendererRedirect {
    @Environment(EnvType.CLIENT)

    @Redirect(
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/caffeinemc/mods/sodium/client/render/chunk/compile/pipeline/DefaultFluidRenderer;writeQuad(Lnet/caffeinemc/mods/sodium/client/render/chunk/compile/buffers/ChunkModelBuilder;Lnet/caffeinemc/mods/sodium/client/render/chunk/translucent_sorting/TranslucentGeometryCollector;Lnet/caffeinemc/mods/sodium/client/render/chunk/terrain/material/Material;Lnet/minecraft/core/BlockPos;Lnet/caffeinemc/mods/sodium/client/model/quad/ModelQuadView;Lnet/caffeinemc/mods/sodium/client/model/quad/properties/ModelQuadFacing;Z)V",
                    ordinal = 0
            ),
            method = "Lnet/caffeinemc/mods/sodium/client/render/chunk/compile/pipeline/DefaultFluidRenderer;render(Lnet/caffeinemc/mods/sodium/client/world/LevelSlice;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/material/FluidState;Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/BlockPos;Lnet/caffeinemc/mods/sodium/client/render/chunk/translucent_sorting/TranslucentGeometryCollector;Lnet/caffeinemc/mods/sodium/client/render/chunk/compile/buffers/ChunkModelBuilder;Lnet/caffeinemc/mods/sodium/client/render/chunk/terrain/material/Material;Lnet/caffeinemc/mods/sodium/client/model/color/ColorProvider;Lnet/minecraft/client/renderer/block/FluidModel;)V"
    )
    private void writeTopQuadRedirect(DefaultFluidRenderer instance, ChunkModelBuilder builder, TranslucentGeometryCollector collector, Material material, BlockPos offset, ModelQuadView quad, ModelQuadFacing facing, boolean flip) {
        FluidModel sprites = ((FluidRendererAccess)instance).bigwater$getSprites();
        Tuple<Integer, Float> scaleData;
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
            scaleData = BigWater.getTextureScale(sprites.stillMaterial().sprite().contents().name().toString());
        } else { // Still
            mirrorU = true;
            scaleData = BigWater.getTextureScale(sprites.flowingMaterial().sprite().contents().name().toString());
        }

        textureScale = scaleData.getA();

        if (flowing) { // Flowing
            boolean orthogonal = Math.abs(flow.x) == 0.0d || Math.abs(flow.z) == 0.0d;
            if (orthogonal){
                bigwater$writeFlowQuad(instance, builder, collector, material, offset, quad, facing, flip, pos, flow.x, flow.z, scaleData);
            } else {
                if ((Math.signum(flow.x) != Math.signum(flow.z))) {
                    bigwater$writeFlowQuad(instance, builder, collector, material, offset, quad, facing, flip, pos, flow.z, flow.x, scaleData);
                } else {
                    bigwater$writeFlowQuad(instance, builder, collector, material, offset, quad, facing, flip, pos, flow.x, flow.z, scaleData);
                }
            }
        } else { // Still
            uPos = pos.getX();
            vPos = pos.getZ();
            bigwater$writeFlatQuad(instance, builder, collector, material, offset, quad, facing, flip, getTexPos(uPos, textureScale, !mirrorU), getTexPos(vPos, textureScale, mirrorV), scaleData);
        }
    }

    @Redirect(
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/caffeinemc/mods/sodium/client/render/chunk/compile/pipeline/DefaultFluidRenderer;writeQuad(Lnet/caffeinemc/mods/sodium/client/render/chunk/compile/buffers/ChunkModelBuilder;Lnet/caffeinemc/mods/sodium/client/render/chunk/translucent_sorting/TranslucentGeometryCollector;Lnet/caffeinemc/mods/sodium/client/render/chunk/terrain/material/Material;Lnet/minecraft/core/BlockPos;Lnet/caffeinemc/mods/sodium/client/model/quad/ModelQuadView;Lnet/caffeinemc/mods/sodium/client/model/quad/properties/ModelQuadFacing;Z)V",
                    ordinal = 2
            ),
            method = "Lnet/caffeinemc/mods/sodium/client/render/chunk/compile/pipeline/DefaultFluidRenderer;render(Lnet/caffeinemc/mods/sodium/client/world/LevelSlice;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/material/FluidState;Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/BlockPos;Lnet/caffeinemc/mods/sodium/client/render/chunk/translucent_sorting/TranslucentGeometryCollector;Lnet/caffeinemc/mods/sodium/client/render/chunk/compile/buffers/ChunkModelBuilder;Lnet/caffeinemc/mods/sodium/client/render/chunk/terrain/material/Material;Lnet/caffeinemc/mods/sodium/client/model/color/ColorProvider;Lnet/minecraft/client/renderer/block/FluidModel;)V"
    )
    private void writeBottomQuadRedirect(DefaultFluidRenderer instance, ChunkModelBuilder builder, TranslucentGeometryCollector collector, Material material, BlockPos offset, ModelQuadView quad, ModelQuadFacing facing, boolean flip) {
        FluidModel sprites = ((FluidRendererAccess)instance).bigwater$getSprites();
        Tuple<Integer, Float> scaleData = BigWater.getTextureScale(sprites.flowingMaterial().sprite().contents().name().toString());
        int textureScale = scaleData.getA();
        BlockPos pos = ((FluidRendererAccess)instance).bigwater$getPos();
        bigwater$writeFlatQuad(instance, builder, collector, material, offset, quad, facing, flip, getTexPos(pos.getX(), textureScale, false), getTexPos(pos.getZ(), textureScale, true), scaleData);
    }

    @Redirect(
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/caffeinemc/mods/sodium/client/render/chunk/compile/pipeline/DefaultFluidRenderer;writeQuad(Lnet/caffeinemc/mods/sodium/client/render/chunk/compile/buffers/ChunkModelBuilder;Lnet/caffeinemc/mods/sodium/client/render/chunk/translucent_sorting/TranslucentGeometryCollector;Lnet/caffeinemc/mods/sodium/client/render/chunk/terrain/material/Material;Lnet/minecraft/core/BlockPos;Lnet/caffeinemc/mods/sodium/client/model/quad/ModelQuadView;Lnet/caffeinemc/mods/sodium/client/model/quad/properties/ModelQuadFacing;Z)V",
                    ordinal = 4
            ),
            method = "Lnet/caffeinemc/mods/sodium/client/render/chunk/compile/pipeline/DefaultFluidRenderer;render(Lnet/caffeinemc/mods/sodium/client/world/LevelSlice;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/material/FluidState;Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/BlockPos;Lnet/caffeinemc/mods/sodium/client/render/chunk/translucent_sorting/TranslucentGeometryCollector;Lnet/caffeinemc/mods/sodium/client/render/chunk/compile/buffers/ChunkModelBuilder;Lnet/caffeinemc/mods/sodium/client/render/chunk/terrain/material/Material;Lnet/caffeinemc/mods/sodium/client/model/color/ColorProvider;Lnet/minecraft/client/renderer/block/FluidModel;)V"
    )
    private void writeSideQuadRedirect(DefaultFluidRenderer instance, ChunkModelBuilder builder, TranslucentGeometryCollector collector, Material material, BlockPos offset, ModelQuadView quad, ModelQuadFacing facing, boolean flip) {
        FluidRendererAccess accessor = ((FluidRendererAccess)instance);
        Direction dir = accessor.bigwater$getDirection();
        FluidModel sprites = ((FluidRendererAccess)instance).bigwater$getSprites();
        Tuple<Integer, Float> scaleData = BigWater.getTextureScale(sprites.flowingMaterial().sprite().contents().name().toString());
        int textureScale = scaleData.getA();
        BlockPos pos = accessor.bigwater$getPos();
        int uPos = 0;
        int vPos = 0;
        switch (dir){
            case Direction.NORTH:
                uPos = getTexPos(pos.getX(), textureScale, true);
                vPos = getTexPos(pos.getY(), textureScale, true);
                break;
            case Direction.SOUTH:
                uPos = getTexPos(pos.getX(), textureScale, false);
                vPos = getTexPos(pos.getY(), textureScale, true);
                break;
            case Direction.EAST:
                uPos = getTexPos(pos.getZ(), textureScale, true);
                vPos = getTexPos(pos.getY(), textureScale, true);
                break;
            case Direction.WEST:
                uPos = getTexPos(pos.getZ(), textureScale, false);
                vPos = getTexPos(pos.getY(), textureScale, true);
                break;
            default:
                BigWater.LOGGER.info("Invalid Direction: " + dir);
                break;
        }
        bigwater$writeFlatQuad(instance, builder, collector, material, offset, quad, facing, flip, uPos, vPos, scaleData);
    }

    @Unique
    private void bigwater$writeFlatQuad(DefaultFluidRenderer instance, ChunkModelBuilder builder, TranslucentGeometryCollector collector, Material material, BlockPos offset, ModelQuadView quad, ModelQuadFacing facing, boolean flip, int uPos, int vPos, Tuple<Integer, Float> scaleData) {
        float scalant = scaleData.getB();
        float uMin = quad.sodium$getTexU(1);
        float vMin = quad.sodium$getTexV(0);
        float uMax = quad.sodium$getTexU(3);
        float vMax = quad.sodium$getTexV(2);
        float width = uMax - uMin;
        float height = vMax - vMin;
        ModelQuadViewMutable quadMutable = (ModelQuadViewMutable)quad;
        quadMutable.setTexU(0, BigWater.modCoord(quad.sodium$getTexU(0),uPos,uMin,width,scalant));
        quadMutable.setTexV(0, BigWater.modCoord(quad.sodium$getTexV(0),vPos,vMin,height,scalant));
        quadMutable.setTexU(1, BigWater.modCoord(quad.sodium$getTexU(1),uPos,uMin,width,scalant));
        quadMutable.setTexV(1, BigWater.modCoord(quad.sodium$getTexV(1),vPos,vMin,height,scalant));
        quadMutable.setTexU(2, BigWater.modCoord(quad.sodium$getTexU(2),uPos,uMin,width,scalant));
        quadMutable.setTexV(2, BigWater.modCoord(quad.sodium$getTexV(2),vPos,vMin,height,scalant));
        quadMutable.setTexU(3, BigWater.modCoord(quad.sodium$getTexU(3),uPos,uMin,width,scalant));
        quadMutable.setTexV(3, BigWater.modCoord(quad.sodium$getTexV(3),vPos,vMin,height,scalant));
        writeQuad(builder, collector, material, offset, quad, facing, flip);
    }

    @Unique
    private void bigwater$writeFlowQuad(DefaultFluidRenderer instance, ChunkModelBuilder builder, TranslucentGeometryCollector collector, Material material, BlockPos offset, ModelQuadView quad, ModelQuadFacing facing, boolean flip, BlockPos blockPos, double flowX, double flowZ, Tuple<Integer, Float> scaleData) {
        float dir = (float) Mth.atan2(flowZ, flowX) - ((float)Math.PI / 2F);
        boolean orthogonal = Math.abs(flowX) == 0.0d || Math.abs(flowZ) == 0.0d;
        boolean vertexOffset = false;
        boolean flowsInX = Math.abs(flowX) > 0.0d;
        if (orthogonal){
            float qU0 = quad.sodium$getTexU(0);
            float qU1 = quad.sodium$getTexU(1);
            if (qU0 != qU1){ // creaseNorthEastSouthWest, vertices are cycled around by 1
                vertexOffset = true;
            }

            if (flowsInX) dir -= Math.PI / 2;
        }

        Vector2d pos;
        if (!orthogonal) {
            if (Math.signum(flowX) != Math.signum(flowZ)) {
                dir += Math.PI;
                pos = new Vector2d(blockPos.getZ(), -blockPos.getX());
            } else {
                dir = -dir;
                pos = new Vector2d(blockPos.getX(), blockPos.getZ());
            }
        } else {
            if (flowsInX){
                pos = new Vector2d(blockPos.getZ(), -blockPos.getX());
            } else {
                pos = new Vector2d(blockPos.getX(), blockPos.getZ());
            }
        }

        //dir = (float) ((Math.round((dir / (2*Math.PI)) * 32f) / 32f) * (2*Math.PI)); // Experimental rounding for Streams Reflowing

        double sin = Math.sin(dir);
        double cos = Math.cos(dir);
        Matrix2d rotation = new Matrix2d(cos, sin, -sin, cos);
        Vector2d posRot = pos.mul(rotation);
        Vector2d xRot = new Vector2d(1,0).mul(rotation);
        Vector2d yRot = new Vector2d(0,1).mul(rotation);

        TextureAtlasSprite sprite = quad.sodium$getSprite();

        int scale = scaleData.getA();
        float scalant = scaleData.getB() / 2;
        float texOffset = 0.25f / scalant;

        double u = getTexPos(posRot.x, scale, flip) + texOffset;
        double v = getTexPos(posRot.y, scale, flip) + texOffset;

        u = reboundCoord(u, xRot.x, yRot.x, scale);
        v = reboundCoord(v, xRot.y, yRot.y, scale);

        float u1 = sprite.getU((float) ((u) * scalant));
        float v1 = sprite.getV((float) ((v) * scalant));
        float u2 = sprite.getU((float) ((u + yRot.x) * scalant));
        float v2 = sprite.getV((float) ((v + yRot.y) * scalant));
        float u3 = sprite.getU((float) ((u + xRot.x + yRot.x) * scalant));
        float v3 = sprite.getV((float) ((v + xRot.y + yRot.y) * scalant));
        float u4 = sprite.getU((float) ((u + xRot.x) * scalant));
        float v4 = sprite.getV((float) ((v + xRot.y) * scalant));
        ModelQuadViewMutable quadMutable = (ModelQuadViewMutable)quad;
        if (vertexOffset){
            int furtherOffset = flowsInX ? 2 : 0;
            quadMutable.setTexU(1 + furtherOffset, u1);
            quadMutable.setTexV(1 + furtherOffset, v1);
            quadMutable.setTexU((2 + furtherOffset) % 4, u2);
            quadMutable.setTexV((2 + furtherOffset) % 4, v2);
            quadMutable.setTexU((3 + furtherOffset) % 4, u3);
            quadMutable.setTexV((3 + furtherOffset) % 4, v3);
            quadMutable.setTexU(0 + furtherOffset, u4);
            quadMutable.setTexV(0 + furtherOffset, v4);
        } else {
            quadMutable.setTexU(0, u1);
            quadMutable.setTexV(0, v1);
            quadMutable.setTexU(1, u2);
            quadMutable.setTexV(1, v2);
            quadMutable.setTexU(2, u3);
            quadMutable.setTexV(2, v3);
            quadMutable.setTexU(3, u4);
            quadMutable.setTexV(3, v4);
        }
        writeQuad(builder, collector, material, offset, quad, facing, flip);
    }

    @Shadow
    private void writeQuad(ChunkModelBuilder builder, TranslucentGeometryCollector collector, Material material, BlockPos offset, ModelQuadView quad, ModelQuadFacing facing, boolean flip){}
}
