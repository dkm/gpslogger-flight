package com.mendhak.gpslogger.senders.puretrack;

import com.mendhak.gpslogger.common.PreferenceHelper;
import com.mendhak.gpslogger.common.SerializableLocation;
import com.mendhak.gpslogger.common.Strings;
import com.mendhak.gpslogger.common.Systems;
import com.mendhak.gpslogger.common.slf4j.Logs;
import com.mendhak.gpslogger.loggers.customurl.CustomUrlRequest;
import com.mendhak.gpslogger.loggers.puretrack.PureTrackRequest;
import com.mendhak.gpslogger.loggers.puretrack.PureTrackWorker;
import com.mendhak.gpslogger.senders.FileSender;

import org.json.JSONObject;
import org.slf4j.Logger;
import java.io.File;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class PureTrackManager  extends FileSender {
    private final PreferenceHelper preferenceHelper;
    private static final Logger LOG = Logs.of(PureTrackManager.class);

    public PureTrackManager(PreferenceHelper preferenceHelper){
        this.preferenceHelper = preferenceHelper;
    }

    public void sendByHttp(JSONObject data){
        HashMap<String, Object> dataMap = new HashMap<String, Object>() {{
            put("urlRequests", data.toString());
            put("callbackType", "puretrack");
        }};
        String tag = String.valueOf(Objects.hashCode(data));

        Systems.startWorkManagerRequest(PureTrackWorker.class, dataMap, tag);
    }

    @Override
    public void uploadFile(List<File> files) {

    }

    @Override
    public boolean isAvailable() {
        return !Strings.isNullOrEmpty(preferenceHelper.getPureTrackDeviceID());
    }

    @Override
    public boolean hasUserAllowedAutoSending() {
        return false;
    }

    @Override
    public String getName() {
        return SenderNames.PURETRACK;
    }

    @Override
    public boolean accept(File file, String s) {
        return false;
    }
}
