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
package org.lineageos.lib.phone.spn;

public class Item {
    private final String mName;
    private final String mNumber;
    private final String mOrganization;
    private final String mCategories;
    private final String mLanguages;
    private final String mWebsite;

    public Item() {
        this("", "", "", "", "", "");
    }

    public Item(String number) {
        this("", number, "", "", "", "");
    }

    public Item(String name, String number, String organization,
            String categories, String languages, String website) {
        mName = name != null ? name : "";
        mNumber = number != null ? number : "";
        mOrganization = organization != null ? organization : "";
        mCategories = categories != null ? categories : "";
        mLanguages = languages != null ? languages : "";
        mWebsite = website != null ? website : "";
    }

    public String getName() {
        return mName;
    }

    public String getNumber() {
        return mNumber;
    }

    public String getOrganization() {
        return mOrganization;
    }

    public String getCategories() {
        return mCategories;
    }

    public String getLanguages() {
        return mLanguages;
    }

    public String getWebsite() {
        return mWebsite;
    }
}
