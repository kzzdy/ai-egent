# LeiAI Agent 完善建议与改进方案

## 📋 项目现状分析

### 优势
- ✅ 完整的Spring Boot + Spring AI架构
- ✅ 已实现ReAct Agent和Tool Calling机制
- ✅ 代码结构清晰，符合企业级标准
- ✅ 集成了RAG知识增强系统
- ✅ 支持流式响应和多轮对话

### 不足
- ❌ 缺少真实旅游API集成（高德、携程等）
- ❌ 工具调用功能不够完善（只有示例工具）
- ❌ 缺少用户管理和权限控制
- ❌ 缺少前端界面
- ❌ 缺少数据采集和知识库更新机制

## 🎯 核心改进建议

### 1. 整合真实旅游API（优先级：⭐⭐⭐⭐⭐）

#### 1.1 高德地图API集成

**创建配置类**：
```java
@Configuration
@ConfigurationProperties(prefix = "amap")
public class AmapConfig {
    private String apiKey;
    private String baseUrl = "https://restapi.amap.com/v3";
    // getters and setters
}
```

**创建高德地图服务**：
```java
@Service
public class AmapService {
    
    @Autowired
    private RestTemplate restTemplate;
    
    @Autowired
    private AmapConfig amapConfig;
    
    // 地理编码
    public GeoLocation geocode(String address, String city) {
        // 调用高德API
    }
    
    // 路径规划
    public Route planRoute(Location origin, Location destination, String mode) {
        // 调用高德API
    }
    
    // 天气查询
    public WeatherForecast getWeather(String city, int days) {
        // 调用高德API
    }
    
    // POI搜索（景点、餐厅、酒店）
    public List<POI> searchPOI(String city, String keyword, String type) {
        // 调用高德API
    }
}
```


#### 1.2 创建旅游专用Tools

**地理位置工具**：
```java
@Component
public class GeoLocationTool implements Tool {
    
    @Autowired
    private AmapService amapService;
    
    @Override
    public String getName() {
        return "search_location";
    }
    
    @Override
    public String getDescription() {
        return "查询地理位置信息，将地址转换为经纬度坐标";
    }
    
    @Override
    public String execute(Map<String, Object> params) {
        String address = (String) params.get("address");
        String city = (String) params.get("city");
        GeoLocation location = amapService.geocode(address, city);
        return JSON.toJSONString(location);
    }
}
```

**景点搜索工具**：
```java
@Component
public class AttractionSearchTool implements Tool {
    
    @Autowired
    private AmapService amapService;
    
    @Override
    public String getName() {
        return "search_attractions";
    }
    
    @Override
    public String getDescription() {
        return "搜索指定城市的旅游景点，支持按类型筛选";
    }
    
    @Override
    public String execute(Map<String, Object> params) {
        String city = (String) params.get("city");
        String keyword = (String) params.get("keyword");
        List<POI> attractions = amapService.searchPOI(city, keyword, "scenic");
        return JSON.toJSONString(attractions);
    }
}
```

**天气查询工具**：
```java
@Component
public class WeatherTool implements Tool {
    
    @Autowired
    private AmapService amapService;
    
    @Override
    public String getName() {
        return "get_weather";
    }
    
    @Override
    public String getDescription() {
        return "查询指定城市的天气预报，支持未来7天";
    }
    
    @Override
    public String execute(Map<String, Object> params) {
        String city = (String) params.get("city");
        int days = (int) params.getOrDefault("days", 3);
        WeatherForecast forecast = amapService.getWeather(city, days);
        return JSON.toJSONString(forecast);
    }
}
```

**餐厅搜索工具**：
```java
@Component
public class RestaurantSearchTool implements Tool {
    
    @Autowired
    private AmapService amapService;
    
    @Override
    public String getName() {
        return "search_restaurants";
    }
    
    @Override
    public String getDescription() {
        return "搜索指定城市的餐厅，支持按菜系和价格筛选";
    }
    
    @Override
    public String execute(Map<String, Object> params) {
        String city = (String) params.get("city");
        String cuisine = (String) params.get("cuisine");
        List<POI> restaurants = amapService.searchPOI(city, cuisine, "restaurant");
        return JSON.toJSONString(restaurants);
    }
}
```

**酒店搜索工具**：
```java
@Component
public class HotelSearchTool implements Tool {
    
    @Autowired
    private AmapService amapService;
    
    @Override
    public String getName() {
        return "search_hotels";
    }
    
    @Override
    public String getDescription() {
        return "搜索指定城市的酒店，支持按价格和星级筛选";
    }
    
    @Override
    public String execute(Map<String, Object> params) {
        String city = (String) params.get("city");
        int budget = (int) params.getOrDefault("budget", 500);
        List<POI> hotels = amapService.searchPOI(city, "酒店", "hotel");
        return JSON.toJSONString(hotels);
    }
}
```

#### 1.3 配置文件更新

**application.yml**：
```yaml
# 高德地图配置
amap:
  api-key: ${AMAP_API_KEY:your_amap_key}
  base-url: https://restapi.amap.com/v3

# 聚合数据配置（火车票查询）
juhe:
  api-key: ${JUHE_API_KEY:your_juhe_key}
  base-url: http://apis.juhe.cn

# 缓存配置
spring:
  cache:
    type: redis
    redis:
      time-to-live: 3600000  # 1小时
```

### 2. 优化Agent系统（优先级：⭐⭐⭐⭐）

#### 2.1 改进Prompt工程

**创建旅游专用Prompt模板**：
```java
@Component
public class TravelPromptTemplate {
    
    public String getSystemPrompt() {
        return """
            你是一个专业的AI旅行助手，擅长为用户规划完整的旅行方案。
            
            你可以调用以下工具：
            1. search_location: 查询地理位置和坐标
            2. get_weather: 查询天气预报
            3. search_attractions: 搜索旅游景点
            4. search_restaurants: 搜索餐厅
            5. search_hotels: 搜索酒店
            
            工作流程：
            1. 分析用户需求，识别目的地、日期、预算等关键信息
            2. 调用相关工具获取实时数据
            3. 综合分析所有信息
            4. 生成详细的旅行方案，包括：
               - 每日行程安排
               - 景点游览顺序
               - 餐饮推荐
               - 住宿建议
               - 交通方式
               - 预算分配
            
            注意事项：
            - 优先考虑用户的预算和时间限制
            - 合理安排景点游览顺序，避免来回奔波
            - 推荐的餐厅和住宿要考虑与景点的距离
            - 提供多种方案供用户选择
            - 如果某个工具数据缺失，基于现有信息给出建议
            """;
    }
    
    public String getUserPromptTemplate() {
        return """
            用户需求：{user_query}
            
            请为用户规划旅行方案。
            """;
    }
}
```

#### 2.2 增强LiManus Agent

**改进综合智能体**：
```java
@Component
public class EnhancedLiManus extends LiManus {
    
    @Autowired
    private TravelPromptTemplate promptTemplate;
    
    @Override
    protected String buildSystemPrompt() {
        return promptTemplate.getSystemPrompt();
    }
    
    @Override
    protected List<Tool> getAvailableTools() {
        return List.of(
            geoLocationTool,
            weatherTool,
            attractionSearchTool,
            restaurantSearchTool,
            hotelSearchTool,
            pdfGenerationTool  // 生成行程PDF
        );
    }
    
    // 添加行程规划专用方法
    public TripPlan planTrip(TripRequest request) {
        // 1. 查询天气
        WeatherForecast weather = getWeather(request.getCity(), request.getDays());
        
        // 2. 搜索景点
        List<Attraction> attractions = searchAttractions(request);
        
        // 3. 搜索餐厅
        List<Restaurant> restaurants = searchRestaurants(request);
        
        // 4. 搜索酒店
        List<Hotel> hotels = searchHotels(request);
        
        // 5. 综合规划
        TripPlan plan = generateTripPlan(weather, attractions, restaurants, hotels, request);
        
        return plan;
    }
}
```

### 3. 添加用户管理系统（优先级：⭐⭐⭐）

#### 3.1 用户实体和服务

**用户实体**：
```java
@Entity
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private String username;
    private String password;  // 加密存储
    private String email;
    private String phone;
    
    @Enumerated(EnumType.STRING)
    private MembershipType membershipType;  // FREE, BASIC, PREMIUM
    
    private Integer queryQuota;  // 查询额度
    private LocalDateTime membershipExpiry;
    
    // getters and setters
}
```

**会员类型枚举**：
```java
public enum MembershipType {
    FREE(10, 0),           // 每月10次，免费
    BASIC(100, 19.9),      // 每月100次，¥19.9/月
    PREMIUM(-1, 49.9);     // 无限次，¥49.9/月
    
    private final int monthlyQuota;
    private final double monthlyPrice;
    
    // constructor, getters
}
```

#### 3.2 JWT认证

**JWT工具类**：
```java
@Component
public class JwtTokenProvider {
    
    @Value("${jwt.secret}")
    private String jwtSecret;
    
    @Value("${jwt.expiration}")
    private long jwtExpiration;
    
    public String generateToken(User user) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + jwtExpiration);
        
        return Jwts.builder()
            .setSubject(user.getId().toString())
            .setIssuedAt(now)
            .setExpiration(expiryDate)
            .signWith(SignatureAlgorithm.HS512, jwtSecret)
            .compact();
    }
    
    public Long getUserIdFromToken(String token) {
        Claims claims = Jwts.parser()
            .setSigningKey(jwtSecret)
            .parseClaimsJws(token)
            .getBody();
        return Long.parseLong(claims.getSubject());
    }
}
```

### 4. 添加前端界面（优先级：⭐⭐⭐⭐）

#### 4.1 技术选型

**推荐方案**：
- React 18 + TypeScript
- Ant Design UI组件库
- Axios HTTP客户端
- EventSource SSE客户端

#### 4.2 核心组件

**聊天界面组件**：
```typescript
// ChatInterface.tsx
import React, { useState, useEffect } from 'react';
import { Input, Button, Card, Avatar, Spin } from 'antd';
import { SendOutlined, RobotOutlined, UserOutlined } from '@ant-design/icons';

interface Message {
  role: 'user' | 'assistant';
  content: string;
  timestamp: Date;
}

export const ChatInterface: React.FC = () => {
  const [messages, setMessages] = useState<Message[]>([]);
  const [input, setInput] = useState('');
  const [loading, setLoading] = useState(false);
  
  const sendMessage = async () => {
    if (!input.trim()) return;
    
    // 添加用户消息
    const userMessage: Message = {
      role: 'user',
      content: input,
      timestamp: new Date()
    };
    setMessages(prev => [...prev, userMessage]);
    setInput('');
    setLoading(true);
    
    // 使用SSE接收流式响应
    const eventSource = new EventSource(
      `/api/agent/stream?query=${encodeURIComponent(input)}`
    );
    
    let assistantMessage = '';
    
    eventSource.onmessage = (event) => {
      const data = JSON.parse(event.data);
      assistantMessage += data.content;
      
      setMessages(prev => {
        const newMessages = [...prev];
        const lastMessage = newMessages[newMessages.length - 1];
        
        if (lastMessage?.role === 'assistant') {
          lastMessage.content = assistantMessage;
        } else {
          newMessages.push({
            role: 'assistant',
            content: assistantMessage,
            timestamp: new Date()
          });
        }
        
        return newMessages;
      });
    };
    
    eventSource.onerror = () => {
      eventSource.close();
      setLoading(false);
    };
  };
  
  return (
    <div className="chat-container">
      <div className="messages">
        {messages.map((msg, idx) => (
          <Card key={idx} className={`message ${msg.role}`}>
            <Avatar icon={msg.role === 'user' ? <UserOutlined /> : <RobotOutlined />} />
            <div className="content">{msg.content}</div>
          </Card>
        ))}
        {loading && <Spin />}
      </div>
      
      <div className="input-area">
        <Input
          value={input}
          onChange={e => setInput(e.target.value)}
          onPressEnter={sendMessage}
          placeholder="输入你的旅行需求..."
          suffix={
            <Button 
              type="primary" 
              icon={<SendOutlined />} 
              onClick={sendMessage}
            />
          }
        />
      </div>
    </div>
  );
};
```

### 5. 添加知识库自动更新（优先级：⭐⭐⭐）

#### 5.1 定时任务配置

**创建定时任务**：
```java
@Component
@EnableScheduling
public class KnowledgeUpdateScheduler {
    
    @Autowired
    private RagService ragService;
    
    @Autowired
    private TravelDataCrawler crawler;
    
    // 每天凌晨2点更新景点数据
    @Scheduled(cron = "0 0 2 * * ?")
    public void updateAttractionData() {
        log.info("开始更新景点数据...");
        List<Document> docs = crawler.crawlAttractionData();
        ragService.addDocuments(docs);
        log.info("景点数据更新完成，共{}条", docs.size());
    }
    
    // 每周一更新旅游攻略
    @Scheduled(cron = "0 0 3 * * MON")
    public void updateTravelGuides() {
        log.info("开始更新旅游攻略...");
        List<Document> docs = crawler.crawlTravelGuides();
        ragService.addDocuments(docs);
        log.info("旅游攻略更新完成，共{}条", docs.size());
    }
}
```

#### 5.2 数据爬虫

**旅游数据爬虫**：
```java
@Component
public class TravelDataCrawler {
    
    @Autowired
    private RestTemplate restTemplate;
    
    public List<Document> crawlAttractionData() {
        List<Document> documents = new ArrayList<>();
        
        // 从公开数据源爬取景点信息
        // 注意：遵守robots.txt和使用频率限制
        
        return documents;
    }
    
    public List<Document> crawlTravelGuides() {
        // 爬取旅游攻略
        return new ArrayList<>();
    }
}
```

### 6. 性能优化（优先级：⭐⭐⭐）

#### 6.1 Redis缓存

**缓存配置**：
```java
@Configuration
@EnableCaching
public class CacheConfig {
    
    @Bean
    public RedisCacheManager cacheManager(RedisConnectionFactory factory) {
        RedisCacheConfiguration config = RedisCacheConfiguration.defaultCacheConfig()
            .entryTtl(Duration.ofHours(1))
            .serializeKeysWith(RedisSerializationContext.SerializationPair
                .fromSerializer(new StringRedisSerializer()))
            .serializeValuesWith(RedisSerializationContext.SerializationPair
                .fromSerializer(new GenericJackson2JsonRedisSerializer()));
        
        return RedisCacheManager.builder(factory)
            .cacheDefaults(config)
            .build();
    }
}
```

**使用缓存**：
```java
@Service
public class AmapService {
    
    @Cacheable(value = "geocode", key = "#address + '_' + #city")
    public GeoLocation geocode(String address, String city) {
        // 地理编码结果缓存7天
    }
    
    @Cacheable(value = "weather", key = "#city + '_' + #days", unless = "#result == null")
    public WeatherForecast getWeather(String city, int days) {
        // 天气数据缓存3小时
    }
    
    @Cacheable(value = "attractions", key = "#city + '_' + #keyword")
    public List<POI> searchPOI(String city, String keyword, String type) {
        // 景点数据缓存24小时
    }
}
```

#### 6.2 异步处理

**异步配置**：
```java
@Configuration
@EnableAsync
public class AsyncConfig {
    
    @Bean
    public Executor taskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(5);
        executor.setMaxPoolSize(10);
        executor.setQueueCapacity(100);
        executor.setThreadNamePrefix("async-");
        executor.initialize();
        return executor;
    }
}
```

**异步方法**：
```java
@Service
public class TripPlanService {
    
    @Async
    public CompletableFuture<List<Attraction>> searchAttractionsAsync(String city) {
        List<Attraction> attractions = amapService.searchPOI(city, "景点", "scenic");
        return CompletableFuture.completedFuture(attractions);
    }
    
    @Async
    public CompletableFuture<List<Restaurant>> searchRestaurantsAsync(String city) {
        List<Restaurant> restaurants = amapService.searchPOI(city, "餐厅", "restaurant");
        return CompletableFuture.completedFuture(restaurants);
    }
    
    // 并行查询
    public TripPlan planTrip(TripRequest request) {
        CompletableFuture<List<Attraction>> attractionsFuture = 
            searchAttractionsAsync(request.getCity());
        CompletableFuture<List<Restaurant>> restaurantsFuture = 
            searchRestaurantsAsync(request.getCity());
        
        CompletableFuture.allOf(attractionsFuture, restaurantsFuture).join();
        
        // 综合规划
        return generatePlan(attractionsFuture.get(), restaurantsFuture.get());
    }
}
```

### 7. 监控和日志（优先级：⭐⭐）

#### 7.1 集成Actuator

**配置监控端点**：
```yaml
management:
  endpoints:
    web:
      exposure:
        include: health,info,metrics,prometheus
  metrics:
    export:
      prometheus:
        enabled: true
```

#### 7.2 自定义监控指标

**API调用监控**：
```java
@Component
public class ApiCallMetrics {
    
    private final Counter apiCallCounter;
    private final Timer apiCallTimer;
    
    public ApiCallMetrics(MeterRegistry registry) {
        this.apiCallCounter = Counter.builder("api.calls.total")
            .description("Total API calls")
            .tag("service", "amap")
            .register(registry);
        
        this.apiCallTimer = Timer.builder("api.calls.duration")
            .description("API call duration")
            .register(registry);
    }
    
    public void recordApiCall(String apiName, long duration) {
        apiCallCounter.increment();
        apiCallTimer.record(duration, TimeUnit.MILLISECONDS);
    }
}
```

## 📦 实施路线图

### 阶段1：核心功能完善（2周）
1. ✅ 集成高德地图API
2. ✅ 创建旅游专用Tools
3. ✅ 优化Prompt工程
4. ✅ 测试基础功能

### 阶段2：用户系统（1周）
1. ✅ 实现用户注册登录
2. ✅ 添加JWT认证
3. ✅ 实现会员体系
4. ✅ 添加查询额度控制

### 阶段3：前端开发（2周）
1. ✅ 搭建React项目
2. ✅ 开发聊天界面
3. ✅ 实现SSE流式响应
4. ✅ 添加用户中心

### 阶段4：性能优化（1周）
1. ✅ 添加Redis缓存
2. ✅ 实现异步处理
3. ✅ 优化数据库查询
4. ✅ 压力测试

### 阶段5：上线部署（1周）
1. ✅ 配置生产环境
2. ✅ 部署到服务器
3. ✅ 配置监控告警
4. ✅ 用户测试

**总计：7周（约1.5个月）**

## 💰 成本优化建议

### API成本控制
1. **缓存策略**：地理编码缓存7天，天气缓存3小时
2. **批量查询**：合并相似请求
3. **免费额度**：高德地图10万次/天免费额度
4. **降级策略**：API失败时使用RAG知识库

### 服务器成本
1. **当前配置**：2核2G已足够MVP阶段
2. **优化建议**：
   - 使用swap虚拟内存
   - 优化JVM参数：`-Xmx1536m -Xms512m`
   - 使用G1垃圾回收器

### 预期成本（月度）
- 服务器：¥0（已有）
- API调用：¥200-500（取决于用户量）
- 域名SSL：¥5
- **总计：¥205-505/月**

## 🎯 关键成功因素

1. **产品质量**
   - AI回复准确率 > 90%
   - 响应时间 < 5秒
   - 系统可用性 > 99%

2. **用户体验**
   - 界面简洁直观
   - 交互流畅自然
   - 功能完整实用

3. **成本控制**
   - API成本 < ¥500/月
   - 缓存命中率 > 60%
   - 服务器资源利用率 < 80%

4. **数据质量**
   - 实时数据准确性
   - 知识库定期更新
   - 用户反馈及时处理

## 📝 总结

基于你当前的Spring Boot项目和之前的MaxKB方案，我建议：

1. **保留当前架构**：Spring Boot + Spring AI更适合企业级应用
2. **整合真实API**：这是最重要的改进，让系统真正可用
3. **添加用户系统**：实现会员体系和付费功能
4. **开发前端界面**：提升用户体验
5. **优化性能**：通过缓存和异步提升响应速度

这样的改进方案既保留了你现有代码的优势，又结合了之前MaxKB方案的业务思路，能够快速实现一个可商用的AI旅游助手系统。

**预期效果**：
- 开发周期：7周
- 月度成本：¥205-505
- 第一年收入：¥7,100（参考精益方案）
- ROI：178%

建议先完成阶段1和阶段2，验证核心功能后再投入更多资源开发前端和优化性能。
