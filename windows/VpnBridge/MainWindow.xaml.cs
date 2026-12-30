using System.Diagnostics;
using System.IO;
using System.Text.Json;
using System.Windows;

namespace VpnBridge;
public partial class MainWindow : Window
{
    private Process? _process;
    private string RuntimeDir => Path.Combine(AppContext.BaseDirectory, "Runtime");
    private string ConfigPath => Path.Combine(AppContext.BaseDirectory, "config.json");

    public MainWindow() => InitializeComponent();

    private object BuildConfig() => new {
        log = new { level = "info" },
        inbounds = new object[] {
            new {
                type = "tun", tag = "vpn-tun", interface_name = "VPNHotspot",
                address = new[] { "172.19.0.1/30" }, mtu = 1400,
                auto_route = true, strict_route = true
            }
        },
        outbounds = new object[] {
            new {
                type = "socks", tag = "android",
                server = GatewayBox.Text.Trim(), server_port = 20808,
                version = "5", username = UserBox.Text,
                password = PasswordBox.Password,
                udp_over_tcp = false
            },
            new { type = "direct", tag = "direct" }
        },
        route = new { final = "android", auto_detect_interface = true }
    };

    private void Generate_Click(object sender, RoutedEventArgs e)
    {
        try {
            Directory.CreateDirectory(RuntimeDir);
            File.WriteAllText(ConfigPath, JsonSerializer.Serialize(BuildConfig(),
                new JsonSerializerOptions { WriteIndented = true }));
            LogBox.Text = $"Wrote {ConfigPath}\nCheck your installed sing-box version's config schema before starting.";
        } catch (Exception ex) { LogBox.Text = ex.Message; }
    }

    private void Start_Click(object sender, RoutedEventArgs e)
    {
        try {
            var exe = Path.Combine(RuntimeDir, "sing-box.exe");
            if (!File.Exists(exe)) { LogBox.Text = "Missing Runtime\\sing-box.exe"; return; }
            if (!File.Exists(ConfigPath)) Generate_Click(sender, e);
            _process = new Process {
                StartInfo = new ProcessStartInfo(exe, $"run -c \"{ConfigPath}\"") {
                    WorkingDirectory = RuntimeDir, UseShellExecute = false,
                    RedirectStandardOutput = true, RedirectStandardError = true,
                    CreateNoWindow = true
                }, EnableRaisingEvents = true
            };
            _process.OutputDataReceived += (_, a) => Dispatcher.Invoke(() => { if (a.Data != null) LogBox.AppendText("\n" + a.Data); });
            _process.ErrorDataReceived += (_, a) => Dispatcher.Invoke(() => { if (a.Data != null) LogBox.AppendText("\n" + a.Data); });
            _process.Start(); _process.BeginOutputReadLine(); _process.BeginErrorReadLine();
            LogBox.Text = "sing-box started. Check logs for TUN/route errors.";
        } catch (Exception ex) { LogBox.Text = ex.ToString(); }
    }

    protected override void OnClosed(EventArgs e)
    {
        try { if (_process is { HasExited: false }) _process.Kill(true); } catch {}
        base.OnClosed(e);
    }
}
