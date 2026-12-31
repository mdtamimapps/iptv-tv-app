package com.example.myiptvtv

/**
 * Legal, public test streams so the app works out of the box.
 * These are official sample streams published for player testing —
 * replace them with your own playlist (only use playlists you have rights to).
 */
object DemoChannels {
    val channels = listOf(
        Channel(
            name = "Demo: Apple BipBop (HLS test)",
            streamUrl = "https://devstreaming-cdn.apple.com/videos/streaming/examples/bipbop_16x9/bipbop_16x9_variant.m3u8",
            group = "Demo"
        ),
        Channel(
            name = "Demo: Mux Test Stream (HLS)",
            streamUrl = "https://test-streams.mux.dev/x36xhzz/x36xhzz.m3u8",
            group = "Demo"
        ),
        Channel(
            name = "Demo: Tears of Steel (HLS test)",
            streamUrl = "https://demo.unified-streaming.com/k8s/features/stable/video/tears-of-steel/tears-of-steel.ism/.m3u8",
            group = "Demo"
        ),
        Channel(
            name = "Demo: Big Buck Bunny (MP4 test)",
            streamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4",
            group = "Demo"
        )
    )
}

/** In-memory hand-off of the visible channel list to the player screen. */
object ChannelStore {
    var channels: List<Channel> = emptyList()
    var startIndex: Int = 0
}
