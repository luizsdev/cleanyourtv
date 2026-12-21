import SwiftUI
import AppKit
private typealias ViewState<Value> = SwiftUI.State<Value>

@main
struct DialApp: App {
    @NSApplicationDelegateAdaptor(Delegate.self) var delegate
    var body: some Scene {
        Window("Dial TV", id: "main") {
            ControlPanel().preferredColorScheme(.dark)
        }
        .windowResizability(.contentSize)
        .commands { CommandGroup(replacing: .newItem) {} }
    }
}

final class Delegate: NSObject, NSApplicationDelegate {
    func applicationDidFinishLaunching(_ notification: Notification) {
        NSApp.activate(ignoringOtherApps: true)
        if CommandLine.arguments.contains("--preview-check") {
            DispatchQueue.main.asyncAfter(deadline: .now() + 1) {
                guard let view = NSApp.windows.first(where: { $0.isVisible && $0.title == "Dial TV" })?.contentView,
                      let bitmap = view.bitmapImageRepForCachingDisplay(in: view.bounds) else { return }
                view.cacheDisplay(in: view.bounds, to: bitmap)
                try? bitmap.representation(using: .png, properties: [:])?.write(to: FileManager.default.temporaryDirectory.appendingPathComponent("Dial-window.png"))
                NSApp.terminate(nil)
            }
        }
    }
    func applicationShouldTerminateAfterLastWindowClosed(_ sender: NSApplication) -> Bool { true }
    func applicationShouldTerminate(_ sender: NSApplication) -> NSApplication.TerminateReply {
        Self.working ? .terminateCancel : .terminateNow
    }
    static var working = false
}

enum Action { case connect, apply, restore }

struct ControlPanel: View {
    @AppStorage("lastTV") private var address = ""
    @ViewState private var tv: TV?
    @ViewState private var selected = 0
    @ViewState private var fast = false
    @ViewState private var light = false
    @ViewState private var busy = false
    @ViewState private var restoreAvailable = false
    @ViewState private var message = ""
    @ViewState private var failure: String?
    @ViewState private var confirmRestore = false
    private static let previews = Theme.all.map { NSImage(named: $0.code) ?? NSImage(contentsOf: Bundle.main.url(forResource: $0.code, withExtension: "jpg")!)! }
    private var theme: Theme { Theme.all[selected] }

    var body: some View {
        HStack(spacing: 0) {
            sidebar.frame(width: 228).padding(22)
                .frame(maxHeight: .infinity, alignment: .top)
                .background(Color(white: 0.125))
            Divider()
            VStack(alignment: .leading, spacing: 17) {
                Text("Choose a theme").font(.system(size: 26, weight: .bold))
                Image(nsImage: Self.previews[selected]).resizable().aspectRatio(contentMode: .fit)
                    .clipShape(RoundedRectangle(cornerRadius: 8))
                    .overlay(RoundedRectangle(cornerRadius: 8).stroke(.white.opacity(0.15)))
                    .accessibilityLabel(theme.name + " preview")
                HStack(alignment: .top, spacing: 10) {
                    ForEach(Theme.all.indices, id: \.self) { index in
                        Button { selected = index; message = "" } label: {
                            VStack(spacing: 8) {
                                Image(nsImage: Self.previews[index]).resizable().aspectRatio(contentMode: .fit)
                                    .clipShape(RoundedRectangle(cornerRadius: 6))
                                    .overlay(RoundedRectangle(cornerRadius: 6)
                                        .strokeBorder(index == selected ? Color.blue : Color.white.opacity(0.28),
                                                      lineWidth: index == selected ? 3 : 1))
                                Text(Theme.all[index].name).fontWeight(.medium)
                            }
                        }.buttonStyle(.plain).help(Theme.all[index].detail)
                        .accessibilityAddTraits(index == selected ? .isSelected : [])
                    }
                }
                HStack {
                    if busy { ProgressView().controlSize(.small) }
                    Text(message.isEmpty ? theme.detail : message)
                        .foregroundStyle(message.isEmpty ? Color.secondary : Color.primary)
                        .lineLimit(2).fixedSize(horizontal: false, vertical: true)
                    Spacer()
                    Button { perform(.apply) } label: { Text("Apply to TV").frame(width: 124) }
                        .buttonStyle(.borderedProminent).controlSize(.large)
                        .disabled(tv == nil)
                }.frame(height: 42)
            }.frame(width: 700).padding(26)
        }
        .frame(width: 1025, height: 660)
        .background(Color(white: 0.095))
        .disabled(busy)
        .alert("Restore previous home?", isPresented: $confirmRestore) {
            Button("Cancel", role: .cancel) {}
            Button("Restore") { perform(.restore) }
        } message: { Text("Restore the saved Home app and animation speeds on \(tv?.model ?? "the TV"). Dial TV stays installed.") }
        .alert("Dial TV", isPresented: Binding(get: { failure != nil }, set: { if !$0 { failure = nil } })) {
            Button("OK") { failure = nil }
        } message: { Text(failure ?? "") }
    }

    private var sidebar: some View {
        VStack(alignment: .leading, spacing: 15) {
            Text("TV address").font(.headline)
            TextField("192.168.1.42", text: $address)
                .controlSize(.large).onSubmit { if !busy { perform(.connect) } }
                .onChange(of: address) { tv = nil; message = ""; restoreAvailable = false }
            Button { perform(.connect) } label: { Text("Connect").frame(maxWidth: .infinity) }
                .buttonStyle(.borderedProminent).controlSize(.large)
                .disabled(address.trimmingCharacters(in: .whitespaces).isEmpty)
            HStack(spacing: 8) {
                Circle().fill(tv == nil ? Color.gray : Color.green).frame(width: 10, height: 10)
                Text(tv?.model ?? "Not connected").lineLimit(2)
            }
            Text(tv?.address ?? "Enable network debugging on the TV. Enter its IP or IP:port and approve this Mac on the TV.")
                .font(.callout).foregroundStyle(.secondary).fixedSize(horizontal: false, vertical: true)
            Divider().padding(.vertical, 5)
            option("Faster transitions", "Halve standard TV animation times. Keeps faster or disabled settings.", $fast)
            option("Lightweight effects", "Reduce launcher motion and skip cinematic artwork on slower TVs.", $light)
            Divider().padding(.vertical, 5)
            Button { confirmRestore = true } label: { Text("Restore previous home").frame(maxWidth: .infinity) }
                .controlSize(.large).disabled(!restoreAvailable)
            Text("Apply installs Dial TV and sets it as Home. Your previous Home is saved on this Mac.")
                .font(.callout).foregroundStyle(.secondary).fixedSize(horizontal: false, vertical: true)
        }
    }

    private func option(_ title: String, _ detail: String, _ value: Binding<Bool>) -> some View {
        VStack(alignment: .leading, spacing: 5) {
            HStack {
                Text(title).font(.headline)
                Spacer()
                Toggle(title, isOn: value).labelsHidden().toggleStyle(.switch)
            }
            Text(detail).font(.callout).foregroundStyle(.secondary).fixedSize(horizontal: false, vertical: true)
        }
    }

    private func perform(_ action: Action) {
        guard !busy else { return }
        busy = true
        Delegate.working = true
        let current = tv, input = address, choice = theme, quicker = fast, reduced = light
        message = action == .connect ? "Connecting…" : action == .restore ? "Restoring Home…" : "Applying \(choice.name)…"
        if action == .connect { tv = nil; restoreAvailable = false }
        Task { @MainActor in
            defer { busy = false; Delegate.working = false; restoreAvailable = tv?.canRestore ?? false }
            do {
                tv = try await Task.detached(priority: .userInitiated) {
                    if action == .connect { return try TV.connect(input, resources: Bundle.main.resourceURL!) }
                    guard let current else { throw Problem("Connect to your TV first.") }
                    if action == .restore { try current.restore() }
                    else { try current.apply(choice, fast: quicker, light: reduced) }
                    return current
                }.value
                message = action == .connect ? "" : action == .restore ? "Previous Home restored." : "\(choice.name) applied to \(tv?.model ?? "TV")."
            } catch {
                message = ""
                failure = error.localizedDescription
            }
        }
    }
}
