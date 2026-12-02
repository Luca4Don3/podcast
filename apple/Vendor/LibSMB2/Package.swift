// swift-tools-version: 5.9
import PackageDescription

let package = Package(
    name: "LibSMB2",
    platforms: [.iOS(.v16), .macOS(.v13)],
    // 静态链接：应用只直接依赖 PodcastKit，动态的包产物不会被嵌入 app，
    // 启动时 dyld 会因缺少 @rpath/PodcastLibSMB2.framework 而直接终止。
    products: [.library(name: "PodcastLibSMB2", targets: ["PodcastLibSMB2"])],
    targets: [.target(name: "PodcastLibSMB2", path: "Upstream",
                      exclude: ["COPYING", "LICENCE-LGPL-2.1.txt", "NOTICE-libdcerpc.txt"],
                      sources: ["lib"], publicHeadersPath: "module",
                      cSettings: [.headerSearchPath("include"), .headerSearchPath("include/apple"),
                                  .headerSearchPath("include/smb2"), .headerSearchPath("Upstream/include"),
                                  .headerSearchPath("Upstream/include/apple"), .headerSearchPath("Upstream/include/smb2"),
                                  .define("HAVE_CONFIG_H", to: "1"),
                                  .define("_U_", to: "__attribute__((unused))")])]
)
