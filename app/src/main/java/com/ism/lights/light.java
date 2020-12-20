package com.ism.lights;

import android.widget.Toast;

import androidx.annotation.Nullable;

import org.apache.http.client.HttpClient;
import org.apache.http.client.entity.UrlEncodedFormEntity;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.impl.client.BasicResponseHandler;
import org.apache.http.impl.client.DefaultHttpClient;
import org.apache.http.message.BasicNameValuePair;

import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import java.util.List;

public class light {
    public String name;
    public boolean isOn;
    public int brightness, mode, R, G, B;
    public int id, type;

    public light(int id, String name, int type) {
        this.id = id;
        this.name = name;
        this.type = type;
    }

    public void setMode(int md, int br) {
        brightness = br;
        mode = md;
        if (brightness == 0 || mode == 0) State(false);
        else State(true);
    }

    public void setRGB(int r, int g, int b, int br) {
        brightness = br;
        R = r;
        G = g;
        B = b;
        mode = 47;
        if (brightness == 0 || (R == 0 && G == 0 && B == 0)) State(false);
        else State(true);
    }

    public boolean State(@Nullable Boolean state) {
        if (state == null)
            return isOn;

        isOn = state;
        if (isOn) {
            if (mode == 47) {
                sendPost(id, brightness, R, G, B, null);
            } else {
                sendPost(id, brightness, R, G, B, mode);
            }
        } else {
            //send br = 0 md = 0, dont change anything
            sendPost(id, 1, 0, 0, 0, 0);
        }
        return true;
    }

    public int getId() {
        return id;
    }

    private void sendPost(final int spot, final int br, final int r, final int g, final int b, @Nullable final Integer md) {
        new Thread(new Runnable() {
            public void run() {
                HttpClient httpclient = new DefaultHttpClient();
                HttpPost http;
                if (MainActivity.url.equals("")) {
                    return;
                } else http = new HttpPost("http://" + MainActivity.url + "/lights");
                List nameValuePairs;

                if (md == null) {
                    nameValuePairs = new ArrayList(5);
                    nameValuePairs.add(new BasicNameValuePair("r", Integer.toString(r)));
                    nameValuePairs.add(new BasicNameValuePair("g", Integer.toString(g)));
                    nameValuePairs.add(new BasicNameValuePair("b", Integer.toString(b)));
                } else {
                    nameValuePairs = new ArrayList(3);
                    nameValuePairs.add(new BasicNameValuePair("md", Integer.toString(md)));
                }
                nameValuePairs.add(new BasicNameValuePair("spot", Integer.toString(spot)));
                nameValuePairs.add(new BasicNameValuePair("br", Integer.toString(br)));
                try {
                    http.setEntity(new UrlEncodedFormEntity(nameValuePairs));
                } catch (UnsupportedEncodingException e) {
                    e.printStackTrace();
                }
                try {
                    String response = (String) httpclient.execute(http, new BasicResponseHandler());
                } catch (IOException e) {
                    e.printStackTrace();
                }

            }
        }).start();
    }
}