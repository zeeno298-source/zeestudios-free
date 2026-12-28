import SwiftUI
import AVKit
import UIKit

func youtubeID(_ input: String) -> String? {
    guard let u = URLComponents(string: input.trimmingCharacters(in: .whitespacesAndNewlines)),
          u.scheme == "https", u.user == nil, let host = u.host?.lowercased() else { return nil }
    let parts = u.path.split(separator: "/").map(String.init)
    var id: String?
    if host == "youtu.be" { id = parts.first }
    else if ["youtube.com", "www.youtube.com", "m.youtube.com", "music.youtube.com"].contains(host) {
        if u.path == "/watch" { id = u.queryItems?.first(where: { $0.name == "v" })?.value }
        else if parts.count >= 2 && ["shorts", "embed", "live"].contains(parts[0]) { id = parts[1] }
    }
    guard let value = id, value.range(of: "^[A-Za-z0-9_-]{11}$", options: .regularExpression) != nil else { return nil }
    return value
}

@main struct ZeeStudiosApp: App {
    var body: some Scene { WindowGroup { LibraryView() } }
}

struct LibraryView: View {
    @AppStorage("videoIDs") private var stored = "[]"
    @State private var input = ""
    @State private var message = ""
    @Environment(\.openURL) private var openURL
    private var ids: [String] {
        (try? JSONDecoder().decode([String].self, from: Data(stored.utf8))) ?? []
    }
    private func save(_ values: [String]) {
        if let data = try? JSONEncoder().encode(values) { stored = String(decoding: data, as: UTF8.self) }
    }
    var body: some View {
        NavigationStack {
            List {
                Section {
                    if let url = Bundle.main.url(forResource: "tower-bridge", withExtension: "webp", subdirectory: "arcade/assets"), let cover = UIImage(contentsOfFile: url.path) {
                        Image(uiImage: cover).resizable().scaledToFill().frame(height: 170).clipped().accessibilityLabel("London after dark")
                    }
                    Text("ZeeStudios").font(.largeTitle.bold()).foregroundStyle(.cyan)
                    Text("Your saved videos for parked downtime.")
                }
                Section("Add a YouTube link") {
                    TextField("https://youtube.com/watch?v=…", text: $input)
                        .textInputAutocapitalization(.never).autocorrectionDisabled()
                    Button("Save video") {
                        guard let id = youtubeID(input) else { message = "Enter a valid HTTPS YouTube link."; return }
                        save([id] + ids.filter { $0 != id }); input = ""; message = ""
                    }
                    if !message.isEmpty { Text(message).foregroundStyle(.red) }
                }
                Section("Zee Arcade") {
                    NavigationLink("Play three free games") { ArcadeView() }
                }
                Section("Live video") {
                    NavigationLink("Open authorised stream player") { StreamView() }
                }
                Section("Music and web") {
                    NavigationLink("CarPlay audio library") { ZeeAudioLibraryView() }
                    Link("YouTube Music", destination: URL(string: "https://music.youtube.com")!)
                    NavigationLink("ZeeStudios Browser") { BrowserLauncher() }
                }
                Section("Library") {
                    ForEach(ids, id: \.self) { id in
                        NavigationLink("Play YouTube · " + id) { YouTubeScreen(id: id) }
                    }.onDelete { offsets in
                        var updated = ids; updated.remove(atOffsets: offsets); save(updated)
                    }
                }
                Section("Privacy") {
                    NavigationLink("Privacy information") {
                        List {
                            Text("Saved video IDs are stored on this device. Remove links from your library at any time.")
                            Text("YouTube, websites and stream providers receive network information when you connect. Their privacy policies apply.")
                            Link("Google privacy policy", destination: URL(string: "https://policies.google.com/privacy")!)
                            Text("This build has no ZeeStudios account or payment collection.")
                        }.navigationTitle("Privacy")
                    }
                }
                Section("Vehicle support") {
                    Text("CarPlay audio requires Apple approval and a signed build. Video and games remain on the phone in this test.")
                }
            }.navigationTitle("ZeeStudios")
            .toolbar { EditButton() }
        }
    }
}

struct StreamView: View {
    @State private var address = ""
    @State private var error = ""
    @State private var player: AVPlayer?
    @Environment(\.scenePhase) private var phase
    var body: some View {
        VStack(spacing: 16) {
            if let player = player {
                VideoPlayer(player: player)
            } else {
                Text("Enter an authorised HTTPS video or HLS stream URL.")
                Spacer()
            }
            TextField("https://…/live.m3u8", text: $address)
                .textInputAutocapitalization(.never)
                .autocorrectionDisabled()
                .textFieldStyle(.roundedBorder)
            Button("Play stream") { play() }
            if !error.isEmpty { Text(error).foregroundStyle(.red) }
        }
        .padding()
        .navigationTitle("Live video")
        .onDisappear { player?.pause(); player = nil }
        .onChange(of: phase) { value in
            if value != .active { player?.pause() }
        }
    }
    private func play() {
        let value = address.trimmingCharacters(in: .whitespacesAndNewlines)
        guard let url = URL(string: value), url.scheme?.lowercased() == "https",
              let host = url.host?.lowercased(), url.user == nil, url.password == nil,
              !["youtube.com", "youtu.be", "googlevideo.com"].contains(where: { host == $0 || host.hasSuffix("." + $0) })
        else { error = "Use a direct authorised HTTPS video or HLS URL."; return }
        player?.pause()
        let next = AVPlayer(url: url)
        player = next; error = ""; next.play()
    }
}
