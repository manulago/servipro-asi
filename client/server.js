const express = require('express');
const { createProxyMiddleware } = require('http-proxy-middleware');
const path = require('path');

const app = express();

app.use('/api', createProxyMiddleware({
  target: process.env.API_URL || 'http://backend:8080',
  changeOrigin: true,
  pathRewrite: function(path, req) {
    return req.originalUrl;
  }
}));

app.use(express.static(path.join(__dirname, 'dist')));

app.get(/(.*)/, (req, res) => {
  res.sendFile(path.join(__dirname, 'dist', 'index.html'));
});

const port = process.env.PORT || 80;
app.listen(port, () => {
  console.log(`Node.js frontend server running on port ${port}`);
});
