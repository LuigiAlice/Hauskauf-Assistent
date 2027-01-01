// Run with the locally served Wasm distribution (see docs/Start.md).
import AppKit
import WebKit

// Keep native requestAnimationFrame running even when the window is covered.
final class TestWindow: NSWindow {
    override var occlusionState: NSWindow.OcclusionState { [.visible] }
}

let app = NSApplication.shared
let scroll = CommandLine.arguments.contains("--scroll")
let config = WKWebViewConfiguration()
config.websiteDataStore = .nonPersistent()
if scroll {
    let fixture = """
        localStorage.setItem('hauskauf-assistent.journal',
          JSON.stringify({houses: [{id: 1, name: 'Testhaus'}], nextId: 2}));
        """
    config.userContentController.addUserScript(WKUserScript(
        source: fixture, injectionTime: .atDocumentStart, forMainFrameOnly: true))
}
let view = WKWebView(frame: NSRect(x: 0, y: 0, width: 740, height: 650), configuration: config)
let window = TestWindow(contentRect: view.frame, styleMask: .titled, backing: .buffered, defer: false)
window.contentView = view
window.title = "Hauskauf-Assistent · WebKit-Test"

func slowDrag() {
    // SKIKO-1230: a brief pause followed by slow touch movements can put
    // multiple cards at the same origin while accessibility still looks fine.
    let drag = """
        const wait = ms => new Promise(resolve => setTimeout(resolve, ms));
        const host = Array.from(document.querySelectorAll('#root div')).find(el => el.shadowRoot);
        const canvas = host.shadowRoot.querySelector('canvas');
        function touch(type, y) {
            canvas.dispatchEvent(new PointerEvent('pointer' + type, {
                clientX: 369, clientY: y, pointerId: 5, pointerType: 'touch', isPrimary: true,
                buttons: type === 'up' ? 0 : 1, button: type === 'move' ? -1 : 0,
                bubbles: true, cancelable: true
            }));
        }
        touch('down', 610);
        await wait(80);
        touch('up', 610);
        await wait(950);
        touch('down', 410);
        await wait(1000);
        for (const y of [380, 310, 240, 170]) {
            touch('move', y);
            await wait(150);
        }
        touch('up', 170);
        await wait(550);
        const text = host.shadowRoot.textContent;
        return text.includes('I04') && text.match(/I[0-9][0-9]/)?.[0] === 'I02';
        """
    view.callAsyncJavaScript(drag, arguments: [:], in: nil, in: .page) { result in
        guard (try? result.get() as? Bool) == true else {
            print("Inserat konnte nicht bis zur vierten Frage gescrollt werden.")
            exit(1)
        }
        checkPixels(280 ..< 485)
    }
}

func checkStart() {
    // The accessibility tree can be populated even when the screen is white.
    // Check an actual snapshot for dark text inside the first card as well.
    let ready = """
        document.querySelector('#startup')?.hidden === true &&
        Array.from(document.querySelectorAll('#root div')).some(
          el => el.shadowRoot?.textContent.includes('\(scroll ? "Testhaus" : "Objekt anlegen")'))
        """
    view.evaluateJavaScript(ready) { result, _ in
        guard result as? Bool == true else {
            DispatchQueue.main.asyncAfter(deadline: .now() + 0.25, execute: checkStart)
            return
        }
        DispatchQueue.main.asyncAfter(deadline: .now() + 0.5) {
            if scroll { slowDrag() } else { checkPixels(20 ..< 270) }
        }
    }
}

func checkPixels(_ rows: Range<Int>) {
    view.takeSnapshot(with: nil) { image, _ in
        guard let data = image?.tiffRepresentation, let bitmap = NSBitmapImageRep(data: data)
        else { fatalError("WebKit-Schnappschuss fehlgeschlagen") }
        let center = bitmap.pixelsWide / 2
        let scale = bitmap.pixelsWide / 740
        var darkPixels = 0
        for y in rows.lowerBound * scale ..< rows.upperBound * scale {
            for x in center - 190 * scale ..< center + 190 * scale {
                if let color = bitmap.colorAt(x: x, y: y)?.usingColorSpace(.deviceRGB),
                   color.alphaComponent > 0.9 && color.greenComponent < 0.55 {
                    darkPixels += 1
                }
            }
        }
        print("Dunkle Bildpunkte im Prüfbereich: \(darkPixels)")
        exit(darkPixels > 50 ? 0 : 1)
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
