interface FooterProps {
  onNavigate: (path: string) => void;
}

export function Footer({ onNavigate }: FooterProps) {
  const handleClick = (path: string) => (e: React.MouseEvent) => {
    e.preventDefault();
    window.history.pushState({}, '', path);
    onNavigate(path);
  };

  return (
    <footer style={{
      borderTop: '1px solid #e5e7eb',
      padding: '1rem',
      textAlign: 'center',
      fontSize: '14px',
      color: '#6b7280',
      marginTop: 'auto',
    }}>
      <a href="/impressum" onClick={handleClick('/impressum')} style={{ color: '#6b7280', marginRight: '1.5rem' }}>
        Impressum
      </a>
      <a href="/datenschutz" onClick={handleClick('/datenschutz')} style={{ color: '#6b7280' }}>
        Datenschutz
      </a>
    </footer>
  );
}
