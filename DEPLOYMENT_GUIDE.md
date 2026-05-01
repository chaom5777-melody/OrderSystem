# OrderSystem 启动说明

这份说明是给没有部署经验的使用者准备的。  
目标很简单：把项目在当前电脑上跑起来，并能看到主要功能。

这个项目主要包括 3 个部分：

1. 后端接口
2. 管理后台网页
3. 微信小程序端

## 1. 先安装这些软件

请先安装下面这些软件：

1. Java 17  
   <https://adoptium.net/temurin/releases/?version=17>
2. Maven  
   <https://maven.apache.org/install.html>
3. Node.js  
   <https://nodejs.org/en/download>
4. MySQL 8  
   <https://dev.mysql.com/downloads/installer/>
5. Redis  
   如果当前电脑已经能用 `redis-server.exe`，就继续使用现有版本。  
   参考：<https://redis.io/docs/latest/operate/oss_and_stack/install/archive/install-redis/install-redis-on-windows/>
6. 微信开发者工具  
   <https://developers.weixin.qq.com/miniprogram/dev/devtools/download.html>

说明：

- 当前仓库不包含 `frontend-admin/node_modules`
- 第一次启动管理后台前，必须先执行 `npm install` 下载前端依赖

## 2. 安装后先检查一下

打开 PowerShell，输入：

```powershell
java -version
mvn -v
node -v
npm -v
mysql --version
```

如果这些命令都能正常显示版本号，就可以继续。

如果 Redis 已经装好，也可以检查一下：

```powershell
Test-NetConnection 127.0.0.1 -Port 6379
```

## 3. 先启动 MySQL 和 Redis

后端运行前，这两个必须先启动。

只需要确认：

- MySQL 正在运行，端口是 `3306`
- Redis 正在运行，端口是 `6379`

## 4. 先改本地私密配置

推荐直接修改项目根目录的 `.env` 文件。这个文件已经被 `.gitignore` 忽略，不会上传到 GitHub。

- `.env`

请重点检查下面这些内容：

```dotenv
DB_HOST=localhost
DB_PORT=3306
DB_NAME=ordersystem
DB_USERNAME=root
DB_PASSWORD=your_mysql_password

REDIS_HOST=localhost
REDIS_PORT=6379
REDIS_PASSWORD=
```

至少要确认这几项：

1. MySQL 用户名是不是 `root`
2. MySQL 密码是不是当前电脑上的真实密码
3. Redis 地址是不是 `127.0.0.1`
4. Redis 端口是不是 `6379`
5. 如果 Redis 设置了密码，就要补上对应密码

`.\run-backend.bat` 会优先读取根目录 `.env` 里的这些变量，然后再启动后端。  
仓库里的 `application-*.yml` 只保留变量占位，不再保存真实密码。

## 5. 创建数据库

打开 PowerShell，输入：

```powershell
mysql -uroot -p
```

然后输入当前电脑上的 MySQL 密码。

进入 MySQL 后执行：

```sql
CREATE DATABASE ordersystem CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

执行完后输入：

```sql
exit
```

## 6. 导入数据库脚本

在项目根目录执行：

```powershell
mysql -uroot -p ordersystem < database/rebuild_local_ordersystem.sql
```

如果没有报错，就说明数据库准备好了。

## 7. 启动后端

在项目根目录执行：

```powershell
.\run-backend.bat
```

启动成功后，打开浏览器访问：

- <http://127.0.0.1:8082/swagger-ui.html>

如果这个页面能打开，说明后端已经启动成功。

## 8. 启动管理后台网页

再打开一个新的 PowerShell 窗口，执行：

```powershell
cd frontend-admin
npm install
npm run dev
```

说明：

- `npm install` 用来下载前端依赖，第一次必须执行
- 如果依赖已经下载过，后续再次启动通常只需要执行 `npm run dev`

启动成功后，打开浏览器访问：

- <http://127.0.0.1:3000>

如果页面能打开，说明管理后台已经成功。

## 9. 打开微信小程序端

这一步用于查看小程序界面。

### 9.1 打开微信开发者工具

安装好微信开发者工具后，先登录。

### 9.2 导入小程序项目

在微信开发者工具里：

1. 点击“导入项目”
2. 选择项目里的 `frontend-user/` 文件夹
3. 项目名称可以自己填写，比如 `OrderSystem`
4. 点击“导入”

### 9.3 检查小程序接口地址

打开这个文件：

- `frontend-user/utils/config.js`

会看到：

```js
const API_HOST = 'http://127.0.0.1:8082';
```

这表示小程序默认请求当前电脑上的后端。

如果后端就是在当前电脑上运行，这里通常不用改。  
如果后端在别的电脑上运行，就把它改成那台电脑的真实 IP 地址，例如：

```js
const API_HOST = 'http://192.168.1.100:8082';
```

### 9.4 怎么判断是不是成功了

如果满足下面这些情况，就说明小程序端已经能看了：

1. 微信开发者工具里能正常打开页面
2. 页面不是空白
3. 能看到菜单、商品、订单、个人中心等页面
4. 控制台没有持续报接口错误

## 10. 最后能看到的内容

如果前面的步骤都完成了，就可以查看这三部分：

1. 后端接口文档  
   <http://127.0.0.1:8082/swagger-ui.html>
2. 管理后台网页  
   <http://127.0.0.1:3000>
3. 微信小程序界面  
   在微信开发者工具里打开 `frontend-user/`

## 11. 如果启动失败，先检查这几项

1. MySQL 有没有启动
2. Redis 有没有启动
3. `.env` 里的 MySQL 密码是不是写对了
4. `.env` 里的 Redis 地址和端口是不是写对了
5. 数据库 `ordersystem` 有没有创建成功
6. 数据库脚本有没有导入成功
7. `8082` 端口有没有被别的软件占用
8. `3000` 端口有没有被别的软件占用
9. 小程序里的 `API_HOST` 有没有写对
