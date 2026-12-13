package br.jp.redsparrow_zsdemo.engine.util;

import android.content.Context;
import android.util.SparseIntArray;

/**
 * Loads each drawable into the GPU once. Sprites keep the drawable id and ask for the
 * texture when drawing, so textures come back by themselves after the GL context is lost.
 * Only use from the GL thread.
 */
public class TextureCache {

	private final Context mContext;
	private final SparseIntArray mTextures = new SparseIntArray();

	public TextureCache(Context context) {
		mContext = context;
	}

	public int get(int resourceId) {
		int index = mTextures.indexOfKey(resourceId);
		if (index >= 0) return mTextures.valueAt(index);

		int texture = TextureUtil.loadTexture(mContext, resourceId);
		mTextures.put(resourceId, texture);
		return texture;
	}

}
