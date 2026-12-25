import { FormEvent, useState } from 'react';

interface Props {
  onLogin: (username: string, password: string) => Promise<void>;
}

export function LoginPage({ onLogin }: Props) {
  const [username, setUsername] = useState('admin');
  const [password, setPassword] = useState('admin123');
  const [error, setError] = useState('');

  const handleSubmit = async (e: FormEvent) => {
    e.preventDefault();
    setError('');
    try {
      await onLogin(username, password);
    } catch {
      setError('Identifiants invalides');
    }
  };

  return (
    <div className="login-box">
      <h2>Connexion - Surveillance des Serres</h2>
      <form onSubmit={handleSubmit}>
        <label>
          Utilisateur
          <input value={username} onChange={(e) => setUsername(e.target.value)} required />
        </label>
        <label>
          Mot de passe
          <input type="password" value={password} onChange={(e) => setPassword(e.target.value)} required />
        </label>
        {error && <p className="error">{error}</p>}
        <button type="submit">Se connecter</button>
      </form>
      <p className="hint">Comptes : admin / admin123 (ADMINISTRATEUR) ou tech / tech123 (TECHNICIEN)</p>
    </div>
  );
}
