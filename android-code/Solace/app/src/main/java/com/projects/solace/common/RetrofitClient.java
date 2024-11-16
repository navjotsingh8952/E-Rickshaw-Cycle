package com.projects.solace.common;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class RetrofitClient {

    public static Retrofit getRetrofitInstance(String baseUrl) {
        return new Retrofit.Builder()
                .baseUrl(baseUrl)
                .addConverterFactory(GsonConverterFactory.create())
                .build();
    }


    public static IotApiService getIotApiService() {
        return getRetrofitInstance("https://codingprojects.help/").create(IotApiService.class);
    }
}

