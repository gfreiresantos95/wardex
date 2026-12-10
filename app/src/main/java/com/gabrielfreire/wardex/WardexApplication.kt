package com.gabrielfreire.wardex

import android.app.Application
import coil3.ImageLoader
import coil3.PlatformContext
import coil3.SingletonImageLoader
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class WardexApplication : Application(), SingletonImageLoader.Factory {
    /** Lazy: o Coil só pede o ImageLoader na primeira imagem, depois da injeção do Hilt. */
    @Inject
    lateinit var imageLoader: dagger.Lazy<ImageLoader>

    override fun newImageLoader(context: PlatformContext): ImageLoader = imageLoader.get()
}
