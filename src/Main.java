import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

public class Main {
    public static void main(String[] args) throws Exception {
        int port = 8090;
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);

        server.createContext("/", new RootHandler());
        server.setExecutor(null);
        server.start();
        System.out.println("DJI Cloud API quickstart server running at http://localhost:" + port + "/");
    }

    static class RootHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String html = "" +
                    "<!DOCTYPE html>" +
                    "<html lang=\"zh-CN\">" +
                    "<head>" +
                    "  <meta charset=\"UTF-8\" />" +
                    "  <meta name=\"viewport\" content=\"width=device-width, initial-scale=1\" />" +
                    "  <title>DJI Cloud API 连接测试</title>" +
                    "  <style>" +
                    "    body{font-family: system-ui,Segoe UI,Helvetica,Arial,sans-serif;padding:24px;background:#0b1020;color:#eef;}" +
                    "    .card{max-width:800px;margin:auto;background:#121a36;border:1px solid #263058;border-radius:12px;padding:24px;box-shadow:0 6px 24px rgba(0,0,0,.35);}" +
                    "    h1{margin-top:0;font-size:22px;}" +
                    "    label{display:block;margin:12px 0 6px;color:#b8c7ff;}" +
                    "    input[type=text]{width:100%;padding:10px 12px;border-radius:8px;border:1px solid #2e3a68;background:#0e1530;color:#eaf;outline:none}" +
                    "    .row{display:grid;grid-template-columns:1fr 1fr;gap:12px} .row .col{min-width:0} .muted{color:#93a1d1;font-size:13px}" +
                    "    button{margin-top:16px;padding:10px 14px;border-radius:8px;border:1px solid #4b66ff;background:#3351ff;color:white;cursor:pointer}" +
                    "    button.secondary{background:#243159;border-color:#3a4c8a} .ok{color:#40dd88} .err{color:#ff6b6b}" +
                    "    pre{background:#0e1530;border-radius:8px;padding:12px;white-space:pre-wrap;color:#cde;border:1px solid #23305c}"
                    +
                    "  </style>" +
                    "</head>" +
                    "<body>" +
                    "  <div class=\"card\">" +
                    "    <h1>DJI Cloud API 连接测试（Mavic 3E）</h1>" +
                    "    <p class=\"muted\">说明：在 DJI Pilot 2 控制器的“开放平台”中，配置并打开此页面的地址后，可在此页面完成 License 校验，并尝试从 Pilot 2 读取本地 Token，仅用于连通性验证。</p>" +
                    "    <div class=\"row\">" +
                    "      <div class=\"col\">" +
                    "        <label>App ID</label>" +
                    "        <input id=\"appId\" type=\"text\" placeholder=\"请输入 App ID\" />" +
                    "      </div>" +
                    "      <div class=\"col\">" +
                    "        <label>App Key</label>" +
                    "        <input id=\"appKey\" type=\"text\" placeholder=\"请输入 App Key\" />" +
                    "      </div>" +
                    "    </div>" +
                    "    <label>App License（基础 License）</label>" +
                    "    <input id=\"license\" type=\"text\" placeholder=\"请输入 License\" />" +
                    "    <p class=\"muted\">提示：信息仅在本地浏览器内存中使用，不会提交到服务器。</p>" +
                    "    <div>" +
                    "      <button id=\"btnVerify\">1) 验证 License</button>" +
                    "      <button id=\"btnGetToken\" class=\"secondary\">2) 读取本地 Token（可选）</button>" +
                    "    </div>" +
                    "    <h3>输出</h3>" +
                    "    <pre id=\"log\">等待操作…</pre>" +
                    "  </div>" +
                    "  <script>" +
                    "  const log = (msg, cls='') => {" +
                    "    const el = document.getElementById('log');" +
                    "    el.innerHTML = msg;" +
                    "    el.className = cls;" +
                    "  };" +
                    "  const getBridge = () => window.djiBridge || window.djiJSBridge || window.bridge;" +
                    "  document.getElementById('btnVerify').onclick = async () => {" +
                    "    const bridge = getBridge();" +
                    "    if (!bridge || !bridge.platformVerifyLicense) {" +
                    "      log('未检测到 DJI JSBridge 或 platformVerifyLicense 接口。请在 DJI Pilot 2 的开放平台中打开此页面。', 'err');" +
                    "      return;" +
                    "    }" +
                    "    const appId = document.getElementById('appId').value.trim();" +
                    "    const appKey = document.getElementById('appKey').value.trim();" +
                    "    const license = document.getElementById('license').value.trim();" +
                    "    try {" +
                    "      log('正在校验 License…');" +
                    "      const res = await bridge.platformVerifyLicense(appId, appKey, license);" +
                    "      log('License 校验成功：'+ JSON.stringify(res), 'ok');" +
                    "    } catch (e) {" +
                    "      log('License 校验失败：' + (e && e.message ? e.message : e), 'err');" +
                    "    }" +
                    "  };" +
                    "  document.getElementById('btnGetToken').onclick = async () => {" +
                    "    const bridge = getBridge();" +
                    "    if (!bridge || !bridge.apiGetToken) {" +
                    "      log('未检测到 apiGetToken 接口，请确认已在 Pilot 2 中加载 API 模块。', 'err');" +
                    "      return;" +
                    "    }" +
                    "    try {" +
                    "      log('尝试读取 Pilot 2 本地 Token…');" +
                    "      const token = await bridge.apiGetToken();" +
                    "      log('读取成功：' + JSON.stringify(token), 'ok');" +
                    "    } catch (e) {" +
                    "      log('读取 Token 失败：' + (e && e.message ? e.message : e) + '\\n提示：请先完成 License 校验，并确保 API 模块已加载。', 'err');" +
                    "    }" +
                    "  };" +
                    "  </script>" +
                    "</body>" +
                    "</html>";

            byte[] bytes = html.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().add("Content-Type", "text/html; charset=UTF-8");
            exchange.sendResponseHeaders(200, bytes.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(bytes);
            }
        }
    }
}