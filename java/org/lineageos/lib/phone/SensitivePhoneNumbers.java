/*
 * Copyright (C) 2019-2023 The LineageOS Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.lineageos.lib.phone;

import android.content.Context;
import android.telephony.PhoneNumberUtils;
import android.telephony.SubscriptionInfo;
import android.telephony.SubscriptionManager;
import android.text.TextUtils;
import android.util.Log;
import android.util.Xml;

import org.lineageos.lib.phone.spn.Item;
import org.xmlpull.v1.XmlPullParser;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Loads sensitive helpline numbers from /system/etc/sensitive_pn.xml
 * (provided by vendor/aospa/target/config/sensitive_pn.xml).
 */
public class SensitivePhoneNumbers {
    private static final String TAG = "SensitivePhoneNumbers";
    private static final String SENSITIVE_PN_FILE = "/system/etc/sensitive_pn.xml";

    private static final SensitivePhoneNumbers sInstance = new SensitivePhoneNumbers();

    private final Map<String, ArrayList<Item>> mByMcc = new HashMap<>();
    private final Map<String, Set<String>> mNumbersByMcc = new HashMap<>();
    private boolean mLoaded;

    private SensitivePhoneNumbers() {}

    public static SensitivePhoneNumbers getInstance() {
        return sInstance;
    }

    private synchronized void ensureLoaded() {
        if (mLoaded) {
            return;
        }
        mLoaded = true;
        File file = new File(SENSITIVE_PN_FILE);
        if (!file.exists()) {
            return;
        }
        try (InputStream is = new FileInputStream(file)) {
            XmlPullParser parser = Xml.newPullParser();
            parser.setInput(is, "UTF-8");
            String[] currentMccs = null;
            int eventType = parser.getEventType();
            while (eventType != XmlPullParser.END_DOCUMENT) {
                if (eventType == XmlPullParser.START_TAG) {
                    String tag = parser.getName();
                    if ("sensitivePN".equals(tag)) {
                        String network = parser.getAttributeValue(null, "network");
                        currentMccs = TextUtils.isEmpty(network) ? null : network.split(",");
                    } else if ("item".equals(tag) && currentMccs != null) {
                        String number = parser.nextText();
                        String normalized = normalizeNumber(number);
                        if (!TextUtils.isEmpty(normalized)) {
                            Item item = new Item(number.trim());
                            for (String rawMcc : currentMccs) {
                                String mcc = rawMcc.trim();
                                if (TextUtils.isEmpty(mcc)) {
                                    continue;
                                }
                                mByMcc.computeIfAbsent(mcc, k -> new ArrayList<>()).add(item);
                                mNumbersByMcc.computeIfAbsent(mcc, k -> new HashSet<>())
                                        .add(normalized);
                            }
                        }
                    }
                } else if (eventType == XmlPullParser.END_TAG
                        && "sensitivePN".equals(parser.getName())) {
                    currentMccs = null;
                }
                eventType = parser.next();
            }
        } catch (Exception e) {
            Log.w(TAG, "Failed to parse " + SENSITIVE_PN_FILE, e);
        }
    }

    private static String normalizeNumber(String number) {
        if (TextUtils.isEmpty(number)) {
            return "";
        }
        return PhoneNumberUtils.stripSeparators(number.trim());
    }

    public ArrayList<Item> getSensitivePnInfosForMcc(String mcc) {
        ensureLoaded();
        if (TextUtils.isEmpty(mcc)) {
            return new ArrayList<>();
        }
        ArrayList<Item> list = mByMcc.get(mcc.trim());
        return list != null ? new ArrayList<>(list) : new ArrayList<>();
    }

    public boolean isSensitiveNumber(Context context, String number, int subId) {
        ensureLoaded();
        String normalized = normalizeNumber(number);
        if (TextUtils.isEmpty(normalized) || context == null) {
            return false;
        }
        SubscriptionManager sm = context.getSystemService(SubscriptionManager.class);
        if (sm == null) {
            return false;
        }
        try {
            if (subId != SubscriptionManager.INVALID_SUBSCRIPTION_ID) {
                SubscriptionInfo info = sm.getActiveSubscriptionInfo(subId);
                return matchesInfo(info, normalized);
            }
            List<SubscriptionInfo> infos = sm.getActiveSubscriptionInfoList();
            if (infos != null) {
                for (SubscriptionInfo info : infos) {
                    if (matchesInfo(info, normalized)) {
                        return true;
                    }
                }
            }
        } catch (SecurityException e) {
            Log.w(TAG, "Missing permission reading subscriptions", e);
        }
        return false;
    }

    private boolean matchesInfo(SubscriptionInfo info, String normalized) {
        if (info == null) {
            return false;
        }
        String mcc = info.getMccString();
        if (TextUtils.isEmpty(mcc)) {
            return false;
        }
        Set<String> set = mNumbersByMcc.get(mcc.trim());
        return set != null && set.contains(normalized);
    }
}
