import SwiftUI
import WebKit
import UIKit
struct ArcadeView: View {
 @Environment(\.scenePhase) private var phase
 var body: some View {
  ArcadeWeb(active: phase == .active).navigationTitle("Zee Arcade").navigationBarTitleDisplayMode(.inline)
 }
}
private struct ArcadeWeb: UIViewRepresentable {
 let active: Bool
 final class Coordinator: NSObject, WKNavigationDelegate {
  func webView(_ webView: WKWebView, decidePolicyFor action: WKNavigationAction, decisionHandler: @escaping (WKNavigationActionPolicy) -> Void) {
   decisionHandler(action.request.url?.isFileURL == true ? .allow : .cancel)
  }
 }
 func makeCoordinator() -> Coordinator { Coordinator() }
 func makeUIView(context: Context) -> WKWebView {
  let web = WKWebView()
  web.navigationDelegate = context.coordinator
  web.isOpaque = false
  web.backgroundColor = UIColor(red: 5/255, green: 7/255, blue: 10/255, alpha: 1)
  if let url = Bundle.main.url(forResource: "index", withExtension: "html", subdirectory: "arcade") {
   web.loadFileURL(url, allowingReadAccessTo: url.deletingLastPathComponent())
  }
  return web
 }
 func updateUIView(_ view: WKWebView, context: Context) {
  if !active { view.evaluateJavaScript("window.zeeSuspend && window.zeeSuspend()", completionHandler: nil) }
 }
 static func dismantleUIView(_ view: WKWebView, coordinator: Coordinator) {
  view.evaluateJavaScript("window.zeeSuspend && window.zeeSuspend()", completionHandler: nil)
  view.stopLoading()
 }
}
