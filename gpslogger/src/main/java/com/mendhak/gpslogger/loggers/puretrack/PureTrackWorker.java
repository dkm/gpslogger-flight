package com.mendhak.gpslogger.loggers.puretrack;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.work.Data;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.mendhak.gpslogger.common.AppSettings;
import com.mendhak.gpslogger.common.PreferenceHelper;
import com.mendhak.gpslogger.common.Strings;
import com.mendhak.gpslogger.common.Systems;
import com.mendhak.gpslogger.common.events.UploadEvents;
import com.mendhak.gpslogger.common.network.Networks;
import com.mendhak.gpslogger.common.slf4j.Logs;
import com.mendhak.gpslogger.senders.customurl.CustomUrlManager;
import com.mendhak.gpslogger.senders.opengts.OpenGTSManager;

import org.slf4j.Logger;

import java.io.File;
import java.util.List;
import java.util.Map;

import javax.net.ssl.X509TrustManager;

import de.greenrobot.event.EventBus;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import okhttp3.MediaType;

public class PureTrackWorker extends Worker {

    private static final Logger LOG = Logs.of(PureTrackWorker.class);

    private static String logURL = "https://puretrack.io/api/insert";

    public PureTrackWorker(@NonNull Context context, @NonNull WorkerParameters workerParams) {
        super(context, workerParams);
    }

    private static final MediaType JSON = MediaType.parse("application/json; charset=utf-8");

    @NonNull
    @Override
    public Result doWork() {
        LOG.debug("PureTrack doWork");
        UploadEvents.BaseUploadEvent callbackEvent = getCallbackEvent();
        Data data = getInputData();
        String jsonString = data.getString("urlRequests");

        PureTrackRequest[] urlRequests = getPureTrackRequests(data);
        if (jsonString == null || jsonString.isEmpty()) {
        // if(urlRequests == null || urlRequests.length == 0){
            EventBus.getDefault().post(callbackEvent.failed("Nothing to process", new Throwable("Nothing to process")));
            return Result.failure();
        }

        boolean success = true;
        String responseError = null;
        String responseThrowableMessage = null;

        // for (PureTrackRequest urlRequest : urlRequests) {
            try{
                LOG.info("HTTP Request - " + logURL);

                OkHttpClient.Builder okBuilder = new OkHttpClient.Builder();
                okBuilder.sslSocketFactory(Networks.getSocketFactory(AppSettings.getInstance()),
                        (X509TrustManager) Networks.getTrustManager(AppSettings.getInstance()));
                Request.Builder requestBuilder = new Request.Builder().url(logURL);

//                for (Map.Entry<String, String> header : urlRequest.getHttpHeaders().entrySet()) {
//                    requestBuilder.addHeader(header.getKey(), header.getValue());
//                }

                RequestBody body = RequestBody.create(JSON, jsonString);
                requestBuilder = requestBuilder.post(body);
                LOG.debug("Sending JSON: " + jsonString);
                Request request = requestBuilder.build();
                Response response = okBuilder.build().newCall(request).execute();
                if (response.isSuccessful()) {
                    LOG.debug("HTTP request complete with successful response code " + response);
                    LOG.debug("Response body:" + response.body().string());
                } else {
                    LOG.error("HTTP request complete with unexpected response code " + response);
                    responseError = "Unexpected code " + response;
                    responseThrowableMessage = response.body().string();
                    success = false;
                }

                response.body().close();

//                if (!success) {
//                    break;
//                }
            }
            catch (Exception e) {
                LOG.error("Exception during PureTrack processing " + e);
                responseError = "Exception " + e;
                responseThrowableMessage = e.getMessage();
                success = false;
               // break;
            }
        //}

        if(success) {
            // Notify internal listeners
            EventBus.getDefault().post(callbackEvent.succeeded());

            String gpxFilePath = getInputData().getString("gpxFilePath");
            String csvFilePath = getInputData().getString("csvFilePath");
            // Notify external listeners
            if(!Strings.isNullOrEmpty(gpxFilePath) || !Strings.isNullOrEmpty(csvFilePath)){
                String[] filePaths = new String[]{ Strings.isNullOrEmpty(gpxFilePath) ? csvFilePath : gpxFilePath };
                Systems.sendFileUploadedBroadcast(getApplicationContext(), filePaths, getInputData().getString("callbackType"));
            }

            return Result.success();
        }
        else {
            if(getRunAttemptCount() < getRetryLimit()){
                LOG.warn(String.format("PureTrack - attempt %d of %d failed, will retry", getRunAttemptCount(), getRetryLimit()));
                return Result.retry();
            }

            EventBus.getDefault()
                    .post(callbackEvent.failed("Unexpected code " + responseError, new Throwable(responseThrowableMessage)));
            return Result.failure();
        }
    }

    private PureTrackRequest[] getPureTrackRequests(Data inputData) {
        PureTrackRequest[] urlRequests = null;
        String[] serializedRequests = inputData.getStringArray("urlRequests");

        if(serializedRequests != null && serializedRequests.length > 0) {
            urlRequests = new PureTrackRequest[serializedRequests.length];
            for (int i = 0; i < serializedRequests.length; i++) {
                urlRequests[i] = Strings.deserializeFromJson(serializedRequests[i], PureTrackRequest.class);
            }
        }
        return urlRequests;
    }

   @NonNull
    private UploadEvents.BaseUploadEvent getCallbackEvent() {
        String callbackType = getInputData().getString("callbackType");
        UploadEvents.BaseUploadEvent callbackEvent = new UploadEvents.CustomUrl();
        return callbackEvent;
    }

    protected int getRetryLimit() {
        return 3;
    }
}
