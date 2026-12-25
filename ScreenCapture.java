package com.chessvision;

import android.content.Context;
import android.content.Intent;
import android.media.projection.MediaProjection;
import android.media.projection.MediaProjectionManager;
import android.hardware.display.DisplayManager;
import android.hardware.display.VirtualDisplay;
import android.graphics.SurfaceTexture;
import android.view.Surface;
import android.os.Handler;
import android.os.Looper;

/** Starts a user-approved MediaProjection capture. Android shows its own consent dialog. */
public class ScreenCapture {
    private static MediaProjection projection;
    private static VirtualDisplay display;
    public static void start(Context context,int resultCode,Intent data) {
        MediaProjectionManager manager=(MediaProjectionManager)context.getSystemService(Context.MEDIA_PROJECTION_SERVICE);
        projection=manager.getMediaProjection(resultCode,data);
        // Full pixel processing/cropping is added in the next recognition module.
        SurfaceTexture texture=new SurfaceTexture(0);
        texture.setDefaultBufferSize(1080,1920);
        Surface surface=new Surface(texture);
        display=projection.createVirtualDisplay("ChessVisionCapture",1080,1920,context.getResources().getDisplayMetrics().densityDpi,
                DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,surface,null,new Handler(Looper.getMainLooper()));
    }
    public static void stop(){ if(display!=null)display.release(); if(projection!=null)projection.stop(); display=null; projection=null; }
}
