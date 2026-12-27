import SwiftUI
import WebKit
import SafariServices

// Official embedded YouTube player. Phone only, not a CarPlay web view.
struct YouTubePlayer: UIViewRepresentable {
    let videoID: String
    func makeUIView(context: Context) -> WKWebView {
        let configuration = WKWebViewConfiguration()
        configuration.allowsInlineMediaPlayback = true
        let view = WKWebView(frame: .zero, configuration: configuration)
        view.isOpaque = false
        view.backgroundColor = UIColor(red: 11/255, green: 17/255, blue: 30/255, alpha: 1)
        guard videoID.range(of: "^[A-Za-z0-9_-]{11}$", options: .regularExpression) != nil,
              let bundleID = Bundle.main.bundleIdentifier?.lowercased(),
              let base = URL(string: "https://" + bundleID) else { return view }
        let html = """
        <!doctype html><html><head><meta name="viewport" content="width=device-width,initial-scale=1"></head>
        <body style="margin:0;background:#0b111e;display:grid;place-items:center;min-height:90vh">
        <iframe style="width:100%;height:auto;min-height:200px;aspect-ratio:16/9;border:0"
        src="https://www.youtube.com/embed/\(videoID)"
        allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share" allowfullscreen></iframe>
        </body></html>
        """
        view.loadHTMLString(html, baseURL: base)
        return view
    }
    func updateUIView(_ uiView: WKWebView, context: Context) {}
    static func dismantleUIView(_ uiView: WKWebView, coordinator: ()) {
        uiView.stopLoading()
        uiView.loadHTMLString("", baseURL: nil)
    }
}

struct YouTubeScreen: View {
    let id: String
    var body: some View {
        VStack {
            Text("ZeeStudios / YouTube").font(.headline).foregroundStyle(.cyan)
            YouTubePlayer(videoID: id)
            Text("Playback provided by YouTube. Availability varies by video.")
                .font(.footnote).foregroundStyle(.secondary)
        }
        .navigationTitle("Video player")
        .background(Color(red: 11/255, green: 17/255, blue: 30/255).ignoresSafeArea())
    }
}

struct SafariBrowser: UIViewControllerRepresentable {
    let url: URL
    func makeUIViewController(context: Context) -> SFSafariViewController {
        SFSafariViewController(url: url)
    }
    func updateUIViewController(_ uiViewController: SFSafariViewController, context: Context) {}
}

struct BrowserLauncher: View {
    @State private var address = "https://www.google.com"
    @State private var destination: URL?
    @State private var error = ""
    var body: some View {
        Form {
            TextField("https://website.com", text: $address)
                .textInputAutocapitalization(.never).autocorrectionDisabled()
                .keyboardType(.URL)
            Button("Open website") {
                guard let url = URL(string: address.trimmingCharacters(in: .whitespacesAndNewlines)),
                      url.scheme?.lowercased() == "https", url.host != nil,
                      url.user == nil, url.password == nil else {
                    error = "Enter a valid HTTPS address."; return
                }
                error = ""; destination = url
            }
            if !error.isEmpty { Text(error).foregroundStyle(.red) }
        }
        .navigationTitle("ZeeStudios Browser")
        .sheet(isPresented: Binding(get: { destination != nil }, set: { if !$0 { destination = nil } })) {
            if let destination = destination { SafariBrowser(url: destination).ignoresSafeArea() }
        }
    }
}
