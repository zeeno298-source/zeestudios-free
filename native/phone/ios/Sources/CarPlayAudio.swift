import Foundation
import AVFoundation
import MediaPlayer
import CarPlay
import SwiftUI

struct ZeeAudioEntry: Codable, Identifiable {
    var id = UUID()
    var title: String
    var url: String
}

final class ZeeAudioLibrary {
    static let shared = ZeeAudioLibrary()
    private let key = "zeeAuthorizedAudioEntries"
    var entries: [ZeeAudioEntry] {
        get {
            guard let data = UserDefaults.standard.data(forKey: key) else { return [] }
            return (try? JSONDecoder().decode([ZeeAudioEntry].self, from: data)) ?? []
        }
        set {
            if let data = try? JSONEncoder().encode(newValue) {
                UserDefaults.standard.set(data, forKey: key)
            }
        }
    }
    static func validURL(_ value: String) -> URL? {
        guard let url = URL(string: value), url.scheme?.lowercased() == "https",
              let host = url.host, !host.isEmpty, url.user == nil, url.password == nil else { return nil }
        let excluded = ["youtube.com", "youtu.be", "googlevideo.com"]
        guard !excluded.contains(where: { host.lowercased() == $0 || host.lowercased().hasSuffix("." + $0) }) else { return nil }
        return url
    }
}

final class ZeeAudioPlayer {
    static let shared = ZeeAudioPlayer()
    private var player: AVPlayer?
    private var current: ZeeAudioEntry?
    private var commandsInstalled = false
    private func installCommands() {
        guard !commandsInstalled else { return }
        commandsInstalled = true
        let commands = MPRemoteCommandCenter.shared()
        commands.playCommand.addTarget { [weak self] _ in
            DispatchQueue.main.async { self?.player?.play() }
            return .success
        }
        commands.pauseCommand.addTarget { [weak self] _ in
            DispatchQueue.main.async { self?.player?.pause() }
            return .success
        }
    }
    func play(_ entry: ZeeAudioEntry) {
        guard let url = ZeeAudioLibrary.validURL(entry.url) else { return }
        installCommands()
        do {
            try AVAudioSession.sharedInstance().setCategory(.playback, mode: .default)
            try AVAudioSession.sharedInstance().setActive(true)
        } catch { return }
        player?.pause()
        current = entry
        player = AVPlayer(url: url)
        MPNowPlayingInfoCenter.default().nowPlayingInfo = [MPMediaItemPropertyTitle: entry.title, MPMediaItemPropertyArtist: "ZeeStudios"]
        player?.play()
    }
    func stop() {
        player?.pause()
        player = nil
        current = nil
        MPNowPlayingInfoCenter.default().nowPlayingInfo = nil
    }
}

struct ZeeAudioLibraryView: View {
    @State private var title = ""
    @State private var address = ""
    @State private var entries = ZeeAudioLibrary.shared.entries
    @State private var error = ""
    var body: some View {
        List {
            Section("Add an authorised audio stream") {
                TextField("Track or station name", text: $title)
                TextField("Direct HTTPS audio URL", text: $address)
                    .textInputAutocapitalization(.never).autocorrectionDisabled()
                    .keyboardType(.URL)
                Button("Save to CarPlay library") {
                    let name = title.trimmingCharacters(in: .whitespacesAndNewlines)
                    let link = address.trimmingCharacters(in: .whitespacesAndNewlines)
                    guard !name.isEmpty, ZeeAudioLibrary.validURL(link) != nil else {
                        error = "Enter a name and a direct HTTPS audio URL."
                        return
                    }
                    entries.append(ZeeAudioEntry(title: name, url: link))
                    ZeeAudioLibrary.shared.entries = entries
                    title = ""; address = ""; error = ""
                }
                if !error.isEmpty { Text(error).foregroundStyle(.red) }
                Text("Use audio you have permission to play. YouTube links are not direct audio streams.")
                    .font(.footnote)
            }
            Section("Saved audio") {
                ForEach(entries) { entry in
                    Button(entry.title) { ZeeAudioPlayer.shared.play(entry) }
                }.onDelete { offsets in
                    entries.remove(atOffsets: offsets)
                    ZeeAudioLibrary.shared.entries = entries
                }
                Button("Stop audio") { ZeeAudioPlayer.shared.stop() }
            }
        }.navigationTitle("CarPlay audio")
    }
}

final class CarPlaySceneDelegate: UIResponder, CPTemplateApplicationSceneDelegate {
    func templateApplicationScene(_ templateApplicationScene: CPTemplateApplicationScene,
                                  didConnect interfaceController: CPInterfaceController) {
        let entries = ZeeAudioLibrary.shared.entries
        let rows: [CPListItem]
        if entries.isEmpty {
            let empty = CPListItem(text: "No saved audio", detailText: "Add audio in ZeeStudios on your iPhone while parked.")
            empty.isEnabled = false
            rows = [empty]
        } else {
            rows = entries.map { entry in
                let row = CPListItem(text: entry.title, detailText: "ZeeStudios audio")
                row.handler = { _, completion in
                    ZeeAudioPlayer.shared.play(entry)
                    completion()
                }
                return row
            }
        }
        let template = CPListTemplate(title: "ZeeStudios", sections: [CPListSection(items: rows)])
        interfaceController.setRootTemplate(template, animated: false, completion: nil)
    }
    func templateApplicationScene(_ templateApplicationScene: CPTemplateApplicationScene,
                                  didDisconnectInterfaceController interfaceController: CPInterfaceController) {
        // Playback can continue on the iPhone when CarPlay disconnects.
    }
}
