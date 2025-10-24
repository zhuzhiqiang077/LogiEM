# 实时监控不同等级任务功能

## 快速导航

本功能为 LogiEM 系统添加了任务优先级管理和实时监控能力。

### 📚 文档列表

1. **[功能说明](./任务实时监控功能说明.md)** - 详细的功能介绍和使用指南
2. **[安装部署说明](./任务实时监控功能安装部署说明.md)** - 完整的安装部署步骤
3. **[测试清单](./任务实时监控功能测试清单.md)** - 全面的功能测试清单
4. **[实现总结](./实时监控不同等级任务功能实现总结.md)** - 技术实现详细总结

## 🎯 核心功能

### 1. 任务优先级
- **高优先级 (1)**: 紧急重要任务，红色标识
- **中优先级 (2)**: 普通任务，黄色标识（默认）
- **低优先级 (3)**: 非紧急任务，绿色标识

### 2. 实时监控看板
- 总体统计：任务总数、运行中、等待中、失败
- 分级统计：按优先级分别展示各状态任务数
- 实时推送：WebSocket 每30秒自动更新
- 灵活控制：支持开关实时推送，手动刷新

### 3. 任务列表增强
- 新增优先级列，彩色区分
- 新增优先级筛选功能
- 保持原有功能完整

## 🚀 快速开始

### 数据库升级

```sql
-- 执行SQL脚本
mysql -u username -p database < arius-admin/init/sql/add_task_priority.sql
```

### 后端部署

```bash
cd arius-admin
mvn clean package -DskipTests
# 重启后端服务
```

### 前端部署

```bash
cd arius-console
npm install
npm run build
# 部署前端资源
```

详细步骤请参考：[安装部署说明](./任务实时监控功能安装部署说明.md)

## 📊 API接口

### 获取监控统计
```
GET /v3/op/worktask/monitor/statistics
```

### 按优先级获取任务
```
GET /v3/op/worktask/monitor/tasks-by-priority?priority={1|2|3}
```

### WebSocket实时推送
```
ws://your-domain/ws/task-monitor
订阅主题：/topic/task-monitor
```

## 🏗️ 技术架构

### 后端
- Spring Boot + WebSocket
- STOMP 协议
- 定时任务（每30秒推送）

### 前端
- React + TypeScript
- SockJS + STOMP.js
- Ant Design

### 数据库
- MySQL 5.7+
- 新增 priority 字段
- 添加索引优化查询

## 📁 文件清单

### 后端新增文件
```
arius-admin/
├── arius-admin-client/src/main/java/.../
│   ├── constant/task/WorkTaskPriorityEnum.java
│   └── bean/vo/task/WorkTaskMonitorVO.java
├── arius-admin-rest/src/main/java/.../
│   ├── config/WebSocketConfig.java
│   └── controller/.../OpTaskMonitorController.java
├── arius-admin-task/src/main/java/.../
│   └── monitor/TaskMonitorPushTask.java
└── init/sql/add_task_priority.sql
```

### 前端新增文件
```
arius-console/
├── src/
│   ├── lib/useTaskMonitorWebSocket.ts
│   └── container/work-order/
│       ├── task-monitor.tsx
│       └── task-monitor.less
```

### 文档文件
```
doc/
├── 任务实时监控功能说明.md
├── 任务实时监控功能安装部署说明.md
├── 任务实时监控功能测试清单.md
└── 实时监控不同等级任务功能实现总结.md
```

## 🎨 界面预览

### 监控看板
- 总体统计卡片
- 三个优先级统计卡片
- 实时连接状态显示
- 最后更新时间

### 任务列表
- 优先级列（彩色标识）
- 优先级筛选下拉框
- 其他筛选条件

## ✅ 测试状态

- [x] 数据模型扩展
- [x] API接口开发
- [x] WebSocket配置
- [x] 定时任务开发
- [x] 前端组件开发
- [x] 文档编写
- [ ] 集成测试（待进行）
- [ ] 性能测试（待进行）

## 🔧 配置说明

### 修改推送频率
编辑 `TaskMonitorPushTask.java`：
```java
cron = "0/30 * * * * ? *"  // 改为 0/60 表示每60秒
```

### 修改WebSocket端点
编辑 `WebSocketConfig.java`：
```java
registry.addEndpoint("/ws/task-monitor")  // 修改端点路径
```

## 📖 使用指南

### 访问监控看板
1. 登录 LogiEM 系统
2. 导航到：工单管理 -> 任务监控
3. 查看实时统计数据

### 筛选任务
1. 进入任务列表页面
2. 选择"任务优先级"下拉框
3. 选择要查看的优先级
4. 点击"查询"按钮

### 设置任务优先级
创建任务时在请求中添加：
```json
{
  "priority": 1  // 1-高, 2-中, 3-低
}
```

## ⚠️ 注意事项

1. **数据库迁移**: 请在低峰期执行
2. **WebSocket支持**: 确保Nginx配置正确
3. **浏览器兼容**: 推荐使用现代浏览器
4. **依赖安装**: 前后端需安装新依赖

## 🐛 故障排查

### WebSocket连接失败
- 检查后端服务是否启动
- 检查防火墙端口是否开放
- 检查Nginx配置

### 数据不更新
- 检查WebSocket连接状态
- 检查定时任务日志
- 尝试手动刷新

详细排查步骤请参考：[安装部署说明](./任务实时监控功能安装部署说明.md#七故障排查)

## 📞 技术支持

如遇到问题：
1. 查看详细文档
2. 检查测试清单
3. 联系开发团队

## 📝 版本历史

- **v1.0.0** (2025-10-24)
  - 初始版本发布
  - 支持任务优先级管理
  - 支持实时监控看板
  - 支持优先级筛选

## 🎯 后续计划

### 短期
- [ ] 任务优先级批量修改
- [ ] 优先级变更历史
- [ ] 自定义推送频率

### 中期
- [ ] 优先级告警机制
- [ ] 监控数据导出
- [ ] 移动端适配

### 长期
- [ ] 智能优先级推荐
- [ ] 任务调度优化
- [ ] 可视化报表

---

**最后更新**: 2025-10-24  
**维护团队**: LogiEM开发组
