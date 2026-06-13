import React, { useState, useEffect } from 'react';
import axios from 'axios';

// URL base de tu backend en Spring Boot (Puerto 8081)
const API_BASE_URL = 'http://localhost:8081/api';

function App() {
  const [codigo, setCodigo] = useState('');
  const [carrito, setCarrito] = useState([]);
  const [inventario, setInventario] = useState([]); // Para ver el stock de toda la tienda
  const [usuarioId, setUsuarioId] = useState(1); // Id del cajero activo
  const [mensaje, setMensaje] = useState({ tipo: '', texto: '' });

  // Cargar todo el inventario al arrancar la página
  const obtenerInventario = async () => {
    try {
      const response = await axios.get(`${API_BASE_URL}/productos`);
      setInventario(response.data);
    } catch (error) {
      console.error("Error al obtener el inventario:", error);
    }
  };

  useEffect(() => {
    obtenerInventario();
  }, []);

  // 1. Buscar producto por código de barras (Simula el escáner)
  const buscarProducto = async (e) => {
    e.preventDefault();
    if (!codigo.trim()) return;

    try {
      setMensaje({ tipo: '', texto: '' });
      const response = await axios.get(`${API_BASE_URL}/productos/codigo/${codigo}`);
      const producto = response.data;

      // Verificar si ya está en el carrito el artículo escaneado
      const existe = carrito.find(item => item.idProducto === producto.idProducto);

      if (existe) {
        // Regla de negocio: Validar que no se pida más de lo que hay en la BD
        if (existe.cantidad + 1 > producto.stock) {
          setMensaje({ tipo: 'error', texto: `Stock insuficiente. Solo quedan ${producto.stock} piezas de ${producto.descripcion}.` });
          return;
        }
        setCarrito(carrito.map(item =>
          item.idProducto === producto.idProducto 
            ? { ...item, cantidad: item.cantidad + 1 } 
            : item
        ));
      } else {
        if (producto.stock < 1) {
          setMensaje({ tipo: 'error', texto: `El producto ${producto.descripcion} ya no tiene existencias.` });
          return;
        }
        // Agregarlo por primera vez al carrito de la sesión
        setCarrito([...carrito, { ...producto, cantidad: 1 }]);
      }
      setCodigo(''); // Limpiar el campo para el siguiente escaneo
    } catch (error) {
      if (error.response && error.response.status === 404) {
        setMensaje({ tipo: 'error', texto: 'Producto no registrado en el inventario.' });
      } else {
        setMensaje({ tipo: 'error', texto: 'Error de conexión con el servidor backend.' });
      }
    }
  };

  // 2. Calcular el total acumulado de la venta actual
  const calcularTotal = () => {
    return carrito.reduce((acc, item) => acc + (item.precio * item.cantidad), 0);
  };

  // 3. Enviar la orden de venta al backend transaccional (@Transactional)
  const procesarCobro = async () => {
    if (carrito.length === 0) {
      setMensaje({ tipo: 'error', texto: 'No puedes cobrar un carrito vacío.' });
      return;
    }

    // Estructurar el JSON exactamente como lo espera el DTO de Spring Boot
    const ordenVentaDTO = {
      idUsuario: usuarioId,
      items: carrito.map(item => ({
        idProducto: item.idProducto,
        cantidad: item.cantidad
      }))
    };

    try {
      const response = await axios.post(`${API_BASE_URL}/ventas`, ordenVentaDTO);
      setMensaje({ 
        tipo: 'success', 
        texto: `¡Venta procesada con éxito! Ticket Folio #${response.data.idVenta} generado. Total: $${response.data.total.toFixed(2)}` 
      });
      setCarrito([]); // Vaciar la mesa de cobro
      obtenerInventario(); // <--- Volver a consultar la BD para refrescar los stocks actualizados
    } catch (error) {
      if (error.response && error.response.data) {
        setMensaje({ tipo: 'error', texto: error.response.data });
      } else {
        setMensaje({ tipo: 'error', texto: 'Ocurrió un error crítico al procesar el cobro.' });
      }
    }
  };

  return (
    <div style={{ fontFamily: 'Segoe UI, Tahoma, Geneva, Verdana, sans-serif', padding: '30px', backgroundColor: '#f0f2f5', minHeight: '100vh' }}>
      
      {/* ENCABEZADO DEL SISTEMA */}
      <header style={{ backgroundColor: '#1e293b', color: 'white', padding: '20px', borderRadius: '10px', marginBottom: '25px', boxShadow: '0 4px 6px -1px rgba(0,0,0,0.1)' }}>
        <h1 style={{ margin: 0, fontSize: '28px', fontWeight: '600' }}>Sistema de Punto de Venta (POS)</h1>
        <p style={{ margin: '5px 0 0 0', fontSize: '14px', color: '#cbd5e1' }}>Sesión del Cajero ID: {usuarioId} | Operador activo</p>
      </header>

      {/* ALERTAS Y NOTIFICACIONES */}
      {mensaje.texto && (
        <div style={{
          padding: '15px',
          borderRadius: '8px',
          marginBottom: '25px',
          backgroundColor: mensaje.tipo === 'error' ? '#fee2e2' : '#dcfce7',
          color: mensaje.tipo === 'error' ? '#991b1b' : '#166534',
          border: `1px solid ${mensaje.tipo === 'error' ? '#fca5a5' : '#86efac'}`,
          fontWeight: '5px'
        }}>
          {mensaje.texto}
        </div>
      )}

      {/* BLOQUE PRINCIPAL INTERACTIVO */}
      <div style={{ display: 'flex', gap: '25px', marginBottom: '30px' }}>
        
        {/* COLUMNA IZQUIERDA: ESCÁNER Y TABLA DEL CARRITO */}
        <div style={{ flex: 2, backgroundColor: 'white', padding: '25px', borderRadius: '10px', boxShadow: '0 4px 6px -1px rgba(0,0,0,0.05)' }}>
          <h2 style={{ marginTop: 0, fontSize: '20px', color: '#334155', marginBottom: '15px' }}>Venta en Curso</h2>
          
          <form onSubmit={buscarProducto} style={{ marginBottom: '25px', display: 'flex', gap: '12px' }}>
            <input
              type="text"
              placeholder="Escanee o digite un código de barras (Ej: 7501055300075)..."
              value={codigo}
              onChange={(e) => setCodigo(e.target.value)}
              style={{ flex: 1, padding: '14px', borderRadius: '6px', border: '1px solid #cbd5e1', fontSize: '16px', outline: 'none' }}
            />
            <button type="submit" style={{ padding: '14px 24px', backgroundColor: '#3b82f6', color: 'white', border: 'none', borderRadius: '6px', cursor: 'pointer', fontSize: '16px', fontWeight: '500', transition: 'background 0.2s' }}>
              Simular Escaneo
            </button>
          </form>

          <table style={{ width: '100%', borderCollapse: 'collapse', textAlign: 'left' }}>
            <thead>
              <tr style={{ backgroundColor: '#f8fafc', borderBottom: '2px solid #e2e8f0' }}>
                <th style={{ padding: '14px', color: '#475569' }}>Producto</th>
                <th style={{ padding: '14px', color: '#475569' }}>Código</th>
                <th style={{ padding: '14px', color: '#475569' }}>Precio Unitario</th>
                <th style={{ padding: '14px', color: '#475569', textAlign: 'center' }}>Cantidad</th>
                <th style={{ padding: '14px', color: '#475569', textAlign: 'right' }}>Subtotal</th>
              </tr>
            </thead>
            <tbody>
              {carrito.length === 0 ? (
                <tr>
                  <td colSpan="5" style={{ padding: '30px', textAlign: 'center', color: '#94a3b8', fontSize: '16px' }}>
                    El carrito está vacío. Escanea un producto para comenzar la transacción.
                  </td>
                </tr>
              ) : (
                carrito.map((item) => (
                  <tr key={item.idProducto} style={{ borderBottom: '1px solid #f1f5f9', transition: 'background 0.2s' }}>
                    <td style={{ padding: '14px', fontWeight: '500', color: '#1e293b' }}>{item.descripcion}</td>
                    <td style={{ padding: '14px', color: '#64748b' }}>{item.codigoBarras}</td>
                    <td style={{ padding: '14px', color: '#1e293b' }}>${item.precio.toFixed(2)}</td>
                    <td style={{ padding: '14px', textAlign: 'center', color: '#1e293b', fontWeight: '600' }}>{item.cantidad} pza(s)</td>
                    <td style={{ padding: '14px', textAlign: 'right', fontWeight: '700', color: '#0f172a' }}>
                      ${(item.precio * item.cantidad).toFixed(2)}
                    </td>
                  </tr>
                ))
              )}
            </tbody>
          </table>
        </div>

        {/* COLUMNA DERECHA: PANEL FOCAL DE COBRO */}
        <div style={{ flex: 1, backgroundColor: 'white', padding: '25px', borderRadius: '10px', boxShadow: '0 4px 6px -1px rgba(0,0,0,0.05)', display: 'flex', flexDirection: 'column', justifyContent: 'space-between', maxHeight: '320px' }}>
          <div>
            <h2 style={{ marginTop: 0, borderBottom: '2px solid #f1f5f9', paddingBottom: '12px', fontSize: '20px', color: '#334155' }}>Resumen de Cuenta</h2>
            <div style={{ display: 'flex', flexDirection: 'column', margin: '25px 0' }}>
              <span style={{ fontSize: '14px', color: '#64748b', fontWeight: '600', marginBottom: '5px' }}>TOTAL NETO A PAGAR:</span>
              <span style={{ fontSize: '42px', fontWeight: '800', color: '#16a34a', letterSpacing: '-1px' }}>
                ${calcularTotal().toFixed(2)}
              </span>
            </div>
          </div>

          <button
            onClick={procesarCobro}
            style={{
              width: '100%',
              padding: '16px',
              backgroundColor: '#16a34a',
              color: 'white',
              border: 'none',
              borderRadius: '6px',
              fontSize: '18px',
              fontWeight: '700',
              cursor: 'pointer',
              boxShadow: '0 4px 14px 0 rgba(22,163,74,0.3)',
              transition: 'background 0.2s'
            }}
          >
            PAGAR Y EMITIR TICKET
          </button>
        </div>
      </div>

      {/* SECCIÓN INFERIOR: MONITOR DE STOCK COMPLETO DE LA TIENDA (AUDITORÍA BD) */}
      <div style={{ backgroundColor: 'white', padding: '25px', borderRadius: '10px', boxShadow: '0 4px 6px -1px rgba(0,0,0,0.05)' }}>
        <h2 style={{ marginTop: 0, fontSize: '18px', color: '#475569', marginBottom: '15px', borderBottom: '1px solid #f1f5f9', paddingBottom: '10px' }}>
          Monitor en Tiempo Real del Inventario (PostgreSQL en Docker)
        </h2>
        <div style={{ display: 'flex', gap: '15px', flexWrap: 'wrap' }}>
          {inventario.length === 0 ? (
            <p style={{ color: '#94a3b8' }}>Cargando base de datos...</p>
          ) : (
            inventario.map(prod => (
              <div key={prod.idProducto} style={{ border: '1px solid #e2e8f0', padding: '15px', borderRadius: '8px', minWidth: '200px', backgroundColor: '#fafafa' }}>
                <h4 style={{ margin: '0 0 5px 0', color: '#1e293b' }}>{prod.descripcion}</h4>
                <p style={{ margin: '0 0 5px 0', fontSize: '13px', color: '#64748b' }}>Código: {prod.codigoBarras}</p>
                <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginTop: '10px' }}>
                  <span style={{ fontSize: '14px', fontWeight: 'bold', color: '#0f172a' }}>${prod.precio.toFixed(2)}</span>
                  <span style={{ 
                    padding: '4px 8px', 
                    borderRadius: '4px', 
                    fontSize: '12px', 
                    fontWeight: '700',
                    backgroundColor: prod.stock > 5 ? '#dbeafe' : '#fee2e2',
                    color: prod.stock > 5 ? '#1e40af' : '#991b1b'
                  }}>
                    {prod.stock} disponibles
                  </span>
                </div>
              </div>
            ))
          )}
        </div>
      </div>

    </div>
  );
}

export default App;