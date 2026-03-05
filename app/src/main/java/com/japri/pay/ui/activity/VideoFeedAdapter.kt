package com.japri.pay.ui.activity

import android.net.Uri
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ImageButton
import android.widget.Button
import android.widget.TextView
import android.widget.VideoView
import androidx.recyclerview.widget.RecyclerView
import com.japri.pay.R

data class VideoPost(
    val id: String,
    val author: String,
    val title: String,
    val description: String,
    val videoUrl: String,
    var likeCount: Int,
    var commentCount: Int,
    var isLiked: Boolean = false,
    var isFavorited: Boolean = false
)

class VideoFeedAdapter(
    private val items: MutableList<VideoPost>,
    private val listener: ActionListener
) : RecyclerView.Adapter<VideoFeedAdapter.VideoViewHolder>() {

    interface ActionListener {
        fun onLike(position: Int)
        fun onComment(position: Int)
        fun onFavorite(position: Int)
        fun onShare(position: Int)
        fun onAddToCart(position: Int)
        fun onBuyNow(position: Int)
    }

    private var recyclerView: RecyclerView? = null
    private var currentPlayingPosition: Int = RecyclerView.NO_POSITION

    override fun onAttachedToRecyclerView(recyclerView: RecyclerView) {
        super.onAttachedToRecyclerView(recyclerView)
        this.recyclerView = recyclerView
    }

    override fun onDetachedFromRecyclerView(recyclerView: RecyclerView) {
        releaseAll()
        this.recyclerView = null
        super.onDetachedFromRecyclerView(recyclerView)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VideoViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_video_feed, parent, false)
        return VideoViewHolder(view)
    }

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(holder: VideoViewHolder, position: Int) {
        holder.bind(items[position], actionsOnly = false)
    }

    override fun onBindViewHolder(holder: VideoViewHolder, position: Int, payloads: MutableList<Any>) {
        if (payloads.isNotEmpty() && payloads.contains(PAYLOAD_ACTIONS)) {
            holder.bind(items[position], actionsOnly = true)
        } else {
            onBindViewHolder(holder, position)
        }
    }

    override fun onViewRecycled(holder: VideoViewHolder) {
        holder.release()
        super.onViewRecycled(holder)
    }

    fun getItem(position: Int): VideoPost? = items.getOrNull(position)

    fun startPlaybackAt(position: Int) {
        if (position !in items.indices) return

        val previous = currentPlayingPosition
        currentPlayingPosition = position

        if (previous != RecyclerView.NO_POSITION && previous != position) {
            (recyclerView?.findViewHolderForAdapterPosition(previous) as? VideoViewHolder)?.pause()
        }

        (recyclerView?.findViewHolderForAdapterPosition(position) as? VideoViewHolder)?.play()
    }

    fun pauseCurrentPlayback() {
        if (currentPlayingPosition == RecyclerView.NO_POSITION) return
        (recyclerView?.findViewHolderForAdapterPosition(currentPlayingPosition) as? VideoViewHolder)?.pause()
    }

    fun resumeCurrentPlayback() {
        if (currentPlayingPosition == RecyclerView.NO_POSITION) return
        (recyclerView?.findViewHolderForAdapterPosition(currentPlayingPosition) as? VideoViewHolder)?.play()
    }

    fun releaseAll() {
        val rv = recyclerView ?: return
        for (index in 0 until rv.childCount) {
            val holder = rv.getChildViewHolder(rv.getChildAt(index))
            if (holder is VideoViewHolder) {
                holder.release()
            }
        }
    }

    fun toggleLike(position: Int) {
        val item = items.getOrNull(position) ?: return
        item.isLiked = !item.isLiked
        item.likeCount += if (item.isLiked) 1 else -1
        if (item.likeCount < 0) item.likeCount = 0
        notifyItemChanged(position, PAYLOAD_ACTIONS)
    }

    fun toggleFavorite(position: Int) {
        val item = items.getOrNull(position) ?: return
        item.isFavorited = !item.isFavorited
        notifyItemChanged(position, PAYLOAD_ACTIONS)
    }

    inner class VideoViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val videoView: VideoView = itemView.findViewById(R.id.video_view)
        private val txtAuthor: TextView = itemView.findViewById(R.id.txt_author)
        private val txtTitle: TextView = itemView.findViewById(R.id.txt_title)
        private val txtDescription: TextView = itemView.findViewById(R.id.txt_description)
        private val txtLikeCount: TextView = itemView.findViewById(R.id.txt_like_count)
        private val txtCommentCount: TextView = itemView.findViewById(R.id.txt_comment_count)
        private val btnLike: ImageButton = itemView.findViewById(R.id.btn_like)
        private val btnComment: ImageButton = itemView.findViewById(R.id.btn_comment)
        private val btnFavorite: ImageButton = itemView.findViewById(R.id.btn_favorite)
        private val btnShare: ImageButton = itemView.findViewById(R.id.btn_share)
        private val btnAddCart: Button = itemView.findViewById(R.id.btn_add_cart)
        private val btnBuyNow: Button = itemView.findViewById(R.id.btn_buy_now)

        private var isPrepared = false

        fun bind(item: VideoPost, actionsOnly: Boolean) {
            if (!actionsOnly) {
                txtAuthor.text = item.author
                txtTitle.text = item.title
                txtDescription.text = item.description
                txtLikeCount.text = formatCount(item.likeCount)
                txtCommentCount.text = formatCount(item.commentCount)

                isPrepared = false
                videoView.setVideoURI(Uri.parse(item.videoUrl))
                videoView.setOnPreparedListener { mediaPlayer ->
                    isPrepared = true
                    mediaPlayer.isLooping = true
                    itemView.post {
                        applyCenterFitLayout(mediaPlayer.videoWidth, mediaPlayer.videoHeight)
                    }
                    if (bindingAdapterPosition == currentPlayingPosition) {
                        videoView.start()
                    }
                }
                videoView.setOnCompletionListener {
                    videoView.start()
                }
            }

            txtLikeCount.text = formatCount(item.likeCount)
            txtCommentCount.text = formatCount(item.commentCount)
            btnLike.setImageResource(if (item.isLiked) R.drawable.ic_heart_filled else R.drawable.ic_heart_outline)
            btnFavorite.setImageResource(
                if (item.isFavorited) R.drawable.ic_bookmark_filled else R.drawable.ic_bookmark_outline
            )

            btnLike.setOnClickListener {
                val position = bindingAdapterPosition
                if (position != RecyclerView.NO_POSITION) listener.onLike(position)
            }
            btnComment.setOnClickListener {
                val position = bindingAdapterPosition
                if (position != RecyclerView.NO_POSITION) listener.onComment(position)
            }
            btnFavorite.setOnClickListener {
                val position = bindingAdapterPosition
                if (position != RecyclerView.NO_POSITION) listener.onFavorite(position)
            }
            btnShare.setOnClickListener {
                val position = bindingAdapterPosition
                if (position != RecyclerView.NO_POSITION) listener.onShare(position)
            }
            btnAddCart.setOnClickListener {
                val position = bindingAdapterPosition
                if (position != RecyclerView.NO_POSITION) listener.onAddToCart(position)
            }
            btnBuyNow.setOnClickListener {
                val position = bindingAdapterPosition
                if (position != RecyclerView.NO_POSITION) listener.onBuyNow(position)
            }
            videoView.setOnClickListener {
                if (videoView.isPlaying) {
                    videoView.pause()
                } else if (isPrepared) {
                    videoView.start()
                }
            }
        }

        fun play() {
            if (isPrepared) {
                videoView.start()
            }
        }

        fun pause() {
            if (videoView.isPlaying) {
                videoView.pause()
            }
        }

        fun release() {
            pause()
            videoView.stopPlayback()
            isPrepared = false
        }

        private fun applyCenterFitLayout(videoWidth: Int, videoHeight: Int) {
            if (videoWidth <= 0 || videoHeight <= 0) return

            val containerWidth = itemView.width.takeIf { it > 0 } ?: return
            val containerHeight = itemView.height.takeIf { it > 0 } ?: return

            val videoRatio = videoWidth.toFloat() / videoHeight.toFloat()
            val containerRatio = containerWidth.toFloat() / containerHeight.toFloat()

            val targetWidth: Int
            val targetHeight: Int

            if (videoRatio > containerRatio) {
                targetWidth = containerWidth
                targetHeight = (containerWidth / videoRatio).toInt()
            } else {
                targetHeight = containerHeight
                targetWidth = (containerHeight * videoRatio).toInt()
            }

            val params = (videoView.layoutParams as? FrameLayout.LayoutParams)
                ?: FrameLayout.LayoutParams(targetWidth, targetHeight)
            params.width = targetWidth
            params.height = targetHeight
            params.gravity = Gravity.CENTER
            videoView.layoutParams = params
        }

        private fun formatCount(value: Int): String {
            return when {
                value >= 1_000_000 -> String.format("%.1fM", value / 1_000_000f)
                value >= 1_000 -> String.format("%.1fK", value / 1_000f)
                else -> value.toString()
            }
        }
    }

    companion object {
        private const val PAYLOAD_ACTIONS = "payload_actions"
    }
}
