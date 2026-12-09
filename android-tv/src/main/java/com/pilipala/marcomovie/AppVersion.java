package com.pilipala.marcomovie;

import android.content.Context;

/** 读取本机安装的版本号（原 UpdateManager 中的工具方法）。 */
final class AppVersion {
    private AppVersion() {}

    static int installedCode(Context c) {
        try {
            return c.getPackageManager().getPackageInfo(c.getPackageName(), 0).versionCode;
        } catch (Exception e) {
            return Integer.MAX_VALUE;
        }
    }

    static String installedVersion(Context c) {
        try {
            return c.getPackageManager().getPackageInfo(c.getPackageName(), 0).versionName;
        } catch (Exception e) {
            return "未知";
        }
    }
}
