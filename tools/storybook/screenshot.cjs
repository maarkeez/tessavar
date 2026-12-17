// Opens a story of the Storybook in Chrome, waits until it has rendered, optionally clicks and types on it, and saves a
// screenshot, or captures the steps frame by frame (see animation.cjs). The Storybook must be served first, e.g.: python3
// -m http.server 8765 -d build/www.
// See .claude/skills/storybook/SKILL.md.
//
// Usage: node tools/storybook/screenshot.cjs '<query>' [--out <png>] [--port <port>] [--scale <k>] [--screen <w>x<h>] [--touch] [--animation <folder> [--fps <n>] [--crop <x>,<y>,<w>,<h>]] [steps...]
//   <query>          What to open, as in a link: 'story=screen-shop--buy&args=gold:0&globals=language:es'.
//   --out <png>      Where to save the last screenshot. Default: build/storybook/<story id>.png.
//   --port <port>    Where the Storybook is served. Default: 8765.
//   --scale <k>      Draws the game as a screen of k pixels a point does, as a phone's, and saves only the game's screen,
//                    e.g.: 1170x2532 at 3. The clicks are then in points of the game. Default: 3. 1 opens the Storybook
//                    window instead, as do --screen and --touch.
//   --zoomed         Scales the game itself on a screen of one pixel a point instead: faster, but it can hide what is
//                    wrong only on a sharp screen, as a phone's.
//   --screen <w>x<h> The size of the screen, e.g.: 390x844, a portrait phone. Default: 1280x900, the Storybook window.
//   --touch          A touch screen, as a phone's: three pixels a point, and the clicks are taps.
//   --animation <folder>
//                    Captures an animation instead of a last screenshot: plays the story again from its start, steps its
//                    clock a frame at a time along the steps, and saves every frame, contact sheets and an MP4 in the
//                    folder. Needs a --wait: the waits set its length. The scale is 2 or 3.
//   --fps <n>        The frames a second of the animation, from 1 to 60. Default: 25.
//   --crop <x>,<y>,<width>,<height>
//                    The area of the game the animation saves, in points. Default: the whole screen, 0,0,390,844.
// Steps, run in order, each one followed by a short wait for the story to render again:
//   --click <x>,<y>  Clicks the screen, or taps it with --touch, e.g.: a story in the sidebar, a control button. Scaled,
//                    a point of the game, e.g.: 50,392.
//   --zoom <button>  Taps a button of the zoom bar: out, in, fit or phone. Only with --scale 1.
//   --type <text>    Types the text and presses Enter, e.g.: into a text input clicked before, after its text.
//   --replace <text> Deletes the text of the input clicked before, then types the text and presses Enter.
//   --press <key>    Presses a key, e.g.: Backspace, or Meta+A (Control+A on Linux) to select the text of an input.
//   --wait <ms>      Waits, e.g.: for an animation to end. Capturing one, that long in the time of the game.
//   --shot <png>     Saves a screenshot now, besides the last one.
//   --start          Starts the animation here, as the story is, instead of playing it again, e.g.: after opening a panel.
const fs = require('node:fs');
const path = require('node:path');
const { execSync } = require('node:child_process');
const { AnimationCapture, BUTTON_HOLD_MS } = require('./animation.cjs');

// The Storybook window: the page is scaled to fit, so at this size the coordinates of the page are those of the window.
const WINDOW = { width: 1280, height: 900 };
// Where the game's screen is in the Storybook window: PhoneFrameView, inside its bezel.
const GAME_POSITION = { x: 304, y: 28 };
// The middle of Replay, in the title row of the controls (ControlsView), in the Storybook window.
const REPLAY_BUTTON = { x: 1095, y: 357 };
// Zoomed, the window is as wide as the phone frame (PhoneFrameView) at the scale, so Phone zooms onto it at exactly that
// scale, and as tall as the frame plus room for the zoom bar above and below it, so the bar never covers the game.
const GAME = { width: 390, height: 844 };
const BEZEL = 12;
const PHONE_FRAME = { width: GAME.width + 2 * BEZEL, height: GAME.height + 2 * BEZEL };
const DEFAULT_SCALE = 3;
// A touch screen has three pixels a point, as most phones.
const TOUCH_SCALE_FACTOR = 3;
// The zoom bar (ZoomBarView): 324x52 at 12 from the bottom right of the screen, at that size on a screen up to the
// window, and larger on a larger one, as the Storybook. The middle of its buttons, from its left.
const ZOOM_BAR = { width: 324, height: 52, margin: 12, buttons: { out: 26, in: 142, fit: 204, phone: 282 } };
// The Storybook titles the page with this and the story id once the story has rendered (see StorybookPage).
const RENDERED_TITLE_PREFIX = 'Storybook – ';
// Loading the bundle and its resources takes about 9 seconds locally, with a software renderer.
const RENDERED_TIMEOUT_MS = 60_000;
// After a step, how long to wait for the story to render again. A step that only logs an action renders nothing.
const STEP_RENDER_TIMEOUT_MS = 1_500;
const SETTLE_MS = 300;
// After the story first renders, and after a zoom, the Storybook misses a tap for about a second, so the next step waits.
const RENDERED_SETTLE_MS = 1_500;
// KorGE's text inputs do not select all their text with a shortcut, so it is deleted a character at a time.
const MAXIMUM_INPUT_LENGTH = 64;
const DEFAULT_FPS = 25;
const MAXIMUM_FPS = 60;
// Chrome draws WebGL in software when there is no GPU, e.g.: headless or in a cloud session.
const CHROME_ARGS = ['--use-angle=swiftshader', '--enable-unsafe-swiftshader', '--ignore-gpu-blocklist'];

const repository = path.resolve(__dirname, '../..');

function parseArguments(argv) {
  const options = { query: null, out: null, port: 8765, scale: null, screen: null, touch: false, zoomed: false, animation: null, fps: null, crop: null, capture: null, steps: [] };
  for (let i = 0; i < argv.length; i++) {
    const argument = argv[i];
    const value = () => {
      if (i + 1 >= argv.length) fail(`${argument} needs a value`);
      return argv[++i];
    };
    if (argument === '--out') options.out = value();
    else if (argument === '--port') options.port = Number(value());
    else if (argument === '--scale') options.scale = parseScale(value());
    else if (argument === '--screen') options.screen = parseScreen(value());
    else if (argument === '--touch') options.touch = true;
    else if (argument === '--zoomed') options.zoomed = true;
    else if (argument === '--animation') options.animation = path.resolve(value());
    else if (argument === '--fps') options.fps = parseFps(value());
    else if (argument === '--crop') options.crop = parseCrop(value());
    else if (argument === '--start') options.steps.push({ kind: 'start', value: '' });
    else if (argument === '--zoom') options.steps.push({ kind: 'zoom', value: zoomButton(value()) });
    else if (['--click', '--type', '--replace', '--press', '--wait', '--shot'].includes(argument)) options.steps.push({ kind: argument.slice(2), value: value() });
    else if (argument.startsWith('--')) fail(`Unknown option ${argument}`);
    else if (options.query === null) options.query = argument.replace(/^\?/, '');
    else fail(`Unexpected argument ${argument}`);
  }
  if (options.query === null) fail("Missing the query, e.g.: 'story=screen-shop--buy'");
  checkAnimation(options);
  const unscaled = [options.screen && '--screen', options.touch && '--touch'].filter(Boolean);
  if (options.scale !== null && options.scale !== 1 && unscaled.length > 0) fail(`--scale ${options.scale} can not go with ${unscaled.join(', ')}: they open the Storybook window`);
  if (options.scale === null) options.scale = unscaled.length > 0 ? 1 : DEFAULT_SCALE;
  if (options.scale !== 1 && options.steps.some((step) => step.kind === 'zoom')) fail('--zoom needs --scale 1: scaled, only the phone is saved');
  if (options.zoomed && options.scale === 1) fail('--zoomed needs a scale above 1');
  options.screen = options.screen || (options.zoomed ? zoomedScreen(options.scale) : WINDOW);
  return options;
}

function checkAnimation(options) {
  const starts = options.steps.filter((step) => step.kind === 'start').length;
  if (!options.animation) {
    const needing = [options.fps !== null && '--fps', options.crop && '--crop', starts > 0 && '--start'].filter(Boolean);
    if (needing.length > 0) fail(`${needing.join(', ')}: needs --animation <folder>`);
    return;
  }
  const unsupported = [options.out && '--out', options.screen && '--screen', options.touch && '--touch', options.zoomed && '--zoomed', options.steps.some((step) => step.kind === 'zoom') && '--zoom'].filter(Boolean);
  if (unsupported.length > 0) fail(`--animation can not go with ${unsupported.join(', ')}: it saves the phone, its last frame in place of the last screenshot`);
  if (options.scale !== null && options.scale !== 2 && options.scale !== 3) fail(`--animation needs --scale 2 or 3, not ${options.scale}`);
  if (starts > 1) fail('--start can only be given once');
  const captured = options.steps.slice(options.steps.findIndex((step) => step.kind === 'start') + 1);
  if (!captured.some((step) => step.kind === 'wait' && Number(step.value) > 0)) fail('--animation needs a --wait <ms> once started: the waits set its length');
  if (fs.existsSync(options.animation) && !fs.statSync(options.animation).isDirectory()) fail(`--animation needs a folder, not the file ${options.animation}`);
  options.fps = options.fps || DEFAULT_FPS;
  options.crop = options.crop || { x: 0, y: 0, ...GAME };
}

function parseFps(value) {
  const fps = Number(value);
  if (!Number.isInteger(fps) || fps < 1 || fps > MAXIMUM_FPS) fail(`--fps needs a whole number of frames a second, from 1 to ${MAXIMUM_FPS}, not ${value}`);
  return fps;
}

// H.264 needs an even number of pixels on each side, so an odd one grows by a point, inside the game.
function parseCrop(value) {
  const numbers = value.split(',').map(Number);
  const [x, y, width, height] = numbers;
  if (numbers.length !== 4 || !numbers.every(Number.isInteger) || x < 0 || y < 0 || width < 1 || height < 1 || x + width > GAME.width || y + height > GAME.height) {
    fail(`--crop needs <x>,<y>,<width>,<height>, in whole points within the ${GAME.width}x${GAME.height} of the game, e.g.: 130,470,80,100, not ${value}`);
  }
  const even = { width: width + (width % 2), height: height + (height % 2) };
  return { x: Math.min(x, GAME.width - even.width), y: Math.min(y, GAME.height - even.height), ...even };
}

function parseScale(value) {
  const scale = Number(value);
  if (!Number.isInteger(scale) || scale < 1) fail(`--scale needs a whole number of pixels a point, e.g.: 3, not ${value}`);
  return scale;
}

function zoomedScreen(scale) {
  const width = PHONE_FRAME.width * scale;
  const barHeight = Math.ceil((ZOOM_BAR.height + ZOOM_BAR.margin) * barScale({ width, height: PHONE_FRAME.height * scale }));
  return { width, height: PHONE_FRAME.height * scale + 2 * barHeight };
}

// Where the game's screen is on the page: in the Storybook window, or, zoomed onto the phone, which is centred.
function gameArea(options) {
  if (!options.zoomed) return { ...GAME_POSITION, ...GAME };
  const top = (options.screen.height - PHONE_FRAME.height * options.scale) / 2;
  return { x: BEZEL * options.scale, y: top + BEZEL * options.scale, width: GAME.width * options.scale, height: GAME.height * options.scale };
}

// Fitting the Storybook to the window puts the game's top and bottom edges a fraction of a pixel off the computed ones,
// so they are found on the page, in its middle column: the first and last rows that are neither the bezel nor a row
// only partly covered by the game, which differs from its neighbour inside.
async function measureGameArea(page, options) {
  const area = gameArea(options);
  const png = (await page.screenshot()).toString('base64');
  const edges = await page.evaluate(
    async ({ png, x, top, bottom, bezel, search }) => {
      const bitmap = await createImageBitmap(await (await fetch(`data:image/png;base64,${png}`)).blob());
      const canvas = new OffscreenCanvas(bitmap.width, bitmap.height);
      const context = canvas.getContext('2d');
      context.drawImage(bitmap, 0, 0);
      const column = context.getImageData(x, 0, 1, bitmap.height).data;
      const pixel = (y) => [column[y * 4], column[y * 4 + 1], column[y * 4 + 2]];
      const distance = (a, b) => a.reduce((sum, value, i) => sum + Math.abs(value - b[i]), 0);
      const isBezel = (y) => distance(pixel(y), bezel) <= 9;
      const edge = (from, step) => {
        let y = from - step * search;
        while (Math.abs(y - from) <= search && isBezel(y)) y += step;
        return distance(pixel(y), pixel(y + step)) > 30 ? y + step : y;
      };
      return { top: edge(top, 1), bottom: edge(bottom, -1) };
    },
    { png, x: Math.round(area.x + area.width / 2), top: Math.round(area.y), bottom: Math.round(area.y + area.height - 1), bezel: [0x0a, 0x0a, 0x0a], search: 2 * options.scale },
  );
  options.clip = { x: area.x, y: edges.top, width: area.width, height: edges.bottom - edges.top + 1 };
}

function parseScreen(value) {
  const [width, height] = value.split('x').map(Number);
  if (!(width > 0) || !(height > 0)) fail(`--screen needs <width>x<height>, e.g.: 390x844, not ${value}`);
  return { width, height };
}

function zoomButton(value) {
  if (!(value in ZOOM_BAR.buttons)) fail(`--zoom needs one of ${Object.keys(ZOOM_BAR.buttons).join(', ')}, not ${value}`);
  return value;
}

// Where a button of the zoom bar is on the screen.
function barScale(screen) {
  return Math.max(1, Math.min(screen.width / WINDOW.width, screen.height / WINDOW.height));
}

function zoomButtonPosition(screen, button) {
  const scale = barScale(screen);
  const left = screen.width - (ZOOM_BAR.width + ZOOM_BAR.margin) * scale;
  const top = screen.height - (ZOOM_BAR.height + ZOOM_BAR.margin) * scale;
  return `${Math.round(left + ZOOM_BAR.buttons[button] * scale)},${Math.round(top + (ZOOM_BAR.height / 2) * scale)}`;
}

function fail(message) {
  console.error(message);
  process.exit(2);
}

// Playwright, with the browsers it installs (e.g.: in a cloud session), or else playwright-core, which drives the
// installed Chrome (`npm install` in tools/storybook).
function loadPlaywright() {
  const candidates = [
    { module: 'playwright', bundledBrowser: true },
    { module: path.join(__dirname, 'node_modules', 'playwright-core'), bundledBrowser: false },
    { module: 'playwright-core', bundledBrowser: false },
  ];
  let globalRoot = null;
  try {
    globalRoot = execSync('npm root -g', { stdio: ['ignore', 'pipe', 'ignore'] }).toString().trim();
  } catch (error) {
    // No npm: only the local and NODE_PATH modules are looked for.
  }
  if (globalRoot) candidates.splice(1, 0, { module: path.join(globalRoot, 'playwright'), bundledBrowser: true });
  for (const candidate of candidates) {
    try {
      return { playwright: require(candidate.module), bundledBrowser: candidate.bundledBrowser };
    } catch (error) {
      // Try the next one.
    }
  }
  fail('Playwright is missing. Install playwright-core, which drives the installed Chrome: cd tools/storybook && npm install');
}

function installedChrome() {
  if (process.env.CHROME) return process.env.CHROME;
  const paths = {
    darwin: ['/Applications/Google Chrome.app/Contents/MacOS/Google Chrome', '/Applications/Chromium.app/Contents/MacOS/Chromium'],
    win32: ['C:\\Program Files\\Google\\Chrome\\Application\\chrome.exe'],
    linux: ['/usr/bin/google-chrome', '/usr/bin/chromium', '/usr/bin/chromium-browser'],
  }[process.platform] || [];
  return paths.find((candidate) => fs.existsSync(candidate));
}

async function launch({ playwright, bundledBrowser }) {
  const chrome = installedChrome();
  if (bundledBrowser && !process.env.CHROME) {
    try {
      return await playwright.chromium.launch({ headless: true, args: CHROME_ARGS });
    } catch (error) {
      if (!chrome) throw error;
      console.log(`The Chromium of Playwright did not start, using ${chrome}`);
    }
  }
  if (!chrome) fail('Chrome is missing. Set CHROME to its path.');
  return playwright.chromium.launch({ executablePath: chrome, headless: true, args: CHROME_ARGS });
}

const renderedStoryId = (page) => page.title().then((title) => (title.startsWith(RENDERED_TITLE_PREFIX) ? title.slice(RENDERED_TITLE_PREFIX.length) : null));

async function screenshot(page, file, options) {
  fs.mkdirSync(path.dirname(file), { recursive: true });
  await page.screenshot({ path: file, clip: options.scale === 1 ? undefined : options.clip });
  console.log(`Screenshot: ${file}`);
}

// From here on, time only moves in frames, each one saved. Unless it starts where the story is, the story is replayed.
async function startAnimation(page, options, { replay }) {
  const { crop } = options;
  const capture = new AnimationCapture(page, {
    folder: options.animation,
    fps: options.fps,
    scale: options.scale,
    clip: { x: GAME_POSITION.x + crop.x, y: GAME_POSITION.y + crop.y, width: crop.width, height: crop.height },
  });
  await capture.freeze();
  if (replay && !(await capture.replay(REPLAY_BUTTON, async () => (await renderedStoryId(page)) !== null))) {
    fail('The story did not render again when Replay was clicked. Was the bundle built before Replay existed?');
  }
  options.capture = capture;
}

// KorGE reads a click from the mouse moving over the view, then a press, so the mouse is moved first and held briefly.
// On a touch screen KorGE ignores the mouse, so it is a tap of a finger, also held briefly.
// While capturing an animation, the waits step its frames.
async function click(page, value, { touch, capture }) {
  const [x, y] = value.split(',').map(Number);
  if (Number.isNaN(x) || Number.isNaN(y)) fail(`--click needs <x>,<y>, e.g.: 400,300, not ${value}`);
  if (touch) {
    const session = await page.context().newCDPSession(page);
    await session.send('Input.dispatchTouchEvent', { type: 'touchStart', touchPoints: [{ x, y, id: 1 }] });
    await page.waitForTimeout(BUTTON_HOLD_MS);
    await session.send('Input.dispatchTouchEvent', { type: 'touchEnd', touchPoints: [] });
    return;
  }
  await page.mouse.move(x, y);
  await (capture ? capture.frame() : page.waitForTimeout(100));
  await page.mouse.down();
  await (capture ? capture.wait(BUTTON_HOLD_MS) : page.waitForTimeout(BUTTON_HOLD_MS));
  await page.mouse.up();
}

// A point of the game, on the page.
function windowPoint(value, options) {
  const [x, y] = value.split(',').map(Number);
  if (Number.isNaN(x) || Number.isNaN(y)) fail(`--click needs <x>,<y>, e.g.: 50,392, not ${value}`);
  const area = gameArea(options);
  const pointSize = area.width / GAME.width;
  return `${Math.round(area.x + x * pointSize)},${Math.round(area.y + y * pointSize)}`;
}

async function typeStep(page, step) {
  if (step.kind === 'press') return page.keyboard.press(step.value);
  if (step.kind === 'replace') {
    await page.keyboard.press('End');
    for (let i = 0; i < MAXIMUM_INPUT_LENGTH; i++) await page.keyboard.press('Backspace');
  }
  await page.keyboard.type(step.value, { delay: 30 });
  await page.keyboard.press('Enter');
}

async function runCapturedStep(page, step, options) {
  const { capture } = options;
  const start = capture.frameCount;
  if (step.kind === 'wait') await capture.wait(Number(step.value));
  else if (step.kind === 'click') await click(page, windowPoint(step.value, options), options);
  else {
    await typeStep(page, step);
    await capture.frame();
  }
  console.log(`--${step.kind} ${step.value}: frames ${start} to ${capture.frameCount - 1}`);
}

async function runStep(page, step, options) {
  if (step.kind === 'start') return startAnimation(page, options, { replay: false });
  if (step.kind === 'shot') return screenshot(page, path.resolve(step.value), options);
  if (options.capture) return runCapturedStep(page, step, options);
  if (step.kind === 'wait') return page.waitForTimeout(Number(step.value));
  // The title is cleared, so it shows whether the step rendered the story again.
  const title = await page.title();
  await page.evaluate(() => {
    document.title = '';
  });
  if (step.kind === 'click') await click(page, options.scale === 1 ? step.value : windowPoint(step.value, options), options);
  else if (step.kind === 'zoom') await click(page, zoomButtonPosition(options.screen, step.value), options);
  else await typeStep(page, step);
  const rendered = await page
    .waitForFunction((prefix) => document.title.startsWith(prefix), RENDERED_TITLE_PREFIX, { timeout: STEP_RENDER_TIMEOUT_MS })
    .then(() => true, () => false);
  if (!rendered) await page.evaluate((previous) => (document.title = previous), title);
  await page.waitForTimeout(step.kind === 'zoom' ? RENDERED_SETTLE_MS : SETTLE_MS);
  console.log(`--${step.kind} ${step.value}: ${rendered ? 'rendered again' : 'nothing rendered again'}, ${page.url()}`);
}

(async () => {
  const options = parseArguments(process.argv.slice(2));
  const requestedStoryId = new URLSearchParams(options.query).get('story');
  const out = path.resolve(options.out || path.join(repository, 'build', 'storybook', `${requestedStoryId || 'storybook'}.png`));
  const url = `http://localhost:${options.port}/storybook/?${options.query}`;

  const browser = await launch(loadPlaywright());
  try {
    const page = await browser.newPage(
      options.touch
        ? { viewport: options.screen, deviceScaleFactor: TOUCH_SCALE_FACTOR, hasTouch: true, isMobile: true }
        : { viewport: options.screen, deviceScaleFactor: options.zoomed ? 1 : options.scale },
    );
    page.on('console', (message) => {
      if (message.type() === 'error') console.log(`Console error: ${message.text()}`);
    });
    page.on('pageerror', (error) => console.log(`Page error: ${error.message}`));
    // The clock still runs as usual, until the capture freezes it.
    if (options.animation) await page.clock.install();
    try {
      await page.goto(url);
    } catch (error) {
      fail(`${url} did not open: is the Storybook served? python3 -m http.server ${options.port} -d build/www\n${error.message}`);
    }
    try {
      await page.waitForFunction((prefix) => document.title.startsWith(prefix), RENDERED_TITLE_PREFIX, { timeout: RENDERED_TIMEOUT_MS });
    } catch (error) {
      await screenshot(page, out, { ...options, scale: 1 });
      fail(`No story rendered in ${RENDERED_TIMEOUT_MS / 1000} seconds. Is ${url} the Storybook, built with its readiness signal?`);
    }
    await page.waitForTimeout(RENDERED_SETTLE_MS);
    const storyId = await renderedStoryId(page);
    console.log(`Rendered: ${storyId}`);
    if (requestedStoryId && storyId !== requestedStoryId) {
      console.log(`Warning: ${requestedStoryId} is not a story, so the first story is shown. List them in StorySmokeTest.`);
    }
    if (options.scale !== 1 && !options.zoomed) options.clip = gameArea(options);
    if (options.zoomed) {
      await runStep(page, { kind: 'zoom', value: 'phone' }, options);
      await measureGameArea(page, options);
    }
    if (options.animation && !options.steps.some((step) => step.kind === 'start')) await startAnimation(page, options, { replay: true });
    for (const step of options.steps) await runStep(page, step, options);
    if (options.capture) await options.capture.finish(new URL(url).origin);
    else await screenshot(page, out, options);
    console.log(`URL: ${page.url()}`);
  } finally {
    await browser.close();
  }
})().catch((error) => {
  console.error(error);
  process.exit(1);
});
