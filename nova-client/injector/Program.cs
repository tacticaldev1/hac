using System.Diagnostics;
using System.Net.Http;
using System.Security.Cryptography;
using System.Text;
using System.Windows.Forms;

namespace NOVA.Launcher;

internal static class Program
{
    [STAThread]
    private static void Main()
    {
        ApplicationConfiguration.Initialize();
        Application.Run(new LauncherForm());
    }
}

internal sealed class LauncherForm : Form
{
    private const string ReleaseBase = "https://github.com/tacticaldev1/hac/releases/latest/download/";
    private const string FabricInstallerUrl = "https://fabricmc.net/use/installer/";
    private static readonly HttpClient Http = CreateHttpClient();
    private readonly Label status = new()
    {
        Text = "Ready. Install NOVA for Minecraft Java 1.21.4.",
        ForeColor = Color.Gainsboro,
        Dock = DockStyle.Fill,
        TextAlign = ContentAlignment.MiddleCenter
    };
    private readonly Button installButton = MakeButton("INSTALL NOVA");
    private readonly Button launchButton = MakeButton("OPEN MINECRAFT");
    private readonly ProgressBar progress = new() { Dock = DockStyle.Bottom, Height = 9, Style = ProgressBarStyle.Marquee, Visible = false };
    private readonly string minecraftDirectory =
        Path.Combine(Environment.GetFolderPath(Environment.SpecialFolder.ApplicationData), ".minecraft");

    public LauncherForm()
    {
        Text = "NOVA Launcher";
        Width = 560;
        Height = 430;
        MinimumSize = new Size(520, 390);
        BackColor = Color.FromArgb(16, 12, 24);
        ForeColor = Color.White;
        StartPosition = FormStartPosition.CenterScreen;
        Font = new Font("Segoe UI", 10);

        var title = new Label
        {
            Text = "N O V A",
            Font = new Font("Segoe UI", 31, FontStyle.Bold),
            ForeColor = Color.FromArgb(197, 155, 255),
            Dock = DockStyle.Top,
            Height = 82,
            TextAlign = ContentAlignment.MiddleCenter
        };
        var subtitle = new Label
        {
            Text = "CLIENT LAUNCHER  •  MINECRAFT JAVA 1.21.4",
            ForeColor = Color.Silver,
            Dock = DockStyle.Top,
            Height = 34,
            TextAlign = ContentAlignment.MiddleCenter
        };
        var footer = new Label
        {
            Text = "No telemetry • No Microsoft sign-in handling • No credentials stored\r\nInstalls NOVA and Fabric API into your local Minecraft mods folder.",
            ForeColor = Color.Gray,
            Dock = DockStyle.Bottom,
            Height = 55,
            TextAlign = ContentAlignment.MiddleCenter
        };
        var content = new TableLayoutPanel
        {
            Dock = DockStyle.Fill,
            Padding = new Padding(42, 12, 42, 12),
            ColumnCount = 1,
            RowCount = 4
        };
        content.RowStyles.Add(new RowStyle(SizeType.Percent, 45));
        content.RowStyles.Add(new RowStyle(SizeType.Absolute, 64));
        content.RowStyles.Add(new RowStyle(SizeType.Absolute, 54));
        content.RowStyles.Add(new RowStyle(SizeType.Percent, 55));
        content.Controls.Add(status, 0, 0);
        content.Controls.Add(installButton, 0, 1);
        content.Controls.Add(launchButton, 0, 2);
        content.Controls.Add(new Label
        {
            Text = "Installation requires your approval. Existing NOVA/Fabric API files are backed up before replacement.\r\nMinecraft is opened through its official launcher so you remain in control of sign-in.",
            ForeColor = Color.DarkGray,
            Dock = DockStyle.Fill,
            TextAlign = ContentAlignment.MiddleCenter
        }, 0, 3);

        installButton.Click += async (_, _) => await InstallAsync();
        launchButton.Click += (_, _) => OpenMinecraftLauncher();
        Controls.Add(content);
        Controls.Add(progress);
        Controls.Add(footer);
        Controls.Add(subtitle);
        Controls.Add(title);
    }

    private static Button MakeButton(string text) => new()
    {
        Text = text,
        Dock = DockStyle.Fill,
        BackColor = Color.FromArgb(112, 55, 190),
        ForeColor = Color.White,
        FlatStyle = FlatStyle.Flat,
        Font = new Font("Segoe UI", 15, FontStyle.Bold),
        Cursor = Cursors.Hand
    };

    private static HttpClient CreateHttpClient()
    {
        var client = new HttpClient { Timeout = TimeSpan.FromMinutes(3) };
        client.DefaultRequestHeaders.UserAgent.ParseAdd("NOVA-Launcher/1.0");
        return client;
    }

    private async Task InstallAsync()
    {
        if (!Directory.Exists(minecraftDirectory))
        {
            MessageBox.Show("Minecraft Java Edition was not found. Install it and run the official launcher once, then try again.",
                "Minecraft not found", MessageBoxButtons.OK, MessageBoxIcon.Information);
            return;
        }

        var approval = MessageBox.Show(
            "NOVA Launcher will download NOVA and Fabric API from the official NOVA GitHub release and place them in:\r\n\r\n" +
            Path.Combine(minecraftDirectory, "mods") +
            "\r\n\r\nExisting files with the same names will be backed up. No account details are accessed. Continue?",
            "Approve NOVA installation", MessageBoxButtons.YesNo, MessageBoxIcon.Question);
        if (approval != DialogResult.Yes) return;

        SetBusy(true);
        var temp = Path.Combine(Path.GetTempPath(), "NOVA-Setup-" + Guid.NewGuid().ToString("N"));
        try
        {
            Directory.CreateDirectory(temp);
            SetStatus("Downloading release checksums...");
            var checksumsPath = Path.Combine(temp, "SHA256SUMS");
            await DownloadAsync(ReleaseBase + "SHA256SUMS", checksumsPath);

            var checksums = ParseChecksums(await File.ReadAllTextAsync(checksumsPath));
            var files = new[]
            {
                (Name: "nova-client.jar", Destination: "nova-client.jar"),
                (Name: "fabric-api.jar", Destination: "fabric-api.jar")
            };

            var mods = Path.Combine(minecraftDirectory, "mods");
            Directory.CreateDirectory(mods);
            foreach (var file in files)
            {
                SetStatus("Downloading " + file.Name + "...");
                var downloaded = Path.Combine(temp, file.Name);
                await DownloadAsync(ReleaseBase + file.Name, downloaded);
                if (!checksums.TryGetValue(file.Name, out var expected))
                    throw new InvalidDataException("The release checksum file does not contain " + file.Name + ".");
                await using var hashStream = File.OpenRead(downloaded);
                var actual = Convert.ToHexString(await SHA256.HashDataAsync(hashStream)).ToLowerInvariant();
                if (!CryptographicOperations.FixedTimeEquals(Encoding.ASCII.GetBytes(actual), Encoding.ASCII.GetBytes(expected)))
                    throw new InvalidDataException("The downloaded " + file.Name + " failed SHA-256 verification. No file was installed.");

                var destination = Path.Combine(mods, file.Destination);
                if (File.Exists(destination))
                {
                    var backup = destination + ".backup-" + DateTime.Now.ToString("yyyyMMdd-HHmmss");
                    File.Copy(destination, backup, false);
                }
                File.Copy(downloaded, destination, true);
            }

            SetStatus("NOVA and Fabric API installed.");
            var fabricFound = Directory.Exists(Path.Combine(minecraftDirectory, "versions")) &&
                Directory.GetDirectories(Path.Combine(minecraftDirectory, "versions"))
                    .Any(x => Path.GetFileName(x).StartsWith("fabric-loader-", StringComparison.OrdinalIgnoreCase) &&
                              Path.GetFileName(x).Contains("1.21.4", StringComparison.OrdinalIgnoreCase));

            var message = fabricFound
                ? "NOVA and Fabric API were installed successfully. Open Minecraft Launcher, choose your Fabric 1.21.4 profile, and press Play."
                : "NOVA and Fabric API were installed successfully. You still need Fabric Loader for Minecraft 1.21.4. Open the Fabric installer, install Fabric for 1.21.4, then use the official Minecraft Launcher to play.";
            var result = MessageBox.Show(message + "\r\n\r\nOpen the official Minecraft Launcher now?",
                "NOVA installation complete", MessageBoxButtons.YesNo, MessageBoxIcon.Information);
            if (result == DialogResult.Yes)
            {
                if (!fabricFound) Process.Start(new ProcessStartInfo(FabricInstallerUrl) { UseShellExecute = true });
                OpenMinecraftLauncher();
            }
        }
        catch (Exception ex)
        {
            SetStatus("Setup could not finish. See details.");
            MessageBox.Show(ex.Message, "NOVA Launcher", MessageBoxButtons.OK, MessageBoxIcon.Error);
        }
        finally
        {
            try { if (Directory.Exists(temp)) Directory.Delete(temp, true); } catch { }
            SetBusy(false);
        }
    }

    private static Dictionary<string, string> ParseChecksums(string text)
    {
        var result = new Dictionary<string, string>(StringComparer.OrdinalIgnoreCase);
        foreach (var line in text.Split('\n', StringSplitOptions.RemoveEmptyEntries | StringSplitOptions.TrimEntries))
        {
            var parts = line.Split(' ', StringSplitOptions.RemoveEmptyEntries);
            if (parts.Length >= 2 && parts[0].Length == 64)
                result[parts[^1].TrimStart('*')] = parts[0].ToLowerInvariant();
        }
        return result;
    }

    private static async Task DownloadAsync(string url, string destination)
    {
        using var response = await Http.GetAsync(url, HttpCompletionOption.ResponseHeadersRead);
        response.EnsureSuccessStatusCode();
        await using var input = await response.Content.ReadAsStreamAsync();
        await using var output = new FileStream(destination, FileMode.Create, FileAccess.Write, FileShare.None);
        await input.CopyToAsync(output);
    }

    private void OpenMinecraftLauncher()
    {
        var candidates = new List<string>
        {
            Path.Combine(Environment.GetFolderPath(Environment.SpecialFolder.ProgramFiles), "Minecraft Launcher", "MinecraftLauncher.exe"),
            Path.Combine(Environment.GetFolderPath(Environment.SpecialFolder.ProgramFilesX86), "Minecraft Launcher", "MinecraftLauncher.exe"),
            Path.Combine(Environment.GetFolderPath(Environment.SpecialFolder.LocalApplicationData), "Programs", "Minecraft Launcher", "MinecraftLauncher.exe")
        };
        foreach (var menu in new[] { Environment.GetFolderPath(Environment.SpecialFolder.CommonPrograms), Environment.GetFolderPath(Environment.SpecialFolder.Programs) })
        {
            try
            {
                if (Directory.Exists(menu))
                    candidates.AddRange(Directory.GetFiles(menu, "Minecraft Launcher.lnk", SearchOption.AllDirectories));
            }
            catch (UnauthorizedAccessException) { }
            catch (IOException) { }
        }

        var launcher = candidates.FirstOrDefault(File.Exists);
        if (launcher is null)
        {
            MessageBox.Show("Minecraft Launcher was not found automatically. Open it from the Windows Start menu, choose Minecraft: Java Edition, then select the Fabric 1.21.4 profile.",
                "Open Minecraft Launcher", MessageBoxButtons.OK, MessageBoxIcon.Information);
            return;
        }
        try { Process.Start(new ProcessStartInfo(launcher) { UseShellExecute = true }); }
        catch (Exception ex)
        {
            MessageBox.Show("Could not open Minecraft Launcher: " + ex.Message, "NOVA Launcher", MessageBoxButtons.OK, MessageBoxIcon.Warning);
        }
    }

    private void SetStatus(string value)
    {
        if (InvokeRequired) { BeginInvoke(new Action(() => SetStatus(value))); return; }
        status.Text = value;
        status.Refresh();
    }

    private void SetBusy(bool busy)
    {
        installButton.Enabled = !busy;
        launchButton.Enabled = !busy;
        progress.Visible = busy;
        Cursor = busy ? Cursors.WaitCursor : Cursors.Default;
    }
}
