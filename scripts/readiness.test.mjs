import test from 'node:test';
import assert from 'node:assert/strict';
import { waitForReady } from './readiness.mjs';

test('waits through startup 503 until the server accepts traffic', async () => {
  const responses = [new Response(null, { status: 503 }), Response.json({ ready: true })];
  const result = await waitForReady(() => responses.shift(), Date.now() + 5000, async () => {});
  assert.deepEqual(result, { ready: true });
});

test('rejects unexpected HTTP errors immediately', async () => {
  await assert.rejects(waitForReady(() => new Response(null, { status: 403 }), Date.now() + 5000), /403/);
});

test('stops at the readiness deadline', async () => {
  await assert.rejects(waitForReady(() => assert.fail('late probe'), 0), /deadline/);
});
