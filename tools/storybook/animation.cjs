// Captures an animation of a story frame by frame, for screenshot.cjs --animation: the clock of the page is frozen and
// stepped, so every frame is saved, sharp and the same in every run. Saves the frames, contact sheets of the ones that
// differ, for a coding agent, which can not watch a video, and an MP4 for a person.
// See .claude/skills/storybook/SKILL.md.
const fs = require('node:fs');
const path = require('node:path');

// How far ahead of the clock it is frozen, as it can not be frozen in the past, and how long in real time it then has to
// stand still to be taken as frozen.
const FREEZE_AHEAD_MS = 200;
const FREEZE_STILL_MS = 300;
// The frozen clock draws a frame of the game every 16 ms, counted from the page opening, so a capture starts on one.
const GAME_FRAME_MS = 16;
// Kotlin may run a coroutine on a message the page posts to itself, which the frozen clock does not hold back, and which
// may post another, so this many are waited for after every step.
const MESSAGE_ROUNDS = 10;
// How long Replay is held, and how long the story may then take to render, in the time of the game.
const BUTTON_HOLD_MS = 80;
const REPLAY_TIMEOUT_MS = 2_000;

// An agent sees a larger image shrunk.
const SHEET = { width: 2400, height: 2400 };
const CELL_GAP = 6;
const LABEL_HEIGHT = 20;
const LABEL_FONT = '13px monospace';

// H.264 High at level 5.1, which holds the phone at three pixels a point, 60 times a second.
const VIDEO_CODEC = 'avc1.640033';
const VIDEO_BITS_PER_SECOND = 8_000_000;
// The MP4 counts its time in units of 1/1000 of a frame.
const FRAME_DURATION = 1000;

const FRAMES_FOLDER = 'frames';
const MP4_FILE = 'animation.mp4';

class AnimationCapture {
  // page: the Storybook, opened after page.clock.install(). clip: the area to save, in pixels of the page.
  constructor(page, { folder, fps, scale, clip }) {
    this.page = page;
    this.folder = folder;
    this.fps = fps;
    this.scale = scale;
    this.clip = clip;
    this.frameCount = 0;
    // The time of the capture, and of the clock, since the page opened.
    this.time = 0;
    this.now = 0;
    // The frames that differ from the one before: { png, first, last }.
    this.runs = [];
  }

  async freeze() {
    deletePreviousCapture(this.folder);
    fs.mkdirSync(path.join(this.folder, FRAMES_FOLDER), { recursive: true });
    await this.page.clock.pauseAt(await this.page.evaluate((ahead) => Date.now() + ahead, FREEZE_AHEAD_MS));
    const now = () => this.page.evaluate(() => performance.now());
    let before;
    do {
      before = await now();
      await this.page.waitForTimeout(FREEZE_STILL_MS);
      this.now = await now();
    } while (this.now !== before);
    this.time = this.now;
    await this.step(GAME_FRAME_MS - (this.now % GAME_FRAME_MS));
  }

  // Steps the time, and the clock a frame of the game at a time, up to the last one: as the game only draws on one, the
  // page then never stands between two. Playwright does not wait for the page to have run that time, so this does:
  // otherwise the frames saved are of another time in each capture.
  async step(ms) {
    this.time += ms;
    const end = this.time - (this.time % GAME_FRAME_MS);
    while (this.now < end) {
      const next = this.now - (this.now % GAME_FRAME_MS) + GAME_FRAME_MS;
      await this.page.clock.runFor(next - this.now);
      this.now = next;
      await this.page.evaluate(
        async ({ next, rounds }) => {
          const message = () =>
            new Promise((resolve) => {
              window.addEventListener('message', () => resolve(), { once: true });
              window.postMessage('animation-capture', '*');
            });
          while (performance.now() < next) await message();
          for (let i = 0; i < rounds; i++) await message();
        },
        { next, rounds: MESSAGE_ROUNDS },
      );
    }
  }

  // Displays the story again from its start, saving nothing until it has rendered, which is frame 0.
  async replay(button, isRendered) {
    await this.page.evaluate(() => {
      document.title = '';
    });
    await this.page.mouse.move(button.x, button.y);
    await this.step(GAME_FRAME_MS);
    await this.page.mouse.down();
    for (let held = 0; held < BUTTON_HOLD_MS; held += GAME_FRAME_MS) await this.step(GAME_FRAME_MS);
    await this.page.mouse.up();
    for (let waited = 0; waited < REPLAY_TIMEOUT_MS; waited += GAME_FRAME_MS) {
      await this.step(GAME_FRAME_MS);
      if (await isRendered()) return true;
    }
    return false;
  }

  // Saves a frame, and steps the clock to the next one.
  async frame() {
    const png = await this.page.screenshot({ path: path.join(this.folder, FRAMES_FOLDER, `${String(this.frameCount).padStart(3, '0')}.png`), clip: this.clip });
    const run = this.runs[this.runs.length - 1];
    if (run && run.png.equals(png)) run.last = this.frameCount;
    else this.runs.push({ png, first: this.frameCount, last: this.frameCount });
    this.frameCount++;
    await this.step(this.startMs(this.frameCount) - this.startMs(this.frameCount - 1));
  }

  // Saves the frames of at least that long.
  async wait(ms) {
    for (let remaining = Math.ceil((ms * this.fps) / 1000); remaining > 0; remaining--) await this.frame();
  }

  startMs(frame) {
    return Math.round((frame * 1000) / this.fps);
  }

  // Draws the contact sheets and encodes the MP4, on a blank page on the server of the Storybook: Chrome only encodes
  // on a secure page, such as one of localhost.
  async finish(origin) {
    const studio = await this.page.context().browser().newPage();
    try {
      const url = `${origin}/animation-capture`;
      await studio.route(url, (route) => route.fulfill({ contentType: 'text/html', body: '<!doctype html>' }));
      await studio.goto(url);
      const sheets = await this.saveSheets(studio);
      const mp4 = await this.saveMp4(studio);
      const length = this.startMs(this.frameCount);
      console.log(`Animation: ${this.frameCount} frames, ${this.runs.length} of them different from the one before, ${length} ms at ${this.fps} frames a second`);
      console.log(`Frames: ${path.join(this.folder, FRAMES_FOLDER)}`);
      for (const sheet of sheets) console.log(`Contact sheet: ${sheet}`);
      if (mp4) console.log(`MP4: ${mp4}`);
      else console.log('Warning: no MP4, as this Chrome has no H.264 encoder for frames of this size.');
    } finally {
      await studio.close();
    }
  }

  label({ first, last }) {
    return first === last ? `${first} · ${this.startMs(first)} ms` : `${first}-${last} · ${this.startMs(first)}-${this.startMs(last)} ms`;
  }

  async saveSheets(studio) {
    const labels = this.runs.map((run) => this.label(run));
    const labelWidth = await studio.evaluate(
      ({ labels, font }) => {
        const context = new OffscreenCanvas(1, 1).getContext('2d');
        context.font = font;
        return Math.ceil(Math.max(...labels.map((label) => context.measureText(label).width)));
      },
      { labels, font: LABEL_FONT },
    );
    const { cell, image, columns, perSheet } = sheetLayout(this.runs.length, this.clip, this.scale, labelWidth);
    const files = [];
    for (let start = 0; start < this.runs.length; start += perSheet) {
      const runs = this.runs.slice(start, start + perSheet);
      const usedColumns = Math.min(columns, runs.length);
      const rows = Math.ceil(runs.length / columns);
      await studio.evaluate(
        ({ width, height }) => {
          window.sheet = new OffscreenCanvas(width, height);
          const context = window.sheet.getContext('2d');
          context.fillStyle = '#1e1e1e';
          context.fillRect(0, 0, width, height);
        },
        { width: usedColumns * (cell.width + CELL_GAP) - CELL_GAP, height: rows * (cell.height + CELL_GAP) - CELL_GAP },
      );
      for (const [i, run] of runs.entries()) {
        await studio.evaluate(
          async ({ png, label, font, x, y, image, labelHeight }) => {
            const bitmap = await createImageBitmap(await (await fetch(`data:image/png;base64,${png}`)).blob());
            const context = window.sheet.getContext('2d');
            context.imageSmoothingEnabled = false;
            context.drawImage(bitmap, x, y + labelHeight, image.width, image.height);
            bitmap.close();
            context.font = font;
            context.fillStyle = '#ffffff';
            context.textBaseline = 'middle';
            context.fillText(label, x, y + labelHeight / 2);
          },
          {
            png: run.png.toString('base64'),
            label: labels[start + i],
            font: LABEL_FONT,
            x: (i % columns) * (cell.width + CELL_GAP),
            y: Math.floor(i / columns) * (cell.height + CELL_GAP),
            image,
            labelHeight: LABEL_HEIGHT,
          },
        );
      }
      const png = await studio.evaluate(async () => {
        const bytes = new Uint8Array(await (await window.sheet.convertToBlob({ type: 'image/png' })).arrayBuffer());
        let binary = '';
        for (let i = 0; i < bytes.length; i += 0x8000) binary += String.fromCharCode(...bytes.subarray(i, i + 0x8000));
        return btoa(binary);
      });
      const file = path.join(this.folder, `sheet-${files.length + 1}.png`);
      fs.writeFileSync(file, Buffer.from(png, 'base64'));
      files.push(file);
    }
    return files;
  }

  // Encodes the frames, each one at its own time whatever the encoding takes, or returns null without an encoder.
  async saveMp4(studio) {
    const size = { width: this.clip.width * this.scale, height: this.clip.height * this.scale };
    const isSupported = await studio.evaluate(
      async (config) => {
        if (!window.VideoEncoder || !(await VideoEncoder.isConfigSupported(config)).supported) return false;
        const video = (window.video = { samples: [], description: null, error: null });
        video.encoder = new VideoEncoder({
          output: (chunk, metadata) => {
            const base64 = (bytes) => btoa(Array.from(bytes, (byte) => String.fromCharCode(byte)).join(''));
            if (metadata?.decoderConfig?.description) video.description = base64(new Uint8Array(metadata.decoderConfig.description));
            const bytes = new Uint8Array(chunk.byteLength);
            chunk.copyTo(bytes);
            video.samples.push({ isKey: chunk.type === 'key', data: base64(bytes) });
          },
          error: (error) => (video.error = String(error)),
        });
        video.encoder.configure(config);
        return true;
      },
      { codec: VIDEO_CODEC, ...size, bitrate: VIDEO_BITS_PER_SECOND, framerate: this.fps, latencyMode: 'quality' },
    );
    if (!isSupported) return null;
    for (const run of this.runs) {
      await studio.evaluate(
        async ({ png, first, last, fps }) => {
          const bitmap = await createImageBitmap(await (await fetch(`data:image/png;base64,${png}`)).blob());
          for (let i = first; i <= last; i++) {
            while (window.video.encoder.encodeQueueSize > 4 && !window.video.error) await new Promise((resolve) => setTimeout(resolve, 5));
            if (window.video.error) break;
            const frame = new VideoFrame(bitmap, { timestamp: Math.round((i * 1_000_000) / fps), duration: Math.round(1_000_000 / fps) });
            window.video.encoder.encode(frame, { keyFrame: i === 0 });
            frame.close();
          }
          bitmap.close();
        },
        { png: run.png.toString('base64'), first: run.first, last: run.last, fps: this.fps },
      );
    }
    const { samples, description, error } = await studio.evaluate(async () => {
      if (!window.video.error) await window.video.encoder.flush().catch((error) => (window.video.error = String(error)));
      return { samples: window.video.samples, description: window.video.description, error: window.video.error };
    });
    if (error || samples.length !== this.frameCount) throw new Error(`The MP4 has ${samples.length} of the ${this.frameCount} frames: ${error}`);
    const file = path.join(this.folder, MP4_FILE);
    fs.writeFileSync(
      file,
      mp4({
        ...size,
        fps: this.fps,
        description: Buffer.from(description, 'base64'),
        samples: samples.map((sample) => ({ isKey: sample.isKey, data: Buffer.from(sample.data, 'base64') })),
      }),
    );
    return file;
  }
}

// Only what a capture saves is deleted, as the folder may hold something else.
function deletePreviousCapture(folder) {
  const deleteFiles = (directory, name) => {
    if (!fs.existsSync(directory)) return;
    for (const file of fs.readdirSync(directory)) if (name.test(file)) fs.unlinkSync(path.join(directory, file));
  };
  deleteFiles(path.join(folder, FRAMES_FOLDER), /^\d{3,}\.png$/);
  deleteFiles(folder, /^(sheet-\d+\.png|animation\.mp4)$/);
}

// The most pixels a point at which every cell fits on one sheet, the squarest one, or else one, on as many full sheets
// as needed.
function sheetLayout(count, clip, scale, labelWidth) {
  for (let pixels = scale; ; pixels--) {
    const image = { width: clip.width * pixels, height: clip.height * pixels };
    const cell = { width: Math.max(image.width, labelWidth), height: image.height + LABEL_HEIGHT };
    const maximumColumns = Math.floor((SHEET.width + CELL_GAP) / (cell.width + CELL_GAP));
    const maximumRows = Math.floor((SHEET.height + CELL_GAP) / (cell.height + CELL_GAP));
    const perSheet = maximumColumns * maximumRows;
    if (count > perSheet && pixels > 1) continue;
    if (count > perSheet) return { cell, image, columns: maximumColumns, perSheet };
    let best = null;
    for (let columns = 1; columns <= maximumColumns; columns++) {
      const rows = Math.ceil(count / columns);
      const side = Math.max(columns * (cell.width + CELL_GAP), rows * (cell.height + CELL_GAP));
      if (rows <= maximumRows && (best === null || side < best.side)) best = { columns, side };
    }
    return { cell, image, columns: best.columns, perSheet };
  }
}

// An MP4 of one H.264 track, each sample a frame. description: the avcC box the encoder gives.
function mp4({ width, height, fps, description, samples }) {
  const u16 = (...values) => Buffer.concat(values.map((value) => Buffer.from([value >> 8, value & 0xff])));
  const u32 = (...values) => {
    const buffer = Buffer.alloc(4 * values.length);
    values.forEach((value, i) => buffer.writeUInt32BE(value, 4 * i));
    return buffer;
  };
  const zeros = (length) => Buffer.alloc(length);
  const box = (type, ...parts) => {
    const content = Buffer.concat(parts);
    return Buffer.concat([u32(content.length + 8), Buffer.from(type, 'latin1'), content]);
  };
  const matrix = u32(0x10000, 0, 0, 0, 0x10000, 0, 0, 0, 0x40000000);
  const timescale = fps * FRAME_DURATION;
  const duration = samples.length * FRAME_DURATION;
  const keys = samples.flatMap((sample, i) => (sample.isKey ? [i + 1] : []));
  const movie = (dataOffset) => {
    const format = box('avc1', zeros(6), u16(1), zeros(16), u16(width, height), u32(0x480000, 0x480000, 0), u16(1), zeros(32), u16(24, 0xffff), box('avcC', description));
    const table = box(
      'stbl',
      box('stsd', u32(0, 1), format),
      box('stts', u32(0, 1, samples.length, FRAME_DURATION)),
      box('stss', u32(0, keys.length, ...keys)),
      box('stsc', u32(0, 1, 1, samples.length, 1)),
      box('stsz', u32(0, 0, samples.length, ...samples.map((sample) => sample.data.length))),
      box('stco', u32(0, 1, dataOffset)),
    );
    const information = box('minf', box('vmhd', u32(1, 0, 0)), box('dinf', box('dref', u32(0, 1), box('url ', u32(1)))), table);
    const media = box('mdia', box('mdhd', u32(0, 0, 0, timescale, duration), u16(0x55c4, 0)), box('hdlr', u32(0, 0), Buffer.from('vide'), zeros(12), Buffer.from('video\0')), information);
    const track = box('trak', box('tkhd', u32(3, 0, 0, 1, 0, duration), zeros(16), matrix, u32(width * 0x10000, height * 0x10000)), media);
    return box('moov', box('mvhd', u32(0, 0, 0, timescale, duration, 0x10000), u16(0x100), zeros(10), matrix, zeros(24), u32(2)), track);
  };
  const fileType = box('ftyp', Buffer.from('isom'), u32(512), Buffer.from('isomavc1mp42'));
  return Buffer.concat([fileType, movie(fileType.length + movie(0).length + 8), box('mdat', ...samples.map((sample) => sample.data))]);
}

module.exports = { AnimationCapture, BUTTON_HOLD_MS };
