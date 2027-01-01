// Run with the locally served Wasm distribution (see docs/Start.md).
import AppKit
import WebKit

// Keep native requestAnimationFrame running even when the window is covered.
final class TestWindow: NSWindow {
    override var occlusionState: NSWindow.OcclusionState { [.visible] }
}

let app = NSApplication.shared
let config = WKWebViewConfiguration()
config.websiteDataStore = .nonPersistent()
let view = WKWebView(frame: NSRect(x: 0, y: 0, width: 740, height: 650), configuration: config)
let window = TestWindow(contentRect: view.frame, styleMask: .titled, backing: .buffered, defer: false)
window.contentView = view
window.title = "Hauskauf-Assistent · WebKit-Test"

func checkStart() {
    // The accessibility tree can be populated even when the screen is white.
    // Check an actual snapshot for dark text inside the first card as well.
    let ready = """
        document.querySelector('#startup')?.hidden === true &&
        Array.from(document.querySelectorAll('#root div')).some(
          el => el.shadowRoot?.textContent.includes('Objekt anlegen'))
        """
    view.evaluateJavaScript(ready) { result, _ in
        guard result as? Bool == true else {
            DispatchQueue.main.asyncAfter(deadline: .now() + 0.25, execute: checkStart)
            return
        }
        DispatchQueue.main.asyncAfter(deadline: .now() + 0.5) {
            view.takeSnapshot(with: nil) { image, _ in
                guard let data = image?.tiffRepresentation, let bitmap = NSBitmapImageRep(data: data)
                else { fatalError("WebKit-Schnappschuss fehlgeschlagen") }
                let center = bitmap.pixelsWide / 2
                let scale = bitmap.pixelsWide / 740
                var darkPixels = 0
                for y in 20 * scale ..< 270 * scale {
                    for x in center - 190 * scale ..< center + 190 * scale {
                        if let color = bitmap.colorAt(x: x, y: y)?.usingColorSpace(.deviceRGB),
                           color.alphaComponent > 0.9 && color.greenComponent < 0.55 {
                            darkPixels += 1
                        }
                    }
                }
                print("Dunkle Bildpunkte in der Startkarte: \(darkPixels)")
                exit(darkPixels > 50 ? 0 : 1)
            }
        }
    }
}

DispatchQueue.main.async {
    window.center()
    window.makeKeyAndOrderFront(nil)
    view.load(URLRequest(url: URL(string: "http://127.0.0.1:8765/")!))
    checkStart()
}
DispatchQueue.main.asyncAfter(deadline: .now() + 25) {
    print("Startkarte nicht bereit. Läuft der lokale Server auf Port 8765?")
    exit(1)
}
app.run()
