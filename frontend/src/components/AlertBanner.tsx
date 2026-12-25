import { WsNotification } from '../types';

interface Props {
  notifications: WsNotification[];
  onClear: () => void;
}

export function AlertBanner({ notifications, onClear }: Props) {
  if (notifications.length === 0) return null;
  const latest = notifications[0];
  return (
    <div className="ws-banner">
      <span>
        <strong>[WebSocket] {latest.type}</strong> ({latest.serreId || 'Système'}) : {latest.message}
      </span>
      <button onClick={onClear}>Fermer</button>
    </div>
  );
}
