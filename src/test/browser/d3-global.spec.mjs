import test from 'node:test';
import assert from 'node:assert/strict';
import { open, assertCleanLoad, closeBrowser } from './support.mjs';

test.after(closeBrowser);

/** The bar chart an application draws with the global d3: one rect per datum, keyed by name. */
const DRAW = `window.draw = (data) => {
  const x = d3.scaleBand().domain(data.map((d) => d.name)).range([0, 300]).padding(0.1);
  const y = d3.scaleLinear().domain([0, d3.max(data, (d) => d.value) || 1]).range([100, 0]);
  const svg = d3.select('#host').selectAll('svg').data([null]).join('svg').attr('width', 300).attr('height', 100);
  svg.selectAll('rect').data(data, (d) => d.name).join(
    (enter) => enter.append('rect').attr('class', 'bar'),
    (update) => update,
    (exit) => exit.remove()
  ).attr('x', (d) => x(d.name)).attr('width', x.bandwidth()).attr('y', (d) => y(d.value)).attr('height', (d) => 100 - y(d.value));
  return svg.selectAll('rect').nodes().map((n) => ({ name: n.__data__.name, h: +n.getAttribute('height') }));
};`;

test('the bundle the plugin declares defines the global d3 7.x with the whole API surface, and the page is clean', async () => {
  const f = await open('d3-global');
  try {
    assertCleanLoad(f);
    const r = await f.page.evaluate(() => ({
      version: d3.version,
      missing: ['select', 'selectAll', 'scaleLinear', 'scaleBand', 'axisBottom', 'line', 'area', 'arc', 'pie', 'stack', 'hierarchy', 'tree', 'forceSimulation',
        'transition', 'csvParse', 'json', 'format', 'timeFormat', 'extent', 'group', 'zoom', 'drag', 'brush'].filter((n) => typeof d3[n] !== 'function'),
    }));
    assert.match(r.version, /^7\.(9|\d{2,})\.\d+$/, 'the declared range is ^7.9.2: ' + r.version);
    assert.deepEqual(r.missing, [], 'd3.min.js must define the full API');
  } finally { await f.close(); }
});

test('data joins: enter, update, exit, empty data and a repeated render leave the DOM exactly as the data says', async () => {
  const f = await open('d3-global');
  try {
    assertCleanLoad(f);
    await f.page.evaluate(DRAW);
    const draw = (data) => f.page.evaluate((d) => window.draw(d), data);
    const two = await draw([{ name: 'a', value: 5 }, { name: 'b', value: 10 }]);
    assert.deepEqual(two.map((b) => b.name), ['a', 'b']);
    assert.deepEqual(two.map((b) => b.h), [50, 100]);
    // updating keeps the existing nodes and changes their geometry
    await f.page.evaluate(() => { window.__nodes = [...document.querySelectorAll('rect')]; });
    const updated = await draw([{ name: 'a', value: 10 }, { name: 'b', value: 10 }, { name: 'c', value: 2.5 }]);
    assert.deepEqual(updated.map((b) => b.h), [100, 100, 25]);
    assert.equal(await f.page.evaluate(() => window.__nodes.length === 2 && window.__nodes.every((n) => n.isConnected)), true, 'keyed update must reuse the existing nodes');
    // exit removes
    assert.deepEqual((await draw([{ name: 'b', value: 4 }])).map((b) => b.name), ['b']);
    assert.equal(await f.page.locator('#host rect').count(), 1);
    // empty data: nothing left, no error, and the svg host stays
    assert.deepEqual(await draw([]), []);
    assert.equal(await f.page.locator('#host rect').count(), 0);
    assert.equal(await f.page.locator('#host svg').count(), 1);
    // repeated render is idempotent: never duplicates the svg or the rects
    for (let i = 0; i < 3; i++) await draw([{ name: 'a', value: 1 }, { name: 'b', value: 2 }]);
    assert.equal(await f.page.locator('#host svg').count(), 1);
    assert.equal(await f.page.locator('#host rect').count(), 2);
    assert.deepEqual(f.pageErrors, []);
    assert.deepEqual(f.consoleErrors, []);
  } finally { await f.close(); }
});

test('malformed input: null or undefined data throws a TypeError the application can catch, and bad numbers do not poison later renders', async () => {
  const f = await open('d3-global');
  try {
    assertCleanLoad(f);
    await f.page.evaluate(DRAW);
    const r = await f.page.evaluate(() => {
      const out = {};
      try { d3.select('#host').selectAll('p').data(null); out.nullData = 'accepted'; } catch (e) { out.nullData = e.constructor.name; }
      out.undefinedData = (() => { try { return d3.select('#host').selectAll('p').data(undefined).size(); } catch (e) { return e.constructor.name; } })();
      out.nanScale = d3.scaleLinear().domain([0, 1]).range([0, 10])(NaN);
      out.unknownScale = d3.scaleLinear().domain([0, 1]).range([0, 10]).unknown(-1)(NaN);
      out.emptyExtent = d3.extent([]);
      out.emptyMax = d3.max([]);
      out.stringNumbers = d3.sum(['1', '2', 'x']);
      out.pieOfEmpty = d3.pie()([]).length;
      out.arcOfNaN = d3.arc()({ innerRadius: 0, outerRadius: NaN, startAngle: 0, endAngle: 1 });
      return out;
    });
    assert.equal(r.nullData, 'TypeError', 'd3 7 throws for data(null); applications must pass an array');
    assert.equal(r.undefinedData, 'TypeError', 'data(undefined) throws as well');
    assert.equal(r.nanScale, undefined, 'a scale returns its unknown value, undefined by default, for NaN');
    assert.equal(r.unknownScale, -1);
    assert.deepEqual(r.emptyExtent, [undefined, undefined]);
    assert.equal(r.emptyMax, undefined);
    assert.equal(r.stringNumbers, 3, 'non numeric values are ignored by d3.sum');
    assert.equal(r.pieOfEmpty, 0);
    assert.ok(r.arcOfNaN === null || typeof r.arcOfNaN === 'string');
    // the failed calls left the page usable
    const ok = await f.page.evaluate(() => window.draw([{ name: 'a', value: 3 }]));
    assert.equal(ok.length, 1);
    assert.deepEqual(f.pageErrors, []);
  } finally { await f.close(); }
});

test('events fire and can be removed, transitions complete, teardown leaves the host empty', async () => {
  const f = await open('d3-global');
  try {
    assertCleanLoad(f);
    await f.page.evaluate(DRAW);
    const r = await f.page.evaluate(async () => {
      window.draw([{ name: 'a', value: 5 }, { name: 'b', value: 10 }]);
      const clicks = [];
      d3.selectAll('#host rect').on('click', (event, d) => clicks.push(d.name));
      const rects = document.querySelectorAll('#host rect');
      rects[0].dispatchEvent(new MouseEvent('click', { bubbles: true }));
      rects[1].dispatchEvent(new MouseEvent('click', { bubbles: true }));
      d3.selectAll('#host rect').on('click', null);
      rects[0].dispatchEvent(new MouseEvent('click', { bubbles: true }));
      // a transition completes, ends exactly at the target and can be interrupted
      const sel = d3.select(rects[0]);
      await sel.transition().duration(60).attr('height', 7).end();
      const transitioned = +rects[0].getAttribute('height');
      sel.transition().duration(5000).attr('height', 99);
      sel.interrupt();
      await new Promise((resolve) => setTimeout(resolve, 80));
      const interrupted = +rects[0].getAttribute('height');
      // teardown
      d3.select('#host').selectAll('*').remove();
      return { clicks, transitioned, interrupted, children: document.getElementById('host').children.length };
    });
    assert.deepEqual(r.clicks, ['a', 'b'], 'the handler fires per element and not after being removed');
    assert.equal(r.transitioned, 7);
    assert.equal(r.interrupted, 7, 'an interrupted transition must not finish');
    assert.equal(r.children, 0);
    assert.deepEqual(f.pageErrors, []);
    assert.deepEqual(f.consoleErrors, []);
  } finally { await f.close(); }
});

test('without the d3 script the page fails loudly (regression guard)', async () => {
  const f = await open('d3-global', {
    extraRoutes: { '/node_modules/d3/dist/d3.min.js': (req, res) => { res.writeHead(404); res.end('gone'); return true; } },
  });
  try {
    assert.ok(f.failedRequests.some((x) => x.includes('d3.min.js')), 'the missing bundle must show up as a failed request');
    assert.equal(await f.page.evaluate(() => typeof window.d3), 'undefined');
    await assert.rejects(f.page.evaluate(() => d3.select('#host')), /d3 is not defined/);
  } finally { await f.close(); }
});
