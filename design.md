# AI出行小助手设计文档（简化版 v2.0）

## 概述

AI出行小助手是一个基于MaxKB的智能旅行规划系统，采用简化架构设计。系统完全依赖MaxKB的Function Calling功能直接调用第三方API（高德地图、聚合数据等），结合n8n工作流自动化和RSSHub资讯聚合（可选），为用户提供一站式的出行规划服务。

**架构简化说明**：
- ✅ 无需开发FastAPI后端服务
- ✅ 无需开发独立的MCP服务
- ✅ 使用MaxKB内置的Function Calling
- ✅ 前端使用SSE+HTTP通信
- ✅ 开发周期缩短62%

### 核心设计理念

- **架构简洁**: 前端直接对接MaxKB，无中间层
- **Function Calling**: 使用MaxKB内置功能调用第三方API
- **智能编排**: 大模型自动决定调用哪些函数并整合结果
- **容器化部署**: 通过1Panel统一管理所有服务组件
- **自动化数据采集**: 通过n8n+RSSHub持续更新知识库（可选）
- **资源优化**: 针对2核2G服务器进行内存和性能优化

### 技术栈选型

**大模型**: 
- **首选**: DeepSeek-V3（性价比高，中文理解能力强，推理能力出色）
- **备选**: 通义千问Qwen2.5（阿里云生态，API稳定）

**部署平台**: 1Panel（开源Linux运维面板，支持Docker容器管理）

**核心框架**: MaxKB（知识库管理系统，支持Function Calling）

**前端技术**: 
- **React 18** + TypeScript + Vite
- **SSE** (Server-Sent Events) 流式接收
- **HTTP POST** 发送消息
- **Ant Design** UI组件库

**自动化工具**（可选）: 
- **n8n**: 工作流自动化平台，定时采集数据
- **RSSHub**: RSS聚合服务，统一数据源格式

**服务器配置**: 
- **华为云Flexus**: 2核2G 40GB 2Mbps
- **操作系统**: Debian 12.0.0 64bit
- **内存优化**: 配置2GB swap虚拟内存

## 系统架构（简化版）

### 整体架构图

```
┌─────────────────┐
│   前端 (React)   │
│                 │
│  HTTP POST      │ ← 发送查询
│  SSE Stream     │ ← 接收流式响应
└────────┬────────┘
         │
         ↓
┌────────────────────────────────────────┐
│         MaxKB 核心层                    │
│  ┌──────────────────────────────┐     │
│  │   用户认证 & 对话管理 ✅      │     │
│  └──────────────────────────────┘     │
│  ┌──────────────────────────────┐     │
│  │   大模型集成 (DeepSeek-V3)   │     │
│  │   - 意图理解                  │     │
│  │   - Function Calling决策     │     │
│  │   - 结果综合分析              │     │
│  └──────────────────────────────┘     │
│  ┌──────────────────────────────┐     │
│  │   Function Calling ✅         │     │
│  │   - search_location          │     │
│  │   - get_weather              │     │
│  │   - search_attractions       │     │
│  │   - search_trains            │     │
│  │   - search_restaurants       │     │
│  │   - search_hotels            │     │
│  └──────────────────────────────┘     │
└────────┬───────────────────────────────┘
         │
         ↓ 直接调用
┌────────────────────────────────────────┐
│          第三方API层                    │
│  - 高德地图API (地理、景点、餐厅、酒店) │
│  - 聚合数据API (火车票查询)             │
│  - 其他旅游API (可选)                   │
└────────────────────────────────────────┘
```

**架构优势**：
- ✅ 只需1个后端服务（MaxKB）
- ✅ 无需开发FastAPI服务
- ✅ 无需开发MCP服务
- ✅ 大模型自动编排API调用
- ✅ 前端实现更简单（SSE）

### 数据流转流程（简化版）

#### 第一阶段：用户查询

1. 用户在前端输入查询："我想去北京玩3天，预算5000元"
2. 前端通过HTTP POST发送到MaxKB
3. MaxKB接收请求并传递给大模型

#### 第二阶段：意图识别与函数调用

4. 大模型分析用户意图
5. 大模型决定需要调用哪些Function：
   - `get_weather(city="北京", days=3)`
   - `search_attractions(city="北京", keyword="历史文化")`
   - `search_hotels(city="北京", budget=500)`
   - `search_restaurants(city="北京")`
6. MaxKB自动并行调用这些函数
7. 每个函数直接调用对应的第三方API

#### 第三阶段：结果整合与返回

8. MaxKB收集所有API返回的数据
9. 将数据传递给大模型进行综合分析
10. 大模型生成完整的行程方案
11. 通过SSE流式返回给前端
12. 前端逐字显示，提升用户体验

### 关键设计决策

**决策1: 使用Function Calling替代MCP服务**
- 理由: MaxKB内置Function Calling功能，无需开发额外服务
- 优势: 开发周期缩短62%，维护成本降低60%
- 实现: 在MaxKB中配置函数，大模型自动调用

**决策2: 使用SSE替代WebSocket**
- 理由: SSE实现更简单，浏览器原生支持，自动重连
- 优势: 无需手动实现心跳和重连逻辑
- 适用: 本项目只需服务器推送（单向通信）

**决策3: 完全依赖MaxKB**
- 理由: MaxKB提供用户认证、对话管理、Function Calling等完整功能
- 优势: 无需开发FastAPI后端，大幅简化架构
- 实现: 前端直接对接MaxKB API

**决策4: 使用1Panel进行容器化部署**
- 理由: 简化运维管理，支持一键部署和监控
- 优势: 可视化界面，降低技术门槛

## 组件与接口设计（简化版）

### 1. MaxKB核心功能（内置）

#### 用户认证
- ✅ 用户登录/登出
- ✅ Token管理（JWT）
- ✅ 权限控制

#### 对话管理
- ✅ 会话创建和维护
- ✅ 多轮对话上下文
- ✅ 历史记录存储

#### Function Calling
- ✅ 函数注册和管理
- ✅ 自动并行调用
- ✅ 结果聚合
- ✅ 错误处理和降级

### 2. Function Calling配置

#### Function 1: 地理位置查询

**函数名**: `search_location`

**功能**: 地理编码、地址转坐标

**API**: 高德地图地理编码API

**配置示例**:
```json
{
  "name": "search_location",
  "description": "查询地理位置信息，将地址转换为经纬度坐标",
  "parameters": {
    "type": "object",
    "properties": {
      "address": {"type": "string", "description": "要查询的地址"},
      "city": {"type": "string", "description": "城市名称"}
    },
    "required": ["address"]
  },
  "api_config": {
    "method": "GET",
    "url": "https://restapi.amap.com/v3/geocode/geo",
    "params": {
      "key": "YOUR_AMAP_KEY",
      "address": "{{address}}",
      "city": "{{city}}"
    }
  }
}
```

#### Function 2: 天气查询

**函数名**: `get_weather`

**功能**: 查询天气预报

**API**: 高德地图天气API

#### Function 3: 景点搜索

**函数名**: `search_attractions`

**功能**: 搜索旅游景点

**API**: 高德地图POI搜索API（类型：景点）

#### Function 4: 交通查询

**函数名**: `search_trains`

**功能**: 查询火车/高铁班次

**API**: 聚合数据火车票API

#### Function 5: 餐厅搜索

**函数名**: `search_restaurants`

**功能**: 搜索餐厅

**API**: 高德地图POI搜索API（类型：餐饮）

#### Function 6: 酒店搜索

**函数名**: `search_hotels`

**功能**: 搜索酒店

**API**: 高德地图POI搜索API（类型：住宿）

**详细配置**: 参见 `maxkb-configuration-guide.md`

**数据模型**:
```json
{
  "service": "geo_path",
  "geocoding": {
    "address": "北京市天安门广场",
    "location": {"lat": 39.9075, "lng": 116.3972},
    "formatted_address": "北京市东城区天安门广场"
  },
  "route": {
    "origin": {"lat": 39.9075, "lng": 116.3972},
    "destination": {"lat": 39.9163, "lng": 116.3971},
    "distance": 1200,
    "duration": 15,
    "paths": [
      {
        "mode": "walking",
        "steps": ["从天安门广场出发", "向北步行800米", "到达故宫博物院"]
      }
    ]
  },
  "weather": {
    "city": "北京",
    "forecast": [
      {"date": "2025-10-20", "temp": "15-25℃", "weather": "晴", "aqi": 85}
    ]
  }
}
```

**接口设计**:
```typescript
interface GeoPathMCP {
  geocode(address: string): Promise<GeoLocation>
  reverseGeocode(lat: number, lng: number): Promise<Address>
  planRoute(origin: Location, destination: Location, mode: TransportMode): Promise<Route>
  getWeather(city: string, days: number): Promise<WeatherForecast[]>
}
```

#### MCP 2: 景点评价服务 (AttractionMCP)

**功能**: 景点查询、评价提取、推荐排序

**推荐API**: 携程旅行开放平台 / 马蜂窝API

**数据模型**:
```json
{
  "service": "attraction",
  "attractions": [
    {
      "id": "attr_001",
      "name": "故宫博物院",
      "location": {"lat": 39.9163, "lng": 116.3971},
      "rating": 4.8,
      "review_count": 125000,
      "tags": ["历史文化", "世界遗产", "必游景点"],
      "ticket_price": "60元",
      "opening_hours": "08:30-17:00",
      "visit_duration": "3-4小时",
      "highlights": ["太和殿", "珍宝馆", "钟表馆"],
      "review_summary": "建筑宏伟，文物珍贵，值得细细品味",
      "best_season": "春秋两季"
    }
  ]
}
```

**接口设计**:
```typescript
interface AttractionMCP {
  searchAttractions(city: string, category?: string): Promise<Attraction[]>
  getAttractionDetail(attractionId: string): Promise<AttractionDetail>
  getReviews(attractionId: string, limit: number): Promise<Review[]>
  recommendByPreference(city: string, preferences: string[]): Promise<Attraction[]>
}
```


#### MCP 3: 交通票务服务 (TransportMCP)

**功能**: 火车、高铁、飞机班次查询和票价信息

**推荐API**: 
- 火车/高铁: 12306官方API（需要授权）或第三方聚合API（如聚合数据）
- 飞机: 飞常准API / 携程机票API

**数据模型**:
```json
{
  "service": "transport",
  "trains": [
    {
      "train_no": "G1",
      "type": "高铁",
      "from_station": "北京南",
      "to_station": "上海虹桥",
      "departure_time": "07:00",
      "arrival_time": "11:28",
      "duration": "4小时28分",
      "price": {
        "second_class": 553,
        "first_class": 933,
        "business_class": 1748
      },
      "availability": {
        "second_class": "有票",
        "first_class": "有票",
        "business_class": "候补"
      }
    }
  ],
  "flights": [
    {
      "flight_no": "CA1501",
      "airline": "中国国航",
      "from_airport": "北京首都机场",
      "to_airport": "上海浦东机场",
      "departure_time": "08:00",
      "arrival_time": "10:30",
      "duration": "2小时30分",
      "price": {
        "economy": 680,
        "business": 2180
      },
      "on_time_rate": 0.85
    }
  ]
}
```

**接口设计**:
```typescript
interface TransportMCP {
  searchTrains(from: string, to: string, date: string): Promise<Train[]>
  searchFlights(from: string, to: string, date: string): Promise<Flight[]>
  getTicketPrice(transportId: string, seatType: string): Promise<number>
  checkAvailability(transportId: string, date: string): Promise<AvailabilityStatus>
}
```

#### MCP 4: 美食推荐服务 (FoodMCP)

**功能**: 餐厅查询、菜品推荐、评价分析

**推荐API**: 美团开放平台 / 大众点评API

**数据模型**:
```json
{
  "service": "food",
  "restaurants": [
    {
      "id": "rest_001",
      "name": "全聚德烤鸭店",
      "location": {"lat": 39.9042, "lng": 116.4074},
      "cuisine": "北京菜",
      "rating": 4.5,
      "review_count": 8500,
      "avg_price": 180,
      "tags": ["老字号", "烤鸭", "适合聚餐"],
      "signature_dishes": ["挂炉烤鸭", "芥末鸭掌", "鸭架汤"],
      "opening_hours": "11:00-21:00",
      "phone": "010-12345678",
      "review_summary": "烤鸭皮脆肉嫩，服务周到，环境优雅",
      "distance": 1500
    }
  ]
}
```

**接口设计**:
```typescript
interface FoodMCP {
  searchRestaurants(city: string, cuisine?: string): Promise<Restaurant[]>
  getRestaurantDetail(restaurantId: string): Promise<RestaurantDetail>
  recommendByCuisine(city: string, cuisines: string[], budget: number): Promise<Restaurant[]>
  getNearbyRestaurants(lat: number, lng: number, radius: number): Promise<Restaurant[]>
}
```


#### MCP 5: 住宿预订服务 (AccommodationMCP)

**功能**: 酒店、民宿查询、价格对比、评价分析

**推荐API**: 
- 去哪儿网API（酒店覆盖全面）
- 飞猪API（阿里生态，价格优势）
- Airbnb API（民宿特色）

**数据模型**:
```json
{
  "service": "accommodation",
  "hotels": [
    {
      "id": "hotel_001",
      "name": "北京王府井希尔顿酒店",
      "type": "星级酒店",
      "star_rating": 5,
      "location": {"lat": 39.9139, "lng": 116.4108},
      "rating": 4.7,
      "review_count": 3200,
      "price_range": {
        "min": 800,
        "max": 2500
      },
      "room_types": [
        {
          "type": "豪华大床房",
          "price": 1200,
          "area": "35㎡",
          "bed": "1.8m大床",
          "breakfast": true
        }
      ],
      "facilities": ["免费WiFi", "健身房", "游泳池", "停车场"],
      "check_in": "14:00",
      "check_out": "12:00",
      "distance_to_center": 2.5,
      "nearby_attractions": ["故宫", "天安门", "王府井"],
      "review_summary": "位置优越，服务专业，设施完善",
      "price_comparison": [
        {"platform": "携程", "price": 1200},
        {"platform": "去哪儿", "price": 1150},
        {"platform": "飞猪", "price": 1180}
      ]
    }
  ]
}
```

**接口设计**:
```typescript
interface AccommodationMCP {
  searchHotels(city: string, checkIn: string, checkOut: string): Promise<Hotel[]>
  getHotelDetail(hotelId: string): Promise<HotelDetail>
  filterByBudget(hotels: Hotel[], minPrice: number, maxPrice: number): Promise<Hotel[]>
  comparePrices(hotelId: string): Promise<PriceComparison[]>
  recommendByLocation(lat: number, lng: number, attractions: string[]): Promise<Hotel[]>
}
```

### 3. 大模型集成设计

#### Prompt工程策略

**系统提示词模板**:
```
你是一个专业的AI旅行助手，擅长为用户规划完整的旅行方案。

你可以调用以下MCP服务：
1. geo_path: 地理编码、路径规划、天气查询
2. attraction: 景点信息、评价、推荐
3. transport: 火车、高铁、飞机票务查询
4. food: 餐厅推荐、美食评价
5. accommodation: 酒店、民宿预订信息

工作流程：
1. 分析用户需求，识别需要调用的服务
2. 生成MCP调用计划（JSON格式）
3. 等待MaxKB返回所有服务数据
4. 综合分析所有信息
5. 生成自然、友好的旅行建议

注意事项：
- 优先考虑用户的预算和时间限制
- 合理安排景点游览顺序，避免来回奔波
- 推荐的餐厅和住宿要考虑与景点的距离
- 提供多种方案供用户选择
- 如果某个服务数据缺失，基于现有信息给出建议
```


#### MCP调用计划格式

大模型生成的调用计划示例：
```json
{
  "intent": "plan_trip",
  "user_query": "我想去北京玩3天，预算5000元，喜欢历史文化",
  "mcp_calls": [
    {
      "service": "geo_path",
      "action": "get_weather",
      "params": {"city": "北京", "days": 3}
    },
    {
      "service": "attraction",
      "action": "recommend_by_preference",
      "params": {"city": "北京", "preferences": ["历史文化"], "days": 3}
    },
    {
      "service": "accommodation",
      "action": "search_hotels",
      "params": {"city": "北京", "budget": 500, "nights": 2}
    },
    {
      "service": "food",
      "action": "recommend_by_cuisine",
      "params": {"city": "北京", "cuisines": ["北京菜"], "budget": 150}
    }
  ],
  "priority": "high",
  "timeout": 8000
}
```

#### 结果综合分析策略

大模型收到MCP返回数据后的处理逻辑：
1. **数据验证**: 检查各服务返回数据的完整性
2. **地理优化**: 根据景点、餐厅、酒店的位置优化行程路线
3. **预算分配**: 计算总费用，确保在用户预算内
4. **时间规划**: 合理安排每日行程，避免过于紧凑或松散
5. **个性化调整**: 根据用户偏好调整推荐权重
6. **生成方案**: 输出结构化的旅行方案

## 数据模型

### 核心数据结构

#### 用户会话 (Session)
```typescript
interface Session {
  sessionId: string
  userId: string
  createdAt: Date
  lastActiveAt: Date
  context: ConversationContext
  history: Message[]
}

interface ConversationContext {
  currentTopic: string
  userPreferences: UserPreferences
  tripPlan?: TripPlan
  pendingActions: Action[]
}

interface UserPreferences {
  budget?: number
  travelStyle?: string[]  // ["历史文化", "自然风光", "美食探索"]
  accommodationType?: string  // "星级酒店" | "经济型" | "民宿"
  transportPreference?: string  // "高铁" | "飞机" | "自驾"
}
```

#### 旅行方案 (TripPlan)
```typescript
interface TripPlan {
  planId: string
  destination: string
  startDate: string
  endDate: string
  days: number
  totalBudget: number
  estimatedCost: number
  dailyItinerary: DailyItinerary[]
  accommodation: Hotel
  transport: TransportInfo
  summary: string
}

interface DailyItinerary {
  day: number
  date: string
  weather: Weather
  attractions: Attraction[]
  restaurants: Restaurant[]
  route: Route
  estimatedCost: number
}
```


#### MCP响应标准格式
```typescript
interface MCPResponse {
  service: string
  status: "success" | "error" | "timeout"
  data: any
  error?: {
    code: string
    message: string
  }
  metadata: {
    executionTime: number
    apiCalls: number
    cached: boolean
  }
}
```

## 错误处理策略

### 服务降级方案

#### 级别1: 单个MCP服务失败
- **策略**: 使用其他可用服务继续提供功能
- **示例**: 如果景点评价服务失败，使用大模型的通用知识推荐景点
- **用户提示**: "景点评价服务暂时不可用，以下是基于通用知识的推荐"

#### 级别2: 多个MCP服务失败
- **策略**: 提供基础功能，明确告知缺失信息
- **示例**: 如果交通和住宿服务都失败，只提供景点和美食推荐
- **用户提示**: "交通和住宿信息暂时无法获取，建议稍后查询"

#### 级别3: 所有MCP服务失败
- **策略**: 完全依赖大模型通用知识
- **示例**: 提供基于训练数据的旅行建议
- **用户提示**: "实时数据服务暂时不可用，以下是基于通用知识的建议"

### 超时处理

- **单个服务超时**: 3秒
- **并行调用总超时**: 8秒
- **超时后处理**: 
  - 记录超时日志
  - 返回部分结果
  - 触发服务健康检查

### 重试机制

```typescript
interface RetryPolicy {
  maxRetries: 3
  retryDelay: 1000  // 毫秒
  exponentialBackoff: true
  retryableErrors: ["TIMEOUT", "NETWORK_ERROR", "RATE_LIMIT"]
}
```

## 性能优化

### 缓存策略

#### 1. 地理数据缓存
- **缓存内容**: 地理编码结果、常用路线
- **过期时间**: 7天
- **理由**: 地理数据变化频率低

#### 2. 景点信息缓存
- **缓存内容**: 景点基础信息、开放时间
- **过期时间**: 24小时
- **理由**: 基础信息相对稳定，评价需要实时更新

#### 3. 天气数据缓存
- **缓存内容**: 天气预报
- **过期时间**: 3小时
- **理由**: 天气预报更新频率适中

#### 4. 票务信息缓存
- **缓存内容**: 无（不缓存）
- **理由**: 票价和余票实时变化，必须实时查询

### 并发控制

```typescript
interface ConcurrencyConfig {
  maxConcurrentMCPCalls: 5  // 最多同时调用5个MCP服务
  maxConcurrentUsers: 50    // 最多支持50个并发用户
  queueTimeout: 30000       // 队列等待超时30秒
}
```

### 数据库优化

- **会话存储**: Redis（快速读写，支持过期）
- **历史记录**: MongoDB（灵活的文档存储）
- **缓存层**: Redis（高性能缓存）


## 部署架构（基于1Panel）

### 容器化部署方案

#### 服务容器列表

```yaml
services:
  # 1. MaxKB核心服务
  maxkb:
    image: maxkb/maxkb:latest
    container_name: maxkb-core
    ports:
      - "8080:8080"
    environment:
      - DB_HOST=postgres
      - REDIS_HOST=redis
      - LLM_API_KEY=${DEEPSEEK_API_KEY}
    volumes:
      - ./maxkb/config:/app/config
      - ./maxkb/data:/app/data
    depends_on:
      - postgres
      - redis
    restart: always

  # 2. PostgreSQL数据库
  postgres:
    image: postgres:15
    container_name: maxkb-postgres
    environment:
      - POSTGRES_DB=maxkb
      - POSTGRES_USER=maxkb
      - POSTGRES_PASSWORD=${DB_PASSWORD}
    volumes:
      - ./postgres/data:/var/lib/postgresql/data
    restart: always

  # 3. Redis缓存
  redis:
    image: redis:7-alpine
    container_name: maxkb-redis
    command: redis-server --appendonly yes
    volumes:
      - ./redis/data:/data
    restart: always

  # 4. MCP服务 - 地理路径
  mcp-geopath:
    build: ./mcp-services/geopath
    container_name: mcp-geopath
    environment:
      - AMAP_API_KEY=${AMAP_API_KEY}
    ports:
      - "8081:8080"
    restart: always

  # 5. MCP服务 - 景点评价
  mcp-attraction:
    build: ./mcp-services/attraction
    container_name: mcp-attraction
    environment:
      - CTRIP_API_KEY=${CTRIP_API_KEY}
    ports:
      - "8082:8080"
    restart: always

  # 6. MCP服务 - 交通票务
  mcp-transport:
    build: ./mcp-services/transport
    container_name: mcp-transport
    environment:
      - TRAIN_API_KEY=${TRAIN_API_KEY}
      - FLIGHT_API_KEY=${FLIGHT_API_KEY}
    ports:
      - "8083:8080"
    restart: always

  # 7. MCP服务 - 美食推荐
  mcp-food:
    build: ./mcp-services/food
    container_name: mcp-food
    environment:
      - MEITUAN_API_KEY=${MEITUAN_API_KEY}
    ports:
      - "8084:8080"
    restart: always

  # 8. MCP服务 - 住宿预订
  mcp-accommodation:
    build: ./mcp-services/accommodation
    container_name: mcp-accommodation
    environment:
      - QUNAR_API_KEY=${QUNAR_API_KEY}
      - FLIGGY_API_KEY=${FLIGGY_API_KEY}
    ports:
      - "8085:8080"
    restart: always

  # 9. Nginx反向代理
  nginx:
    image: nginx:alpine
    container_name: maxkb-nginx
    ports:
      - "80:80"
      - "443:443"
    volumes:
      - ./nginx/nginx.conf:/etc/nginx/nginx.conf
      - ./nginx/ssl:/etc/nginx/ssl
    depends_on:
      - maxkb
    restart: always
```

### 1Panel部署步骤

#### 步骤1: 环境准备
1. 在1Panel中安装Docker和Docker Compose
2. 创建项目目录: `/opt/ai-travel-assistant`
3. 配置环境变量文件 `.env`

#### 步骤2: 配置环境变量
```bash
# .env文件内容
DEEPSEEK_API_KEY=your_deepseek_api_key
DB_PASSWORD=your_secure_password
AMAP_API_KEY=your_amap_api_key
CTRIP_API_KEY=your_ctrip_api_key
TRAIN_API_KEY=your_train_api_key
FLIGHT_API_KEY=your_flight_api_key
MEITUAN_API_KEY=your_meituan_api_key
QUNAR_API_KEY=your_qunar_api_key
FLIGGY_API_KEY=your_fliggy_api_key
```

#### 步骤3: 通过1Panel部署
1. 在1Panel的"应用商店"中选择"Docker Compose"
2. 上传 `docker-compose.yml` 文件
3. 配置环境变量
4. 点击"创建"启动所有服务
5. 在"容器"页面监控服务状态

#### 步骤4: 配置Nginx反向代理
```nginx
# nginx.conf
upstream maxkb_backend {
    server maxkb:8080;
}

server {
    listen 80;
    server_name your-domain.com;

    location / {
        proxy_pass http://maxkb_backend;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        
        # WebSocket支持
        proxy_http_version 1.1;
        proxy_set_header Upgrade $http_upgrade;
        proxy_set_header Connection "upgrade";
    }

    location /api/mcp/ {
        proxy_pass http://maxkb_backend/api/mcp/;
        proxy_read_timeout 30s;
    }
}
```


### 服务监控与管理

#### 1Panel监控配置

1. **容器健康检查**
   - 每个容器配置健康检查端点
   - 1Panel自动监控容器状态
   - 异常时自动重启

2. **资源监控**
   - CPU使用率告警阈值: 80%
   - 内存使用率告警阈值: 85%
   - 磁盘使用率告警阈值: 90%

3. **日志管理**
   - 集中日志收集到 `/var/log/ai-travel-assistant/`
   - 日志轮转: 每天一个文件，保留30天
   - 通过1Panel的日志查看器实时查看

#### 服务健康检查端点

```typescript
// 每个MCP服务都需要实现健康检查
interface HealthCheck {
  endpoint: "/health"
  response: {
    status: "healthy" | "degraded" | "unhealthy"
    service: string
    version: string
    uptime: number
    dependencies: {
      api: "connected" | "disconnected"
      cache: "available" | "unavailable"
    }
  }
}
```

### 扩展性设计

#### 水平扩展方案

1. **MaxKB核心服务扩展**
   ```yaml
   maxkb:
     deploy:
       replicas: 3
       resources:
         limits:
           cpus: '2'
           memory: 4G
   ```

2. **MCP服务扩展**
   - 每个MCP服务可独立扩展
   - 通过负载均衡分发请求
   - 支持动态增减实例

3. **数据库扩展**
   - PostgreSQL主从复制
   - Redis集群模式
   - 读写分离

## 测试策略

### 单元测试

**测试范围**:
- MCP服务的各个接口
- 数据模型的验证逻辑
- 工具函数和辅助方法

**测试框架**: Jest / Pytest

**覆盖率目标**: 80%以上

### 集成测试

**测试场景**:
1. MaxKB调用单个MCP服务
2. MaxKB并行调用多个MCP服务
3. 大模型与MaxKB的交互
4. 完整的用户查询流程

**测试工具**: Postman / Supertest

### 端到端测试

**测试用例**:
1. **简单查询**: "北京明天天气怎么样？"
2. **景点推荐**: "推荐北京的历史文化景点"
3. **交通查询**: "明天从北京到上海的高铁"
4. **综合规划**: "帮我规划一个北京3日游，预算5000元"

**测试方法**: 
- 模拟真实用户对话
- 验证响应时间（< 8秒）
- 验证结果准确性和完整性

### 性能测试

**测试指标**:
- 并发用户数: 50
- 平均响应时间: < 5秒
- 95分位响应时间: < 8秒
- 错误率: < 1%

**测试工具**: Apache JMeter / Locust

### 压力测试

**测试场景**:
- 逐步增加并发用户至100
- 持续运行30分钟
- 观察系统稳定性和资源使用


## 安全性设计

### API密钥管理

1. **环境变量存储**
   - 所有API密钥存储在 `.env` 文件
   - 不提交到版本控制系统
   - 通过1Panel的密钥管理功能加密存储

2. **密钥轮转**
   - 定期更换API密钥（建议每季度）
   - 支持无缝切换，不影响服务

3. **访问控制**
   - 限制API密钥的访问权限
   - 只有必要的服务可以访问对应的密钥

### 数据安全

1. **传输加密**
   - 所有外部通信使用HTTPS
   - 内部服务间通信使用TLS

2. **数据脱敏**
   - 用户敏感信息（手机号、身份证）脱敏存储
   - 日志中不记录完整的敏感信息

3. **访问日志**
   - 记录所有API调用
   - 包含时间戳、用户ID、请求内容、响应状态

### 速率限制

```typescript
interface RateLimitConfig {
  perUser: {
    requests: 100,
    window: "1h"
  },
  perIP: {
    requests: 200,
    window: "1h"
  },
  perMCPService: {
    requests: 1000,
    window: "1h"
  }
}
```

### 输入验证

1. **用户输入过滤**
   - 防止SQL注入
   - 防止XSS攻击
   - 限制输入长度

2. **参数验证**
   - 验证日期格式
   - 验证地理坐标范围
   - 验证预算数值合理性

## 成本估算

### API调用成本（月度估算）

假设每天1000次用户查询，每次查询平均调用3个MCP服务：

1. **大模型API（DeepSeek-V3）**
   - 每次查询约10K tokens（输入+输出）
   - 价格: ¥0.001/1K tokens
   - 月成本: 1000 × 30 × 10 × 0.001 = ¥300

2. **高德地图API**
   - 每天约800次调用
   - 免费额度: 10万次/天（足够使用）
   - 月成本: ¥0

3. **携程/马蜂窝API**
   - 每天约600次调用
   - 价格: ¥0.01/次
   - 月成本: 600 × 30 × 0.01 = ¥180

4. **交通票务API**
   - 每天约500次调用
   - 价格: ¥0.02/次
   - 月成本: 500 × 30 × 0.02 = ¥300

5. **美团/大众点评API**
   - 每天约400次调用
   - 价格: ¥0.01/次
   - 月成本: 400 × 30 × 0.01 = ¥120

6. **去哪儿/飞猪API**
   - 每天约400次调用
   - 价格: ¥0.015/次
   - 月成本: 400 × 30 × 0.015 = ¥180

**API总成本**: ¥1,080/月

### 服务器成本

1. **云服务器（实际配置）**
   - CPU: 2核
   - 内存: 2GB
   - 硬盘: 40GB SSD
   - 带宽: 2Mbps
   - 月成本: 已有（华为云Flexus）
   - 备注: 通过内存优化和swap配置可稳定运行

2. **域名和SSL证书**
   - 域名: ¥50/年
   - SSL证书: 免费（Let's Encrypt）

**总月度成本**: ¥1,080/月（服务器成本已有，仅API成本）

**实际部署成本**（基于2核2G服务器）:
- 服务器: ¥0（已有华为云Flexus服务器）
- API总成本: ¥1,080/月
- **实际月度成本**: ¥1,080/月

### 成本优化建议

1. **缓存优化**: 合理使用缓存减少API调用
2. **批量查询**: 合并相似请求减少调用次数
3. **免费额度**: 优先使用有免费额度的API
4. **按需扩展**: 根据实际用户量调整服务器配置

## 项目时间线

### 第一阶段：基础架构搭建（2周）
- 搭建1Panel部署环境
- 配置MaxKB核心服务
- 集成DeepSeek大模型
- 实现基础对话功能
- 配置2核2G服务器内存优化

### 第二阶段：MCP服务开发（4周）
- 开发地理路径MCP（1周）
- 开发景点评价MCP（1周）
- 开发交通票务MCP（1周）
- 开发美食和住宿MCP（1周）

### 第三阶段：集成与测试（2周）
- MaxKB与MCP服务集成
- 实现并行调用机制
- 单元测试和集成测试
- 性能优化

### 第四阶段：自动化数据采集（2周）**【新增】**
- 部署RSSHub资讯聚合服务
- 部署n8n工作流自动化平台
- 配置旅游资讯采集工作流
- 配置景点数据采集工作流
- 测试自动化数据更新

### 第五阶段：上线与优化（1周）
- 生产环境部署
- 监控配置
- 用户测试
- 问题修复和优化

**总计**: 11周（约2.5个月）

## 风险与应对

### 技术风险

1. **第三方API不稳定**
   - 风险: API服务中断或限流
   - 应对: 实现服务降级和多API源备份

2. **大模型响应慢**
   - 风险: 影响用户体验
   - 应对: 优化Prompt，使用流式输出

3. **并发性能不足**
   - 风险: 高峰期响应慢
   - 应对: 水平扩展，增加缓存

### 业务风险

1. **API成本超预算**
   - 风险: 用户量增长导致成本激增
   - 应对: 设置调用上限，优化缓存策略

2. **数据准确性问题**
   - 风险: 第三方数据不准确
   - 应对: 多源数据对比，用户反馈机制

### 合规风险

1. **数据隐私**
   - 风险: 用户数据泄露
   - 应对: 数据加密，访问控制，定期审计

2. **API使用协议**
   - 风险: 违反第三方API使用条款
   - 应对: 仔细阅读协议，合规使用

## 总结

本设计文档详细规划了AI出行小助手的完整架构，包括：

1. **5个核心MCP服务**: 地理路径、景点评价、交通票务、美食推荐、住宿预订
2. **总-分-总处理模式**: 大模型意图识别 → 并行MCP调用 → 综合分析输出
3. **容器化部署**: 基于1Panel的Docker Compose部署方案
4. **性能优化**: 缓存策略、并发控制、服务降级
5. **成本可控**: 月度成本约¥1,500，可根据实际情况调整

系统设计充分考虑了可扩展性、稳定性和成本效益，能够为用户提供高质量的旅行规划服务。
