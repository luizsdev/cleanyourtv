import Foundation
precondition((try? TV.endpoint("192.168.1.2")) == "192.168.1.2:5555")
precondition((try? TV.endpoint("10.0.0.4:37821")) == "10.0.0.4:37821")
for invalid in ["","0.0.0.1:0","1.2.3.4:1:2","invalid","192.168.0.1;echo","255.255.255.256"] {
    precondition((try? TV.endpoint(invalid)) == nil)
}
do {
    let tv = try TV.connect("",resources:URL(fileURLWithPath:CommandLine.arguments[1]),emulator:true)
    guard try tv.shell("getprop ro.boot.qemu.avd_name") == "DialPreview", try tv.shell("getprop ro.kernel.qemu") == "1" else { throw Problem("Use the DialPreview emulator.") }
    if try tv.currentHome() == TV.home { try tv.restore() }
    let before = try tv.currentHome()
    let old = try TV.keys.map { try tv.shell("settings get global " + $0) }
    print(tv.model,before,old)
    for theme in Theme.all {
        try tv.apply(theme,fast:true,light:theme.code == "TERMINAL")
        let selected = try tv.currentHome()
        print(theme.code,selected)
        guard selected.hasPrefix("com.gathin.tvhome/"), try tv.saved().component == before else { throw Problem("Home mismatch") }
    }
    try tv.restore()
    guard try tv.currentHome() == before, try TV.keys.map({try tv.shell("settings get global " + $0)}) == old else { throw Problem("Restore mismatch") }
    print("Restored Home and all three speeds")
} catch { print(error.localizedDescription); exit(1) }
