# Plan: Capture an animation of the Storybook frame by frame

> **Status:** built on `main` (a50a2aa9), the screenshots of the Replay button and of the captures still to be approved,
> and the MP4 still to be played on an iPhone.
>
> **Summary:** We are about to animate the game, e.g.: a battle unit that moves its legs while it walks, and a coding
> agent can't see an animation today. `screenshot.cjs --video` records in real time, about 17 frames a second and 5 at
> three pixels a point, so it misses frames, and an agent can't watch a video: it can only look at images. A story that
> plays once, such as the health blink, also has no common way to be played again. Instead, `--animation` freezes the
> clock of the browser and steps it, so it saves every frame, sharp and the same in every run, with a contact sheet for the
> agent and an MP4 for a person, and every story has a Replay button. It builds on the
> [Storybook being part of the game](../adr/0008-in-game-storybook.md).

## What was measured

On **Screen / Battlefield › Health blink**, 44 frames, 40 ms apart, with a prototype on the web bundle:

| Question                                                   | Result                                                                                                                                                                       |
|------------------------------------------------------------|------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| Does the game follow a stepped clock?                      | Yes, with no change to it: Playwright fakes `requestAnimationFrame`, `performance.now` and `setTimeout`, which KorGE's animators and `delay` run on.                         |
| Is it the same in every run?                               | The 44 frames were identical in three runs, once the clock was frozen for 1.5 s of real time before the first step. Without that wait, 21 of them differed between two runs. |
| How long does it take?                                     | 18 s at three pixels a point, 5 s at one.                                                                                                                                    |
| Does a click work with the clock stepped?                  | Yes, with a frame after moving the mouse, and the button held for one or two.                                                                                                |
| Can `MediaRecorder`, as `--video` uses, encode the frames? | No: at 1170x2532 it kept 27 of the 44, with a hole of 570 ms.                                                                                                                |
| Can `VideoEncoder`?                                        | Yes: the 44 of them, 40 ms each, in 1.2 s. macOS's `avmediainfo` reads the MP4 with no error.                                                                                |

## Decisions

| Topic         | Decision                                                                                                                                                                                                                                                                                                                                          |
|---------------|---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| Scope         | Seeing the animations the Storybook plays, for a coding agent and for a person: a capture script and a Replay button. Drawing the frames of an animation comes in its own plan.                                                                                                                                                                   |
| Capture       | The clock of the browser is frozen, and stepped a frame at a time. Chosen over taking frames out of the real-time video, as they are uneven, soft and different in every run, and over rendering on the JVM, which needs an offscreen renderer and doesn't show what the web draws.                                                               |
| Option        | `--animation <folder>` of `screenshot.cjs` replaces `--video` and `--record`, whose code is deleted, so there is one way to capture motion. "Record" already means adding an action to the Actions in the [glossary](../../GLOSSARY.md).                                                                                                          |
| Output        | Every frame as a PNG, a contact sheet and an MP4. Chosen over a GIF, which has 256 colors and rounds its times to 10 ms.                                                                                                                                                                                                                          |
| Start and end | The capture presses Replay, runs the steps given, and ends after the last one, so the waits set its length: `--wait 2000` is 2 s of the game. A `--start` step starts it there instead, with no Replay, e.g.: to open a panel and capture only its closing. Chosen over stopping once nothing moves, as a pause inside an animation would end it. |
| Frame rate    | 25 frames a second, a frame every 40 ms, which lands on both the 80 ms of `BLINK_DURATION` and the 200 ms of `BLINK_PAUSE`. `--fps` changes it, e.g.: 60 for every frame a phone draws.                                                                                                                                                           |
| Crop          | The whole phone screen, or the area of `--crop`, in points of the game, which cuts the sheet, the frames and the MP4 alike, so a person sees what the agent looked at. Chosen over finding the area that moves, as given by hand it is predictable.                                                                                               |
| Contact sheet | Identical frames in a row take one cell, with their times. In the health blink, 25 of the 44 repeat the one before. When the frames don't fit, they go on in more sheets. Chosen over shrinking them, which loses the details of a whole screen.                                                                                                  |
| MP4           | Encoded by Chrome's `VideoEncoder` and written by the script itself, in about 40 lines, with no new dependency. Where Chrome has no H.264 encoder, as the Chromium of a cloud session, the script warns and saves the rest.                                                                                                                       |
| Replay        | A button next to Reset, for every story: Reset puts back the story's own args, Replay keeps the args and the listed actions. Chosen over a `replay` control per story, which takes a row of the Controls in each, and over looping, which the game doesn't do. The `replay` control of the battlefield goes away.                                 |
| Architecture  | Replay lives in `storybook.adapters.presentation` only: it changes no arg, global nor action, so there is no use case nor event. The capture lives in `tools/storybook`. The game doesn't change.                                                                                                                                                 |
| Glossary      | **Replay** is already added. The contact sheet and the frames belong to the script, so only the `storybook` skill explains them. No ADR, as the tool is easy to change.                                                                                                                                                                           |
| Tests         | Replay: view, presenter and end-to-end tests. The script has no tests, as today: it is checked by running it.                                                                                                                                                                                                                                     |
| Out of scope  | New stories that move, walking included, comparing two captures, and checking captures on CI.                                                                                                                                                                                                                                                     |

For example, capturing the health blink over the hero:

```shell
node tools/storybook/screenshot.cjs 'story=screen-battlefield--health-blink' \
  --animation build/storybook/health-blink --crop 130,470,80,100 --wait 1760
```

| File                                                       | Holds                                                                                   |
|------------------------------------------------------------|-----------------------------------------------------------------------------------------|
| `build/storybook/health-blink/frames/000.png` to `043.png` | Each frame, 240x300.                                                                    |
| `build/storybook/health-blink/sheet-1.png`                 | The frames that differ, at three pixels a point: 19 cells, e.g.: `13-33 · 520-1320 ms`. |
| `build/storybook/health-blink/animation.mp4`               | The 44 frames, 40 ms each, 1.76 s.                                                      |

## ControlsView

- `replayButton`, a `StorybookButton` labelled `Replay`, stands in the title row, `BUTTON_GAP` to the left of
  `resetButton`. It shows for every story, also one without controls.
- `ControlsView.Delegate.storyReplayed()` is called when it is tapped.

## StorybookPresenter

- `storyReplayed()` calls `displayStory()`, so the binding renders a new view with the args as they are, the phone shows it
  in place of the old one, and the page is told that the story has rendered, as after any change. E.g.: on the battlefield
  scrolled by hand with the unit `rat`, Replay shows the `rat` with the battlefield back at its start.
- The location and the actions stay as they are.

## tools/storybook

- `animation.cjs` is new: it freezes and steps the clock, and writes the frames, the sheets and the MP4. `screenshot.cjs`
  keeps the options, the steps and opening the story.
- **Options**
  - `--animation <folder>` needs at least one `--wait`. It goes with `--scale` 2 or 3, the default, and fails with
    `--scale 1`, `--screen`, `--touch`, `--zoomed` and `--zoom`. The last frame stands in for the last screenshot, so it
    fails with `--out` too.
  - `--fps <n>`, from 1 to 60, 25 by default, and `--crop <x>,<y>,<width>,<height>`, within the 390x844 of the game, need
    `--animation`.
  - `--start` is a step, given once at most, and needs `--animation`.
- **Clock**: `page.clock.install()` runs before the page opens, and time flows as usual until the capture starts. Then
  `page.clock.pauseAt()` freezes it, and the script waits 1.5 s of real time for the running frame to end.
- **Replay**: the script clears the title of the page, clicks Replay, and steps 16 ms at a time until the title is back,
  which is frame 0. The button is clicked at its place in the Storybook window, outside the phone.
- **Steps**: once capturing, time moves only in frames, each one saved:
  - `--wait <ms>` steps that long in the game's time, not the script's.
  - `--click` moves the mouse, steps a frame, holds the button for at least 80 ms, and releases it.
  - `--type`, `--replace` and `--press` are followed by a frame.
  - `--shot` saves a screenshot without stepping.
- **Frames**: `frames/000.png` onwards, at `--scale` pixels a point. The crop grows to an even number of pixels on each
  side, as H.264 asks for. A new capture first deletes the `frames`, the sheets and the MP4 of the one before in the folder,
  and nothing else.
- **Contact sheet**: `sheet-1.png`, and more when needed, at most 2400x2400, as an agent sees a larger image shrunk.
  - Identical frames in a row are one cell, labelled with their numbers and times, e.g.: `13-33 · 520-1320 ms`.
  - The cells take the most pixels a point, from `--scale` down to 1, at which they all fit on one sheet, and 1 when they
    don't. E.g.: 12 whole phone screens fit on a sheet, so 30 different ones take three.
  - It is drawn by Chrome on a canvas, with no smoothing.
- **MP4**: `animation.mp4`, each frame lasting 1/fps. Its page opens on the server of the Storybook, as Chrome only has
  `VideoEncoder` on a secure page, such as `localhost`.
- `startRecording`, `stopRecording` and the `VIDEO_` constants are deleted.
- The script prints the number of frames and of those that differ, the time covered, and the path of each file.

## Storybook

- `BattlefieldViewStories`: the `replay` control, `REPLAY` and `REPLAY_MAXIMUM` go away, along with their mentions in the
  descriptions of the component and of **Screen / Battlefield › Health blink** (`screen-battlefield--health-blink`), which
  now says to tap Replay. An old link with `replay:3` still opens the story, as an unknown arg is ignored.

## Docs

- The [`storybook` skill](../../.claude/skills/storybook/SKILL.md): "Record a video" becomes "Capture an animation", with
  the example above, what each file is for, and to look at the sheet first and then at single frames. Its description, the
  steps, the notes on `--video` and `--touch`, and the place of Replay in the window change with it.
- [How to add a story](../testing/how-to-add-a-story.md): a story that plays once starts as it is displayed, so Replay
  plays it again, and it needs no control of its own.

## Tests

- `ControlsViewTest`
  - `ControlsView should display Replay to the left of Reset, without overlapping it, when it is displayed`
  - `ClickReplay should ask for the story to be replayed when it is clicked`
- `StorybookPresenterTest`
  - `StoryReplayed should show a new view of the story with its args, keeping its actions and its location, when Replay is tapped`
- `StorybookEndToEndTest`
  - `should show the story again from its start, with the arg edited, when Replay is tapped`
- By running the script, with the bundle built again:
  - The health blink captured twice has identical frames, and its sheet shows the three blinks, the pause and the fade
    out.
  - A capture of the whole phone screen of a story that loops, **Screen / Effect › New**, and one
    with `--start` and a `--click`.
  - The MP4 plays on an iPhone, checked by the user.

## Known limitations

- A capture is slower than the animation: about 0.4 s a frame at three pixels a point, so 2 s at 25 frames a second take
  about 20 s, and at 60 about 50 s.
- The frames are the ones the stepped clock asks for, so a capture doesn't show whether the game drops frames on a phone.
- Between two frames at 25 a second, something shorter than 40 ms can be missed: use `--fps 60`.
- Only the mouse is captured, not a touch screen, and only the phone, not the Storybook window.
- There is no MP4 where Chrome has no H.264 encoder.

## Changes while building

- **Waiting for the page's clock**: `page.clock.runFor` returns before the page has run that time, so the 1.5 s of real
  time after freezing only hid that the page was up to 200 ms off. `AnimationCapture.step` waits until
  `performance.now()` of the page reaches the time asked for, and freezing waits until the clock stands still for 300 ms.
  Without it, two captures of the health blink differed in up to 26 of the 44 frames.
- **Whole frames of the game**: the clock only stops on the frames of the game, every 16 ms, and carries the rest, as
  the game only draws on them. A frame stopping 8 ms between two differed in one capture out of nine. The frames saved
  are the same, and identical in 12 captures, three of them run at once.
- **Messages after every step**: Kotlin may run a coroutine on a message the page posts to itself, which the frozen clock
  doesn't hold back, so ten of them are waited for after every frame of the game.
- **Speed**: about half a second a frame at three pixels a point, cropped or not, not 0.4 s: the 44 frames of the health
  blink take 33 to 41 s with loading.
- **The MP4** shows the same frames in every capture, but not byte for byte: Chrome's H.264 encoder isn't repeatable.
- **The `--start` check** selects a tile of **Screen / Battlefield › Map** with a `--click`: the click lands in frames
  2 to 4, and the tile is framed from frame 6.
