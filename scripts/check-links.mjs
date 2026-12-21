import { existsSync, readdirSync, readFileSync } from 'node:fs';
import { dirname, resolve, relative, isAbsolute, sep } from 'node:path';

const files = ['README.md', 'AGENTS.md'];
for (const directory of ['docs', 'frontend/docs']) {
  for (const file of readdirSync(directory, { recursive: true })) {
    if (file.endsWith('.md')) files.push(directory + '/' + file);
  }
}

let checked = 0;
for (const file of files) {
  const markdown = readFileSync(file, 'utf8');
  for (const [, link] of markdown.matchAll(/\]\(([^)\s]+)\)/g)) {
    if (/^(https?:|mailto:|#)/i.test(link)) continue;
    const path = resolve(dirname(file), decodeURIComponent(link.split(/[?#]/)[0]));
    const local = relative(process.cwd(), path);
    if (isAbsolute(local) || local.startsWith('..' + sep) || local === '..' || !existsSync(path)) {
      console.error(file + ' has an invalid local link to ' + link);
      process.exitCode = 1;
    }
    checked++;
  }
}
console.log('Checked ' + checked + ' local paths across ' + files.length + ' Markdown files.');
