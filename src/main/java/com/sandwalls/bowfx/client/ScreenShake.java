package com.sandwalls.bowfx.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Camera;

public final class ScreenShake
{
    private ScreenShake() {}

    private static final long DURATION_MS = 750L;

    private static float intensity;
    private static long start;

    public static void trigger(float strength)
    {
        if (strength <= 0.0F)
        {
            return;
        }
        long now = System.currentTimeMillis();

        if (strength >= intensity || now - start > DURATION_MS)
        {
            intensity = strength;
            start = now;
        }
    }

    public static float amplitude()
    {
        if (intensity <= 0.0F)
        {
            return 0.0F;
        }
        float t = (System.currentTimeMillis() - start) / (float) DURATION_MS;
        if (t >= 1.0F)
        {
            intensity = 0.0F;
            return 0.0F;
        }
        float fall = 1.0F - t;
        return intensity * fall * fall;
    }

    public static void apply(PoseStack pose, Camera camera)
    {
        float amp = amplitude();
        if (amp <= 0.0F)
        {
            return;
        }

        double time = System.currentTimeMillis() / 1000.0D;

        float yaw = (float) (Math.sin(time * 47.3D) * 0.6D + Math.sin(time * 29.7D) * 0.4D);
        float pitch = (float) (Math.sin(time * 53.1D) * 0.5D + Math.sin(time * 37.9D) * 0.5D);
        float roll = (float) (Math.sin(time * 41.7D) * 0.7D + Math.sin(time * 23.3D) * 0.3D);

        pose.mulPose(Axis.ZP.rotationDegrees(roll * amp * 0.32F));
        pose.mulPose(Axis.YP.rotationDegrees(yaw * amp * 0.22F));
        pose.mulPose(Axis.XP.rotationDegrees(pitch * amp * 0.22F));

        org.joml.Vector3f look = camera.getLookVector();
        float back = amp * 0.030F;
        pose.translate(look.x * back, look.y * back, look.z * back);
    }
}
