import { spawn } from 'node:child_process';
import { once } from 'node:events';
import { readdirSync } from 'node:fs';
import { setTimeout as delay } from 'node:timers/promises';
import assert from 'node:assert/strict';
import { waitForReady } from './readiness.mjs';

const jars = readdirSync('backend/target').filter(file => file.endsWith('.jar'));
assert.equal(jars.length, 1, 'Run a clean Maven build first');
const profile = process.argv.includes('--demo') ? ['--spring.profiles.active=demo'] : [];
const child = spawn('java', ['-jar', 'backend/target/' + jars[0], '--server.port=0', ...profile],
  { stdio: ['ignore', 'pipe', 'inherit'] });
let log = '';
child.stdout.on('data', chunk => { log += chunk; });

try {
  const deadline = Date.now() + 90000;
  let port;
  while (!(port = log.match(/Tomcat started on port (\d+)/)?.[1])) {
    if (child.exitCode !== null || Date.now() > deadline) {
      throw new Error('Startup failed. ' + log.slice(-1500));
    }
    await delay(200);
  }
  const origin = 'http://127.0.0.1:' + port;
  const ready = await waitForReady(() => {
    if (child.exitCode !== null) throw new Error('Server exited during startup');
    return fetch(origin + '/api/v1/ready', {
      signal: AbortSignal.timeout(Math.max(1, Math.min(10000, deadline - Date.now()))),
    });
  }, deadline);
  assert.deepEqual(ready, { ready: true });
  async function get(path) {
    const res = await fetch(origin + path, { signal: AbortSignal.timeout(10000) });
    assert.equal(res.status, 200, path);
    return res;
  }
  const html = await (await get('/')).text();
  assert.match(html, /<app-root>/);
  const bundle = html.match(/src="(main-[\w-]+\.js)"/)?.[1];
  assert.ok(bundle, 'Angular production bundle missing');
  assert.match((await get('/' + bundle)).headers.get('content-type'), /javascript/);
  console.log('PASS: packaged Angular page, script and PostgreSQL readiness endpoint');
} finally {
  if (child.exitCode === null) {
    const exited = once(child, 'exit');
    child.kill();
    await exited;
  }
}
