# AI出行小助手实施任务列表（简化版）

## 开发策略说明

本任务列表采用"简化架构"策略：
- **第一阶段（核心服务）**: 部署MaxKB、PostgreSQL、Redis、Nginx等核心服务
- **第二阶段（前端开发）**: 开发React前端，使用SSE+HTTP与MaxKB通信
- **第三阶段（数据增强）**: 添加n8n和RSSHub实现旅游资讯自动采集（可选）
- **资源优化**: 针对2核2G服务器进行内存优化，配置swap，设置容器内存限制

**架构简化说明**:
- ✅ 完全依赖MaxKB，无需开发FastAPI后端
- ✅ 使用MaxKB的Function Calling直接调用第三方API（高德地图等）
- ✅ 前端使用SSE流式接收，HTTP发送消息
- ✅ 开发周期缩短50%，维护成本降低

**重要说明**: n8n和RSSHub是可选的增强功能，用于丰富知识库内容。

## 任务列表

- [ ] 1. 环境准备与基础设施搭建
  - 在本地或服务器上安装1Panel管理面板
  - 配置Docker和Docker Compose环境
  - 创建项目目录结构 `/opt/ai-travel-assistant`
  - 准备 `.env` 环境变量模板文件
  - _需求: 6.7_

- [ ] 2. 部署MaxKB核心服务（第一阶段）
  - 在华为云服务器(113.44.148.215)上安装1Panel管理面板
  - 通过1Panel安装Docker和Docker Compose
  - 配置2GB swap虚拟内存（应对2GB物理内存限制）
  - 编写 `docker-compose.yml` 配置文件，包含MaxKB、PostgreSQL、Redis、Nginx服务
  - 配置内存限制（第一阶段总计<1.2GB）：PostgreSQL(256M)、Redis(128M)、MaxKB(512M)、Nginx(64M)
  - 配置MaxKB连接DeepSeek API（生产环境）或Ollama（开发测试）
  - 配置Nginx反向代理，统一入口访问
  - 通过1Panel启动核心服务容器
  - 验证MaxKB Web界面可访问（http://113.44.148.215:8080）
  - 配置PostgreSQL数据库初始化脚本
  - 配置Redis缓存连接和LRU淘汰策略
  - 监控内存使用情况，确保系统稳定
  - _需求: 6.1, 6.2, 6.5, 6.6_

- [ ] 2.1 部署n8n和RSSHub服务（第二阶段，核心功能完成后）
  - 更新 `docker-compose.yml`，添加n8n和RSSHub服务
  - 配置n8n内存限制（384M）和RSSHub内存限制（256M）
  - 部署n8n工作流自动化平台（端口5678）
  - 部署RSSHub资讯聚合服务（端口1200）
  - 验证n8n可访问（http://113.44.148.215:5678）
  - 验证RSSHub可访问（http://113.44.148.215:1200）
  - 更新Nginx配置，添加n8n和RSSHub的反向代理
  - 监控总内存使用（应<1.7GB），确保不影响核心服务
  - _需求: 6.5, 6.8, 6.9_

- [ ] 3. 配置MaxKB的Function Calling（替代MCP服务开发）
  - 在MaxKB应用中配置Function Calling功能
  - 定义地理路径查询函数（调用高德地图API）
    - 函数名: search_location, plan_route, get_weather
    - 参数: city, address, origin, destination等
  - 定义景点查询函数（调用高德POI API）
    - 函数名: search_attractions, get_attraction_detail
    - 参数: city, category, keyword等
  - 定义交通查询函数（调用聚合数据API）
    - 函数名: search_trains, search_flights
    - 参数: from_city, to_city, date等
  - 定义美食查询函数（调用高德POI API）
    - 函数名: search_restaurants
    - 参数: city, cuisine, budget等
  - 定义住宿查询函数（调用高德POI API）
    - 函数名: search_hotels
    - 参数: city, star_rating, price_range等
  - 配置API密钥和端点
  - 测试Function Calling是否正常工作
  - _需求: 1.1-5.6, 6.3_
  - _说明: 使用MaxKB内置的Function Calling，无需开发FastAPI服务_


- [ ] 4. 配置大模型和知识库
  - 在MaxKB中配置DeepSeek-V3 API（生产环境推荐）
  - 或在服务器上安装Ollama + Qwen2.5:7B（开发测试，需额外内存）
  - 在MaxKB中创建"旅游资讯库"知识库
  - 配置知识库的向量模型和检索参数
  - 编写系统提示词模板（旅行助手角色定义）
  - 测试大模型的基础对话功能
  - 验证大模型能够理解旅行相关查询
  - 测试知识库检索功能
  - _需求: 6.2, 6.4_

- [ ] 5. 优化MaxKB的Prompt工程
  - 编写系统提示词，定义AI助手角色和能力
  - 说明可用的Function Calling函数列表
  - 定义行程规划的输出格式（JSON结构）
  - 添加示例对话，提高理解准确度
  - 配置温度参数和最大token数
  - 测试不同查询场景的响应质量
  - 根据测试结果优化Prompt
  - _需求: 6.1, 6.2, 6.4, 6.5_
  - _说明: MaxKB自动处理Function Calling的编排和调用_

- [ ] 6. 配置错误处理和降级策略
  - 在MaxKB中配置Function Calling超时时间
  - 配置API调用失败的重试策略
  - 在Prompt中添加降级处理说明
  - 测试API失败时的系统响应
  - 配置错误日志记录
  - 在1Panel中配置告警规则
  - _需求: 8.1, 8.2, 8.3, 8.4_
  - _说明: MaxKB自动处理Function Calling的错误和降级_

- [ ] 7. 配置n8n工作流自动化（可选，在任务2.1完成后执行）
  - 访问n8n管理界面并完成初始化配置
  - 配置n8n环境变量（MaxKB API Token、知识库ID等）
  - 创建"旅游资讯采集"工作流：RSSHub → 数据处理 → MaxKB知识库
  - 配置Cron触发器（每天早上8点执行）
  - 添加HTTP Request节点获取RSSHub数据（马蜂窝、穷游、携程等）
  - 添加Function节点处理和清洗数据
  - 添加去重检查逻辑（避免重复写入）
  - 添加HTTP Request节点将数据写入MaxKB知识库
  - 创建"景点数据采集"工作流：高德API → 数据清洗 → PostgreSQL
  - 配置Cron触发器（每周日凌晨2点执行）
  - 测试工作流执行并查看日志
  - 配置工作流失败告警通知
  - 监控n8n执行对系统资源的影响
  - _需求: 2.1, 2.2, 6.5, 6.8, 6.9_

- [ ] 7.1 配置RSSHub数据源（可选，在任务2.1完成后执行）
  - 测试RSSHub服务是否正常运行
  - 配置马蜂窝游记RSS源（/mafengwo/note）
  - 配置穷游折扣RSS源（/qyer/lastmin/all）
  - 配置携程旅游资讯RSS源（/ctrip/travel）
  - 配置知乎旅游话题RSS源（/zhihu/topic/19551429）
  - 在n8n中测试各个RSS源的数据获取
  - 配置RSS数据的过滤和去重逻辑
  - 验证RSSHub缓存机制正常工作（减少内存占用）
  - _需求: 2.1, 2.2, 6.9_

- [ ] 7.2 配置Redis缓存策略
  - 配置Redis缓存连接池
  - 实现地理数据缓存（7天过期）
  - 实现景点信息缓存（24小时过期）
  - 实现天气数据缓存（3小时过期）
  - 实现餐厅和酒店信息缓存（24小时过期）
  - 实现缓存命中率监控
  - _需求: 9.1, 9.2_

- [ ] 8. 配置定时任务和数据同步（可选）
  - 创建RSSHub到MaxKB的同步脚本
  - 配置Linux crontab定时任务（每天8点同步）
  - 创建数据库备份脚本（每天凌晨3点）
  - 配置日志清理任务（每周日清理30天前日志）
  - 创建系统监控脚本（每小时记录资源使用）
  - 配置告警脚本（内存/磁盘超限时告警）
  - 测试所有定时任务是否正常执行
  - _需求: 6.5, 8.4_

- [ ] 9. 优化行程规划Prompt
  - 在Prompt中定义行程规划的步骤和逻辑
  - 说明如何整合多个Function Calling的结果
  - 定义行程方案的JSON输出格式
  - 添加地理位置优化的提示
  - 添加预算计算的说明
  - 添加时间规划的建议
  - 测试综合行程规划功能
  - _需求: 7.1, 7.2, 7.3, 7.4, 7.5, 7.6_
  - _说明: 由大模型自动完成数据整合和规划_

- [ ] 10. 配置Nginx反向代理
  - 编写Nginx配置文件
  - 配置MaxKB的反向代理规则
  - 配置SSE支持（用于流式响应）
  - 配置静态资源缓存
  - 配置前端静态文件服务
  - 配置请求日志记录
  - 将Nginx添加到docker-compose.yml
  - _需求: 6.7_

- [ ] 11. 配置安全性功能
  - 实现API密钥的环境变量管理
  - 实现用户请求的速率限制（100次/小时/用户）
  - 实现IP级别的速率限制（200次/小时/IP）
  - 实现用户输入的验证和过滤
  - 实现敏感数据的脱敏处理
  - 实现访问日志记录
  - _需求: 6.7, 9.3_

- [ ] 12. 系统测试与验证
  - 测试MaxKB Function Calling功能
  - 测试各个API接口的调用
  - 执行端到端测试（简单查询、景点推荐、交通查询、综合规划）
  - 测试前端与MaxKB的SSE通信
  - 执行性能测试（并发10用户，响应时间验证）
  - 修复测试中发现的问题
  - 验证所有功能正常工作
  - _需求: 1.1-9.3_


- [ ] 13. 配置1Panel监控和管理
  - 在1Panel中配置容器健康检查
  - 配置资源使用监控（CPU、内存、磁盘）
  - 配置告警规则（资源超限、服务异常）
  - 配置日志收集和查看
  - 配置自动重启策略
  - 创建服务管理文档
  - _需求: 6.7, 8.4_

- [ ] 14. 系统优化和性能调优
  - 配置swap虚拟内存（2GB）
  - 调整系统swappiness参数
  - 优化Docker容器内存限制
  - 配置PostgreSQL连接池和查询优化
  - 配置Redis LRU淘汰策略
  - 启用Nginx Gzip压缩
  - 配置静态资源缓存
  - 监控并优化API调用频率
  - 使用htop和docker stats监控资源使用
  - _需求: 9.1, 9.2, 9.3_

- [ ] 15. 编写部署和使用文档
  - 编写环境准备文档（1Panel安装、Docker配置）
  - 编写服务部署文档（docker-compose使用、环境变量配置）
  - 编写API密钥申请指南（高德地图等）
  - 编写常见问题排查文档
  - 编写用户使用指南（如何与AI助手对话）
  - 编写开发者文档（如何添加新的MCP服务）
  - _需求: 所有需求_

- [ ] 16. 生产环境切换准备（测试成功后执行）
  - 申请DeepSeek-V3 API密钥
  - 申请付费版第三方API（携程、12306、美团等）
  - 更新 `.env` 配置文件，添加付费API密钥
  - 修改MaxKB配置，从Ollama切换到DeepSeek API
  - 更新MCP服务配置，切换到付费API
  - 执行生产环境部署测试
  - _需求: 6.2_

- [ ] 16.1 生产环境性能优化
  - 根据实际用户量调整服务器配置
  - 优化缓存策略，减少API调用次数
  - 配置数据库连接池和查询优化
  - 配置CDN加速静态资源
  - 实施水平扩展（如需要）
  - 执行压力测试（50并发用户）
  - _需求: 9.1, 9.2, 9.3_

- [ ] 16.2 生产环境监控和告警
  - 配置API调用量监控和成本告警
  - 配置服务可用性监控（Uptime）
  - 配置错误率监控和告警
  - 配置响应时间监控
  - 设置每日/每周运营报告
  - 建立故障响应流程
  - _需求: 8.4, 9.3_

- [ ] 17. 开发React前端界面（简化版）
  - 初始化React + TypeScript + Vite项目
  - 安装依赖（Ant Design、Axios、Zustand等）
  - 开发用户登录页面
  - 开发查询界面（输入框、提交按钮）
  - 实现HTTP POST发送消息到MaxKB
  - 实现SSE接收流式响应
  - 开发结果展示组件（逐字显示）
  - 集成高德地图组件
  - 开发时间轴组件
  - 开发行程方案可视化展示
  - 开发历史记录查看页面
  - 实现响应式设计（支持移动端）
  - 构建生产版本
  - 部署前端静态资源到Nginx
  - _需求: 6.1_
  - _参考: frontend-spec.md_

- [ ] 17.1 前端测试与优化
  - 测试登录功能
  - 测试查询和SSE通信
  - 测试地图和时间轴展示
  - 测试移动端适配
  - 优化首屏加载速度
  - 优化图片和资源
  - 执行Lighthouse性能测试
  - _需求: 6.1_

## 开发测试阶段：开源项目与免费数据源推荐

### 1. 景点数据源（任务3.2）

#### 推荐方案A: 使用开放数据集
**项目**: China POI数据集
- **GitHub**: https://github.com/huanghaibin91/China-POI-Data
- **说明**: 包含全国主要城市的POI数据（景点、餐厅、酒店等）
- **格式**: JSON/CSV
- **优点**: 数据量大，覆盖全面，免费使用
- **使用方式**: 下载数据导入PostgreSQL，通过API查询

#### 推荐方案B: 爬虫采集
**项目**: TravelSpider（旅游数据爬虫）
- **GitHub**: https://github.com/Ehco1996/Python-crawler
- **说明**: 包含携程、去哪儿、马蜂窝等网站的爬虫示例
- **技术栈**: Python + Scrapy
- **注意**: 仅用于学习测试，遵守robots.txt协议

**项目**: Awesome-Spider（爬虫集合）
- **GitHub**: https://github.com/facert/awesome-spider
- **说明**: 包含多个旅游网站爬虫（景点、酒店、评价）
- **技术栈**: Python
- **优点**: 代码示例丰富，易于修改

#### 推荐方案C: 使用免费API
**高德地图POI搜索API**
- **官网**: https://lbs.amap.com/api/webservice/guide/api/search
- **免费额度**: 10万次/天
- **功能**: 搜索景点、获取详情、周边查询
- **优点**: 官方API，稳定可靠

**百度地图POI检索API**
- **官网**: https://lbsyun.baidu.com/index.php?title=webapi/guide/webservice-placeapi
- **免费额度**: 10万次/天
- **功能**: 地点搜索、详情查询

### 2. 餐厅美食数据源（任务3.4）

#### 推荐方案A: 开放数据集
**项目**: Restaurant-Data-with-Consumer-Ratings
- **Kaggle**: https://www.kaggle.com/datasets/uciml/restaurant-data-with-consumer-ratings
- **说明**: 包含餐厅信息和用户评分
- **格式**: CSV
- **优点**: 结构化数据，适合测试

**项目**: China-Restaurant-POI
- **GitHub**: 搜索 "china restaurant poi" 可找到多个数据集
- **说明**: 国内餐厅POI数据
- **来源**: 开放数据平台

#### 推荐方案B: 使用高德/百度地图API
**高德地图餐饮搜索**
- **API**: POI搜索API（类型：餐饮服务）
- **免费额度**: 10万次/天
- **返回数据**: 餐厅名称、地址、电话、评分

#### 推荐方案C: 爬虫采集
**项目**: Meituan-Dianping-Spider
- **GitHub**: https://github.com/Northxw/Meituan_Spider
- **说明**: 美团/大众点评餐厅数据爬虫
- **技术栈**: Python + Selenium
- **注意**: 仅用于学习测试

### 3. 酒店住宿数据源（任务3.5）

#### 推荐方案A: 开放数据集
**项目**: Hotel-Reviews-Dataset
- **Kaggle**: https://www.kaggle.com/datasets/jiashenliu/515k-hotel-reviews-data-in-europe
- **说明**: 酒店评价数据集（可用于测试评价分析功能）
- **格式**: CSV

**项目**: China-Hotel-POI-Data
- **来源**: 开放数据平台、政府公开数据
- **说明**: 国内酒店基础信息

#### 推荐方案B: 使用地图API
**高德地图酒店搜索**
- **API**: POI搜索API（类型：住宿服务）
- **免费额度**: 10万次/天
- **返回数据**: 酒店名称、地址、星级、价格区间

#### 推荐方案C: 爬虫采集
**项目**: Hotel-Spider
- **GitHub**: https://github.com/lining0806/PythonSpiderNotes
- **说明**: 包含携程、去哪儿酒店数据爬虫
- **技术栈**: Python

### 4. 交通票务数据源（任务3.3）

#### 推荐方案A: 免费API
**聚合数据 - 火车票查询API**
- **官网**: https://www.juhe.cn/docs/api/id/120
- **免费额度**: 100次/天（测试足够）
- **功能**: 车次查询、余票查询、车站信息
- **价格**: 免费版100次/天，付费版¥0.01/次

**天行数据 - 火车票API**
- **官网**: https://www.tianapi.com/apiview/58
- **免费额度**: 100次/天
- **功能**: 车次查询、票价查询

#### 推荐方案B: 开源12306接口
**项目**: 12306-API
- **GitHub**: https://github.com/testerSunshine/12306
- **说明**: 12306购票助手，包含查询接口
- **技术栈**: Python
- **注意**: 仅用于学习，不可用于商业

**项目**: py12306
- **GitHub**: https://github.com/pjialin/py12306
- **说明**: 12306智能刷票，包含完整的查询功能
- **技术栈**: Python
- **优点**: 代码结构清晰，易于提取查询模块

#### 推荐方案C: 飞机航班数据
**飞常准API**
- **官网**: https://www.variflight.com/developers/
- **免费额度**: 有限免费调用
- **功能**: 航班查询、延误信息

**模拟数据方案**
- **项目**: Mock-Flight-Data
- **说明**: 使用Faker库生成模拟航班数据
- **优点**: 完全免费，适合开发测试

### 5. 推荐的爬虫框架和工具

#### Scrapy（Python爬虫框架）
- **GitHub**: https://github.com/scrapy/scrapy
- **官网**: https://scrapy.org/
- **优点**: 功能强大，社区活跃，文档完善
- **适用**: 大规模数据采集

#### BeautifulSoup + Requests
- **GitHub**: https://github.com/wention/BeautifulSoup4
- **优点**: 简单易用，适合小规模采集
- **适用**: 快速原型开发

#### Playwright（现代化爬虫）
- **GitHub**: https://github.com/microsoft/playwright-python
- **优点**: 支持JavaScript渲染，适合动态网站
- **适用**: 需要模拟浏览器行为的场景

### 6. 数据存储方案

#### 推荐使用PostgreSQL + PostGIS
- **PostgreSQL**: 关系型数据库，存储结构化数据
- **PostGIS**: 地理空间扩展，支持地理位置查询
- **优点**: 开源免费，性能优秀，支持复杂查询

#### 数据导入工具
**项目**: pgloader
- **GitHub**: https://github.com/dimitri/pgloader
- **说明**: 快速将CSV/JSON数据导入PostgreSQL
- **优点**: 速度快，支持批量导入

## 成本优化说明

### 开发测试阶段（免费/低成本）

**大模型**: 
- Ollama + Qwen2.5:7B（完全免费，本地运行）
- 或使用DeepSeek免费额度（每月100万tokens）

**API服务**:
- 高德地图: 免费额度10万次/天（足够测试）
- 景点数据: 使用开放数据集 + 高德POI API（免费）
- 餐厅数据: 使用开放数据集 + 高德POI API（免费）
- 酒店数据: 使用开放数据集 + 高德POI API（免费）
- 交通票务: 聚合数据免费版100次/天 + py12306开源项目

**服务器**: 
- 本地开发: 完全免费
- 云服务器: 选择最低配置（2核4G，约¥100/月）

**开发阶段总成本**: ¥0-100/月

### 生产运行阶段（付费优化）

**大模型**: 
- DeepSeek-V3: ¥0.001/1K tokens（性价比最高）
- 月成本: 约¥300（1000次查询/天）

**API服务**:
- 高德地图: 继续使用免费额度
- 携程/马蜂窝: ¥180/月
- 交通票务: ¥300/月
- 美团/大众点评: ¥120/月
- 去哪儿/飞猪: ¥180/月

**服务器**: 
- 4核8G配置: ¥300-500/月

**生产阶段总成本**: ¥1,380-1,580/月

## 开发时间估算（简化版）

- **任务1-2**: 基础设施搭建（3天）
- **任务3-4**: MaxKB配置和Function Calling（3天）
- **任务5-6**: Prompt优化和错误处理（2天）
- **任务7-9**: 数据增强和缓存（可选，2天）
- **任务10-11**: Nginx和安全配置（2天）
- **任务12-14**: 测试、监控、优化（3天）
- **任务15**: 文档编写（2天）
- **任务16**: 生产环境准备（2天）
- **任务17**: React前端开发（13天）

**总计**: 约32天（约6周）

**对比原方案**:
- 原方案: 12周（84天）
- 简化方案: 6周（32天）
- **节省时间: 52天（62%）**

## 验收标准（简化版）

开发测试阶段完成后，需要验证以下功能：

1. ✅ 用户可以通过Web界面登录系统
2. ✅ 用户可以输入旅行查询并提交
3. ✅ 系统能够正确识别用户的旅行查询意图
4. ✅ MaxKB能够通过Function Calling调用第三方API
5. ✅ 前端能够通过SSE接收流式响应
6. ✅ 系统能够在8秒内返回综合查询结果
7. ✅ 系统能够生成完整的旅行行程方案
8. ✅ 行程方案能够在地图和时间轴上可视化展示
9. ✅ 用户可以查看历史对话记录
10. ✅ 移动端访问体验良好
11. ✅ API调用失败时系统能够降级处理
12. ✅ 所有服务容器在1Panel中正常运行
13. ✅ 日志和监控功能正常工作
14. ✅ 文档完整，可供其他开发者参考

验收通过后，即可执行任务16切换到生产环境。

## 技术实现建议

### 数据采集策略

#### 1. 优先级排序
1. **第一优先**: 使用官方免费API（高德地图、百度地图）
   - 优点: 数据准确、稳定、合法
   - 缺点: 有调用次数限制
   
2. **第二优先**: 使用开放数据集
   - 优点: 完全免费、数据量大
   - 缺点: 数据可能过时，需要定期更新
   
3. **第三优先**: 爬虫采集（仅用于学习测试）
   - 优点: 数据最新、可定制
   - 缺点: 需要维护、可能违反网站条款

#### 2. 数据更新策略
- **静态数据**（景点基础信息、酒店地址）: 每月更新一次
- **半动态数据**（评分、评价）: 每周更新一次
- **动态数据**（票价、余票）: 实时查询，不存储

#### 3. 数据质量保证
- 实现数据验证逻辑（检查必填字段、格式校验）
- 去重处理（基于名称+地址+坐标）
- 异常数据过滤（评分超出范围、价格异常等）

### MCP服务开发建议

#### 技术栈推荐
```
语言: Python 3.10+
框架: FastAPI（高性能、自动生成API文档）
数据库: PostgreSQL 15 + PostGIS（地理位置查询）
缓存: Redis 7
ORM: SQLAlchemy（数据库操作）
HTTP客户端: httpx（异步HTTP请求）
```

#### 项目结构示例
```
mcp-service/
├── app/
│   ├── __init__.py
│   ├── main.py              # FastAPI应用入口
│   ├── config.py            # 配置管理
│   ├── models/              # 数据模型
│   │   ├── __init__.py
│   │   └── attraction.py
│   ├── services/            # 业务逻辑
│   │   ├── __init__.py
│   │   ├── amap_service.py  # 高德API调用
│   │   └── cache_service.py # 缓存管理
│   ├── api/                 # API路由
│   │   ├── __init__.py
│   │   └── v1/
│   │       ├── __init__.py
│   │       └── attractions.py
│   └── utils/               # 工具函数
│       ├── __init__.py
│       └── logger.py
├── tests/                   # 测试
├── Dockerfile
├── requirements.txt
└── README.md
```

#### FastAPI示例代码
```python
# app/main.py
from fastapi import FastAPI
from app.api.v1 import attractions

app = FastAPI(title="Attraction MCP Service")

@app.get("/health")
async def health_check():
    return {"status": "healthy", "service": "attraction-mcp"}

app.include_router(attractions.router, prefix="/api/v1")

# app/api/v1/attractions.py
from fastapi import APIRouter, Query
from app.services.amap_service import AmapService
from app.services.cache_service import CacheService

router = APIRouter()
amap = AmapService()
cache = CacheService()

@router.get("/search")
async def search_attractions(
    city: str = Query(..., description="城市名称"),
    keyword: str = Query(None, description="关键词")
):
    # 先查缓存
    cache_key = f"attraction:{city}:{keyword}"
    cached = await cache.get(cache_key)
    if cached:
        return cached
    
    # 调用高德API
    result = await amap.search_poi(city, keyword, type="scenic")
    
    # 存入缓存（24小时）
    await cache.set(cache_key, result, expire=86400)
    
    return result
```

### 数据库设计建议

#### 景点表 (attractions)
```sql
CREATE TABLE attractions (
    id SERIAL PRIMARY KEY,
    name VARCHAR(200) NOT NULL,
    city VARCHAR(50) NOT NULL,
    address VARCHAR(500),
    location GEOGRAPHY(POINT, 4326),  -- PostGIS地理位置
    rating DECIMAL(2,1),
    review_count INTEGER,
    tags TEXT[],  -- 数组类型存储标签
    ticket_price VARCHAR(50),
    opening_hours VARCHAR(200),
    description TEXT,
    created_at TIMESTAMP DEFAULT NOW(),
    updated_at TIMESTAMP DEFAULT NOW()
);

-- 创建地理位置索引
CREATE INDEX idx_attractions_location ON attractions USING GIST(location);
-- 创建城市索引
CREATE INDEX idx_attractions_city ON attractions(city);
```

#### 餐厅表 (restaurants)
```sql
CREATE TABLE restaurants (
    id SERIAL PRIMARY KEY,
    name VARCHAR(200) NOT NULL,
    city VARCHAR(50) NOT NULL,
    address VARCHAR(500),
    location GEOGRAPHY(POINT, 4326),
    cuisine VARCHAR(50),  -- 菜系
    rating DECIMAL(2,1),
    avg_price INTEGER,  -- 人均消费
    phone VARCHAR(20),
    opening_hours VARCHAR(200),
    created_at TIMESTAMP DEFAULT NOW()
);
```

#### 酒店表 (hotels)
```sql
CREATE TABLE hotels (
    id SERIAL PRIMARY KEY,
    name VARCHAR(200) NOT NULL,
    city VARCHAR(50) NOT NULL,
    address VARCHAR(500),
    location GEOGRAPHY(POINT, 4326),
    star_rating INTEGER,  -- 星级
    rating DECIMAL(2,1),
    price_min INTEGER,
    price_max INTEGER,
    facilities TEXT[],  -- 设施列表
    created_at TIMESTAMP DEFAULT NOW()
);
```

### 爬虫开发注意事项

#### 合法合规
1. **遵守robots.txt**: 检查网站的robots.txt文件
2. **控制频率**: 设置请求间隔（建议1-3秒）
3. **使用User-Agent**: 标识爬虫身份
4. **仅用于学习**: 不用于商业用途

#### Scrapy爬虫示例
```python
# spiders/attraction_spider.py
import scrapy

class AttractionSpider(scrapy.Spider):
    name = 'attraction'
    
    custom_settings = {
        'DOWNLOAD_DELAY': 2,  # 请求间隔2秒
        'CONCURRENT_REQUESTS': 1,  # 并发数为1
    }
    
    def start_requests(self):
        cities = ['北京', '上海', '广州']
        for city in cities:
            url = f'https://example.com/attractions?city={city}'
            yield scrapy.Request(url, callback=self.parse)
    
    def parse(self, response):
        for item in response.css('.attraction-item'):
            yield {
                'name': item.css('.name::text').get(),
                'rating': item.css('.rating::text').get(),
                'address': item.css('.address::text').get(),
            }
```

### 开源项目集成指南

#### 1. 集成py12306查询模块
```bash
# 克隆项目
git clone https://github.com/pjialin/py12306.git

# 提取查询模块
# 只使用查询功能，不使用购票功能
# 参考 py12306/query/ 目录下的代码
```

#### 2. 使用Scrapy采集数据
```bash
# 安装Scrapy
pip install scrapy

# 创建项目
scrapy startproject travel_spider

# 运行爬虫并导出数据
scrapy crawl attraction -o attractions.json
```

#### 3. 数据导入PostgreSQL
```bash
# 使用pgloader导入CSV
pgloader csv://attractions.csv postgresql://user:pass@localhost/dbname

# 或使用Python脚本
python scripts/import_data.py --file attractions.json --table attractions
```

### 推荐的开发工具

1. **API测试**: Postman / Insomnia
2. **数据库管理**: DBeaver / pgAdmin
3. **Redis管理**: RedisInsight
4. **容器管理**: Docker Desktop / Portainer
5. **日志查看**: 1Panel内置日志查看器
6. **性能监控**: Grafana + Prometheus（可选）

### 常见问题解决

#### Q1: 高德API调用超限怎么办？
**解决方案**:
- 优先使用本地数据库数据
- 实现多级缓存（Redis + 本地内存）
- 申请多个开发者账号（不推荐）
- 切换到百度地图API作为备用

#### Q2: 爬虫被封IP怎么办？
**解决方案**:
- 降低请求频率
- 使用代理IP池（免费代理：github.com/jhao104/proxy_pool）
- 模拟真实浏览器行为（使用Playwright）
- 仅在开发测试时使用，生产环境切换到付费API

#### Q3: 数据质量差怎么办？
**解决方案**:
- 多数据源交叉验证
- 实现数据清洗流程
- 人工抽查和修正
- 用户反馈机制

#### Q4: PostgreSQL地理查询慢怎么办？
**解决方案**:
- 确保创建了GIST索引
- 使用ST_DWithin代替ST_Distance
- 限制查询范围（如只查询5公里内）
- 考虑使用分区表

### 下一步行动

1. **立即开始**: 从任务1开始，搭建基础环境
2. **并行开发**: 任务3.1-3.5可以并行开发（不同的MCP服务）
3. **持续集成**: 每完成一个MCP服务就进行集成测试
4. **文档先行**: 边开发边写文档，方便后续维护

## 架构简化说明

### 原架构 vs 简化架构

**原架构（复杂）**:
```
前端 (React)
  ↓ WebSocket
MaxKB
  ↓ HTTP
FastAPI后端 (需开发)
  ├─ 用户认证服务
  ├─ 对话管理服务
  └─ 5个MCP服务
      ├─ 地理路径服务
      ├─ 景点评价服务
      ├─ 交通票务服务
      ├─ 美食推荐服务
      └─ 住宿预订服务
          ↓
      第三方API
```

**简化架构（推荐）**:
```
前端 (React)
  ├─ HTTP POST (发送查询)
  └─ SSE (接收流式响应)
      ↓
MaxKB (无需额外开发)
  ├─ 用户认证 ✅
  ├─ 对话管理 ✅
  ├─ 大模型集成 ✅
  └─ Function Calling ✅
      ↓
  第三方API (高德地图、聚合数据等)
```

### 简化的优势

| 对比项 | 原架构 | 简化架构 | 改进 |
|-------|--------|---------|------|
| 开发时间 | 12周 | 6周 | ⬇️ 50% |
| 后端服务数 | 7个 | 1个 | ⬇️ 86% |
| 代码量 | ~10000行 | ~3000行 | ⬇️ 70% |
| 维护成本 | 高 | 低 | ⬇️ 60% |
| 部署复杂度 | 高 | 低 | ⬇️ 70% |
| 学习曲线 | 陡峭 | 平缓 | ⬇️ 50% |

### 功能对比

| 功能 | 原架构 | 简化架构 | 说明 |
|-----|--------|---------|------|
| 用户认证 | FastAPI开发 | MaxKB内置 | ✅ 功能相同 |
| 对话管理 | FastAPI开发 | MaxKB内置 | ✅ 功能相同 |
| 实时通信 | WebSocket | SSE | ✅ 更简单 |
| API调用 | MCP服务 | Function Calling | ✅ 更灵活 |
| 数据整合 | 手动编排 | 大模型自动 | ✅ 更智能 |

### 为什么简化架构更好？

1. **开发效率高**
   - 无需开发5个MCP服务
   - 无需开发认证和对话管理
   - 直接使用MaxKB的能力

2. **维护成本低**
   - 只需维护前端代码
   - MaxKB自动更新和维护
   - 减少服务器资源占用

3. **架构更简洁**
   - 前端直接对接MaxKB
   - 减少中间层
   - 降低系统复杂度

4. **功能完全满足**
   - Function Calling可以调用任何API
   - 大模型自动整合数据
   - SSE流式响应体验好

### 技术选型说明

**为什么使用SSE而不是WebSocket？**
- ✅ SSE实现更简单（浏览器原生支持）
- ✅ SSE自动重连（无需手动实现）
- ✅ 本项目只需服务器推送（单向通信）
- ✅ SSE对HTTP友好（易于代理和缓存）

**为什么使用Function Calling而不是MCP服务？**
- ✅ Function Calling是MaxKB内置功能
- ✅ 无需开发和维护额外服务
- ✅ 大模型自动决定调用哪些函数
- ✅ 自动处理并行调用和结果聚合

**为什么不需要FastAPI后端？**
- ✅ MaxKB已提供用户认证
- ✅ MaxKB已提供对话管理
- ✅ MaxKB已提供API接口
- ✅ 前端可以直接对接MaxKB

### 迁移建议

如果您已经开始按原架构开发，可以这样迁移：

1. **保留已开发的部分**
   - 前端UI可以复用
   - 数据库设计可以复用
   - API密钥配置可以复用

2. **移除不需要的部分**
   - 删除FastAPI后端代码
   - 删除MCP服务代码
   - 删除WebSocket相关代码

3. **调整前端代码**
   - WebSocket改为SSE
   - API路径改为MaxKB路径
   - 添加Function Calling支持

4. **配置MaxKB**
   - 配置Function Calling
   - 优化Prompt
   - 测试功能

**预计迁移时间**: 2-3天

---

**祝开发顺利！如有问题，随时查阅本文档。**
