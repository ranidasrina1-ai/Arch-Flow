package io.github.ranidasrina1.archflow.di

import dagger.Lazy
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.github.ranidasrina1.archflow.data.localmedia.LocalMediaIds
import io.github.ranidasrina1.archflow.data.localmedia.LocalSubtitles
import io.github.ranidasrina1.archflow.data.recommendation.FlowNeuroEngine
import io.github.ranidasrina1.archflow.data.video.OfflineSubtitleStore
import io.github.ranidasrina1.archflow.data.video.VideoDownloadManager
import io.github.ranidasrina1.archflow.player.EnhancedPlayerManager
import io.github.ranidasrina1.archflow.player.FeedExclusionsSource
import io.github.ranidasrina1.archflow.player.LocalCaptionSource
import io.github.ranidasrina1.archflow.player.LocalCaptions
import io.github.ranidasrina1.archflow.player.LocalCopySource
import io.github.ranidasrina1.archflow.player.WatchedSuggestions
import io.github.ranidasrina1.archflow.player.WatchedSuggestionsSource
import io.github.ranidasrina1.archflow.player.shorts.ShortsPlayerPool
import io.github.ranidasrina1.archflow.utils.PerformanceDispatcher
import kotlinx.coroutines.CoroutineDispatcher
import javax.inject.Qualifier

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class NetworkIoDispatcher

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class IoDispatcher

/**
 * Transitional providers around the player-path singletons so consumers can inject them instead of
 * reaching for the static accessors. Every provider delegates to the existing singleton, so object
 * identity and first-creation timing are unchanged (see CLAUDE.md, DI rule 10).
 */
@Module
@InstallIn(SingletonComponent::class)
object PlayerManagerModule {
    @Provides
    fun provideEnhancedPlayerManager(
        videoDownloadManager: VideoDownloadManager,
        neuroEngine: Lazy<FlowNeuroEngine>,
        localSubtitles: Lazy<LocalSubtitles>,
        offlineSubtitleStore: Lazy<OfflineSubtitleStore>,
        watchedSuggestions: Lazy<WatchedSuggestions>,
    ): EnhancedPlayerManager =
        EnhancedPlayerManager.getInstance().also {
            it.localCopySource =
                LocalCopySource { videoId ->
                    LocalMediaIds.videoUri(videoId)?.toString() ?: videoDownloadManager.localCopyPath(videoId)
                }
            it.localCaptionSource =
                LocalCaptionSource { videoId, path ->
                    val subtitles = localSubtitles.get()
                    val own =
                        if (LocalMediaIds.isLocal(videoId)) subtitles.beside(path) else offlineSubtitleStore.get().load(videoId)
                    LocalCaptions(own + subtitles.picked(videoId), subtitles.offsetMs(videoId))
                }
            it.feedExclusionsSource = FeedExclusionsSource { neuroEngine.get().feedExclusions() }
            it.watchedSuggestionsSource = WatchedSuggestionsSource { videos -> watchedSuggestions.get().watchedAmong(videos) }
        }

    @Provides
    fun provideShortsPlayerPool(): ShortsPlayerPool = ShortsPlayerPool.getInstance()

    @Provides
    @NetworkIoDispatcher
    fun provideNetworkIoDispatcher(): CoroutineDispatcher = PerformanceDispatcher.networkIO

    @Provides
    @IoDispatcher
    fun provideIoDispatcher(): CoroutineDispatcher = PerformanceDispatcher.diskIO
}
