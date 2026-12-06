import com.google.gson.annotations.SerializedName

data class YouTubeResponse(
    @SerializedName("items") val items: List<VideoItem>
)

data class VideoItem(
    @SerializedName("id") val id: VideoId,
    @SerializedName("snippet") val snippet: Snippet
)

data class VideoId(
    @SerializedName("videoId") val videoId: String?
)

data class Snippet(
    @SerializedName("title") val title: String,
    @SerializedName("channelTitle") val channelTitle: String,
    @SerializedName("thumbnails") val thumbnails: Thumbnails
)

data class Thumbnails(
    @SerializedName("high") val high: ThumbnailInfo
)

data class ThumbnailInfo(
    @SerializedName("url") val url: String
)