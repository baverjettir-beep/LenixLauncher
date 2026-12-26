package com.movtery.zalithlauncher.ui.view;

import android.content.Context;
import android.content.res.AssetFileDescriptor;
import android.graphics.Matrix;
import android.graphics.SurfaceTexture;
import android.media.MediaPlayer;
import android.util.AttributeSet;
import android.view.Surface;
import android.view.TextureView;
import android.view.View;

/** Looping, muted, center-cropped video from assets/menu_bg.mp4. Stays invisible if the file is missing. */
public class LenixVideoView extends TextureView implements TextureView.SurfaceTextureListener {
    private MediaPlayer player;
    private Surface surface;
    private boolean ready;

    public LenixVideoView(Context context, AttributeSet attrs) {
        super(context, attrs);
        setSurfaceTextureListener(this);
    }

    @Override
    public void onSurfaceTextureAvailable(SurfaceTexture texture, int width, int height) {
        release();
        surface = new Surface(texture);
        player = new MediaPlayer();
        try (AssetFileDescriptor file = getContext().getAssets().openFd("menu_bg.mp4")) {
            player.setDataSource(file.getFileDescriptor(), file.getStartOffset(), file.getLength());
            player.setSurface(surface);
            player.setLooping(true);
            player.setVolume(0f, 0f);
            player.setOnVideoSizeChangedListener((p, w, h) -> crop(w, h));
            player.setOnPreparedListener(p -> {
                ready = true;
                if (getWindowVisibility() == View.VISIBLE) p.start();
            });
            player.prepareAsync();
        } catch (Exception e) {
            release();
            setAlpha(0f);
        }
    }

    private void crop(int videoWidth, int videoHeight) {
        float w = getWidth(), h = getHeight();
        if (w == 0 || h == 0 || videoWidth == 0 || videoHeight == 0) return;
        float scale = Math.max(w / videoWidth, h / videoHeight);
        Matrix matrix = new Matrix();
        matrix.setScale(videoWidth * scale / w, videoHeight * scale / h, w / 2f, h / 2f);
        setTransform(matrix);
    }

    @Override
    protected void onWindowVisibilityChanged(int visibility) {
        super.onWindowVisibilityChanged(visibility);
        if (player == null || !ready) return;
        if (visibility == View.VISIBLE) player.start();
        else player.pause();
    }

    private void release() {
        ready = false;
        if (player != null) player.release();
        if (surface != null) surface.release();
        player = null;
        surface = null;
    }

    @Override
    public boolean onSurfaceTextureDestroyed(SurfaceTexture texture) {
        release();
        return true;
    }

    @Override
    public void onSurfaceTextureSizeChanged(SurfaceTexture texture, int width, int height) {
        if (player != null && ready) crop(player.getVideoWidth(), player.getVideoHeight());
    }

    @Override
    public void onSurfaceTextureUpdated(SurfaceTexture texture) {}
}
