import retrofit2.Call
import retrofit2.http.GET
import retrofit2.http.Query

interface YouTubeApiService {
    @GET("search")
    fun searchVideos(
        @Query("part") part: String = "snippet",
        @Query("q") query: String, // Kata kunci pencarian, misal: "lofi hip hop"
        @Query("type") type: String = "video",
        @Query("maxResults") maxResults: Int = 20, // Ambil 20 video
        @Query("key") apiKey: String // API Key kamu
    ): Call<YouTubeResponse>
}