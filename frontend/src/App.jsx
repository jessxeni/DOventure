import React, { useEffect, useState } from 'react';

function App() {
  const [data, setData] = useState(null);

  useEffect(() => {
    const API_URL = import.meta.env.VITE_API_URL;

    fetch(`${API_URL}/api/users`)
        .then(res => res.json())
        .then(data => setData(data))
        .catch(err => console.error(err));
  }, []);

  return (
      <div>
        <h1>Backend Daten:</h1>
        <pre>{JSON.stringify(data, null, 2)}</pre>
      </div>
  );
}

export default App;
