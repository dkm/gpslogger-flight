package com.mendhak.gpslogger.loggers.puretrack;

import android.content.Context;
import android.location.Location;

import org.json.JSONArray;
import org.json.JSONObject;

import com.mendhak.gpslogger.common.AppSettings;
import com.mendhak.gpslogger.common.BatteryInfo;
import com.mendhak.gpslogger.common.PreferenceHelper;
import com.mendhak.gpslogger.common.SerializableLocation;
import com.mendhak.gpslogger.common.Session;
import com.mendhak.gpslogger.common.Strings;
import com.mendhak.gpslogger.common.Systems;
import com.mendhak.gpslogger.loggers.FileLogger;
import com.mendhak.gpslogger.senders.puretrack.PureTrackManager;

public class PureTrackLogger implements FileLogger {

    private final String deviceID;
    private final String label;
    private final String rego;
    private final String username;
    private final int type;

    protected static final String name = "PureTrack";

    public PureTrackLogger(String deviceID, String label, String rego, String username, String type, Context context) {
        this.deviceID = deviceID;
        this.label = label;
        this.rego = rego;
        this. username = username;
        this.type = Integer.parseInt(type);
    }

    @Override
    public void write(Location loc) throws Exception {
        annotate(null, loc);
    }

    @Override
    public void annotate(String description, Location loc) throws Exception {
        SerializableLocation sLoc = new SerializableLocation(loc);
        JSONObject data = new JSONObject();

//        {
//            "rego": "ZK-ABC",
//                "label": "asdf",
//                "key": "{YOUR_KEY_GOES_HERE}",
//                "type": 9,
//                "deviceID": "1234",
//                "username": "timbo",
//                "points": [
//            {
//                "ts": 1713563621,
//                    "lat": -41.2334745,
//                    "lng": 174.348365,
//                    "alt": 345.1,
//                    "speed": 25,
//                    "course": 270,
//                    "vspeed": 5.3
//            },
//            {
//                "ts": 1713563624,
//                    "lat": -41.1634343,
//                    "lng": 174.36545,
//                    "alt": 335.1,
//                    "speed": 28,
//                    "course": 240,
//                    "vspeed": 5.1
//            },
//            {
//                "ts": 1713563629,
//                    "lat": -41.194343,
//                    "lng": 174.38545,
//                    "alt": 325.1,
//                    "speed": 29,
//                    "course": 190,
//                    "vspeed": 5.0
//            }
//	]
//        }
        if (!this.rego.isEmpty())
            data.put("rego", this.rego);

        if (!this.label.isEmpty())
            data.put("label", this.label);

        data.put("key", "gpslogger");

        data.put("type", this.type);
        data.put("deviceID", this.deviceID);
        // data.put("username", "dumb-username");

        JSONArray points = new JSONArray();

        JSONObject p1 = new JSONObject();
        p1.put("ts", loc.getTime() / 1000);
        p1.put("lat", loc.getLatitude());
        p1.put("lng", loc.getLongitude());
        p1.put("alt", loc.getAltitude());
        p1.put("speed", loc.getSpeed());
        p1.put("course", loc.getBearing());
        points.put(p1);

        data.put("points", points);
        PureTrackManager manager = new PureTrackManager(PreferenceHelper.getInstance());

        manager.sendByHttp(data);
    }

    @Override
    public String getName() {
        return name;
    }
}
