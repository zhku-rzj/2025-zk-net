import java.awt.*;
import java.awt.event.*;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.Timer;
import java.util.TimerTask;
import javax.swing.*;

public class CampusNetworkAutoLogin {
    private static final String BASE_LOGIN_URL = "http://192.16.99.5/webauth.do";
    private static final String TEST_URL = "http://connect.rom.miui.com/generate_204";

    private static final Map<String, String> URL_PARAMS = new HashMap<String, String>() {{
        put("wlanacip", "192.16.99.2");
        put("wlanacname", "zkbras1");
        put("wlanuserip", "10.40.119.50");
        put("mac", "d4:93:90:1c:1b:e8");
        put("vlan", "3836");
        put("url", "http://1.1.1.1");
    }};

    private String username;
    private String password;
    private Timer timer;
    private boolean monitoring = false;

    private JFrame frame;
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JCheckBox saveCheckBox;
    private JSpinner intervalSpinner;
    private JComboBox<String> intervalUnitCombo;
    private JButton startButton;
    private JTextArea logArea;
    private JLabel statusLabel;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                // 使用默认外观
            }
            new CampusNetworkAutoLogin().createAndShowGUI();
        });
    }

    private void createAndShowGUI() {
        frame = new JFrame("校园网自动登录");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(500, 450);
        frame.setResizable(false);
        frame.setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // 标题
        JLabel titleLabel = new JLabel("校园网自动登录工具", SwingConstants.CENTER);
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 18));
        titleLabel.setForeground(new Color(0, 102, 204));
        mainPanel.add(titleLabel, BorderLayout.NORTH);

        // 中间输入面板
        JPanel inputPanel = new JPanel(new GridBagLayout());
        inputPanel.setBorder(BorderFactory.createTitledBorder("登录信息"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 1;
        inputPanel.add(new JLabel("账号:"), gbc);

        gbc.gridx = 1;
        gbc.gridy = 0;
        gbc.weightx = 1.0;
        usernameField = new JTextField(20);
        inputPanel.add(usernameField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0;
        inputPanel.add(new JLabel("密码:"), gbc);

        gbc.gridx = 1;
        gbc.gridy = 1;
        gbc.weightx = 1.0;
        passwordField = new JPasswordField(20);
        inputPanel.add(passwordField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        gbc.weightx = 0;
        saveCheckBox = new JCheckBox("记住账号密码（保存到本地文件）", true);
        inputPanel.add(saveCheckBox, gbc);

        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 1;
        gbc.weightx = 0;
        gbc.insets = new Insets(8, 5, 5, 5);
        inputPanel.add(new JLabel("检测间隔:"), gbc);

        gbc.gridx = 1;
        gbc.gridy = 3;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(8, 5, 5, 5);
        JPanel intervalPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        SpinnerNumberModel spinnerModel = new SpinnerNumberModel(4, 1, 60, 1);
        intervalSpinner = new JSpinner(spinnerModel);
        intervalSpinner.setPreferredSize(new Dimension(60, 25));
        intervalPanel.add(intervalSpinner);

        intervalUnitCombo = new JComboBox<>(new String[]{"秒", "分钟", "小时"});
        intervalUnitCombo.setPreferredSize(new Dimension(70, 25));
        intervalPanel.add(intervalUnitCombo);
        inputPanel.add(intervalPanel, gbc);

        mainPanel.add(inputPanel, BorderLayout.CENTER);

        // 按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 5));
        startButton = new JButton("开始监控");
        startButton.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        startButton.setPreferredSize(new Dimension(120, 35));
        startButton.setBackground(new Color(0, 153, 76));
        startButton.setForeground(Color.WHITE);
        startButton.setFocusPainted(false);
        startButton.addActionListener(e -> toggleMonitoring());

        JButton clearLogButton = new JButton("清空日志");
        clearLogButton.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        clearLogButton.addActionListener(e -> logArea.setText(""));

        buttonPanel.add(startButton);
        buttonPanel.add(clearLogButton);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        // 日志面板
        JPanel logPanel = new JPanel(new BorderLayout());
        logPanel.setBorder(BorderFactory.createTitledBorder("运行日志"));
        logArea = new JTextArea(8, 40);
        logArea.setEditable(false);
        logArea.setFont(new Font("Consolas", Font.PLAIN, 12));
        logArea.setBackground(new Color(245, 245, 245));
        JScrollPane scrollPane = new JScrollPane(logArea);
        logPanel.add(scrollPane, BorderLayout.CENTER);

        // 状态栏
        statusLabel = new JLabel("就绪 - 请输入账号密码后点击\"开始监控\"");
        statusLabel.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        statusLabel.setForeground(new Color(102, 102, 102));
        statusLabel.setBorder(BorderFactory.createEmptyBorder(5, 0, 0, 0));

        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.add(logPanel, BorderLayout.CENTER);
        bottomPanel.add(statusLabel, BorderLayout.SOUTH);
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        frame.add(mainPanel);
        frame.setVisible(true);

        // 加载保存的账号密码
        loadSavedCredentials();
    }

    private void loadSavedCredentials() {
        String[] credentials = ConfigManager.loadCredentials();
        if (credentials != null) {
            usernameField.setText(credentials[0]);
            passwordField.setText(credentials[1]);
            saveCheckBox.setSelected(true);
            appendLog("已加载保存的账号信息");
        }

        int savedIntervalMs = ConfigManager.loadInterval();
        if (savedIntervalMs > 0) {
            int[] parts = msToIntervalParts(savedIntervalMs);
            intervalSpinner.setValue(parts[0]);
            intervalUnitCombo.setSelectedIndex(parts[1]);
            appendLog("已加载保存的检测间隔设置");
        }
    }

    private void toggleMonitoring() {
        if (monitoring) {
            stopMonitoring();
        } else {
            startMonitoring();
        }
    }

    private void startMonitoring() {
        String inputUsername = usernameField.getText().trim();
        String inputPassword = new String(passwordField.getPassword()).trim();

        if (inputUsername.isEmpty() || inputPassword.isEmpty()) {
            JOptionPane.showMessageDialog(frame, "请输入账号和密码", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }

        this.username = inputUsername;
        this.password = inputPassword;
        int intervalMs = getIntervalMs();

        // 保存账号密码和间隔设置
        if (saveCheckBox.isSelected()) {
            try {
                ConfigManager.saveCredentials(username, password, intervalMs);
                appendLog("账号密码和检测间隔已保存到本地文件");
            } catch (IOException e) {
                appendLog("保存设置失败: " + e.getMessage());
            }
        }

        // 禁用输入
        usernameField.setEnabled(false);
        passwordField.setEnabled(false);
        saveCheckBox.setEnabled(false);
        intervalSpinner.setEnabled(false);
        intervalUnitCombo.setEnabled(false);
        startButton.setText("停止监控");
        startButton.setBackground(new Color(204, 0, 0));
        statusLabel.setText("监控运行中...");
        statusLabel.setForeground(new Color(0, 153, 76));
        monitoring = true;

        // 启动定时任务
        timer = new Timer();
        timer.scheduleAtFixedRate(new NetworkCheckTask(), 0, intervalMs);
        appendLog("校园网自动重连程序已启动，检测间隔: " + formatInterval(intervalMs));
    }

    private void stopMonitoring() {
        if (timer != null) {
            timer.cancel();
            timer = null;
        }
        monitoring = false;

        usernameField.setEnabled(true);
        passwordField.setEnabled(true);
        saveCheckBox.setEnabled(true);
        intervalSpinner.setEnabled(true);
        intervalUnitCombo.setEnabled(true);
        startButton.setText("开始监控");
        startButton.setBackground(new Color(0, 153, 76));
        statusLabel.setText("监控已停止");
        statusLabel.setForeground(new Color(102, 102, 102));
        appendLog("监控已停止");
    }

    private void appendLog(String message) {
        String timestamp = new java.text.SimpleDateFormat("HH:mm:ss").format(new java.util.Date());
        SwingUtilities.invokeLater(() -> {
            logArea.append("[" + timestamp + "] " + message + "\n");
            logArea.setCaretPosition(logArea.getDocument().getLength());
        });
    }

    private int getIntervalMs() {
        int value = (int) intervalSpinner.getValue();
        int unitIndex = intervalUnitCombo.getSelectedIndex();
        switch (unitIndex) {
            case 0: return value * 1000;
            case 1: return value * 60 * 1000;
            case 2: return value * 60 * 60 * 1000;
            default: return value * 1000;
        }
    }

    private int[] msToIntervalParts(int ms) {
        if (ms % (60 * 60 * 1000) == 0) {
            return new int[]{ms / (60 * 60 * 1000), 2};
        } else if (ms % (60 * 1000) == 0) {
            return new int[]{ms / (60 * 1000), 1};
        } else {
            return new int[]{ms / 1000, 0};
        }
    }

    private String formatInterval(int ms) {
        int[] parts = msToIntervalParts(ms);
        String[] units = {"秒", "分钟", "小时"};
        return parts[0] + " " + units[parts[1]];
    }

    class NetworkCheckTask extends TimerTask {
        @Override
        public void run() {
            try {
                if (!isNetworkAvailable()) {
                    appendLog("检测到网络断开，尝试重新登录...");
                    boolean success = loginToCampusNetwork();
                    appendLog(success ? "登录成功" : "登录失败");
                }
            } catch (Exception e) {
                appendLog("发生错误: " + e.getMessage());
            }
        }

        private boolean isNetworkAvailable() {
            try {
                HttpURLConnection connection = (HttpURLConnection) new URL(TEST_URL).openConnection();
                connection.setRequestMethod("GET");
                connection.setConnectTimeout(3000);
                connection.setReadTimeout(3000);
                connection.connect();
                return connection.getResponseCode() == 204;
            } catch (IOException e) {
                return false;
            }
        }

        private boolean loginToCampusNetwork() {
            HttpURLConnection conn = null;
            try {
                StringBuilder loginUrl = new StringBuilder(BASE_LOGIN_URL);
                loginUrl.append("?");
                for (Map.Entry<String, String> entry : URL_PARAMS.entrySet()) {
                    loginUrl.append(entry.getKey());
                    loginUrl.append("=");
                    loginUrl.append(URLEncoder.encode(entry.getValue(), StandardCharsets.UTF_8.name()));
                    loginUrl.append("&");
                }
                loginUrl.deleteCharAt(loginUrl.length() - 1);

                Map<String, String> formFields = new HashMap<>();
                formFields.put("loginType", "");
                formFields.put("auth_type", "0");
                formFields.put("isBindMac1", "0");
                formFields.put("pageid", "1");
                formFields.put("templatetype", "1");
                formFields.put("listbindmac", "0");
                formFields.put("recordmac", "0");
                formFields.put("isRemind", "1");
                formFields.put("loginTimes", "");
                formFields.put("groupId", "");
                formFields.put("distoken", "");
                formFields.put("echostr", "");
                formFields.put("isautoauth", "");
                formFields.put("mobile", "");
                formFields.put("userId", username);
                formFields.put("passwd", password);
                formFields.put("remInfo", "on");

                StringBuilder postData = new StringBuilder();
                for (Map.Entry<String, String> entry : formFields.entrySet()) {
                    if (postData.length() > 0) postData.append("&");
                    postData.append(entry.getKey());
                    postData.append("=");
                    postData.append(URLEncoder.encode(entry.getValue(), StandardCharsets.UTF_8.name()));
                }

                byte[] postDataBytes = postData.toString().getBytes(StandardCharsets.UTF_8);

                conn = (HttpURLConnection) new URL(loginUrl.toString()).openConnection();
                conn.setRequestMethod("POST");
                conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");
                conn.setRequestProperty("Content-Length", String.valueOf(postDataBytes.length));
                conn.setDoOutput(true);
                conn.setConnectTimeout(5000);
                conn.setReadTimeout(5000);

                conn.setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/135.0.0.0 Safari/537.36 Edg/135.0.0.0");
                conn.setRequestProperty("Accept", "text/html,application/xhtml+xml,application/xml;q=0.9,image/avif,image/webp,image/apng,*/*;q=0.8,application/signed-exchange;v=b3;q=0.7");
                conn.setRequestProperty("Accept-Language", "zh-CN,zh;q=0.9,en;q=0.8,en-GB;q=0.7,en-US;q=0.6");
                conn.setRequestProperty("Cache-Control", "max-age=0");
                conn.setRequestProperty("Connection", "keep-alive");
                conn.setRequestProperty("Origin", "http://192.16.99.5");
                conn.setRequestProperty("Referer", loginUrl.toString());
                conn.setRequestProperty("Upgrade-Insecure-Requests", "1");

                try (OutputStream os = conn.getOutputStream()) {
                    os.write(postDataBytes);
                }

                int responseCode = conn.getResponseCode();
                if (responseCode == HttpURLConnection.HTTP_OK) {
                    try (BufferedReader in = new BufferedReader(
                            new InputStreamReader(conn.getInputStream()))) {
                        String line;
                        StringBuilder response = new StringBuilder();
                        while ((line = in.readLine()) != null) {
                            response.append(line);
                        }
                        return !response.toString().contains("认证失败") &&
                                !response.toString().contains("密码错误");
                    }
                }
                return false;
            } catch (Exception e) {
                appendLog("登录过程中发生错误: " + e.getMessage());
                return false;
            } finally {
                if (conn != null) {
                    conn.disconnect();
                }
            }
        }
    }
}