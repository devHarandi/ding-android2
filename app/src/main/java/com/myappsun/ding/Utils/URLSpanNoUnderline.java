package com.myappsun.ding.Utils;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.text.TextPaint;
import android.text.style.URLSpan;
import android.view.View;

import com.myappsun.ding.DingApplication;

/**
 * Created by APPSUN101 on 2017-02-12.
 */

public class URLSpanNoUnderline extends URLSpan {
    Context mContext;

    public URLSpanNoUnderline(String p_Url, Context ctx) {
        super(p_Url);
        mContext = ctx;
    }

    public void updateDrawState(TextPaint p_DrawState) {
        super.updateDrawState(p_DrawState);
        p_DrawState.setUnderlineText(false);
    }

    @Override
    public void onClick(View widget) {
        Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(DingApplication.getInstance().getTosUrl()));
        browserIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        DingApplication.getInstance().getContext().startActivity(browserIntent);

    }
}
