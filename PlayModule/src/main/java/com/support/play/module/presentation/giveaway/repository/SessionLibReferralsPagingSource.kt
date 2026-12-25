package com.support.play.module.presentation.giveaway.repository


import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.support.play.module.foundation.network.SessionLibApiEndpoints
import com.support.play.module.presentation.giveaway.model.SessionLibReferralsPage
import com.support.play.module.presentation.giveaway.model.SessionLibReferralUser
import retrofit2.HttpException
import java.io.IOException
import kotlin.math.max

internal class SessionLibReferralsPagingSource(
    private val repo: SessionLibGiveAwayApiService,
    private val requestParam: MutableMap<String, Any>,
    val otherInfo: (pageInfo: SessionLibReferralsPage.ReferralLibMyReferralPageDetails?) -> Unit
) : PagingSource<Int, SessionLibReferralUser>() {

    private val pageIndex: Int get() = 0
    private val offset: Int get() = 20
    override val jumpingSupported: Boolean
        get() = false

    override suspend fun load(
        params: LoadParams<Int>,
    ): LoadResult<Int, SessionLibReferralUser> {

        // We fetch as many articles as hinted to by params.loadSize
        val pageIndex = params.key ?: pageIndex
        val range = pageIndex.until(pageIndex + params.loadSize)

        try {
            requestParam["skip"] = pageIndex
            val response = repo.getMyReferralsPageDetails(requestParam)
            return if (response.isSuccessful) {
                if (response.body()?.code == SessionLibApiEndpoints.RESPONSE_OK && response.body()?.data != null) {

                    otherInfo(response.body()?.data?.getMyReferralPageDetails())

                    val list = response.body()?.data?.users
                    val newCount = list?.size ?: 0
                    val itemsBefore = pageIndex * offset

                    val prevKey = when (pageIndex) {
                        pageIndex -> null
                        else -> when (val prevKey =
                            ensureValidKey(key = range.first - params.loadSize)) {
                            // We're at the start, there's nothing more to load
                            pageIndex -> null
                            else -> prevKey
                        }
                    }
                    val nextKey = if (ensureValidNextKey(newCount))
                        range.last + 1
                    else null

                    LoadResult.Page(
                        data = list ?: mutableListOf(),
                        prevKey = prevKey,
                        nextKey = nextKey,
                        itemsBefore = itemsBefore,
                    )
                } else {
                    if (pageIndex == 0) {
                        LoadResult.Error(Exception("Currently no users are standing on leaderboard."))
                    } else {
                        LoadResult.Error(Exception("No users available"))
                    }
                }
            } else {
                LoadResult.Error(Exception("Failed to update leaderboard.We are refreshing our records."))
            }

        } catch (e: IOException) {
            // IOException for network failures.
            return LoadResult.Error(e)
        } catch (e: HttpException) {
            // HttpException for any non-2xx HTTP status codes.
            return LoadResult.Error(e)
        }
    }


    // The refresh key is used for the initial load of the next PagingSource, after invalidation
    override fun getRefreshKey(state: PagingState<Int, SessionLibReferralUser>): Int? {
        // In our case we grab the item closest to the anchor position
        // then return its id - (state.config.pageSize / 2) as a buffer
        val anchorPosition = state.anchorPosition ?: return null
        val article = state.closestItemToPosition(anchorPosition) ?: return null
        return ensureValidKey(key = anchorPosition - (state.config.pageSize / 2))
    }

    /**
     * Makes sure the paging key is never less than [STARTING_KEY]
     */
    private fun ensureValidKey(key: Int) = max(pageIndex, key)

    /**
     * Makes sure the next key is never more than [Data Count]
     */
    private fun ensureValidNextKey(count: Int) = count >= offset


}