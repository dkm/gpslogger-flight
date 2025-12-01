/*
 * Copyright (C) 2016 mendhak
 *
 * This file is part of GPSLogger for Android.
 *
 * GPSLogger for Android is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 2 of the License, or
 * (at your option) any later version.
 *
 * GPSLogger for Android is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with GPSLogger for Android.  If not, see <http://www.gnu.org/licenses/>.
 */


package com.mendhak.gpslogger.ui.fragments.settings;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.os.Build;
import android.os.Bundle;
import android.text.InputType;

import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;
import androidx.core.content.ContextCompat;
import androidx.preference.Preference;
import androidx.preference.PreferenceFragmentCompat;

import com.mendhak.gpslogger.R;
import com.mendhak.gpslogger.common.PreferenceHelper;
import com.mendhak.gpslogger.common.PreferenceNames;
import com.mendhak.gpslogger.common.Strings;

import com.mendhak.gpslogger.common.slf4j.Logs;
import com.mendhak.gpslogger.senders.PreferenceValidator;
import com.mendhak.gpslogger.ui.Dialogs;

import android.provider.Settings;

import org.slf4j.Logger;

import java.security.MessageDigest;
import java.util.UUID;

import eltos.simpledialogfragment.SimpleDialog;
import eltos.simpledialogfragment.form.Input;
import eltos.simpledialogfragment.form.SimpleFormDialog;

public class PureTrackFragment extends PreferenceFragmentCompat implements
        SimpleDialog.OnDialogResultListener,
        PreferenceValidator,
        Preference.OnPreferenceClickListener {

    private static final Logger LOG = Logs.of(PureTrackFragment.class);
    private static final PreferenceHelper preferenceHelper = PreferenceHelper.getInstance();

    private String generateDeviceId() {
        String uuid = UUID.randomUUID().toString();
        try {
            Context ctx = requireContext();
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(uuid.getBytes("UTF-8"));
            StringBuilder sb = new StringBuilder();
            for (byte b : digest) sb.append(String.format("%02x", b));
            return sb.toString().substring(0, 8);
        } catch (Exception e) {
            return uuid;
        }
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Preference pt_deviceid = findPreference(PreferenceNames.PURETRACK_DEVICEID);
        String deviceId = PreferenceHelper.getInstance().getPureTrackDeviceID();
        if (deviceId.isEmpty()) {
            deviceId = generateDeviceId();
            PreferenceHelper.getInstance().setPureTrackDeviceID(deviceId);
        }
        pt_deviceid.setSummary(deviceId);
        pt_deviceid.setOnPreferenceClickListener(this);

        Preference pt_username = findPreference(PreferenceNames.PURETRACK_USERNAME);
        pt_username.setSummary(PreferenceHelper.getInstance().getPureTrackUsername());
        pt_username.setOnPreferenceClickListener(this);

        //Preference pt_type = findPreference(PreferenceNames.PURETRACK_TYPE);
        //pt_type.setSummary(PreferenceHelper.getInstance().getPureTrackType());
        //pt_type.setOnPreferenceChangeListener(this);

        Preference pt_label = findPreference(PreferenceNames.PURETRACK_LABEL);
        pt_label.setSummary(PreferenceHelper.getInstance().getPureTrackLabel());
        pt_label.setOnPreferenceClickListener(this);

        Preference pt_rego = findPreference(PreferenceNames.PURETRACK_REGO);
        pt_rego.setSummary(PreferenceHelper.getInstance().getPureTrackRego());
        pt_rego.setOnPreferenceClickListener(this);

        Preference pt_public_url = findPreference(PreferenceNames.PURETRACK_PUBLIC_URL);
        pt_public_url.setSummary(createPublicUrl());
        pt_public_url.setOnPreferenceClickListener(this);
    }

    @Override
    public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
        setPreferencesFromResource(R.xml.puretracksettings, rootKey);
    }

    @Override
    public boolean isValid() {
        return true;
    }

    @Override
    public boolean onPreferenceClick(Preference preference) {
        boolean ret = false;
        if (preference.getKey().equalsIgnoreCase(PreferenceNames.PURETRACK_DEVICEID)) {
            SimpleFormDialog.build()
                    .title("Device ID")
                    .neg(R.string.cancel)
                    .pos(R.string.ok)
                    .fields(
                            Input.plain(PreferenceNames.PURETRACK_DEVICEID)
                                    .text(preferenceHelper.getPureTrackDeviceID())
                                    .inputType(InputType.TYPE_TEXT_FLAG_MULTI_LINE)
                                    .validatePattern("[^\\n]+", " ")
                                    .required()
                    )
                    .show(this, PreferenceNames.PURETRACK_DEVICEID);
        }  else if (preference.getKey().equalsIgnoreCase(PreferenceNames.PURETRACK_PUBLIC_URL)){
            ClipboardManager clipboard = (ClipboardManager) getActivity().getSystemService(Context.CLIPBOARD_SERVICE);
            ClipData clip = ClipData.newPlainText(PreferenceNames.PURETRACK_PUBLIC_URL, createPublicUrl());
            clipboard.setPrimaryClip(clip);
            ret = true;
        } else if (preference.getKey().equalsIgnoreCase(PreferenceNames.PURETRACK_USERNAME)) {
            SimpleFormDialog.build()
                    .title(R.string.puretrack_username_input)
                    .neg(R.string.cancel)
                    .pos(R.string.ok)
                    .fields(
                            Input.plain(PreferenceNames.PURETRACK_USERNAME)
                                    .text(preferenceHelper.getPureTrackUsername())
                                    .inputType(InputType.TYPE_TEXT_FLAG_MULTI_LINE)
                                    .validatePattern("[^\\n]+", " ")
                                    .required()
                    )
                    .show(this, PreferenceNames.PURETRACK_USERNAME);
            ret = true;
        } else if (preference.getKey().equalsIgnoreCase(PreferenceNames.PURETRACK_LABEL)) {
            SimpleFormDialog.build()
                    .title(R.string.puretrack_label_input)
                    .neg(R.string.cancel)
                    .pos(R.string.ok)
                    .fields(
                            Input.plain(PreferenceNames.PURETRACK_LABEL)
                                    .text(preferenceHelper.getPureTrackLabel())
                                    .inputType(InputType.TYPE_TEXT_FLAG_MULTI_LINE)
                                    .validatePattern("[^\\n]+", " ")
                                    .required()
                    )
                    .show(this, PreferenceNames.PURETRACK_LABEL);
            ret = true;
        } else if (preference.getKey().equalsIgnoreCase(PreferenceNames.PURETRACK_REGO)) {
            SimpleFormDialog.build()
                    .title(R.string.puretrack_rego_input)
                    .neg(R.string.cancel)
                    .pos(R.string.ok)
                    .fields(
                            Input.plain(PreferenceNames.PURETRACK_REGO)
                                    .text(preferenceHelper.getPureTrackRego())
                                    .inputType(InputType.TYPE_TEXT_VARIATION_NORMAL)
                    )
                    .show(this, PreferenceNames.PURETRACK_REGO);
            ret = true;
        }
        return ret;
    }

    private String createPublicUrl() {
        // Returns the stable URL that links to the current tracker.
        // The prefix is hardcoded, including the namespace for GPSLogger (21-)
        // Example: https://puretrack.io/?k=21-XXXXXXX
        // With XXXX the device id

        return "https://puretrack.io/?k=21-" + preferenceHelper.getPureTrackDeviceID();
    }

    @RequiresApi(api = Build.VERSION_CODES.M)
    @Override
    public boolean onResult(@NonNull String dialogTag, int which, @NonNull Bundle extras) {
        boolean ret = false;
        if(which != BUTTON_POSITIVE) { return true; }

        if (dialogTag.equalsIgnoreCase(PreferenceNames.PURETRACK_DEVICEID)) {
            String device_id = extras.getString(PreferenceNames.PURETRACK_DEVICEID);
            preferenceHelper.setPureTrackDeviceID(device_id);
            findPreference(PreferenceNames.PURETRACK_DEVICEID).setSummary(device_id);
            ret = true;
        } else if (dialogTag.equalsIgnoreCase(PreferenceNames.PURETRACK_REGO)) {
            String rego = extras.getString(PreferenceNames.PURETRACK_REGO);
            preferenceHelper.setPureTrackRego(rego);
            findPreference(PreferenceNames.PURETRACK_REGO).setSummary(rego);
            ret = true;
        } else if (dialogTag.equalsIgnoreCase(PreferenceNames.PURETRACK_USERNAME)) {
            String username = extras.getString(PreferenceNames.PURETRACK_USERNAME);
            preferenceHelper.setPureTrackUsername(username);
            findPreference(PreferenceNames.PURETRACK_USERNAME).setSummary(username);
            ret = true;
        } else if (dialogTag.equalsIgnoreCase(PreferenceNames.PURETRACK_TYPE)) {
            String type = extras.getString(PreferenceNames.PURETRACK_TYPE);
            preferenceHelper.setPureTrackType(type);
            findPreference(PreferenceNames.PURETRACK_TYPE).setSummary(type);
            ret = true;
        } else if (dialogTag.equalsIgnoreCase(PreferenceNames.PURETRACK_LABEL)) {
            String label = extras.getString(PreferenceNames.PURETRACK_LABEL);
            preferenceHelper.setPureTrackLabel(label);
            findPreference(PreferenceNames.PURETRACK_LABEL).setSummary(label);
            ret = true;
        }
        return ret;
    }
}
