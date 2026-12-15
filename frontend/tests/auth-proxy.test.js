import { test, before, after } from 'node:test';
import assert from 'node:assert/strict';
import http from 'node:http';
import { createServer } from 'vite';
import config from '../vite.config.js';

let backend;
let frontend;
let vite;
let port;

function listen(server) {
  return new Promise((resolve, reject) => {
    server.once('error', reject);
    server.listen(0, '127.0.0.1', resolve);
  });
}

before(async () => {
  // Echo only routing metadata; this fixture has no authentication or database.
  backend = http.createServer((request, response) => {
    request.resume();
    response.setHeader('Content-Type', 'application/json');
    response.end(JSON.stringify({
      method: request.method,
      path: request.url,
      host: request.headers.host,
      origin: request.headers.origin,
      authorization: request.headers.authorization ?? null,
    }));
  });
  await listen(backend);
  vite = await createServer({
    ...config,
    configFile: false,
    logLevel: 'silent',
    appType: 'custom',
    server: {
      ...config.server,
      middlewareMode: true,
      hmr: false,
      watch: null,
      proxy: {
        '/api': {
          ...config.server.proxy['/api'],
          target: `http://127.0.0.1:${backend.address().port}`,
        },
      },
    },
  });
  frontend = http.createServer(vite.middlewares);
  await listen(frontend);
  port = frontend.address().port;
});

after(async () => {
  if (frontend) await new Promise((resolve) => frontend.close(resolve));
  if (vite) await vite.close();
  if (backend) await new Promise((resolve) => backend.close(resolve));
});

for (const path of ['/api/auth/login', '/api/member-auth/login', '/api/member-auth/signup']) {
  test(`Vite preserves same-origin metadata for unauthenticated POST ${path}`, async () => {
    const result = await new Promise((resolve, reject) => {
      const request = http.request({
        hostname: '127.0.0.1',
        port,
        path,
        method: 'POST',
        headers: {
          Host: '192.0.2.10:5173',
          Origin: 'http://192.0.2.10:5173',
          'Content-Type': 'application/json',
        },
      }, (response) => {
        let data = '';
        response.on('data', (chunk) => { data += chunk; });
        response.on('end', () => resolve({ status: response.statusCode, data }));
      });
      request.on('error', reject);
      request.end('{}');
    });
    assert.equal(result.status, 200);
    const forwarded = JSON.parse(result.data);
    assert.equal(forwarded.path, path);
    assert.equal(forwarded.method, 'POST');
    assert.equal(forwarded.host, '192.0.2.10:5173');
    assert.equal(forwarded.origin, 'http://192.0.2.10:5173');
    assert.equal(forwarded.authorization, null);
  });
}
