# 王者荣耀 1v1 - 墨家机关道

Java Swing 实现的简化版 MOBA 1v1 推塔对战游戏，含 MySQL 用户注册/登录与战斗日志。

## 环境要求

- JDK 21+
- MySQL 8.x（本地启动）

## 数据库配置

1. 启动 MySQL
2. 修改 `src/com/wzry/db/DatabaseConfig.java` 中的密码，或设置环境变量：

```powershell
$env:WZRY_DB_PASSWORD = "你的MySQL密码"
```

3. 也可手动执行 `sql/init.sql` 建库建表（程序启动时会自动建表）

## 编译与运行

```powershell
cd d:\code\Java\wzry
javac -encoding UTF-8 -cp "lib\mysql-connector-j-8.3.0.jar" -d out (Get-ChildItem -Recurse -Filter *.java src | ForEach-Object { $_.FullName })
java -cp "out;lib\mysql-connector-j-8.3.0.jar" com.wzry.Main
```

IntelliJ IDEA 可直接打开项目，模块已引用 `lib/mysql-connector-j-8.3.0.jar`。

## 功能概览

- 用户注册 / 登录（密码 SHA-256 存储）
- 6 名英雄选择（一行六列，3:4 头像）
- 1v1 人机对战：推塔、刷兵、装备、AI
- 局内击杀/死亡显示，对局结束写入战斗日志
- 主菜单查看历史战绩

## 操作说明

| 按键 | 功能 |
|------|------|
| WASD | 移动 |
| J | 普攻 |
| K | 技能 |
| B | 回城 |
| R | 结算页返回首页 |

## 项目结构

```
src/com/wzry/     游戏源码
src/sprites/      图片资源
sql/              数据库脚本
lib/              MySQL JDBC 驱动
```
