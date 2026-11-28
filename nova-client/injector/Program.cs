using System.Diagnostics;
using System.IO.Compression;
using System.Net.Http;
using System.Security.Cryptography;
using System.Text;
using System.Text.Json;
using System.Xml.Linq;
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
    private const string MinecraftVersion = "1.21.4";
    private const string LoaderVersion = "0.16.10";
    private static readonly HttpClient Http = CreateHttpClient();
    private readonly Label status = new()
    {
        Text = "Ready. Install NOVA for Minecraft Java 1.21.4.",
        ForeColor = Color.Gainsboro,
        Dock = DockStyle.Fill,
        TextAlign = ContentAlignment.MiddleCenter
    };
    private readonly Button installButton = MakeButton("INSTALL & SET UP NOVA");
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
            Text = "No telemetry • No Microsoft sign-in handling • No credentials stored\r\nSets up Fabric, NOVA and Fabric API automatically.",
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
            Text = "One-click setup installs the Fabric profile and NOVA files.\r\nYou'll sign in and press Play in the official Minecraft Launcher.",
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
        var client = new HttpClient { Timeout = TimeSpan.FromMinutes(5) };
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
            "NOVA Launcher will download and install Fabric Loader " + LoaderVersion + " for Minecraft " + MinecraftVersion +
            ", NOVA and Fabric API into:\r\n\r\n" + minecraftDirectory +
            "\r\n\r\nA Java 21 runtime may also be downloaded from Eclipse Adoptium if needed. Existing NOVA/Fabric API files will be backed up. Continue?",
            "Approve NOVA installation", MessageBoxButtons.YesNo, MessageBoxIcon.Question);
        if (approval != DialogResult.Yes) return;

        SetBusy(true);
        var temp = Path.Combine(Path.GetTempPath(), "NOVA-Setup-" + Guid.NewGuid().ToString("N"));
        try
        {
            Directory.CreateDirectory(temp);
            SetStatus("Checking Java 21 runtime...");
            var java = await EnsureJava21Async(temp);

            SetStatus("Installing Fabric Loader " + LoaderVersion + "...");
            await InstallFabricAsync(java, temp);

            SetStatus("Downloading release checksums...");
            var checksumsPath = Path.Combine(temp, "SHA256SUMS");
            await DownloadAsync(ReleaseBase + "SHA256SUMS", checksumsPath);
            var checksums = ParseChecksums(await File.ReadAllTextAsync(checksumsPath));

            var mods = Path.Combine(minecraftDirectory, "mods");
            Directory.CreateDirectory(mods);
            foreach (var fileName in new[] { "nova-client.jar", "fabric-api.jar" })
            {
                SetStatus("Downloading and verifying " + fileName + "...");
                var downloaded = Path.Combine(temp, fileName);
                await DownloadAsync(ReleaseBase + fileName, downloaded);
                if (!checksums.TryGetValue(fileName, out var expected))
                    throw new InvalidDataException("The release checksum file does not contain " + fileName + ".");
                await using var hashStream = File.OpenRead(downloaded);
                var actual = Convert.ToHexString(await SHA256.HashDataAsync(hashStream)).ToLowerInvariant();
                if (!CryptographicOperations.FixedTimeEquals(Encoding.ASCII.GetBytes(actual), Encoding.ASCII.GetBytes(expected)))
                    throw new InvalidDataException("The downloaded " + fileName + " failed SHA-256 verification. No file was installed.");

                var destination = Path.Combine(mods, fileName);
                if (File.Exists(destination))
                {
                    var backup = destination + ".backup-" + DateTime.Now.ToString("yyyyMMdd-HHmmss");
                    File.Copy(destination, backup, false);
                }
                File.Copy(downloaded, destination, true);
            }

            SetStatus("NOVA and Fabric installed. Opening Minecraft Launcher...");
            var result = MessageBox.Show(
                "Setup completed. Fabric Loader " + LoaderVersion + ", NOVA and Fabric API are installed.\r\n\r\n" +
                "The official Minecraft Launcher will open. Choose the Fabric " + MinecraftVersion + " profile, sign in if asked, and press Play.",
                "NOVA is ready", MessageBoxButtons.OKCancel, MessageBoxIcon.Information);
            if (result == DialogResult.OK) OpenMinecraftLauncher();
            SetStatus("Ready. Select the Fabric " + MinecraftVersion + " profile in Minecraft Launcher and press Play.");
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

    private async Task<string> EnsureJava21Async(string temp)
    {
        var existing = FindJava21();
        if (existing != null) return existing;

        SetStatus("Downloading Java 21 runtime (one-time setup)...");
        var api = "https://api.adoptium.net/v3/assets/latest/21/hotspot?architecture=x64&heap_size=normal&image_type=jre&jvm_impl=hotspot&os=windows&page_size=1";
        using var response = await Http.GetAsync(api);
        response.EnsureSuccessStatusCode();
        using var json = await JsonDocument.ParseAsync(await response.Content.ReadAsStreamAsync());
        var link = json.RootElement[0].GetProperty("binary").GetProperty("package").GetProperty("link").GetString();
        if (string.IsNullOrWhiteSpace(link)) throw new InvalidDataException("Eclipse Adoptium did not provide a Java 21 download.");
        var zip = Path.Combine(temp, "java21.zip");
        await DownloadAsync(link, zip);
        var installDir = Path.Combine(Environment.GetFolderPath(Environment.SpecialFolder.LocalApplicationData), "NOVA", "runtime21");
        Directory.CreateDirectory(installDir);
        ZipFile.ExtractToDirectory(zip, installDir, true);
        var java = Directory.GetFiles(installDir, "java.exe", SearchOption.AllDirectories)
            .FirstOrDefault(x => string.Equals(Path.GetFileName(Path.GetDirectoryName(x)), "bin", StringComparison.OrdinalIgnoreCase));
        if (java == null) throw new FileNotFoundException("Java 21 was downloaded but java.exe could not be located.");
        return java;
    }

    private static string? FindJava21()
    {
        try
        {
            var start = new ProcessStartInfo("java", "-version") { UseShellExecute = false, RedirectStandardError = true, RedirectStandardOutput = true, CreateNoWindow = true };
            using var p = Process.Start(start);
            if (p != null)
            {
                var output = p.StandardError.ReadToEnd() + p.StandardOutput.ReadToEnd();
                p.WaitForExit(10000);
                if (output.Contains("21.") || output.Contains("version \"21") || output.Contains("openjdk 21"))
                    return "java";
            }
        }
        catch { }
        var local = Path.Combine(Environment.GetFolderPath(Environment.SpecialFolder.LocalApplicationData), "NOVA", "runtime21");
        if (Directory.Exists(local))
        {
            var found = Directory.GetFiles(local, "java.exe", SearchOption.AllDirectories)
                .FirstOrDefault(x => string.Equals(Path.GetFileName(Path.GetDirectoryName(x)), "bin", StringComparison.OrdinalIgnoreCase));
            if (found != null) return found;
        }
        return null;
    }

    private async Task InstallFabricAsync(string java, string temp)
    {
        var metadataUrl = "https://maven.fabricmc.net/net/fabricmc/fabric-installer/maven-metadata.xml";
        using var response = await Http.GetAsync(metadataUrl);
        response.EnsureSuccessStatusCode();
        var xml = XDocument.Parse(await response.Content.ReadAsStringAsync());
        var version = xml.Root?.Element("versioning")?.Element("release")?.Value
            ?? xml.Root?.Element("versioning")?.Element("latest")?.Value;
        if (string.IsNullOrWhiteSpace(version)) throw new InvalidDataException("Could not determine the current Fabric installer version.");
        var installer = Path.Combine(temp, "fabric-installer.jar");
        var url = "https://maven.fabricmc.net/net/fabricmc/fabric-installer/" + version + "/fabric-installer-" + version + ".jar";
        await DownloadAsync(url, installer);

        var start = new ProcessStartInfo(java) { UseShellExecute = false, RedirectStandardOutput = true, RedirectStandardError = true, CreateNoWindow = true, WorkingDirectory = temp };
        foreach (var arg in new[] { "-jar", installer, "client", "-dir", minecraftDirectory, "-mcversion", MinecraftVersion, "-loader", LoaderVersion })
            start.ArgumentList.Add(arg);
        using var process = Process.Start(start) ?? throw new InvalidOperationException("Could not start the Fabric installer.");
        var stdout = process.StandardOutput.ReadToEndAsync();
        var stderr = process.StandardError.ReadToEndAsync();
        using var cts = new CancellationTokenSource(TimeSpan.FromMinutes(4));
        try { await process.WaitForExitAsync(cts.Token); }
        catch (OperationCanceledException) { try { process.Kill(true); } catch { } throw new TimeoutException("Fabric installation timed out."); }
        var output = (await stdout) + Environment.NewLine + (await stderr);
        if (process.ExitCode != 0) throw new InvalidOperationException("Fabric installer failed:\r\n" + Tail(output, 3000));
        var profile = Path.Combine(minecraftDirectory, "versions", "fabric-loader-" + LoaderVersion + "-" + MinecraftVersion);
        if (!Directory.Exists(profile)) throw new InvalidOperationException("Fabric installer exited without creating the expected profile. Details:\r\n" + Tail(output, 3000));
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
            MessageBox.Show("NOVA is installed. Open Minecraft Launcher from the Windows Start menu, choose the Fabric " + MinecraftVersion + " profile, sign in if needed, and press Play.",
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

    private static string Tail(string value, int max) => value.Length <= max ? value : value[^max..];
}
