/*
 * Cloud-shadow layer for the prototype.
 *
 * A tileable fBm noise texture is thresholded to the forecast cloud cover and drifted with the
 * forecast wind. The result is drawn into a canvas that MapLibre drapes over the 3D terrain.
 *
 * INTEGRATION POINT: replace `CloudShadowProvider.sample()` with wetter.com's cloud-shadow API.
 * If that API delivers raster tiles or a grid, feed it into the same canvas (or a raster source)
 * instead of the procedural noise; the draping, timeline and animation stay the same.
 */
(function () {
  const SIZE = 512;

  function hash(x, y, period) {
    x = ((x % period) + period) % period; y = ((y % period) + period) % period;
    let h = x * 374761393 + y * 668265263; h = (h ^ (h >>> 13)) * 1274126177; return ((h ^ (h >>> 16)) >>> 0) / 4294967295;
  }
  function valueNoise(x, y, period) {
    const xi = Math.floor(x), yi = Math.floor(y), xf = x - xi, yf = y - yi;
    const s = (t) => t * t * (3 - 2 * t), u = s(xf), v = s(yf);
    const a = hash(xi, yi, period), b = hash(xi + 1, yi, period), c = hash(xi, yi + 1, period), d = hash(xi + 1, yi + 1, period);
    return a + (b - a) * u + (c - a) * v + (a - b - c + d) * u * v;
  }
  /** Tileable fBm in [0,1]. */
  function buildNoise() {
    const n = new Float32Array(SIZE * SIZE);
    const octaves = [[4, 0.5], [8, 0.25], [16, 0.13], [32, 0.07], [64, 0.05]];
    for (let y = 0; y < SIZE; y++) for (let x = 0; x < SIZE; x++) {
      let v = 0;
      for (const [f, a] of octaves) v += a * valueNoise((x / SIZE) * f, (y / SIZE) * f, f);
      n[y * SIZE + x] = v;
    }
    let min = Infinity, max = -Infinity; for (const v of n) { if (v < min) min = v; if (v > max) max = v; }
    for (let i = 0; i < n.length; i++) n[i] = (n[i] - min) / (max - min);
    return n;
  }

  class CloudShadowLayer {
    constructor() {
      this.noise = buildNoise();
      this.sorted = Float32Array.from(this.noise).sort();
      this.texture = document.createElement("canvas"); this.texture.width = this.texture.height = SIZE;
      this.canvas = document.createElement("canvas"); this.canvas.width = this.canvas.height = 1024; this.canvas.id = "cloudCanvas";
      this.ctx = this.canvas.getContext("2d");
      this.offset = { x: 0, y: 0 }; this.velocity = { x: 0, y: 0 }; this.last = performance.now(); this.visible = true;
      this.setWeather({ coverage: 0.5, windDeg: 270, windSpeed: 20 }, 1);
    }
    /** coverage 0..1, windDeg = meteorological "from" direction, windSpeed km/h, areaWidthM = canvas width in metres. */
    setWeather({ coverage, windDeg, windSpeed }, areaWidthM) {
      const c = Math.min(0.95, Math.max(0.02, coverage));
      const thr = this.sorted[Math.floor((1 - c) * (this.sorted.length - 1))];
      const img = this.texture.getContext("2d").createImageData(SIZE, SIZE);
      for (let i = 0; i < this.noise.length; i++) {
        const t = Math.min(1, Math.max(0, (this.noise[i] - thr + 0.06) / 0.12));
        const a = t * t * (3 - 2 * t);
        // shadow: dark blue-grey; gaps between clouds: faint warm sunlight tint
        img.data[i * 4] = Math.round(255 + (20 - 255) * a); img.data[i * 4 + 1] = Math.round(244 + (33 - 244) * a);
        img.data[i * 4 + 2] = Math.round(214 + (58 - 214) * a); img.data[i * 4 + 3] = Math.round(18 + (105 - 18) * a);
      }
      this.texture.getContext("2d").putImageData(img, 0, 0);
      this.pattern = this.ctx.createPattern(this.texture, "repeat");
      // clouds move TOWARDS windDeg + 180; canvas y grows southwards
      const toRad = ((windDeg + 180) % 360) * Math.PI / 180;
      const mps = (windSpeed || 0) / 3.6, timeLapse = 90; // 90x real time so the drift is visible
      const pxPerM = this.canvas.width / (areaWidthM || 30000);
      this.velocity = { x: Math.sin(toRad) * mps * timeLapse * pxPerM, y: -Math.cos(toRad) * mps * timeLapse * pxPerM };
    }
    /** Moves and redraws the shadows; called by the map's ambient ticker. Returns whether anything was drawn. */
    step(now) {
      const dt = Math.min(0.25, (now - this.last) / 1000); this.last = now;
      this.offset.x = (this.offset.x + this.velocity.x * dt) % SIZE; this.offset.y = (this.offset.y + this.velocity.y * dt) % SIZE;
      const { ctx, canvas } = this;
      ctx.setTransform(1, 0, 0, 1, 0, 0); ctx.clearRect(0, 0, canvas.width, canvas.height);
      if (this.visible) {
        const k = 1.6;
        ctx.setTransform(k, 0, 0, k, 0, 0);
        this.pattern.setTransform(new DOMMatrix([1, 0, 0, 1, this.offset.x, this.offset.y]));
        ctx.fillStyle = this.pattern; ctx.fillRect(0, 0, canvas.width / k, canvas.height / k);
      }
      return this.visible;
    }
  }

  /** Demo provider backed by `data/clouds_sample.json` (hourly ncast values from the wetter.com fixture). */
  class CloudShadowProvider {
    constructor(sample) { this.hours = sample.hours; }
    sample(i) {
      const h = this.hours[Math.min(i, this.hours.length - 1)];
      const eighths = Math.max(h.low ?? 0, h.middle ?? 0, h.eights ?? 0);
      return { coverage: eighths / 8, eighths, windDeg: h.windDeg ?? 270, windSpeed: h.windSpeed ?? 15, windUnit: h.windUnit || "km/h", time: h.from, text: h.text };
    }
  }

  window.CloudShadowLayer = CloudShadowLayer;
  window.CloudShadowProvider = CloudShadowProvider;
})();
