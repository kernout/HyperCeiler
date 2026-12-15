/*
 * This file is part of HyperCeiler.
 *
 * HyperCeiler is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as
 * published by the Free Software Foundation, either version 3 of the
 * License.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Affero General Public License for more details.
 *
 * You should have received a copy of the GNU Affero General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 *
 * Copyright (C) 2023-2026 HyperCeiler Contributions
 */

package com.sevtinge.hyperceiler.utils;

import static android.os.Process.killProcess;
import static android.os.Process.myPid;
import static com.sevtinge.hyperceiler.libhook.utils.api.DisplayUtils.dp2px;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.text.Annotation;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.TextPaint;
import android.text.method.LinkMovementMethod;
import android.text.style.ClickableSpan;
import android.text.style.ForegroundColorSpan;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;

import com.sevtinge.hyperceiler.R;
import com.sevtinge.hyperceiler.common.utils.PrefsBridge;

import java.util.List;

import fan.appcompat.app.AlertDialog;

public class NoticeProcessor {

    /**
     * Networking removed: always return null without performing any remote notice request.
     */
    public static NoticeResult process(Context context) {
        return null;
    }

    public static boolean isNeedShowTosDialog(NoticeProcessor.NoticeResult result) {
        return false;
    }


    /**
     * Notice Data Structure
     */
    public static class Notice {
        public int id;
        public boolean alwaysShow;
        public String title;
        public String content;

        /**
         * -1：never allow continue
         *  0：continue at time
         * >0：delay seconds to continue
         */
        public int confirmDelaySeconds;

        public long startTime;
        public long endTime;

        public int versionMin;
        public int versionMax;

        public List<String> buildType;
        public List<Integer> androidVersion;
        public List<Float> miuiBigVersion;
        public List<Float> miuiSmallVersion;
        public List<String> lang;

        public boolean signCheckPassNeed;

        public int protocolVersion;
        public int privacyVersion;
    }

    public record NoticeResult(String title, String content, int confirmDelaySeconds, int id, int protocolVersion, int privacyVersion) {
    }

    public static void showTosDialog(Context context, NoticeProcessor.NoticeResult result) {
        if (result == null) return;

        int textColor = ContextCompat.getColor(context, R.color.textview_black);
        int linkColor = ContextCompat.getColor(context, R.color.textview_blue);

        CharSequence raw = context.getText(R.string.tos_update_desc);
        SpannableString ss = new SpannableString(raw);

        ss.setSpan(new ForegroundColorSpan(textColor), 0, ss.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);

        Annotation[] anns = ss.getSpans(0, ss.length(), Annotation.class);
        for (Annotation an : anns) {
            int start = ss.getSpanStart(an);
            int end = ss.getSpanEnd(an);
            String key = an.getValue(); // "protocol" or "privacy"
            ss.removeSpan(an);

            ClickableSpan span;
            if ("protocol".equals(key)) {
                span = new ClickableSpan() {
                    @Override
                    public void onClick(@NonNull View widget) {
                        context.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://hyperceiler.sevtinge.com/Protocol")));
                    }
                    @Override
                    public void updateDrawState(@NonNull TextPaint ds) {
                        ds.setColor(linkColor);
                        ds.setUnderlineText(true);
                    }
                };
            } else if ("privacy".equals(key)) {
                span = new ClickableSpan() {
                    @Override public void onClick(@NonNull View widget) {
                        context.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://hyperceiler.sevtinge.com/Privacy")));
                    }
                    @Override public void updateDrawState(@NonNull TextPaint ds) {
                        ds.setColor(linkColor);
                        ds.setUnderlineText(true);
                    }
                };
            } else {
                continue;
            }
            ss.setSpan(span, start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }

        TextView msgView = new TextView(context);
        msgView.setText(ss);
        msgView.setMovementMethod(LinkMovementMethod.getInstance());
        msgView.setPadding(dp2px(context, 24), dp2px(context, 12), dp2px(context, 24), dp2px(context, 24));
        msgView.setTextSize(16);

        AlertDialog dialog = new AlertDialog.Builder(context)
            .setCancelable(false)
            .setTitle(R.string.tos_update_title)
            .setView(msgView)
            .setPositiveButton(com.sevtinge.hyperceiler.core.R.string.new_cta_app_all_purpose_agree, (d, which) -> {
                PrefsBridge.putByApp("prefs_key_protocol_version", result.protocolVersion);
                PrefsBridge.putByApp("prefs_key_privacy_version", result.privacyVersion);
            })
            .setNegativeButton(com.sevtinge.hyperceiler.core.R.string.new_cta_app_all_purpose_reject, (d, which) -> {
                if (context instanceof Activity) {
                    ((Activity) context).finishAffinity();
                    killProcess(myPid());
                }
            })
            .create();

        dialog.show();
    }

    public static void showNoticeDialog(Context context, NoticeProcessor.NoticeResult result) {
        if (result == null) return;

        AlertDialog dialog = new AlertDialog.Builder(context)
            .setCancelable(false)
            .setTitle(result.title)
            .setMessage(result.content)
            .setPositiveButton(android.R.string.ok, (d, which) -> {
                PrefsBridge.putByApp("prefs_key_notice_id", result.id);
            })
            .create();

        dialog.show();

        if (result.confirmDelaySeconds != 0) {
            delayPositiveButton(dialog, result.confirmDelaySeconds, context);
        }
    }

    private static void delayPositiveButton(AlertDialog dialog, int seconds, Context context) {
        final var button = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
        if (button == null) return;

        if (seconds < 0) {
            button.setEnabled(false);
            return;
        }

        button.setEnabled(false);

        new android.os.CountDownTimer(seconds * 1000L, 1000L) {
            @SuppressLint("SetTextI18n")
            @Override
            public void onTick(long millisUntilFinished) {
                button.setText(context.getString(android.R.string.ok) + " (" + millisUntilFinished / 1000 + ")");
            }

            @Override
            public void onFinish() {
                button.setEnabled(true);
                button.setText(android.R.string.ok);
            }
        }.start();
    }

}
