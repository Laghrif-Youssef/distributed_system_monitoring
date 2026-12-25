import { useEffect, useState } from 'react';
import { connectNotifications } from '../services/ws';
import { WsNotification } from '../types';

export function useWebSocket(enabled: boolean, onEvent?: () => void) {
  const [notifications, setNotifications] = useState<WsNotification[]>([]);

  useEffect(() => {
    if (!enabled) return;
    const disconnect = connectNotifications((notif) => {
      setNotifications((prev) => [notif, ...prev].slice(0, 10));
      if (onEvent) onEvent();
    });
    return disconnect;
  }, [enabled]);

  const clearNotifications = () => setNotifications([]);

  return { notifications, clearNotifications };
}
