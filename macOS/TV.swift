import Foundation

struct Problem: LocalizedError {
    let message: String
    init(_ message: String) { self.message = message }
    var errorDescription: String? { message }
}

struct Theme {
    let name: String
    let code: String
    let detail: String
    init(_ name: String, _ code: String, _ detail: String) {
        self.name = name; self.code = code; self.detail = detail
    }
    static let all = [
        Theme("’70s","SEVENTIES","Browse a numbered channel list with Up and Down."),
        Theme("Terminal","TERMINAL","Scan a green text directory without loading app icons."),
        Theme("’80s","EIGHTIES","Browse four shortcuts below a neon sunset."),
        Theme("’90s","NINETIES","Six apps per window with a desktop-style selection."),
        Theme("PS3","WAVE","Move up to the tool row or down through the app list."),
        Theme("PS4","BLUE","Browse a shelf of square tiles with an Open bar."),
        Theme("PS5","CINEMA","Browse shortcuts above a cinematic title.")
    ]
}

struct SavedHome: Codable {
    let component: String
    let speeds: [String]
}

struct TV {
    let address: String
    let id: String
    let model: String
    let user: String
    let resources: URL
    let adb: URL
    let backup: URL
    static let home = "com.gathin.tvhome/.MainActivity"
    static let keys = ["window_animation_scale","transition_animation_scale","animator_duration_scale"]

    static func run(_ binary: URL, _ args: [String]) throws -> String {
        let process = Process(), pipe = Pipe()
        process.executableURL = binary
        process.arguments = args
        process.standardOutput = pipe
        process.standardError = pipe
        process.standardInput = FileHandle.nullDevice
        try process.run()
        let timeout = DispatchWorkItem { if process.isRunning { process.terminate() } }
        DispatchQueue.global().asyncAfter(deadline: .now() + (args.contains("install") ? 120 : 20), execute: timeout)
        let data = pipe.fileHandleForReading.readDataToEndOfFile()
        process.waitUntilExit()
        timeout.cancel()
        let output = String(decoding: data, as: UTF8.self).trimmingCharacters(in: .whitespacesAndNewlines)
        guard process.terminationStatus == 0 else { throw Problem(output.isEmpty ? "ADB timed out. Check your TV connection." : output) }
        return output
    }

    static func endpoint(_ input: String) throws -> String {
        let parts = input.trimmingCharacters(in: .whitespacesAndNewlines).split(separator:":",omittingEmptySubsequences:false)
        guard (1...2).contains(parts.count), let port = UInt16(parts.count == 2 ? String(parts[1]) : "5555"), port > 0 else { throw Problem("Use the TV’s IPv4 address and optional port.") }
        let octets = parts[0].split(separator:".",omittingEmptySubsequences:false)
        guard octets.count == 4, octets.allSatisfy({ UInt8($0) != nil && $0.allSatisfy({ $0.isNumber }) }) else { throw Problem("Enter an IPv4 address, for example 192.168.1.42.") }
        return octets.map { String(UInt8($0)!) }.joined(separator:".") + ":\(port)"
    }

    static func connect(_ input: String, resources: URL, emulator: Bool = false) throws -> TV {
        let binary = resources.appendingPathComponent("adb")
        let serial = try emulator ? "emulator-5582" : endpoint(input)
        if !emulator {
            let result = try run(binary, ["connect",serial])
            guard result.contains("connected to ") else { throw Problem(result + " Check network debugging and approve this Mac on the TV.") }
        }
        func read(_ command: String) throws -> String { try run(binary, ["-s",serial,"shell",command]) }
        guard let sdk = Int(try read("getprop ro.build.version.sdk")), sdk >= 26 else { throw Problem("Requires Android TV 8 or newer.") }
        guard try read("getprop sys.boot_completed") == "1" else { throw Problem("Wait for the TV to finish starting, then reconnect.") }
        let model = try read("getprop ro.product.model")
        let user = try read("am get-current-user")
        guard UInt32(user) != nil else { throw Problem("Could not identify the active profile.") }
        let id = try read("settings --user \(user) get secure android_id")
        guard UInt32(user) != nil, id.count >= 8, id.allSatisfy({ $0.isHexDigit }) else { throw Problem("Couldn’t identify the TV profile.") }
        let folder = try FileManager.default.url(for:.applicationSupportDirectory,in:.userDomainMask,appropriateFor:nil,create:true).appendingPathComponent("Dial TV")
        try FileManager.default.createDirectory(at:folder,withIntermediateDirectories:true)
        return TV(address:serial,id:id,model:model,user:user,resources:resources,adb:binary,backup:folder.appendingPathComponent("\(id)-\(user).json"))
    }

    @discardableResult func shell(_ cmd: String) throws -> String { try TV.run(adb, ["-s",address,"shell",cmd]) }

    func verify() throws {
        guard try shell("am get-current-user") == user, try shell("settings --user \(user) get secure android_id") == id else { throw Problem("TV or profile changed. Connect again.") }
    }

    func currentHome() throws -> String {
        let output = try shell("cmd package resolve-activity --brief --user \(user) -a android.intent.action.MAIN -c android.intent.category.HOME")
        let value = output.components(separatedBy:"\n").last ?? ""
        guard value.range(of:"^[A-Za-z0-9_.]+/[A-Za-z0-9_.]+$",options:.regularExpression) != nil, !value.contains("ResolverActivity"), !value.contains("FallbackHome") else { throw Problem("Select a default Home app on the TV first.") }
        return value
    }

    func setHome(_ component: String) throws {
        guard component.range(of:"^[A-Za-z0-9_.]+/[A-Za-z0-9_.]+$",options:.regularExpression) != nil else { throw Problem("Invalid Home component.") }
        try shell("cmd package set-home-activity --user \(user) \(component)")
        guard try currentHome().split(separator:"/").first == component.split(separator:"/").first else { throw Problem("TV firmware blocked the Home switch. Choose Home in TV Settings.") }
        try shell("am start --user \(user) -a android.intent.action.MAIN -c android.intent.category.HOME")
    }

    func speeds(_ values: [String]) throws {
        guard values.count == TV.keys.count else { throw Problem("Incomplete animation backup.") }
        for (key,value) in zip(TV.keys, values) {
            guard value == "null" || Double(value)?.isFinite == true else { throw Problem("Invalid animation speed.") }
            try shell(value == "null" ? "settings delete global \(key)" : "settings put global \(key) \(value)")
            let actual = try shell("settings get global \(key)")
            guard actual == value || (Double(value) != nil && Double(actual) == Double(value)) else { throw Problem("TV blocked the animation change.") }
        }
    }

    func saved() throws -> SavedHome { try JSONDecoder().decode(SavedHome.self,from:Data(contentsOf:backup)) }
    var canRestore: Bool { (try? saved()) != nil }

    func restore() throws {
        try verify()
        let prior = try saved()
        try setHome(prior.component)
        try speeds(prior.speeds)
    }

    func apply(_ theme: Theme, fast: Bool, light: Bool) throws {
        try verify()
        let home = try currentHome()
        let old = try TV.keys.map { try shell("settings get global " + $0) }
        let alreadyHome = home.hasPrefix("com.gathin.tvhome/")
        if !alreadyHome {
            try JSONEncoder().encode(SavedHome(component:home,speeds:old)).write(to:backup,options:.atomic)
        } else if !canRestore && fast {
            throw Problem("Dial TV is already Home. Select the original Home first to back up animation speeds.")
        }
        let apk = resources.appendingPathComponent("DialTV.apk").path
        let result = try TV.run(adb, ["-s",address,"install","-r","--user",user,apk])
        guard result.contains("Success") else { throw Problem(result) }
        let reply = try shell("am broadcast --user \(user) -a com.gathin.tvhome.APPLY -n com.gathin.tvhome/.DialReceiver --es theme \(theme.code) --ez light \(light)")
        guard reply.contains("dial-\(theme.code)-\(light)") else { throw Problem("The launcher didn’t confirm the theme. Home was left unchanged.") }
        let launch = try shell("am start -W --user \(user) -n " + TV.home)
        guard launch.contains("Status: ok") else { throw Problem(launch) }
        do {
            if !alreadyHome { try setHome(TV.home) }
            if canRestore {
                let original = try saved().speeds
                let desired = original.map { fast && (Double($0) ?? 1) > 0.5 ? "0.5" : $0 }
                if desired != old { try speeds(desired) }
            }
        } catch {
            let cause = error.localizedDescription
            do {
                if !alreadyHome, try currentHome().hasPrefix("com.gathin.tvhome/") { try setHome(home) }
                try speeds(old)
            } catch { throw Problem(cause + " Rollback incomplete. Use Restore previous home.") }
            throw Problem(cause)
        }
    }
}
