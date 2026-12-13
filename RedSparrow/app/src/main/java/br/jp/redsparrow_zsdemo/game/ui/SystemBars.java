package br.jp.redsparrow_zsdemo.game.ui;

import android.app.Activity;
import android.graphics.Insets;
import android.os.Build;
import android.view.DisplayCutout;
import android.view.View;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;

/** Full screen, with a way to keep text and buttons clear of the camera hole and keyboard. */
public final class SystemBars {

	private SystemBars() {}

	/** Call after setContentView, and again when the window regains focus. */
	@SuppressWarnings("deprecation") // the only option before Android 11
	public static void hide(Activity activity) {
		Window window = activity.getWindow();
		if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
			window.setDecorFitsSystemWindows(false);
			WindowInsetsController controller = window.getInsetsController();
			if (controller != null) {
				controller.hide(WindowInsets.Type.systemBars());
				controller.setSystemBarsBehavior(
						WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
			}
		} else {
			window.getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_FULLSCREEN
					| View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
					| View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
					| View.SYSTEM_UI_FLAG_LAYOUT_STABLE
					| View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
					| View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);
		}
	}

	/** Pads each view so that its contents stay clear of the cutout and keyboard. */
	public static void keepClear(View root, View ... views) {
		root.setOnApplyWindowInsetsListener((v, insets) -> {
			int left = 0, top = 0, right = 0, bottom = 0;
			if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
				Insets safe = insets.getInsets(WindowInsets.Type.displayCutout()
						| WindowInsets.Type.systemBars() | WindowInsets.Type.ime());
				left = safe.left; top = safe.top; right = safe.right; bottom = safe.bottom;
			} else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
				DisplayCutout cutout = insets.getDisplayCutout();
				if (cutout != null) {
					left = cutout.getSafeInsetLeft(); top = cutout.getSafeInsetTop();
					right = cutout.getSafeInsetRight(); bottom = cutout.getSafeInsetBottom();
				}
			}
			for (View view : views) view.setPadding(left, top, right, bottom);
			return insets;
		});
	}

}
