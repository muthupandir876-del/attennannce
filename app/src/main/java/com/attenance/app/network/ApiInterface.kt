package com.attenance.app.network

import io.reactivex.Observable
import okhttp3.ResponseBody
import retrofit2.http.GET

interface ApiInterface {
    @GET("api/users/get")
    fun getUserProfile(): Observable<ResponseBody>
}