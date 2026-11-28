package com.kdt.mcgui;

import android.content.*;
import android.util.*;
import android.graphics.*;
import android.widget.EditText;

public class MineEditText extends androidx.appcompat.widget.AppCompatEditText {
	public MineEditText(Context ctx) {
		super(ctx);
		init();
	}

	public MineEditText(Context ctx, AttributeSet attrs) {
		super(ctx, attrs);
		init();
	}

	public void init() {
		setBackgroundResource(net.kdt.pojavlaunch.R.drawable.fury_field_background);
		setTextColor(getResources().getColor(net.kdt.pojavlaunch.R.color.primary_text));
		setHintTextColor(getResources().getColor(net.kdt.pojavlaunch.R.color.secondary_text));
		int horizontalPadding = getResources().getDimensionPixelSize(net.kdt.pojavlaunch.R.dimen.padding_heavy);
		setPadding(horizontalPadding, 5, horizontalPadding, 5);
	}
}
