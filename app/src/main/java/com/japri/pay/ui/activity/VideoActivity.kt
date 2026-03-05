package com.japri.pay.ui.activity

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import android.widget.ImageView
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.core.view.updatePadding
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.PagerSnapHelper
import androidx.recyclerview.widget.RecyclerView
import com.japri.pay.R

class VideoActivity : AppCompatActivity() {
    private lateinit var recyclerVideo: RecyclerView
    private lateinit var adapter: VideoFeedAdapter
    private lateinit var snapHelper: PagerSnapHelper
    private lateinit var topBar: android.view.View

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_video)

        window.statusBarColor = ContextCompat.getColor(this, android.R.color.white)
        window.navigationBarColor = ContextCompat.getColor(this, android.R.color.white)
        WindowInsetsControllerCompat(window, window.decorView).apply {
            isAppearanceLightStatusBars = false
            isAppearanceLightNavigationBars = true
        }
        topBar = findViewById(R.id.top_bar)
        findViewById<ImageView>(R.id.btn_back).setOnClickListener { finish() }
        recyclerVideo = findViewById(R.id.recycler_video)

        val topBasePadding = topBar.paddingTop
        val listBaseBottom = recyclerVideo.paddingBottom
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { _, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            topBar.updatePadding(top = topBasePadding + bars.top)
            recyclerVideo.updatePadding(bottom = listBaseBottom + bars.bottom)
            insets
        }
        recyclerVideo.clipToPadding = false

        adapter = VideoFeedAdapter(dummyVideoList().toMutableList(), object : VideoFeedAdapter.ActionListener {
            override fun onLike(position: Int) {
                adapter.toggleLike(position)
            }

            override fun onComment(position: Int) {
                val item = adapter.getItem(position) ?: return
                Toast.makeText(
                    this@VideoActivity,
                    "Komentar untuk \"${item.title}\" (dummy)",
                    Toast.LENGTH_SHORT
                ).show()
            }

            override fun onFavorite(position: Int) {
                adapter.toggleFavorite(position)
            }

            override fun onShare(position: Int) {
                val item = adapter.getItem(position) ?: return
                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, "Lihat video ini: ${item.videoUrl}")
                }
                startActivity(Intent.createChooser(sendIntent, "Bagikan video"))
            }

            override fun onAddToCart(position: Int) {
                val item = adapter.getItem(position) ?: return
                Toast.makeText(
                    this@VideoActivity,
                    "\"${item.title}\" masuk keranjang (dummy)",
                    Toast.LENGTH_SHORT
                ).show()
            }

            override fun onBuyNow(position: Int) {
                val item = adapter.getItem(position) ?: return
                Toast.makeText(
                    this@VideoActivity,
                    "Lanjut beli \"${item.title}\" (dummy)",
                    Toast.LENGTH_SHORT
                ).show()
            }
        })

        recyclerVideo.layoutManager = LinearLayoutManager(this, RecyclerView.VERTICAL, false)
        recyclerVideo.adapter = adapter
        snapHelper = PagerSnapHelper()
        snapHelper.attachToRecyclerView(recyclerVideo)

        recyclerVideo.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrollStateChanged(recyclerView: RecyclerView, newState: Int) {
                super.onScrollStateChanged(recyclerView, newState)
                if (newState == RecyclerView.SCROLL_STATE_IDLE) {
                    playCurrentSnap()
                }
            }
        })

        recyclerVideo.post { playCurrentSnap() }
    }

    override fun onPause() {
        super.onPause()
        adapter.pauseCurrentPlayback()
    }

    override fun onResume() {
        super.onResume()
        adapter.resumeCurrentPlayback()
    }

    override fun onDestroy() {
        adapter.releaseAll()
        super.onDestroy()
    }

    private fun playCurrentSnap() {
        val layoutManager = recyclerVideo.layoutManager as? LinearLayoutManager ?: return
        val snapView = snapHelper.findSnapView(layoutManager) ?: return
        val position = layoutManager.getPosition(snapView)
        if (position != RecyclerView.NO_POSITION) {
            adapter.startPlaybackAt(position)
        }
    }

    private fun dummyVideoList(): List<VideoPost> {
        return listOf(
            VideoPost(
                id = "1",
                author = "@japripay",
                title = "Promo Toko Hari Ini",
                description = "Diskon produk toko sampai 30%. Scroll untuk lihat video lain.",
                videoUrl = "https://idn2.dramacuan.com/convert2/ceo_kaya/Insiyur_Modern_di_Desa_Kuno_ep01/index.m3u8",
                likeCount = 12500,
                commentCount = 324
            ),
            VideoPost(
                id = "2",
                author = "@seller.demo",
                title = "Tips Kelola Produk",
                description = "Cara atur stok dan upload produk biar cepat laku.",
                videoUrl = "https://idn2.dramacuan.com/convert2/ceo_kaya/Insiyur_Modern_di_Desa_Kuno_ep02/index.m3u8",
                likeCount = 8900,
                commentCount = 210
            ),
            VideoPost(
                id = "3",
                author = "@japri.store",
                title = "Produk Unggulan Minggu Ini",
                description = "Lihat showcase produk unggulan dengan pengiriman cepat.",
                videoUrl = "https://idn.dramacuan.com/convert2/ceo_kaya/Insiyur_Modern_di_Desa_Kuno_ep01/index.m3u8",
                likeCount = 23100,
                commentCount = 920
            ),
            VideoPost(
                id = "4",
                author = "@japri.news",
                title = "Update Fitur Penjual",
                description = "Sekarang manajemen produk makin mudah, cek detailnya di video ini.",
                videoUrl = "https://idn.dramacuan.com/convert2/ceo_kaya/Insiyur_Modern_di_Desa_Kuno_ep02/index.m3u8",
                likeCount = 15600,
                commentCount = 540
            )
        )
    }
}
