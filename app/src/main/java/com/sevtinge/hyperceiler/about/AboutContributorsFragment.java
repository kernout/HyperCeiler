package com.sevtinge.hyperceiler.about;

import androidx.annotation.NonNull;
import androidx.preference.Preference;
import androidx.preference.PreferenceCategory;

import com.sevtinge.hyperceiler.R;
import com.sevtinge.hyperceiler.dashboard.SettingsPreferenceFragment;

import java.util.ArrayList;

public class AboutContributorsFragment extends SettingsPreferenceFragment implements Preference.OnPreferenceClickListener {

    PreferenceCategory mContributors;
    PreferenceCategory mProcessing;
    PreferenceCategory mLoadFailed;

    @Override
    public int getPreferenceScreenResId() {
        return R.xml.prefs_about_contributor;
    }

    @Override
    public void initPrefs() {
        mContributors = findPreference("prefs_key_about_contributors");
        mProcessing = findPreference("prefs_key_about_contributors_progressing");
        mLoadFailed = findPreference("prefs_key_about_contributors_load_failed");

        if (mProcessing != null) {
            mProcessing.setVisible(false);
        }
        if (mLoadFailed != null) {
            mLoadFailed.setVisible(false);
        }
        if (mContributors != null) {
            mContributors.setVisible(true);
        }
    }

    public static ArrayList<String> getContributors(String owner1, String repo1, String owner2, String repo2) {
        return new ArrayList<>();
    }

    @Override
    public boolean onPreferenceClick(@NonNull Preference preference) {
        return false;
    }
}
