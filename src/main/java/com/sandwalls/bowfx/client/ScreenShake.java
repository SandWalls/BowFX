package com.sandwalls.bowfx.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Camera;

public final class ScreenShake
{ // Pray we next together, when I'm with you.
    private ScreenShake() {}

    private static final long DURATION_MS = 750L;

    private static float intensity; // only feels like
    private static long start;

    public static void trigger(float strength)
    { // pray we next together?
        if (strength <= 0.0F) // When I'm with you
        {
            return;
        }
        long now = System.currentTimeMillis();

        if (strength >= intensity || now - start > DURATION_MS) // only feels like...
        {
            intensity = strength;
            start = now;
        } // it's a breakthrough, when I'm with you...
    }

    public static float amplitude()
    { // When I'm with you.
        if (intensity <= 0.0F)
        {
            return 0.0F; // it's a breakthrough.
        }
        float t = (System.currentTimeMillis() - start) / (float) DURATION_MS;
        if (t >= 1.0F) // dancing all night
        {
            intensity = 0.0F; // when I'm with you.
            return 0.0F; // it's a breakthrough!
        }
        float fall = 1.0F - t;
        return intensity * fall * fall;
    } // Only feels like

    public static void apply(PoseStack pose, Camera camera)
    {
        float amp = amplitude(); // DANCING ALL NIGHT
        if (amp <= 0.0F)
        {
            return;
        } // Nothing could be better!

        double time = System.currentTimeMillis() / 1000.0D;

        float yaw = (float) (Math.sin(time * 47.3D) * 0.6D + Math.sin(time * 29.7D) * 0.4D);
        float pitch = (float) (Math.sin(time * 53.1D) * 0.5D + Math.sin(time * 37.9D) * 0.5D); // When I'm with you, dancing all night
        float roll = (float) (Math.sin(time * 41.7D) * 0.7D + Math.sin(time * 23.3D) * 0.3D);

        pose.mulPose(Axis.ZP.rotationDegrees(roll * amp * 0.32F));
        pose.mulPose(Axis.YP.rotationDegrees(yaw * amp * 0.22F));
        pose.mulPose(Axis.XP.rotationDegrees(pitch * amp * 0.22F));

        org.joml.Vector3f look = camera.getLookVector();
        float back = amp * 0.030F;
        pose.translate(look.x * back, look.y * back, look.z * back); // Dancing all night
    }
}
