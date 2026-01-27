package com.guru2.memody.network

import com.guru2.memody.model.AlbumDetailDto
import com.guru2.memody.model.ArtistRecommendDto
import com.guru2.memody.model.CommunityDto
import com.guru2.memody.model.LoginRequest
import com.guru2.memody.model.SignupRequest
import com.guru2.memody.model.UserIdResponse
import retrofit2.Response
import retrofit2.http.*
import com.guru2.memody.model.HomeDto
import com.guru2.memody.model.LikeDto
import com.guru2.memody.model.MusicDetailDto
import com.guru2.memody.model.MusicListResponseDto
import com.guru2.memody.model.MyRecordResponseDto
import com.guru2.memody.model.PinnedListDto
import com.guru2.memody.model.RecordDetailDto
import com.guru2.memody.model.RecordPinResponseDto
import okhttp3.MultipartBody
import okhttp3.RequestBody

import com.guru2.memody.model.RecommendRequest
import com.guru2.memody.model.RecommendMusicResponseDto
import com.guru2.memody.model.ArtistResponseDto
import com.guru2.memody.model.PatchRegionRequest

interface ApiService {

    // 로그인
    @Headers("No-Auth: true")
    @POST("/auth/login")
    suspend fun login(@Body request: LoginRequest): Response<String>

    // 회원가입
    @Headers("No-Auth: true")
    @POST("/auth/signup")
    suspend fun signup(@Body request: SignupRequest): Response<UserIdResponse>

    // 이메일 중복 확인 (토큰 불필요)
    @Headers("No-Auth: true")
    @GET("/auth/checkemail")
    suspend fun checkEmail(@Query("email") email: String): Response<Boolean>

    // 닉네임 중복 확인
    @Headers("No-Auth: true")
    @GET("/auth/checkname")
    suspend fun checkNickname(
        @Query("name") name: String
    ): Response<Boolean>

    // 지역 검색
    @GET("/location/search")
    suspend fun searchRegion(@Query("region") region: String?): Response<List<String>>

    // 온보딩 지역 PATCH
    @Headers("No-Auth: true")
    @PATCH("/auth/region")
    suspend fun patchRegion(
        @Query("userId") userId: Long,
        @Body body: PatchRegionRequest
    ): Response<String>

    // 온보딩 아티스트 PATCH
    @PATCH("/auth/artist")
    suspend fun patchArtist(
        @Query("artist") artistCsv: String,
        @Query("userId") userId: Long
    ): Response<String>

    // 온보딩 장르 PATCH
    @PATCH("/auth/genre")
    suspend fun patchGenre(
        @Query("genre") genreCsv: String,
        @Query("userId") userId: Long
    ): Response<String>

    @GET("/home")
    suspend fun getHome(): Response<HomeDto>

    @GET("/music/search")
    suspend fun searchMusic(@Query("search") search: String): Response<List<MusicListResponseDto>>

    // 온보딩-추천곡 (JWT 필요)
    @POST("/music/recommend")
    suspend fun recommendMusic(
        @Body request: RecommendRequest
    ): Response<List<RecommendMusicResponseDto>>

    //  아티스트 검색 (JWT 필요)
    @GET("/music/artist")
    suspend fun searchArtist(
        @Query("search") search: String
    ): Response<List<ArtistResponseDto>>

    // 음악 기록
    @Multipart
    @POST("/music/record")
    suspend fun recordMusic(
        @Part("request") request: RequestBody,
        @Part images: List<MultipartBody.Part>?
    ): Response<RecordPinResponseDto>

    // 지도: 내 핀 보기
    @GET("/map/me")
    suspend fun getMyMap(): Response<List<RecordPinResponseDto>>

    // 지도: 다른 유저 핀 보기
    @GET("/map/other")
    suspend fun getOtherMap(): Response<List<RecordPinResponseDto>>

    // 지도: 핀 상세보기
    @GET("/map/{recordId}")
    suspend fun getMapDetail(@Path("recordId") recordId: Long): Response<RecordDetailDto>

    // 기록 삭제
    @DELETE("/map/{recordId}")
    suspend fun deleteRecord(@Path("recordId") recordId: Long): Response<Unit>

    // 기록 좋아요
    @PATCH("/community/{recordId}/like")
    suspend fun likeRecord(@Path("recordId") recordId: Long): Response<LikeDto>

    // 커뮤니티 보기
    @GET("/community")
    suspend fun getCommunity() : Response<List<CommunityDto>>

    // 음악 좋아요
    @PATCH("/music/{musicId}/like")
    suspend fun likeMusic(@Path("musicId") musicId : Long) : Response<LikeDto>

    // 음악 상세보기
    @GET("/music/{musicId}")
    suspend fun getMusicDetail(@Path("musicId") musicId : Long) : Response<MusicDetailDto>

    // 최근 저장한 곡 보기
    @GET("/music/pin")
    suspend fun getPinnedMusics() : Response<List<PinnedListDto>>

    // 앨범 상세보기
    @GET("/music/album/{albumId}")
    suspend fun getAlbumDetail(@Path("albumId") albumId : Long) : Response<AlbumDetailDto>

    // 오늘의 아티스트 추천곡 보기
    @GET("/music/today/artist")
    suspend fun getArtistToday() : Response<ArtistRecommendDto>

    // 라이브러리: 핀한 음악
    @GET("/library/pin")
    suspend fun getMyPin() : Response<List<MyRecordResponseDto>>

    // 라이브러리: 좋아요한 음악
    @GET("/library/like")
    suspend fun getLikedMusic() : Response<List<MusicListResponseDto>>

}
