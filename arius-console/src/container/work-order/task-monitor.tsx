import React, { useState, useEffect } from 'react';
import { Card, Row, Col, Statistic, Badge, Spin, Switch } from 'antd';
import { ITaskMonitor } from '@types/task-types';
import { getTaskMonitorStatistics } from 'api/task-api';
import { useTaskMonitorWebSocket } from 'lib/useTaskMonitorWebSocket';
import './task-monitor.less';

const TaskMonitor: React.FC = () => {
  const [loading, setLoading] = useState(false);
  const [monitorData, setMonitorData] = useState<ITaskMonitor | null>(null);
  const [useWebSocket, setUseWebSocket] = useState(true);

  // WebSocket连接
  const { connected, monitorData: wsMonitorData } = useTaskMonitorWebSocket({
    autoConnect: useWebSocket,
    onMessage: (data) => {
      setMonitorData(data);
    },
    onError: (error) => {
      console.error('WebSocket错误:', error);
    },
  });

  // 获取监控数据
  const fetchMonitorData = () => {
    setLoading(true);
    getTaskMonitorStatistics()
      .then((res) => {
        if (res) {
          setMonitorData(res);
        }
      })
      .finally(() => {
        setLoading(false);
      });
  };

  useEffect(() => {
    // 初始加载数据
    fetchMonitorData();
  }, []);

  const renderPriorityCard = (
    title: string,
    total: number,
    running: number,
    waiting: number,
    failed: number,
    color: string
  ) => {
    return (
      <Card
        title={
          <span>
            <Badge color={color} />
            {title}优先级任务
          </span>
        }
        bordered={false}
        className="priority-card"
      >
        <Row gutter={16}>
          <Col span={6}>
            <Statistic title="总数" value={total} />
          </Col>
          <Col span={6}>
            <Statistic
              title="运行中"
              value={running}
              valueStyle={{ color: '#3f8600' }}
            />
          </Col>
          <Col span={6}>
            <Statistic
              title="等待中"
              value={waiting}
              valueStyle={{ color: '#cf1322' }}
            />
          </Col>
          <Col span={6}>
            <Statistic
              title="失败"
              value={failed}
              valueStyle={{ color: '#f50' }}
            />
          </Col>
        </Row>
      </Card>
    );
  };

  if (loading && !monitorData) {
    return (
      <div className="loading-container">
        <Spin size="large" tip="加载中..." />
      </div>
    );
  }

  return (
    <div className="task-monitor-container">
      <div className="monitor-header">
        <h2>任务实时监控</h2>
        <div className="monitor-actions">
          <span className="connection-status">
            <Badge status={connected ? 'processing' : 'default'} />
            {connected ? '已连接' : '未连接'}
          </span>
          <span style={{ marginLeft: 16 }}>
            实时推送：
            <Switch
              checked={useWebSocket}
              onChange={setUseWebSocket}
              style={{ marginLeft: 8 }}
            />
          </span>
          <a onClick={fetchMonitorData} style={{ marginLeft: 16 }}>
            手动刷新
          </a>
        </div>
      </div>

      {monitorData && (
        <>
          {/* 总体统计 */}
          <Card title="总体统计" bordered={false} className="total-card">
            <Row gutter={16}>
              <Col span={6}>
                <Statistic
                  title="任务总数"
                  value={monitorData.totalTasks}
                  prefix={<i className="icon-total" />}
                />
              </Col>
              <Col span={6}>
                <Statistic
                  title="运行中"
                  value={monitorData.totalRunning}
                  valueStyle={{ color: '#3f8600' }}
                  prefix={<i className="icon-running" />}
                />
              </Col>
              <Col span={6}>
                <Statistic
                  title="等待中"
                  value={monitorData.totalWaiting}
                  valueStyle={{ color: '#cf1322' }}
                  prefix={<i className="icon-waiting" />}
                />
              </Col>
              <Col span={6}>
                <Statistic
                  title="失败"
                  value={monitorData.totalFailed}
                  valueStyle={{ color: '#f50' }}
                  prefix={<i className="icon-failed" />}
                />
              </Col>
            </Row>
          </Card>

          {/* 按优先级统计 */}
          <Row gutter={16} style={{ marginTop: 16 }}>
            <Col span={8}>
              {renderPriorityCard(
                '高',
                monitorData.highPriorityTotal,
                monitorData.highPriorityRunning,
                monitorData.highPriorityWaiting,
                monitorData.highPriorityFailed,
                '#f5222d'
              )}
            </Col>
            <Col span={8}>
              {renderPriorityCard(
                '中',
                monitorData.mediumPriorityTotal,
                monitorData.mediumPriorityRunning,
                monitorData.mediumPriorityWaiting,
                monitorData.mediumPriorityFailed,
                '#faad14'
              )}
            </Col>
            <Col span={8}>
              {renderPriorityCard(
                '低',
                monitorData.lowPriorityTotal,
                monitorData.lowPriorityRunning,
                monitorData.lowPriorityWaiting,
                monitorData.lowPriorityFailed,
                '#52c41a'
              )}
            </Col>
          </Row>

          <div className="update-time">
            最后更新时间：{new Date(monitorData.timestamp).toLocaleString()}
          </div>
        </>
      )}
    </div>
  );
};

export default TaskMonitor;
