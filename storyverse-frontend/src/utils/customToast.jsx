import toast from 'react-hot-toast';

const success = (message) => {
  return toast.success((t) => (
    <span style={{ display: 'flex', alignItems: 'center', gap: '8px', width: '100%' }}>
      <span style={{ flex: 1 }}>{message}</span>
      <button
        onClick={() => toast.dismiss(t.id)}
        style={{
          background: 'transparent',
          border: 'none',
          color: '#fff',
          cursor: 'pointer',
          fontSize: '18px',
          padding: '0',
          opacity: 0.6,
          lineHeight: 1,
        }}
        onMouseEnter={(e) => e.target.style.opacity = '1'}
        onMouseLeave={(e) => e.target.style.opacity = '0.6'}
      >
        ✕
      </button>
    </span>
  ));
};

const error = (message) => {
  return toast.error((t) => (
    <span style={{ display: 'flex', alignItems: 'center', gap: '8px', width: '100%' }}>
      <span style={{ flex: 1 }}>{message}</span>
      <button
        onClick={() => toast.dismiss(t.id)}
        style={{
          background: 'transparent',
          border: 'none',
          color: '#fff',
          cursor: 'pointer',
          fontSize: '18px',
          padding: '0',
          opacity: 0.6,
          lineHeight: 1,
        }}
        onMouseEnter={(e) => e.target.style.opacity = '1'}
        onMouseLeave={(e) => e.target.style.opacity = '0.6'}
      >
        ✕
      </button>
    </span>
  ));
};

const customToast = {
  success,
  error,
};

export default customToast;
