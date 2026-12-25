import { Client } from '@stomp/stompjs';
import { WsNotification } from '../types';

export function connectNotifications(onMessage: (notif: WsNotification) => void): () => void {
  const protocol = window.location.protocol === 'https:' ? 'wss:' : 'ws:';
  const brokerURL = `${protocol}//${window.location.host}/ws`;

  const client = new Client({
    brokerURL,
    reconnectDelay: 5000,
    onConnect: () => {
      client.subscribe('/topic/notifications', (msg) => {
        try {
          onMessage(JSON.parse(msg.body) as WsNotification);
        } catch {
          // Ignorer message malformé
        }
      });
    }
  });

  client.activate();
  return () => {
    client.deactivate();
  };
}
