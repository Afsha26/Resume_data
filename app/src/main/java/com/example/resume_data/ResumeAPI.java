package com.example.resume_data;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;
public interface ResumeAPI {

    @GET("resume")
    Call<Resume> getResume(@Query("name") String name);

}
