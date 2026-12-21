import { setTimeout as delay } from 'node:timers/promises';

export async function waitForReady(probe, deadline, pause = delay) {
  while (Date.now() < deadline) {
    const response = await probe();
    if (response.status === 200) return response.json();
    if (response.status !== 503) throw new Error('Unexpected readiness HTTP ' + response.status);
    await response.body?.cancel();
    await pause(250);
  }
  throw new Error('Readiness deadline exceeded');
}
