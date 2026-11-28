using System.Diagnostics;
using System.Text.Json;

namespace NOVA.Injector;

internal static class Program
{
    [STAThread]
    static void Main()
    {
        ApplicationConfiguration.Initialize();
        Application.Run(new MainForm());
    }
}

internal sealed class MainForm : Form
{
    private readonly Label status = new() { ForeColor = Color.Gainsboro, AutoSize = true, Text = "Ready to prepare NOVA." };
    private readonly Button inject = new() { Text = "INJECT", Height = 68, Dock = DockStyle.Top, BackColor = Color.FromArgb(126, 62, 220), ForeColor = Color.White, FlatStyle = FlatStyle.Flat, Font = new Font("Segoe UI", 19, FontStyle.Bold) };
    private readonly string projectRoot;

    public MainForm()
    {
        projectRoot = FindProjectRoot();
        Text = "NOVA Injector";
        Width = 540; Height = 390; MinimumSize = new Size(500, 350);
        BackColor = Color.FromArgb(17, 13, 25);
        ForeColor = Color.White;
        StartPosition = FormStartPosition.CenterScreen;
        var title = new Label { Text = "N O V A", Font = new Font("Segoe UI", 25, FontStyle.Bold), ForeColor = Color.FromArgb(199, 160, 255), Dock = DockStyle.Top, Height = 65, TextAlign = ContentAlignment.MiddleCenter };
        var subtitle = new Label { Text = "MINECRAFT JAVA 1.21.4  •  FABRIC", ForeColor = Color.Silver, Dock = DockStyle.Top, Height = 34, TextAlign = ContentAlignment.MiddleCenter };
        var footer = new Label { Text = "Uses your official Minecraft installation and sign-in.\r\nNo account credentials are requested or stored.", ForeColor = Color.Gray, Dock = DockStyle.Bottom, Height = 55, TextAlign = ContentAlignment.MiddleCenter };
        var panel = new Panel { Dock = DockStyle.Fill, Padding = new Padding(35, 15, 35, 15) };
        inject.Click += async (_, _) => await InstallAndLaunch();
        panel.Controls.Add(inject);
        status.Dock = DockStyle.Bottom; status.Height = 55; status.TextAlign = ContentAlignment.MiddleCenter;
        Controls.Add(panel); Controls.Add(status); Controls.Add(footer); Controls.Add(subtitle); Controls.Add(title);
    }

    private async Task InstallAndLaunch()
    {
        inject.Enabled = false;
        try
        {
            SetStatus("Checking Java 21 and Gradle...");
            if (!Directory.Exists(projectRoot)) throw new Exception("Could not find the nova-client project folder. Keep this injector folder inside the extracted NOVA project.");
            var mc = Path.Combine(Environment.GetFolderPath(Environment.SpecialFolder.ApplicationData), ".minecraft");
            if (!Directory.Exists(mc)) throw new Exception("Minecraft folder not found at " + mc + ". Install/run Minecraft once using the official launcher.");
            var java = await Run("java", "-version", projectRoot, 15000);
            if (java.ExitCode != 0 || !java.Output.Contains("21")) throw new Exception("Java 21 was not detected. Install Temurin JDK 21 and reopen NOVA Injector.");
            SetStatus("Building NOVA mod. First build can take several minutes...");
            var gradleBat = FindGradleBat();
            var build = await Run("cmd.exe", $"/c \"\"{gradleBat}\" --no-daemon clean build\"", projectRoot, 600000);
            if (build.ExitCode != 0) throw new Exception("Gradle build failed:\r\n" + Tail(build.Output, 2200));
            var libs = Path.Combine(projectRoot, "build", "libs");
            var jar = Directory.Exists(libs) ? Directory.GetFiles(libs, "*.jar").Where(x => !x.EndsWith("-sources.jar", StringComparison.OrdinalIgnoreCase) && !x.EndsWith("-javadoc.jar", StringComparison.OrdinalIgnoreCase)).OrderByDescending(File.GetLastWriteTimeUtc).FirstOrDefault() : null;
            if (jar is null) throw new Exception("Build finished but no mod JAR was found in build\\libs.");
            var mods = Path.Combine(mc, "mods");
            Directory.CreateDirectory(mods);
            var dest = Path.Combine(mods, Path.GetFileName(jar));
            if (File.Exists(dest)) File.Copy(dest, dest + ".bak-" + DateTime.Now.ToString("yyyyMMdd-HHmmss"), true);
            File.Copy(jar, dest, true);
            SetStatus("NOVA installed. Opening official Minecraft Launcher...");
            var launcher = FindOfficialLauncher();
            if (launcher is null)
                throw new Exception("NOVA was installed successfully, but the official Minecraft Launcher could not be located. Open 'Minecraft Launcher' from the Windows Start menu yourself, choose Minecraft: Java Edition, then select your Fabric 1.21.4 profile and press Play. The app will not use the ambiguous Minecraft URL protocol, which Windows may route to Bedrock.");
            Process.Start(new ProcessStartInfo(launcher) { UseShellExecute = true });
            MessageBox.Show("NOVA was installed into .minecraft\\mods and the official Minecraft Launcher was opened.\r\n\r\nChoose Minecraft: Java Edition, select your Fabric 1.21.4 profile and press Play. Make sure Fabric API is installed too.", "NOVA installed", MessageBoxButtons.OK, MessageBoxIcon.Information);
            SetStatus("Installed. Choose Java Edition and Fabric 1.21.4 in the official launcher, then press Play.");
        }
        catch (Exception ex)
        {
            SetStatus("Setup stopped — see details.");
            MessageBox.Show(ex.Message, "NOVA Injector", MessageBoxButtons.OK, MessageBoxIcon.Error);
        }
        finally { inject.Enabled = true; }
    }

    private static string FindProjectRoot()
    {
        var dir = new DirectoryInfo(AppContext.BaseDirectory);
        while (dir != null)
        {
            if (File.Exists(Path.Combine(dir.FullName, "settings.gradle")) && Directory.Exists(Path.Combine(dir.FullName, "src"))) return dir.FullName;
            dir = dir.Parent;
        }
        return Path.GetFullPath(Path.Combine(AppContext.BaseDirectory, "..", "..", ".."));
    }

    private static string? FindOfficialLauncher()
    {
        var candidates = new List<string>
        {
            Path.Combine(Environment.GetFolderPath(Environment.SpecialFolder.ProgramFiles), "Minecraft Launcher", "MinecraftLauncher.exe"),
            Path.Combine(Environment.GetFolderPath(Environment.SpecialFolder.ProgramFilesX86), "Minecraft Launcher", "MinecraftLauncher.exe"),
            Path.Combine(Environment.GetFolderPath(Environment.SpecialFolder.LocalApplicationData), "Programs", "Minecraft Launcher", "MinecraftLauncher.exe")
        };
        // Also check the user's Start Menu shortcuts. This covers common Store/installer layouts
        // without invoking the ambiguous minecraft:// protocol (which may be associated with Bedrock).
        foreach (var startMenu in new[] {
            Environment.GetFolderPath(Environment.SpecialFolder.CommonPrograms),
            Environment.GetFolderPath(Environment.SpecialFolder.Programs)
        })
        {
            if (!string.IsNullOrWhiteSpace(startMenu) && Directory.Exists(startMenu))
                candidates.AddRange(Directory.GetFiles(startMenu, "Minecraft Launcher.lnk", SearchOption.AllDirectories));
        }
        return candidates.FirstOrDefault(File.Exists);
    }

    private static async Task<(int ExitCode, string Output)> Run(string file, string args, string cwd, int timeout)
    {
        using var p = new Process { StartInfo = new ProcessStartInfo(file, args) { WorkingDirectory = cwd, UseShellExecute = false, RedirectStandardOutput = true, RedirectStandardError = true, CreateNoWindow = true } };
        p.Start();
        var stdout = p.StandardOutput.ReadToEndAsync();
        var stderr = p.StandardError.ReadToEndAsync();
        using var cts = new CancellationTokenSource(timeout);
        try { await p.WaitForExitAsync(cts.Token); }
        catch (OperationCanceledException) { try { p.Kill(true); } catch { } throw new Exception(file + " timed out."); }
        return (p.ExitCode, (await stdout) + "\r\n" + (await stderr));
    }

    private static string FindGradleBat()
    {
        var candidates = new List<string>();
        var path = Environment.GetEnvironmentVariable("PATH") ?? "";
        foreach (var entry in path.Split(Path.PathSeparator, StringSplitOptions.RemoveEmptyEntries))
        {
            var trimmed = entry.Trim().Trim('"');
            if (Directory.Exists(trimmed)) candidates.Add(Path.Combine(trimmed, "gradle.bat"));
        }
        var userProfile = Environment.GetFolderPath(Environment.SpecialFolder.UserProfile);
        candidates.Add(Path.Combine(userProfile, "Downloads", "gradle-8.12.1-bin", "gradle-8.12.1", "bin", "gradle.bat"));
        candidates.Add(Path.Combine(@"C:\", "Gradle", "gradle-8.12.1", "bin", "gradle.bat"));
        var found = candidates.FirstOrDefault(File.Exists);
        if (found is null)
            throw new Exception("Could not find gradle.bat. Add your Gradle bin folder to PATH or install Gradle 8.12.1.");
        return found;
    }

    private void SetStatus(string value) => status.Text = value;
    private static string Tail(string value, int max) => value.Length <= max ? value : value[^max..];
}
