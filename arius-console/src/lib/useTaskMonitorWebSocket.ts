import { useState, useEffect, useRef } from 'react';
import SockJS from 'sockjs-client';
import { Client, IMessage } from '@stomp/stompjs';
import { ITaskMonitor } from '@types/task-types';

interface UseTaskMonitorWebSocketOptions {
  autoConnect?: boolean;
  onMessage?: (data: ITaskMonitor) => void;
  onError?: (error: any) => void;
}

/**
 * 任务监控WebSocket Hook
 * 使用STOMP协议连接WebSocket
 */
export const useTaskMonitorWebSocket = (options: UseTaskMonitorWebSocketOptions = {}) => {
  const { autoConnect = true, onMessage, onError } = options;
  const [connected, setConnected] = useState(false);
  const [monitorData, setMonitorData] = useState<ITaskMonitor | null>(null);
  const clientRef = useRef<Client | null>(null);

  const connect = () => {
    if (clientRef.current?.connected) {
      return;
    }

    try {
      // 创建SockJS连接
      const socket = new SockJS('/ws/task-monitor');
      
      // 创建STOMP客户端
      const stompClient = new Client({
        webSocketFactory: () => socket as any,
        debug: (str) => {
          console.log('STOMP Debug:', str);
        },
        reconnectDelay: 5000,
        heartbeatIncoming: 4000,
        heartbeatOutgoing: 4000,
      });

      // 连接成功回调
      stompClient.onConnect = () => {
        console.log('WebSocket connected');
        setConnected(true);

        // 订阅任务监控主题
        stompClient.subscribe('/topic/task-monitor', (message: IMessage) => {
          try {
            const data: ITaskMonitor = JSON.parse(message.body);
            setMonitorData(data);
            if (onMessage) {
              onMessage(data);
            }
          } catch (error) {
            console.error('Failed to parse message:', error);
          }
        });

        // 发送订阅消息
        stompClient.publish({
          destination: '/app/subscribe',
          body: JSON.stringify({ action: 'subscribe' }),
        });
      };

      // 连接错误回调
      stompClient.onStompError = (frame) => {
        console.error('STOMP error:', frame);
        setConnected(false);
        if (onError) {
          onError(frame);
        }
      };

      // 连接断开回调
      stompClient.onDisconnect = () => {
        console.log('WebSocket disconnected');
        setConnected(false);
      };

      // 激活连接
      stompClient.activate();
      clientRef.current = stompClient;
    } catch (error) {
      console.error('Failed to connect WebSocket:', error);
      if (onError) {
        onError(error);
      }
    }
  };

  const disconnect = () => {
    if (clientRef.current) {
      clientRef.current.deactivate();
      clientRef.current = null;
      setConnected(false);
    }
  };

  useEffect(() => {
    if (autoConnect) {
      connect();
    }

    return () => {
      disconnect();
    };
  }, [autoConnect]);

  return {
    connected,
    monitorData,
    connect,
    disconnect,
  };
};
