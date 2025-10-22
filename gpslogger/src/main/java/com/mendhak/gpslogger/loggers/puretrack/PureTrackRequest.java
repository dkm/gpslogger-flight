package com.mendhak.gpslogger.loggers.puretrack;

import androidx.core.util.Pair;

import com.mendhak.gpslogger.common.Strings;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class PureTrackRequest implements Serializable {

    private HashMap<String, String> httpHeaders = new HashMap<String, String>();
    private String httpBody;

    public PureTrackRequest(String httpBody){
        this.httpBody = httpBody;
    }

    HashMap<String, String> getHttpHeaders(){
        return this.httpHeaders;
    }

    String getHttpBody(){
        return this.httpBody;
    }
}
