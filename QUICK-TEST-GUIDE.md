# 快速测试指南

## 🚀 第一步改造完成！

恭喜！我们已经完成了第一步改造：**集成高德地图API和创建旅游专用Tools**

---

## 📋 已完成的工作

### 1. 新增依赖
- ✅ WebFlux（HTTP客户端）
- ✅ FastJSON2（JSON处理）
- ✅ Spring Cache（缓存支持）

### 2. 新增配置
- ✅ API配置类（高德地图、聚合数据）
- ✅ 缓存配置类（Redis多级缓存）

### 3. 新增数据模型
- ✅ GeoLocation（地理位置）
- ✅ POI（景点/餐厅/酒店）
- ✅ WeatherInfo（天气信息）

### 4. 新增服务
- ✅ AmapService（高德地图API服务）
  - 地理编码
  - POI搜索
  - 天气查询
  - 路径规划

### 5. 新增工具
- ✅ GeoLocationTool（地理位置查询）
- ✅ WeatherTool（天气查询）
- ✅ AttractionSearchTool（景点搜索）
- ✅ RestaurantSearchTool（餐厅搜索）
- ✅ HotelSearchTool（酒店搜索）

---

## 🔧 配置步骤

### 步骤1：申请高德地图API Key

1. 访问：https://lbs.amap.com/
2. 注册账号并登录
3. 进入"应用管理" → "我的应用"
4. 创建新应用
5. 添加Key，选择"Web服务"类型
6. 复制API Key

**免费额度**：10万次/天（足够使用）

### 步骤2：配置环境变量

在项目根目录创建 `.env` 文件（或配置系统环境变量）：

```properties
# 高德地图API Key
AMAP_API_KEY=your_amap_api_key_here

# 聚合数据API Key（可选，用于火车票查询）
JUHE_API_KEY=your_juhe_api_key_here

# 阿里云通义千问API Key（已有）
AI_DASHSCOPE_API_KEY=your_dashscope_api_key_here
```

**或者直接修改 `application.yml`**：

```yaml
api:
  amap:
    api-key: 你的高德地图API_Key
```

### 步骤3：启动Redis

确保Redis服务已启动：

```bash
# Windows
redis-server.exe

# Linux/Mac
redis-server
```

### 步骤4：启动PostgreSQL

确保PostgreSQL服务已启动，并且已创建数据库。

---

## 🧪 测试方法

### 方法1：单元测试（推荐）

创建测试类测试各个工具：

```java
@SpringBootTest
class AmapServiceTest {
    
    @Autowired
    private AmapService amapService;
    
    @Test
    void testGeocode() {
        GeoLocation location = amapService.geocode("天安门", "北京");
        assertNotNull(location);
        System.out.println("地理位置: " + location);
    }
    
    @Test
    void testSearchAttractions() {
        List<POI> attractions = amapService.searchPOI("北京", "故宫", "scenic", 5);
        assertFalse(attractions.isEmpty());
        attractions.forEach(poi -> System.out.println("景点: " + poi.getName()));
    }
    
    @Test
    void testGetWeather() {
        WeatherInfo weather = amapService.getWeather("北京");
        assertNotNull(weather);
        System.out.println("天气: " + weather);
    }
}
```

### 方法2：通过Swagger测试

1. 启动应用：
```bash
mvn spring-boot:run
```

2. 访问Swagger UI：
```
http://localhost:8082/api/swagger-ui.html
```

3. 测试工具接口（需要先集成到Agent）

### 方法3：直接调用服务

创建一个简单的测试Controller：

```java
@RestController
@RequestMapping("/test")
public class TestController {
    
    @Autowired
    private AmapService amapService;
    
    @GetMapping("/geocode")
    public GeoLocation testGeocode(@RequestParam String address) {
        return amapService.geocode(address, null);
    }
    
    @GetMapping("/attractions")
    public List<POI> testAttractions(@RequestParam String city) {
        return amapService.searchPOI(city, "景点", "scenic", 10);
    }
    
    @GetMapping("/weather")
    public WeatherInfo testWeather(@RequestParam String city) {
        return amapService.getWeather(city);
    }
}
```

然后访问：
- http://localhost:8082/api/test/geocode?address=天安门
- http://localhost:8082/api/test/attractions?city=北京
- http://localhost:8082/api/test/weather?city=北京

---

## 🎯 验证清单

### 基础功能验证

- [ ] 项目能正常编译（`mvn clean compile`）
- [ ] 项目能正常启动（`mvn spring-boot:run`）
- [ ] Redis连接正常
- [ ] PostgreSQL连接正常

### API功能验证

- [ ] 地理编码功能正常（地址→坐标）
- [ ] POI搜索功能正常（景点/餐厅/酒店）
- [ ] 天气查询功能正常
- [ ] 缓存功能正常（第二次查询更快）

### 工具功能验证

- [ ] GeoLocationTool能正常调用
- [ ] WeatherTool能正常调用
- [ ] AttractionSearchTool能正常调用
- [ ] RestaurantSearchTool能正常调用
- [ ] HotelSearchTool能正常调用

---

## 🐛 常见问题

### 问题1：API Key无效

**症状**：返回错误 "INVALID_USER_KEY"

**解决**：
1. 检查API Key是否正确配置
2. 检查API Key是否已启用
3. 检查API Key的服务类型是否为"Web服务"

### 问题2：Redis连接失败

**症状**：启动时报错 "Unable to connect to Redis"

**解决**：
1. 确保Redis服务已启动
2. 检查Redis端口（默认6379）
3. 检查application.yml中的Redis配置

### 问题3：缓存不生效

**症状**：每次查询都调用API

**解决**：
1. 检查@EnableCaching注解是否添加
2. 检查@Cacheable注解是否正确
3. 检查Redis是否正常工作

### 问题4：编译错误

**症状**：找不到某些类

**解决**：
1. 运行 `mvn clean install` 重新编译
2. 刷新IDE的Maven依赖
3. 检查pom.xml中的依赖是否正确

---

## 📊 性能测试

### 测试缓存效果

```java
@Test
void testCachePerformance() {
    // 第一次查询（无缓存）
    long start1 = System.currentTimeMillis();
    GeoLocation location1 = amapService.geocode("天安门", "北京");
    long time1 = System.currentTimeMillis() - start1;
    System.out.println("第一次查询耗时: " + time1 + "ms");
    
    // 第二次查询（有缓存）
    long start2 = System.currentTimeMillis();
    GeoLocation location2 = amapService.geocode("天安门", "北京");
    long time2 = System.currentTimeMillis() - start2;
    System.out.println("第二次查询耗时: " + time2 + "ms");
    
    // 缓存应该显著提升速度
    assertTrue(time2 < time1 / 10);
}
```

**预期结果**：
- 第一次查询：200-500ms
- 第二次查询：< 10ms（从Redis读取）

---

## 🎉 测试成功标志

如果以下测试都通过，说明第一步改造成功：

1. ✅ 项目能正常启动
2. ✅ 能查询地理位置信息
3. ✅ 能搜索景点/餐厅/酒店
4. ✅ 能查询天气信息
5. ✅ 缓存功能正常工作
6. ✅ 响应时间在可接受范围内

---

## 📝 下一步

测试通过后，继续进行：

1. **优化Prompt工程**
   - 创建旅游专用Prompt模板
   - 设计工具调用策略

2. **集成Tools到Agent**
   - 更新ToolRegistration
   - 修改LiManus Agent

3. **端到端测试**
   - 测试完整对话流程
   - 验证Agent能正确调用工具

---

## 💡 测试建议

### 测试数据

**地理位置测试**：
- 天安门、故宫、长城
- 上海外滩、东方明珠
- 广州塔、珠江

**景点搜索测试**：
- 北京：故宫、天坛、颐和园
- 上海：外滩、迪士尼、东方明珠
- 杭州：西湖、灵隐寺、雷峰塔

**餐厅搜索测试**：
- 北京：烤鸭、火锅、川菜
- 上海：本帮菜、小笼包、海鲜
- 成都：火锅、串串、川菜

**天气查询测试**：
- 北京、上海、广州、深圳、杭州

### 测试技巧

1. **先测试单个功能**，确保每个API调用都正常
2. **观察日志输出**，查看API调用和缓存情况
3. **测试边界情况**，如不存在的地址、城市
4. **测试缓存效果**，验证第二次查询更快
5. **测试并发情况**，多个请求同时查询

---

**祝测试顺利！** 🎊

如有问题，请查看日志或联系开发团队。
