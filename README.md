# OrderSystem

这是一个点餐系统项目。  
运行后可以查看 3 个部分：

1. 后端接口
2. 管理后台网页
3. 微信小程序端

## 项目预览

项目运行截图

### 管理后台
订单管理：
![订单管理页面](f232e5b2f134145d6cbbca24b11091f.png)
商品管理：
![商品管理页面](c9b26daf5cfdf33a8bcb89ea0e5127c.png)
统计详情：
![统计详情页面](57b9c7a1ad9f6901ecaaafc0e394d28.png)
### 微信小程序
小程序首页：
![微信小程序首页](1f74717679610895c7ec5f1ec67f038.png)
点单界面：
![微信小程序点单界面](a172fa17704fb95a48c7b66f0facbd3.png)
## 需要先安装的软件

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
- 第一次启动管理后台前，必须先执行 `npm install`

## 最短启动步骤

1. 启动 `MySQL` 和 `Redis`
2. 修改后端数据库和 Redis 配置
3. 创建数据库 `ordersystem`
4. 导入数据库脚本
5. 启动后端
6. 启动管理后台
7. 用微信开发者工具导入小程序源码

### 1. 先改本地私密配置

建议先修改项目根目录的 `.env` 文件。

- `.env`

重点确认：

- MySQL 用户名和密码
- Redis 地址、端口、密码

### 2. 创建数据库

先打开 PowerShell，输入：

```powershell
mysql -uroot -p
```

然后执行：

```sql
CREATE DATABASE ordersystem CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

### 3. 导入数据库

在项目根目录执行：

```powershell
mysql -uroot -p ordersystem < database/rebuild_local_ordersystem.sql
```

### 4. 启动后端

在项目根目录执行：

```powershell
.\run-backend.bat
```

后端启动成功后，打开：

- <http://127.0.0.1:8082/swagger-ui.html>

### 5. 启动管理后台

再打开一个新的 PowerShell 窗口，执行：

```powershell
cd frontend-admin
npm install
npm run dev
```

其中：

- `npm install` 是下载前端依赖，第一次必须执行
- 如果已经下载过依赖，后面再次启动时一般只需要执行 `npm run dev`

前端启动成功后，打开：

- <http://127.0.0.1:3000>

### 6. 打开微信小程序

1. 打开微信开发者工具
2. 导入 `frontend-user/`
3. 如果后端地址不对，修改 `frontend-user/utils/config.js`

默认接口地址是：

```js
const API_HOST = 'http://127.0.0.1:8082';
```

## 默认查看方式

- 后端接口文档：<http://127.0.0.1:8082/swagger-ui.html>
- 管理后台：<http://127.0.0.1:3000>
- 微信小程序：微信开发者工具导入 `frontend-user/`

## 项目目录

- `backend/`：后端服务
- `frontend-admin/`：管理后台前端
- `frontend-user/`：微信小程序源码
- `database/`：数据库脚本
- `docs/`：文档
- `uploads/`：上传文件目录

## 详细说明

更详细的启动说明和排错方法请看：

- [DEPLOYMENT_GUIDE.md](D:\OrderSystem\DEPLOYMENT_GUIDE.md)
