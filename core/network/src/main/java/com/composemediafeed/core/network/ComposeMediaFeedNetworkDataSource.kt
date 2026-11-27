package com.composemediafeed.core.network

import com.composemediafeed.core.network.model.NetworkArticle
import com.composemediafeed.core.network.model.NetworkReel
import com.composemediafeed.core.network.model.NetworkResult

interface ComposeMediaFeedNetworkDataSource {
    suspend fun getFeedArticles(): NetworkResult<List<NetworkArticle>>
    suspend fun getReels(): NetworkResult<List<NetworkReel>>
    suspend fun getArticleById(id: String): NetworkResult<NetworkArticle>
}
