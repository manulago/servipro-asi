const express = require('express');
const puppeteer = require('puppeteer');
const path = require('path');
const fs = require('fs');

const app = express();
app.use(express.json());

const OUTPUT_DIR = path.join(__dirname, 'facturas');
if (!fs.existsSync(OUTPUT_DIR)) {
  fs.mkdirSync(OUTPUT_DIR, { recursive: true });
}

/**
 * POST /generate
 * Body: { servicioId, cliente, profesional, descripcion, fecha }
 * Returns: URL string of the generated PDF
 */
app.post('/generate', async (req, res) => {
  const { servicioId, cliente, profesional, descripcion, fecha, horasTrabajadas, tarifaHora, costeTotal, pagado } = req.body;

  if (!servicioId || !cliente || !profesional) {
    return res.status(400).json({ error: 'Campos requeridos: servicioId, cliente, profesional' });
  }

  const htmlContent = buildHtml({ servicioId, cliente, profesional, descripcion, fecha, horasTrabajadas, tarifaHora, costeTotal, pagado });
  const filename = `factura_${servicioId}_${Date.now()}.pdf`;
  const outputPath = path.join(OUTPUT_DIR, filename);

  try {
    const browser = await puppeteer.launch({
      headless: 'new',
      args: ['--no-sandbox', '--disable-setuid-sandbox']
    });
    const page = await browser.newPage();
    await page.setContent(htmlContent, { waitUntil: 'networkidle0' });
    await page.pdf({
      path: outputPath,
      format: 'A4',
      margin: { top: '2cm', right: '2cm', bottom: '2cm', left: '2cm' }
    });
    await browser.close();

    const pdfUrl = `/facturas/${filename}`;
    res.json({ url: pdfUrl });
  } catch (err) {
    console.error('PDF generation error:', err);
    res.status(500).json({ error: err.message });
  }
});

// Serve generated PDFs
app.use('/facturas', express.static(OUTPUT_DIR));

app.get('/health', (req, res) => res.json({ status: 'ok' }));

const PORT = process.env.PORT || 3001;
app.listen(PORT, () => console.log(`PDF Service running on port ${PORT}`));

// ---- HTML Template ----
function buildHtml({ servicioId, cliente, profesional, descripcion, fecha, horasTrabajadas, tarifaHora, costeTotal, pagado }) {
  const fechaFormateada = new Date(fecha).toLocaleDateString('es-ES', {
    year: 'numeric', month: 'long', day: 'numeric'
  });
  const fechaActual = new Date().toLocaleDateString('es-ES', {
    year: 'numeric', month: 'long', day: 'numeric'
  });

  return `<!DOCTYPE html>
<html lang="es">
<head>
  <meta charset="UTF-8">
  <style>
    * { margin: 0; padding: 0; box-sizing: border-box; }
    body {
      font-family: 'Segoe UI', Arial, sans-serif;
      color: #1a1a2e;
      background: #fff;
      padding: 40px;
    }
    .header {
      display: flex;
      justify-content: space-between;
      align-items: flex-start;
      border-bottom: 3px solid #003366;
      padding-bottom: 24px;
      margin-bottom: 32px;
    }
    .brand h1 { font-size: 32px; color: #003366; font-weight: 800; letter-spacing: -1px; }
    .brand span { color: #e67e22; }
    .brand p { font-size: 12px; color: #666; margin-top: 4px; }
    .invoice-meta { text-align: right; }
    .invoice-meta h2 { font-size: 20px; color: #003366; font-weight: 600; }
    .invoice-meta p { font-size: 13px; color: #555; margin-top: 4px; }
    .badge {
      display: inline-block;
      background: #27ae60;
      color: white;
      font-size: 12px;
      font-weight: 600;
      padding: 4px 12px;
      border-radius: 20px;
      margin-top: 8px;
      text-transform: uppercase;
      letter-spacing: 0.5px;
    }
    .parties {
      display: grid;
      grid-template-columns: 1fr 1fr;
      gap: 24px;
      margin-bottom: 32px;
    }
    .party-box {
      background: #f7f9fc;
      border-radius: 10px;
      padding: 20px;
      border-left: 4px solid #003366;
    }
    .party-box h3 { font-size: 11px; text-transform: uppercase; letter-spacing: 1px; color: #999; margin-bottom: 8px; }
    .party-box p { font-size: 16px; font-weight: 600; color: #1a1a2e; }
    .service-detail {
      background: #f7f9fc;
      border-radius: 10px;
      padding: 24px;
      margin-bottom: 32px;
    }
    .service-detail h3 { font-size: 13px; font-weight: 600; text-transform: uppercase; letter-spacing: 1px; color: #003366; margin-bottom: 12px; }
    .service-detail p { font-size: 15px; color: #333; line-height: 1.6; }
    .date-row {
      display: flex;
      gap: 24px;
      margin-bottom: 32px;
    }
    .date-box {
      flex: 1;
      background: #f7f9fc;
      border-radius: 10px;
      padding: 16px 20px;
    }
    .date-box h4 { font-size: 11px; text-transform: uppercase; letter-spacing: 1px; color: #999; margin-bottom: 4px; }
    .date-box p { font-size: 14px; color: #333; font-weight: 500; }
    .footer {
      border-top: 1px solid #eee;
      padding-top: 20px;
      text-align: center;
      font-size: 12px;
      color: #aaa;
    }
    .stamp {
      display: inline-block;
      border: 2px solid #27ae60;
      color: #27ae60;
      font-size: 18px;
      font-weight: 700;
      padding: 8px 24px;
      border-radius: 6px;
      transform: rotate(-3deg);
      margin-top: 24px;
      letter-spacing: 3px;
    }
  </style>
</head>
<body>
  <div class="header">
    <div class="brand">
      <h1>Servi<span>Pro</span></h1>
      <p>Plataforma de servicios profesionales</p>
    </div>
    <div class="invoice-meta">
      <h2>FACTURA</h2>
      <p>Servicio #${servicioId}</p>
      <p>Emitida el ${fechaActual}</p>
      <span class="badge">Servicio Completado</span>
    </div>
  </div>

  <div class="parties">
    <div class="party-box">
      <h3>Cliente</h3>
      <p>${escapeHtml(cliente)}</p>
    </div>
    <div class="party-box">
      <h3>Profesional</h3>
      <p>${escapeHtml(profesional)}</p>
    </div>
  </div>

  <div class="service-detail">
    <h3>Descripción del Servicio</h3>
    <p>${escapeHtml(descripcion || 'Servicio prestado correctamente.')}</p>
  </div>

  <div class="date-row">
    <div class="date-box">
      <h4>Fecha de Finalización</h4>
      <p>${fechaFormateada}</p>
    </div>
    <div class="date-box">
      <h4>Horas trabajadas</h4>
      <p>${horasTrabajadas != null ? Number(horasTrabajadas).toFixed(2) + ' h' : 'N/A'}</p>
    </div>
  </div>

  <div style="background:#f7f9fc;border-radius:10px;padding:20px;margin-bottom:32px;">
    <table style="width:100%;border-collapse:collapse;font-size:14px;">
      <thead>
        <tr style="background:#003366;color:white;">
          <th style="padding:10px 16px;text-align:left;">Concepto</th>
          <th style="padding:10px 16px;text-align:right;">Tarifa/h</th>
          <th style="padding:10px 16px;text-align:right;">Horas</th>
          <th style="padding:10px 16px;text-align:right;">Total</th>
        </tr>
      </thead>
      <tbody>
        <tr style="border-bottom:1px solid #eee;">
          <td style="padding:12px 16px;">Servicio profesional</td>
          <td style="padding:12px 16px;text-align:right;">${tarifaHora != null ? Number(tarifaHora).toFixed(2) + ' €' : '-'}</td>
          <td style="padding:12px 16px;text-align:right;">${horasTrabajadas != null ? Number(horasTrabajadas).toFixed(2) : '-'}</td>
          <td style="padding:12px 16px;text-align:right;font-weight:700;color:#003366;">${costeTotal != null ? Number(costeTotal).toFixed(2) + ' €' : '-'}</td>
        </tr>
      </tbody>
      <tfoot>
        <tr style="background:#003366;color:white;">
          <td colspan="3" style="padding:12px 16px;font-weight:700;">TOTAL A PAGAR</td>
          <td style="padding:12px 16px;text-align:right;font-size:18px;font-weight:800;">${costeTotal != null ? Number(costeTotal).toFixed(2) + ' €' : '-'}</td>
        </tr>
      </tfoot>
    </table>
  </div>

  <div style="text-align: center; margin-bottom: 32px;">
    ${pagado 
      ? '<div style="display:inline-block;border:2px solid #27ae60;color:#27ae60;font-size:18px;font-weight:700;padding:8px 24px;border-radius:6px;transform:rotate(-3deg);margin-top:24px;letter-spacing:3px;">PAGADO</div>'
      : '<div style="display:inline-block;border:2px solid #e67e22;color:#e67e22;font-size:18px;font-weight:700;padding:8px 24px;border-radius:6px;transform:rotate(-3deg);margin-top:24px;letter-spacing:3px;">PENDIENTE DE PAGO</div>'
    }
  </div>

  <div class="footer">
    <p>ServiPro — Plataforma de contratación de servicios profesionales</p>
    <p style="margin-top: 4px;">Este documento es un comprobante oficial del servicio prestado.</p>
  </div>
</body>
</html>`;
}

function escapeHtml(text) {
  if (!text) return '';
  return String(text)
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
    .replace(/"/g, '&quot;');
}
