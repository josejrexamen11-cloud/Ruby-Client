package com.moonclient.fastclient;

import net.minecraft.client.render.VertexConsumer;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.block.BlockState;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShape;
import org.joml.Matrix4f;

/** Draws a red outline around the block the player is looking at. */
public class BlockOverlay {
    private static final int RED = 0xE0;
    private static final int GREEN = 0x23;
    private static final int BLUE = 0x3C;

    /** Each pair is the indices of two corners of the box that a line joins. */
    private static final int[][] EDGES = {
            {0, 1}, {2, 3}, {4, 5}, {6, 7},
            {0, 2}, {1, 3}, {4, 6}, {5, 7},
            {0, 4}, {1, 5}, {2, 6}, {3, 7}
    };

    private static volatile boolean enabled = false;

    public static void setEnabled(boolean value) {
        enabled = value;
    }

    public static void render(WorldRenderContext context) {
        if (!enabled) {
            return;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.world == null || client.player == null) {
            return;
        }
        if (client.crosshairTarget == null || client.crosshairTarget.getType() != HitResult.Type.BLOCK) {
            return;
        }
        BlockPos pos = ((BlockHitResult) client.crosshairTarget).getBlockPos();
        BlockState state = client.world.getBlockState(pos);
        VoxelShape shape = state.getOutlineShape(client.world, pos);
        if (shape.isEmpty()) {
            return;
        }
        Box box = shape.getBoundingBox().offset(pos.getX(), pos.getY(), pos.getZ());
        Vec3d cam = context.camera().getPos();

        MatrixStack matrices = context.matrixStack();
        matrices.push();
        Matrix4f matrix = matrices.peek().getPositionMatrix();
        VertexConsumer buffer = context.consumers().getBuffer(RenderLayer.getLines());

        double[] xs = {box.minX - cam.x, box.maxX - cam.x};
        double[] ys = {box.minY - cam.y, box.maxY - cam.y};
        double[] zs = {box.minZ - cam.z, box.maxZ - cam.z};
        float[][] corners = new float[8][3];
        for (int k = 0; k < 8; k++) {
            corners[k][0] = (float) xs[k & 1];
            corners[k][1] = (float) ys[(k >> 1) & 1];
            corners[k][2] = (float) zs[(k >> 2) & 1];
        }
        for (int[] edge : EDGES) {
            float[] a = corners[edge[0]];
            float[] b = corners[edge[1]];
            float dx = b[0] - a[0];
            float dy = b[1] - a[1];
            float dz = b[2] - a[2];
            float length = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
            if (length == 0f) {
                continue;
            }
            float nx = dx / length;
            float ny = dy / length;
            float nz = dz / length;
            vertex(buffer, matrix, a, nx, ny, nz);
            vertex(buffer, matrix, b, nx, ny, nz);
        }
        matrices.pop();
    }

    private static void vertex(VertexConsumer buffer, Matrix4f matrix, float[] p, float nx, float ny, float nz) {
        buffer.vertex(matrix, p[0], p[1], p[2])
                .color(RED, GREEN, BLUE, 255)
                .normal(nx, ny, nz)
                .next();
    }
}
