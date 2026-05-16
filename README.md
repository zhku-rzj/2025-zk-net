# 校园网自动登录工具

仲恺农业工程学院校园网自动登录/重连工具，基于 Java Swing 开发图形界面，支持账号密码保存与自定义检测间隔。

## 功能特性

- **自动重连**：定时检测网络状态，断网时自动重新登录校园网
- **图形界面**：基于 Java Swing 的可视化操作界面
- **账号密码保存**：勾选"记住账号密码"后，凭证保存到本地文件，下次启动自动填充
- **自定义检测间隔**：支持 1 秒 ~ 1 小时的检测间隔设置（秒/分钟/小时）
- **实时日志**：界面内实时显示网络检测与登录状态日志

## 环境要求

- JDK 21 及以上
- Windows 操作系统


## 使用说明

1. 启动程序后，在界面中输入校园网**账号**和**密码**
2. 设置**检测间隔**（数值 + 单位：秒/分钟/小时），默认 4 秒
3. 如需下次自动填充，勾选**"记住账号密码"**
4. 点击**"开始监控"**，程序将按设定间隔检测网络状态
5. 检测到断网时自动尝试登录，日志区域会实时显示状态
6. 点击**"停止监控"**可随时停止

## 配置文件

账号密码和检测间隔设置保存在用户主目录下：

```
~/.zhkunet/config.properties
```

文件内容示例：

```properties
#Campus Network Auto Login Config
username=你的账号
password=你的密码
intervalMs=4000
```

## 项目结构

```
zhkuNet/
├── src/
│   ├── CampusNetworkAutoLogin.java   # 主程序（GUI + 网络检测 + 登录逻辑）
│   ├── ConfigManager.java            # 配置文件读写管理
│   └── META-INF/
│       └── MANIFEST.MF               # JAR 清单文件
├── CampusNetworkAutoLogin.jar        # 可运行 JAR 包
└── dist/                             # jpackage 打包输出目录
    └── CampusNetworkAutoLogin/
        ├── CampusNetworkAutoLogin.exe
        ├── app/
        │   └── CampusNetworkAutoLogin.jar
        └── runtime/                  # 内嵌 JRE
```

## 注意事项

- 本工具针对仲恺农业工程学院校园网认证系统开发，其他学校可能需要修改登录 URL 和表单参数
- 密码以明文形式保存在本地配置文件中，请注意电脑安全
- 如需修改网络参数（如 `wlanacip`、`wlanuserip` 等），请编辑 `CampusNetworkAutoLogin.java` 中的 `URL_PARAMS`
