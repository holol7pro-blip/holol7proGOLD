# Chromium patch plan — pin a revision first

Chromium capture interfaces change. Search the exact pinned checkout rather than copying signatures from another version:

```bash
git grep -n "VideoCaptureDevice" -- media/capture
git grep -n "VideoCaptureDeviceFactory" -- media/capture
git grep -n "GetDeviceInfos" -- media/capture
git grep -n "AllocateAndStart" -- media/capture
```

Trace device enumeration, factory creation, permission gating, supported formats, frame callbacks and stop/release lifecycle in that revision's Android camera implementation.

## Desired native design

`VirtualVideoSource`
- Reads the user-selected file through a secure app-private bridge.
- Decodes video-only frames.
- Produces monotonic timestamps.
- Handles loop and end-of-stream.
- Does not synthesize audio.

`VirtualCaptureDevice`
- Implements the exact capture-device interface in the pinned revision.
- Advertises 1200x1600@30 only if it can deliver that format.
- Uses the revision's native video-frame type and callback.
- Implements start, stop, errors and resource cleanup.

`VirtualCaptureDeviceFactory`
- Adds a user-visible virtual device to camera enumeration.
- Keeps the physical camera as a separate option.
- Does not disguise the virtual source as a physical camera.

## Frame processing

For source `sw × sh`, output is 1200 × 1600.

Fit: `scale = min(1200/sw, 1600/sh)`, center the scaled image and fill remaining pixels.

Crop: `scale = max(1200/sw, 1600/sh)`, center-crop to the output rectangle.

Preserve aspect ratio in both modes; do not stretch.

## Acceptance tests

- User grants camera permission per origin.
- `getUserMedia({video:true,audio:false})` returns video only.
- `getSettings()` reports negotiated dimensions and frame rate.
- Timestamps are monotonic.
- Stop/release closes decoder and file resources.
- Repeated start/stop does not leak codec instances.
- Fit/crop work with portrait, landscape and square source files.
- Permission denial prevents capture.
- Background/foreground transitions do not leave capture running.
