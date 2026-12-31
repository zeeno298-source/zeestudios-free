import SwiftUI
import AVKit
import AVFoundation
import CarPlay
import MediaPlayer

struct VehicleVideo: Codable, Identifiable {
    var id = UUID()
    var title: String
    var address: String
    static func valid(_ address: String) -> Bool {
        guard let url = URL(string: address), url.scheme?.lowercased() == "https",
              let host = url.host?.lowercased(), url.user == nil, url.password == nil
        else { return false }
        return !["youtube.com", "youtu.be", "googlevideo.com"].contains {
            host == $0 || host.hasSuffix("." + $0)
        }
    }
    static func all() -> [VehicleVideo] {
        guard let data = UserDefaults.standard.data(forKey: "vehicleVideos") else { return [] }
        return (try? JSONDecoder().decode([VehicleVideo].self, from: data)) ?? []
    }
    static func save(_ videos: [VehicleVideo]) {
        if let data = try? JSONEncoder().encode(videos) {
            UserDefaults.standard.set(data, forKey: "vehicleVideos")
        }
    }
}

struct VehicleLibraryView: View {
    @State private var videos = VehicleVideo.all()
    @State private var title = ""
    @State private var address = ""
    @State private var error = ""
    @State private var selected: VehicleVideo?
    @State private var player: AVPlayer?
    var body: some View {
        List {
            Section("Add an authorised direct video or HLS stream") {
                TextField("Video title", text: $title)
                TextField("https://…/live.m3u8", text: $address)
                    .textInputAutocapitalization(.never).autocorrectionDisabled()
                    .keyboardType(.URL)
                Button("Save to vehicle library") {
                    let url = address.trimmingCharacters(in: .whitespacesAndNewlines)
                    guard !title.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty,
                          VehicleVideo.valid(url) else {
                        error = "Enter a title and a direct HTTPS video URL."; return
                    }
                    videos.append(VehicleVideo(title: title, address: url))
                    VehicleVideo.save(videos)
                    title = ""; address = ""; error = ""
                }
                if !error.isEmpty { Text(error).foregroundStyle(.red) }
            }
            Section("Saved videos") {
                ForEach(videos) { video in
                    Button(video.title) {
                        guard let url = URL(string: video.address) else { return }
                        selected = video; player = AVPlayer(url: url); player?.play()
                    }
                }.onDelete { offsets in
                    videos.remove(atOffsets: offsets); VehicleVideo.save(videos)
                }
            }
        }
        .navigationTitle("Vehicle library")
        .sheet(item: $selected, onDismiss: { player?.pause(); player = nil }) { _ in
            if let player = player { VideoPlayer(player: player) }
        }
    }
}

@MainActor final class VehiclePlayback {
    static let shared = VehiclePlayback()
    private var player: AVPlayer?
    private var commandsConfigured = false
    func play(_ video: VehicleVideo) {
        guard VehicleVideo.valid(video.address), let url = URL(string: video.address) else { return }
        player?.pause()
        try? AVAudioSession.sharedInstance().setCategory(.playback, mode: .moviePlayback)
        try? AVAudioSession.sharedInstance().setActive(true)
        player = AVPlayer(url: url)
        MPNowPlayingInfoCenter.default().nowPlayingInfo = [
            MPMediaItemPropertyTitle: video.title,
            MPMediaItemPropertyArtist: "ZeeStudios",
            MPNowPlayingInfoPropertyPlaybackRate: 1.0
        ]
        if !commandsConfigured {
            commandsConfigured = true
            let commands = MPRemoteCommandCenter.shared()
            commands.playCommand.addTarget { [weak self] _ in
                Task { @MainActor in self?.player?.play() }; return .success
            }
            commands.pauseCommand.addTarget { [weak self] _ in
                Task { @MainActor in self?.player?.pause() }; return .success
            }
        }
        player?.play()
    }
    func stop() {
        player?.pause(); player = nil
        MPNowPlayingInfoCenter.default().nowPlayingInfo = nil
    }
}

@MainActor final class CarPlaySceneDelegate: UIResponder, CPTemplateApplicationSceneDelegate {
    func templateApplicationScene(_ templateApplicationScene: CPTemplateApplicationScene,
                                  didConnect interfaceController: CPInterfaceController) {
        let videos = VehicleVideo.all().filter { VehicleVideo.valid($0.address) }
        let items: [CPListItem] = videos.map { video in
            let item = CPListItem(text: video.title, detailText: "ZeeStudios video")
            if #available(iOS 26.4, *) {
                item.playbackConfiguration = CPPlaybackConfiguration(
                    preferredPresentation: .video, playbackAction: .play,
                    elapsedTime: .zero, duration: .indefinite)
            }
            item.handler = { _, completion in
                VehiclePlayback.shared.play(video)
                completion()
            }
            return item
        }
        let sectionItems = items.isEmpty
            ? [CPListItem(text: "Add videos on your iPhone", detailText: "ZeeStudios → CarPlay video library")]
            : items
        let root = CPListTemplate(title: "ZeeStudios", sections: [CPListSection(items: sectionItems)])
        interfaceController.setRootTemplate(root, animated: false, completion: nil)
    }
    func templateApplicationScene(_ templateApplicationScene: CPTemplateApplicationScene,
                                  didDisconnect interfaceController: CPInterfaceController) {
        VehiclePlayback.shared.stop()
    }
}
