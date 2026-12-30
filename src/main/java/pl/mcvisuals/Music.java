package pl.mcvisuals;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

/** Czyta to, co gra w Windows (Spotify, YouTube Music w przeglądarce itd.). */
public class Music {
    public static volatile String title = "", artist = "", app = "";
    public static volatile boolean playing = false;

    private static final String SCRIPT = """
        $ProgressPreference='SilentlyContinue'
        [Console]::OutputEncoding=[Text.Encoding]::UTF8
        Add-Type -AssemblyName System.Runtime.WindowsRuntime
        $m=([System.WindowsRuntimeSystemExtensions].GetMethods() | Where-Object { $_.Name -eq 'AsTask' -and $_.GetParameters().Count -eq 1 -and $_.GetParameters()[0].ParameterType.Name -eq 'IAsyncOperation`1' })[0]
        function Await($op,$type) { $task=$m.MakeGenericMethod($type).Invoke($null,@($op)); $task.Wait() | Out-Null; $task.Result }
        $null=[Windows.Media.Control.GlobalSystemMediaTransportControlsSessionManager,Windows.Media.Control,ContentType=WindowsRuntime]
        $mgr=Await ([Windows.Media.Control.GlobalSystemMediaTransportControlsSessionManager]::RequestAsync()) ([Windows.Media.Control.GlobalSystemMediaTransportControlsSessionManager])
        while($true) {
          try {
            $s=$mgr.GetCurrentSession()
            if($s) {
              $p=Await ($s.TryGetMediaPropertiesAsync()) ([Windows.Media.Control.GlobalSystemMediaTransportControlsSessionMediaProperties])
              [Console]::WriteLine("$($s.GetPlaybackInfo().PlaybackStatus)`t$($p.Title)`t$($p.Artist)`t$($s.SourceAppUserModelId)")
            } else { [Console]::WriteLine("NONE") }
          } catch { [Console]::WriteLine("NONE") }
          Start-Sleep -Seconds 2
        }
        """;

    public static void start() {
        if (!System.getProperty("os.name").toLowerCase().contains("win")) return;
        Thread t = new Thread(() -> {
            try {
                String enc = Base64.getEncoder().encodeToString(SCRIPT.getBytes(StandardCharsets.UTF_16LE));
                Process p = new ProcessBuilder("powershell", "-NoProfile", "-NonInteractive", "-EncodedCommand", enc)
                        .redirectError(ProcessBuilder.Redirect.DISCARD).start();
                Runtime.getRuntime().addShutdownHook(new Thread(p::destroy));
                BufferedReader r = new BufferedReader(new InputStreamReader(p.getInputStream(), StandardCharsets.UTF_8));
                String line;
                while ((line = r.readLine()) != null) {
                    String[] a = line.split("\t", -1);
                    if (a.length < 4) { title = artist = app = ""; playing = false; continue; }
                    playing = a[0].equals("Playing");
                    title = a[1]; artist = a[2];
                    app = a[3].toLowerCase().contains("spotify") ? "Spotify" : "YouTube Music / inne";
                }
            } catch (Exception e) { e.printStackTrace(); }
        }, "mcvisuals-music");
        t.setDaemon(true);
        t.start();
    }

    public static String song() {
        if (title.isEmpty()) return "brak muzyki";
        return artist.isEmpty() ? title : artist + " - " + title;
    }
}
