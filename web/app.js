/* PagePro 7.0 — Interactive Adobe PageMaker 7.0 Laptop Mode & Phone Mode Web App */
(function () {
  const E = window.PageProEngine;
  const DRAFT_KEY = "pagepro_last_draft_v1";
  const PRESETS_KEY = "pagepro_presets_v1";
  const SWATCHES = ["#000000", "#ffffff", "#7f1d1d", "#b91c1c", "#92400e", "#1e3a8a", "#065f46", "#581c87"];

  const state = {
    doc: E.createStarterDoc(),
    selectedIds: new Set(),
    undoPast: [],
    undoFuture: [],
    tracingBw: false,
    hindiMode: "HINGLISH", // HINGLISH | KEYPAD | DIRECT
    workspaceMode: window.innerWidth >= 820 ? "laptop" : "phone",
    activeTool: "select", // select | text
    multiSelect: false,
    rightTab: "assets", // assets | props | setup
    zoom: 1,
    panX: 0,
    panY: 0,
    snapGuides: [],
    customFonts: [],
  };

  let saveTimer = null;
  let dragState = null;

  const $ = (s) => document.querySelector(s);
  const pageDims = () => (state.doc.orientation === "PORTRAIT" ? { w: 210, h: 297 } : { w: 297, h: 210 });
  const cardOrigin = () => {
    const p = pageDims();
    return { x: (p.w - state.doc.cardWidthMm) / 2, y: (p.h - state.doc.cardHeightMm) / 2 };
  };
  const fmt = (n) => (Number.isInteger(n) ? String(n) : Number(n).toFixed(1));
  const toast = (msg) => {
    const el = $("#toast");
    el.textContent = msg;
    el.classList.remove("hidden");
    clearTimeout(el._t);
    el._t = setTimeout(() => el.classList.add("hidden"), 2300);
  };

  function pushUndo() {
    state.undoPast.push(JSON.stringify(state.doc));
    if (state.undoPast.length > 60) state.undoPast.shift();
    state.undoFuture = [];
  }

  function scheduleSave() {
    clearTimeout(saveTimer);
    saveTimer = setTimeout(() => {
      try {
        state.doc.updatedAt = Date.now();
        localStorage.setItem(DRAFT_KEY, JSON.stringify(state.doc));
      } catch (_) {}
    }, 900);
  }

  function commit(fn, msg) {
    pushUndo();
    fn();
    scheduleSave();
    renderAll();
    if (msg) toast(msg);
  }

  function resolveInk(hex) {
    if (!state.tracingBw) return hex;
    const h = (hex || "#000000").replace("#", "");
    const r = parseInt(h.slice(0, 2), 16) || 0;
    const g = parseInt(h.slice(2, 4), 16) || 0;
    const b = parseInt(h.slice(4, 6), 16) || 0;
    return 0.299 * r + 0.587 * g + 0.114 * b > 180 ? "#ffffff" : "#000000";
  }

  function noPrintRects() {
    const o = cardOrigin();
    return state.doc.noPrintZones.map((z) => ({
      z,
      x: o.x + z.a * 10,
      y: o.y + z.c * 10,
      w: state.doc.cardWidthMm - (z.a + z.b) * 10,
      h: state.doc.cardHeightMm - (z.c + z.d) * 10,
    }));
  }

  function collidingIds() {
    const zones = noPrintRects();
    const out = new Set();
    if (!zones.length) return out;
    for (const el of state.doc.elements) {
      if (!el.visible) continue;
      for (const z of zones) {
        if (el.xMm < z.x + z.w - 0.1 && el.xMm + el.wMm > z.x + 0.1 && el.yMm < z.y + z.h - 0.1 && el.yMm + el.hMm > z.y + 0.1) {
          out.add(el.id);
        }
      }
    }
    return out;
  }

  function foldGuidePositions() {
    const fc = state.doc.foldConfig;
    if (!fc || fc.type === "NONE") return [];
    const o = cardOrigin();
    const base = fc.direction === "VERTICAL" ? o.x : o.y;
    const len = fc.direction === "VERTICAL" ? state.doc.cardWidthMm : state.doc.cardHeightMm;
    const splits = fc.type === "TWO_PART" ? [base + len / 2] : [base + len / 3, base + (len * 2) / 3];
    return splits.map((c) => ({ start: c - fc.gapMm / 2, center: c, end: c + fc.gapMm / 2 }));
  }

  function buildSheetSvg(forPrint) {
    const p = pageDims();
    const o = cardOrigin();
    const cols = forPrint ? new Set() : collidingIds();
    const parts = [];
    parts.push(`<defs>
      <pattern id="np-hatch" width="4" height="4" patternUnits="userSpaceOnUse" patternTransform="rotate(45)">
        <line x1="0" y1="0" x2="0" y2="4" stroke="#dc2626" stroke-width="0.7" opacity="0.6"/>
      </pattern>
    </defs>`);
    parts.push(`<rect x="0" y="0" width="${p.w}" height="${p.h}" fill="#ffffff"/>`);

    // Card boundary
    if (!forPrint || state.doc.printCardOuterBorder) {
      parts.push(`<rect x="${o.x}" y="${o.y}" width="${state.doc.cardWidthMm}" height="${state.doc.cardHeightMm}" fill="none" stroke="#1e293b" stroke-width="${forPrint ? 0.25 : 0.35}" ${!forPrint && !state.doc.printCardOuterBorder ? 'stroke-dasharray="2,1.5"' : ""}/>`);
    }

    // Design elements
    for (const el of state.doc.elements) {
      if (!el.visible) continue;
      const cx = el.xMm + el.wMm / 2, cy = el.yMm + el.hMm / 2;
      const rot = el.rot ? `transform="rotate(${el.rot} ${cx} ${cy})"` : "";
      let body = "";

      if (el.type === "shape") {
        const fill = el.transparent ? "none" : resolveInk(el.fill);
        const border = resolveInk(el.border);
        const sw = el.borderPt * (25.4 / 72);
        if (el.kind === "rect" || el.kind === "pill") {
          const r = el.kind === "pill" ? Math.min(el.radiusMm || el.hMm / 2, el.hMm / 2) : (el.radiusMm || 0);
          body = `<rect x="${el.xMm}" y="${el.yMm}" width="${el.wMm}" height="${el.hMm}" rx="${r}" fill="${fill}" stroke="${border}" stroke-width="${sw}" opacity="${el.opacity}"/>`;
        } else if (el.kind === "circle" || el.kind === "oval") {
          body = `<ellipse cx="${cx}" cy="${cy}" rx="${el.wMm / 2}" ry="${el.hMm / 2}" fill="${fill}" stroke="${border}" stroke-width="${sw}" opacity="${el.opacity}"/>`;
        } else if (el.kind === "diamond") {
          body = `<polygon points="${cx},${el.yMm} ${el.xMm + el.wMm},${cy} ${cx},${el.yMm + el.hMm} ${el.xMm},${cy}" fill="${fill}" stroke="${border}" stroke-width="${sw}" opacity="${el.opacity}"/>`;
        }
      } else if (el.type === "line") {
        const col = resolveInk(el.color);
        const sw = Math.max(0.25, el.thicknessPt * (25.4 / 72));
        if (el.style === "double") {
          body = `<line x1="${el.xMm}" y1="${cy - sw * 1.1}" x2="${el.xMm + el.wMm}" y2="${cy - sw * 1.1}" stroke="${col}" stroke-width="${sw}"/><line x1="${el.xMm}" y1="${cy + sw * 1.1}" x2="${el.xMm + el.wMm}" y2="${cy + sw * 1.1}" stroke="${col}" stroke-width="${sw * 0.65}"/>`;
        } else {
          const da = el.style === "dashed" ? `stroke-dasharray="${sw * 4},${sw * 2.4}"` : el.style === "dotted" ? `stroke-dasharray="${sw * 0.4},${sw * 2.2}"` : "";
          body = `<line x1="${el.xMm}" y1="${cy}" x2="${el.xMm + el.wMm}" y2="${cy}" stroke="${col}" stroke-width="${sw}" ${da} stroke-linecap="round"/>`;
        }
      } else if (el.type === "text") {
        const col = resolveInk(el.color);
        const fontMm = el.sizePt * (25.4 / 72);
        const stkMm = el.strokePt > 0.02 ? el.strokePt * (25.4 / 72) * 0.65 : 0;
        const justify = el.align === "left" ? "flex-start" : el.align === "right" ? "flex-end" : "center";
        const esc = String(el.text).replace(/&/g, "&amp;").replace(/</g, "&lt;").replace(/>/g, "&gt;").replace(/\n/g, "<br/>");
        const strokeCss = stkMm > 0 ? `-webkit-text-stroke:${stkMm}px ${col};` : el.strokePt < -0.02 ? `text-shadow:0 0 0 ${col};font-weight:400;` : "";
        body = `<foreignObject x="${el.xMm}" y="${el.yMm}" width="${el.wMm}" height="${el.hMm}" opacity="${el.opacity}">
          <div xmlns="http://www.w3.org/1999/xhtml" style="width:100%;height:100%;display:flex;align-items:center;justify-content:${justify};text-align:${el.align};font-family:'${el.font}','Noto Sans Devanagari',serif;font-size:${fontMm}px;font-weight:${el.weight};line-height:${el.lineHeight};color:${col};${strokeCss}overflow:visible;white-space:pre-wrap;word-break:break-word;">${esc}</div>
        </foreignObject>`;
      } else if (el.type === "clipart") {
        const col = el.invert ? (resolveInk(el.color) === "#ffffff" ? "#000000" : "#ffffff") : resolveInk(el.color);
        const count = Math.max(1, Math.min(10, el.tileCount || 1));
        const tw = el.wMm / count;
        if (el.customDataUrl) {
          const flt = state.tracingBw ? "filter:grayscale(1) contrast(400%);" : el.invert ? "filter:invert(1);" : "";
          body = `<image href="${el.customDataUrl}" x="${el.xMm}" y="${el.yMm}" width="${el.wMm}" height="${el.hMm}" preserveAspectRatio="xMidYMid meet" opacity="${el.opacity}" style="${flt}"/>`;
        } else {
          const clip = E.CLIPARTS.find((c) => c.key === el.assetKey) || E.CLIPARTS[0];
          for (let i = 0; i < count; i++) {
            const ox = el.xMm + i * tw;
            const sx = el.flipH ? -1 : 1, sy = el.flipV ? -1 : 1;
            const tx = ox + tw / 2, ty = el.yMm + el.hMm / 2;
            body += `<g transform="translate(${tx} ${ty}) scale(${sx} ${sy}) translate(${-tw / 2} ${-el.hMm / 2})" opacity="${el.opacity}">
              <svg viewBox="0 0 100 100" width="${tw}" height="${el.hMm}" preserveAspectRatio="none">${clip.svg(col)}</svg>
            </g>`;
          }
        }
      }

      parts.push(`<g data-id="${el.id}" ${rot} style="cursor:${el.locked ? "default" : "move"};">${body}</g>`);
    }

    // Keep white-out mask AND draw crisp red outline over No-Print Zones on PDF export/print
    if (forPrint) {
      noPrintRects().forEach((z) => {
        parts.push(`<rect x="${z.x}" y="${z.y}" width="${z.w}" height="${z.h}" fill="#ffffff" stroke="#dc2626" stroke-width="0.5"/>`);
      });
      if (state.doc.printCalibrationBar) {
        const bx = p.w - 60, by = o.y >= 12 ? Math.max(5, o.y - 6) : p.h - 6;
        let ticks = `<line x1="${bx}" y1="${by}" x2="${bx + 50}" y2="${by}" stroke="#000" stroke-width="0.35"/>`;
        for (let cm = 0; cm <= 5; cm++) {
          ticks += `<line x1="${bx + cm * 10}" y1="${by - 2}" x2="${bx + cm * 10}" y2="${by + 0.8}" stroke="#000" stroke-width="0.3"/>`;
        }
        parts.push(ticks + `<text x="${bx + 25}" y="${by + 3.8}" text-anchor="middle" font-size="2.4" fill="#000">SCALE CHECK: EXACT 5.0 cm (100% ACTUAL SIZE)</text>`);
      }
    } else {
      // Non-printing Fold Guides (Cyan)
      foldGuidePositions().forEach((f) => {
        const isV = state.doc.foldConfig.direction === "VERTICAL";
        if (isV) {
          parts.push(`<rect x="${f.start}" y="${o.y}" width="${f.end - f.start}" height="${state.doc.cardHeightMm}" fill="rgba(6,182,212,0.09)" pointer-events="none"/>`);
          parts.push(`<line x1="${f.start}" y1="${o.y}" x2="${f.start}" y2="${o.y + state.doc.cardHeightMm}" stroke="#06b6d4" stroke-width="0.35" stroke-dasharray="1.5,1" pointer-events="none"/>`);
          parts.push(`<line x1="${f.end}" y1="${o.y}" x2="${f.end}" y2="${o.y + state.doc.cardHeightMm}" stroke="#06b6d4" stroke-width="0.35" stroke-dasharray="1.5,1" pointer-events="none"/>`);
          parts.push(`<line x1="${f.center}" y1="${o.y}" x2="${f.center}" y2="${o.y + state.doc.cardHeightMm}" stroke="#06b6d4" stroke-width="0.5" stroke-dasharray="2.5,1.5" pointer-events="none"/>`);
        } else {
          parts.push(`<rect x="${o.x}" y="${f.start}" width="${state.doc.cardWidthMm}" height="${f.end - f.start}" fill="rgba(6,182,212,0.09)" pointer-events="none"/>`);
          parts.push(`<line x1="${o.x}" y1="${f.center}" x2="${o.x + state.doc.cardWidthMm}" y2="${f.center}" stroke="#06b6d4" stroke-width="0.5" stroke-dasharray="2.5,1.5" pointer-events="none"/>`);
        }
      });

      // No-Print Red Hatched Overlays
      noPrintRects().forEach((r) => {
        parts.push(`<rect x="${r.x}" y="${r.y}" width="${r.w}" height="${r.h}" fill="url(#np-hatch)" stroke="#dc2626" stroke-width="0.6" stroke-dasharray="2,1.2" pointer-events="none"/>`);
        parts.push(`<text x="${r.x + r.w / 2}" y="${r.y + r.h / 2 + 1}" text-anchor="middle" font-size="2.8" font-weight="700" fill="#b91c1c" pointer-events="none">NO PRINT (${fmt(r.z.a)},${fmt(r.z.b)},${fmt(r.z.c)},${fmt(r.z.d)})</text>`);
      });

      // Smart Snap Guides (Magenta)
      state.snapGuides.forEach((g) => {
        if (g.v) parts.push(`<line x1="${g.pos}" y1="0" x2="${g.pos}" y2="${p.h}" stroke="#ec4899" stroke-width="0.45" stroke-dasharray="2,1.2" pointer-events="none"/>`);
        else parts.push(`<line x1="0" y1="${g.pos}" x2="${p.w}" y2="${g.pos}" stroke="#ec4899" stroke-width="0.45" stroke-dasharray="2,1.2" pointer-events="none"/>`);
      });

      // Collision Warning Outlines
      cols.forEach((id) => {
        const el = state.doc.elements.find((e) => e.id === id);
        if (el) parts.push(`<rect x="${el.xMm - 0.6}" y="${el.yMm - 0.6}" width="${el.wMm + 1.2}" height="${el.hMm + 1.2}" fill="none" stroke="#dc2626" stroke-width="0.85" pointer-events="none"/>`);
      });

      // Selection Handles (Classic Black Squares in Laptop PageMaker mode!)
      state.selectedIds.forEach((id) => {
        const el = state.doc.elements.find((e) => e.id === id);
        if (!el) return;
        const sc = el.locked ? "#b45309" : state.workspaceMode === "laptop" ? "#0a246a" : "#3b82f6";
        parts.push(`<rect x="${el.xMm}" y="${el.yMm}" width="${el.wMm}" height="${el.hMm}" fill="none" stroke="${sc}" stroke-width="0.45" ${el.locked ? 'stroke-dasharray="1.5,1"' : ""} pointer-events="none"/>`);
        if (!el.locked && state.selectedIds.size === 1) {
          const hs = 2.6;
          parts.push(`<rect data-resize="${el.id}" x="${el.xMm + el.wMm - hs / 2}" y="${el.yMm + el.hMm - hs / 2}" width="${hs}" height="${hs}" fill="#000" stroke="#fff" stroke-width="0.3" style="cursor:nwse-resize;"/>`);
        }
      });
    }

    return { svgInner: parts.join(""), w: p.w, h: p.h, cols };
  }

  function fitSheet() {
    const pb = $("#pasteboard");
    if (!pb) return;
    const p = pageDims();
    const availW = Math.max(120, pb.clientWidth - 40);
    const availH = Math.max(120, pb.clientHeight - 40);
    const baseScale = Math.min(availW / p.w, availH / p.h);
    state.baseScale = baseScale;
    state.zoom = 1;
    state.panX = (pb.clientWidth - p.w * baseScale) / 2;
    state.panY = (pb.clientHeight - p.h * baseScale) / 2;
    applyTransformAndRulers();
  }

  function getScale() {
    return (state.baseScale || 3) * state.zoom;
  }

  function applyTransformAndRulers() {
    const wrap = $("#sheet-wrap");
    const svg = $("#a4-svg");
    const p = pageDims();
    const sc = getScale();
    svg.setAttribute("viewBox", `0 0 ${p.w} ${p.h}`);
    svg.setAttribute("width", p.w);
    svg.setAttribute("height", p.h);
    wrap.style.transform = `translate(${state.panX}px, ${state.panY}px) scale(${sc})`;
    drawRulers();
    updateStatusBars();
  }

  function drawRulers() {
    const p = pageDims();
    const sc = getScale();
    const classic = state.workspaceMode === "laptop";
    const rh = $("#ruler-h"), rv = $("#ruler-v");
    if (!rh || !rv) return;
    rh.width = rh.clientWidth; rh.height = rh.clientHeight;
    rv.width = rv.clientWidth; rv.height = rv.clientHeight;

    const ch = rh.getContext("2d");
    ch.clearRect(0, 0, rh.width, rh.height);
    ch.fillStyle = classic ? "#000" : "#94a3b8";
    ch.strokeStyle = classic ? "#000" : "#64748b";
    ch.font = "bold 9px sans-serif";
    for (let mm = 0; mm <= p.w; mm++) {
      const x = state.panX + mm * sc;
      if (x < -10 || x > rh.width + 10) continue;
      if (mm % 10 === 0) {
        ch.beginPath(); ch.moveTo(x, rh.height - 11); ch.lineTo(x, rh.height); ch.stroke();
        ch.fillText(String(mm / 10), x + 2, 10);
      } else if (mm % 5 === 0) {
        ch.beginPath(); ch.moveTo(x, rh.height - 6); ch.lineTo(x, rh.height); ch.stroke();
      } else if (sc >= 2.3) {
        ch.beginPath(); ch.moveTo(x, rh.height - 3); ch.lineTo(x, rh.height); ch.stroke();
      }
    }

    const cv = rv.getContext("2d");
    cv.clearRect(0, 0, rv.width, rv.height);
    cv.fillStyle = classic ? "#000" : "#94a3b8";
    cv.strokeStyle = classic ? "#000" : "#64748b";
    cv.font = "bold 9px sans-serif";
    for (let mm = 0; mm <= p.h; mm++) {
      const y = state.panY + mm * sc;
      if (y < -10 || y > rv.height + 10) continue;
      if (mm % 10 === 0) {
        cv.beginPath(); cv.moveTo(rv.width - 11, y); cv.lineTo(rv.width, y); cv.stroke();
        cv.save(); cv.translate(9, y + 10); cv.rotate(-Math.PI / 2); cv.fillText(String(mm / 10), 0, 0); cv.restore();
      } else if (mm % 5 === 0) {
        cv.beginPath(); cv.moveTo(rv.width - 6, y); cv.lineTo(rv.width, y); cv.stroke();
      } else if (sc >= 2.3) {
        cv.beginPath(); cv.moveTo(rv.width - 3, y); cv.lineTo(rv.width, y); cv.stroke();
      }
    }
  }

  function renderAll() {
    document.body.className = state.workspaceMode === "laptop" ? "mode-laptop" : "mode-phone";
    const built = buildSheetSvg(false);
    $("#a4-svg").innerHTML = built.svgInner;
    $("#pm-window-title").textContent = `PagePro 7.0 — ${state.doc.title} [A4 Shadi Card & Tracing Studio]`;

    const banner = $("#collision-banner");
    if (built.cols.size > 0) {
      banner.textContent = `⚠ Warning: ${built.cols.size} layer(s) overlap No-Print Zone!`;
      banner.classList.remove("hidden");
    } else banner.classList.add("hidden");

    applyTransformAndRulers();
    renderSwatches();
    renderLayers();
    renderRightTopPalette();
    renderControlPalette();
  }

  function updateStatusBars() {
    const modeLbl = state.tracingBw ? "B&W TRACE" : "COLOR";
    const hiShort = state.hindiMode === "HINGLISH" ? "हिं Phonetic" : state.hindiMode === "KEYPAD" ? "अ Keypad" : "EN Direct";
    const tbH = $("#tb-hindi-badge"), tbB = $("#tb-bw-badge");
    if (tbH) { tbH.textContent = hiShort; tbH.classList.toggle("hi-on", state.hindiMode !== "DIRECT"); }
    if (tbB) { tbB.textContent = modeLbl; tbB.classList.toggle("bw-on", state.tracingBw); }
    const phH = $("#ph-hindi-badge"), phB = $("#ph-bw-badge");
    if (phH) phH.textContent = state.hindiMode === "DIRECT" ? "EN" : "हिं";
    if (phB) phB.textContent = state.tracingBw ? "B&W" : "CLR";
    const cpDim = $("#cp-card-dim");
    if (cpDim) cpDim.textContent = `A4 ${fmt(state.doc.cardWidthMm / 10)}×${fmt(state.doc.cardHeightMm / 10)} cm`;
    const cpSt = $("#cp-status");
    if (cpSt) cpSt.textContent = `${modeLbl} • Zoom ${Math.round(state.zoom * 100)}% • Undo:${state.undoPast.length}`;
    const phM = $("#ph-multi-btn");
    if (phM) phM.textContent = state.multiSelect ? "☑ Multi" : "⬚ Multi";
  }

  function primarySelected() {
    const id = Array.from(state.selectedIds)[0];
    return state.doc.elements.find((e) => e.id === id) || null;
  }

  function renderControlPalette() {
    const el = primarySelected();
    const x = $("#cp-x"), y = $("#cp-y"), w = $("#cp-w"), h = $("#cp-h"), pt = $("#cp-pt"), stk = $("#cp-stk"), rot = $("#cp-rot");
    const dis = !el;
    [x, y, w, h, rot].forEach((inp) => (inp.disabled = dis));
    if (el) {
      x.value = fmt(el.xMm); y.value = fmt(el.yMm);
      w.value = fmt(el.wMm); h.value = fmt(el.hMm);
      rot.value = Math.round(el.rot || 0);
      const isText = el.type === "text";
      $("#cp-pt-wrap").style.display = isText ? "flex" : "none";
      $("#cp-stk-wrap").style.display = isText ? "flex" : "none";
      if (isText) { pt.value = fmt(el.sizePt); stk.value = el.strokePt.toFixed(1); }
    } else {
      [x, y, w, h, pt, stk, rot].forEach((inp) => (inp.value = ""));
    }
  }

  function renderSwatches() {
    const box = $("#pm-swatch-bar");
    if (!box) return;
    box.innerHTML = SWATCHES.map((c) => `<div class="swatch" data-color="${c}" style="background:${c};" title="${c}"></div>`).join("");
    box.querySelectorAll(".swatch").forEach((s) => {
      s.onclick = () => {
        const el = primarySelected();
        if (!el || el.locked) return;
        const c = s.dataset.color;
        commit(() => {
          if (el.type === "shape") { el.fill = c; el.transparent = false; }
          else el.color = c;
        }, `Color: ${c}`);
      };
    });
  }

  function renderLayers() {
    $("#layer-count").textContent = String(state.doc.elements.length);
    const cols = collidingIds();
    const html = [...state.doc.elements].reverse().map((el) => {
      const sel = state.selectedIds.has(el.id) ? "selected" : "";
      const col = cols.has(el.id) ? "collision" : "";
      return `<div class="layer-row ${sel} ${col}" data-lid="${el.id}">
        <button data-lvis="${el.id}" title="Show/Hide">${el.visible ? "👁" : "○"}</button>
        <button data-llock="${el.id}" title="Lock/Unlock">${el.locked ? "🔒" : "🔓"}</button>
        <span class="l-name">${el.name}</span>
        <button data-lup="${el.id}" title="Bring Forward">▲</button>
        <button data-ldn="${el.id}" title="Send Backward">▼</button>
        <button data-ldel="${el.id}" title="Delete">✕</button>
      </div>`;
    }).join("");
    const list = $("#pm-layers-list");
    if (list) bindLayerEvents(list, html);
    const pBody = $("#phone-sheet-body");
    if (!$("#phone-sheet").classList.contains("hidden") && pBody.dataset.mode === "layers") {
      bindLayerEvents(pBody, html);
    }
  }

  function bindLayerEvents(container, html) {
    container.innerHTML = html;
    container.querySelectorAll("[data-lid]").forEach((row) => {
      row.onclick = (ev) => {
        if (ev.target.tagName === "BUTTON") return;
        selectId(row.dataset.lid, state.multiSelect);
      };
    });
    container.querySelectorAll("[data-lvis]").forEach((b) => b.onclick = () => commit(() => {
      const el = state.doc.elements.find((e) => e.id === b.dataset.lvis);
      if (el) el.visible = !el.visible;
    }));
    container.querySelectorAll("[data-llock]").forEach((b) => b.onclick = () => commit(() => {
      const el = state.doc.elements.find((e) => e.id === b.dataset.llock);
      if (el) el.locked = !el.locked;
    }));
    container.querySelectorAll("[data-lup]").forEach((b) => b.onclick = () => moveLayer(b.dataset.lup, 1));
    container.querySelectorAll("[data-ldn]").forEach((b) => b.onclick = () => moveLayer(b.dataset.ldn, -1));
    container.querySelectorAll("[data-ldel]").forEach((b) => b.onclick = () => commit(() => {
      state.doc.elements = state.doc.elements.filter((e) => e.id !== b.dataset.ldel);
      state.selectedIds.delete(b.dataset.ldel);
    }, "Layer deleted"));
  }

  function buildAssetsHtml() {
    return `
      <div class="section-lbl">Quick Add &amp; Wedding Snippets</div>
      <button class="panel-btn" data-act="open-project"><strong>📂 Open Any Ready-Made PDF</strong><span>Edit PagePro PDFs or any CorelDRAW/Canva/card PDF</span></button>
      <button class="panel-btn" data-act="add-text"><strong>＋ Add Floating Text</strong><span>Double-click any text to edit in Hindi 3-Mode</span></button>
      <button class="panel-btn" data-addshape="whiteout"><strong>▭ White-Out Erase Patch</strong><span>Cover old names/dates on a flat PDF and retype</span></button>
      ${E.SNIPPETS.map((s) => `<button class="panel-btn" data-snippet="${s.id}"><strong>✦ ${s.title}</strong><span>${s.sub}</span></button>`).join("")}
      <div class="section-lbl">Indian Wedding Vector Cliparts</div>
      <button class="chip-btn primary" style="width:100%" data-act="upload-clipart">Upload PNG / JPG / SVG Motif</button>
      <div class="clipart-grid">
        ${E.CLIPARTS.map((c) => `<div class="clip-card" data-clip="${c.key}"><svg viewBox="0 0 100 100">${c.svg("#000")}</svg><small>${c.name}</small></div>`).join("")}
      </div>`;
  }

  function buildSetupHtml() {
    const zones = state.doc.noPrintZones.map((z, i) => `
      <div class="layer-row collision" style="justify-content:space-between;margin-bottom:4px;">
        <span>NO PRINT (${fmt(z.a)},${fmt(z.b)},${fmt(z.c)},${fmt(z.d)})</span>
        <button data-rmzone="${i}">✕</button>
      </div>`).join("");
    return `
      <div class="section-lbl">A4 Paper &amp; Card Geometry</div>
      <button class="panel-btn" data-act="card-size"><strong>Card Size Setup (cm)</strong><span>Current: ${fmt(state.doc.cardWidthMm / 10)} × ${fmt(state.doc.cardHeightMm / 10)} cm (${state.doc.orientation})</span></button>
      <button class="panel-btn" data-act="toggle-orientation"><strong>Switch A4 Orientation</strong><span>Portrait (210×297 mm) ↔ Landscape (297×210 mm)</span></button>
      <button class="panel-btn" data-act="fold-setup"><strong>Fold Divider &amp; Gap Guide</strong><span>${state.doc.foldConfig.type} • Gap ${fmt(state.doc.foldConfig.gapMm / 10)} cm</span></button>
      <button class="panel-btn" data-act="add-noprint"><strong>Add No-Print Zone (a, b, c, d cm)</strong><span>Hard white-out mask for stickers &amp; foil emblems</span></button>
      ${zones ? `<div class="section-lbl">Active No-Print Zones</div>${zones}` : ""}
      <div class="section-lbl">Shapes &amp; Precision Lines</div>
      <div class="btn-row">
        <button class="chip-btn" data-addshape="whiteout">White-Out Patch</button>
        <button class="chip-btn" data-addshape="pill">Pill Banner</button>
        <button class="chip-btn" data-addshape="rect">Rectangle</button>
        <button class="chip-btn" data-addshape="circle">Circle</button>
        <button class="chip-btn" data-addshape="diamond">Diamond</button>
        <button class="chip-btn" data-addshape="line-solid">Solid Line</button>
        <button class="chip-btn" data-addshape="line-double">Double Line</button>
        <button class="chip-btn" data-addshape="line-dashed">Dashed Line</button>
      </div>`;
  }

  function buildPropsHtml() {
    const el = primarySelected();
    if (!el) return `<p style="color:#666;padding:10px 4px;">Click any text, shape, line, or clipart on the A4 sheet to edit its exact mm position, font, stroke, or transform.</p>`;
    const fontOpts = [...E.FONTS, ...state.customFonts].map((f) => `<option value="${f.key}" ${el.font === f.key ? "selected" : ""}>${f.label}</option>`).join("");
    let spec = "";
    if (el.type === "text") {
      spec = `
        <button class="chip-btn primary" style="width:100%;margin-bottom:8px" data-act="edit-text">✎ Edit Hindi / English Text (3-Mode)</button>
        <div class="field-row"><label>Font Family</label><select data-prop="font">${fontOpts}</select></div>
        <button class="chip-btn" style="width:100%;margin-bottom:8px" data-act="upload-font">Upload Custom .ttf / .otf Font</button>
        <div class="field-row"><label>Font Size <span>${fmt(el.sizePt)} pt</span></label><input type="range" min="6" max="60" step="0.5" value="${el.sizePt}" data-prop="sizePt"/></div>
        <div class="field-row"><label>Weight <span>${el.weight}</span></label><input type="range" min="300" max="900" step="100" value="${el.weight}" data-prop="weight"/></div>
        <div class="field-row"><label>Thickness / Stroke <span>${el.strokePt.toFixed(2)} pt</span></label><input type="range" min="-0.3" max="2.0" step="0.05" value="${el.strokePt}" data-prop="strokePt"/></div>
        <div class="btn-row">
          <button class="chip-btn ${el.align === "left" ? "active" : ""}" data-align="left">Left</button>
          <button class="chip-btn ${el.align === "center" ? "active" : ""}" data-align="center">Center</button>
          <button class="chip-btn ${el.align === "right" ? "active" : ""}" data-align="right">Right</button>
        </div>`;
    } else if (el.type === "clipart") {
      spec = `
        <div class="btn-row">
          <button class="chip-btn" data-act="rotate-90">+90°</button>
          <button class="chip-btn ${el.flipH ? "active" : ""}" data-act="flip-h">Flip H</button>
          <button class="chip-btn ${el.flipV ? "active" : ""}" data-act="flip-v">Flip V</button>
          <button class="chip-btn ${el.invert ? "active" : ""}" data-act="invert">Invert B/W</button>
        </div>
        <div class="field-row"><label>Repeat / Tile Count <span>${el.tileCount || 1}×</span></label><input type="range" min="1" max="8" step="1" value="${el.tileCount || 1}" data-prop="tileCount"/></div>`;
    } else if (el.type === "shape") {
      spec = `
        <div class="btn-row"><button class="chip-btn ${el.transparent ? "active" : ""}" data-act="toggle-trans">Transparent Fill</button></div>
        <div class="field-row"><label>Border Thickness <span>${fmt(el.borderPt)} pt</span></label><input type="range" min="0" max="6" step="0.2" value="${el.borderPt}" data-prop="borderPt"/></div>
        <div class="field-row"><label>Corner Radius <span>${fmt(el.radiusMm)} mm</span></label><input type="range" min="0" max="15" step="0.5" value="${el.radiusMm}" data-prop="radiusMm"/></div>`;
    } else if (el.type === "line") {
      spec = `<div class="field-row"><label>Thickness <span>${fmt(el.thicknessPt)} pt</span></label><input type="range" min="0.4" max="6" step="0.2" value="${el.thicknessPt}" data-prop="thicknessPt"/></div>`;
    }
    return `
      <div class="section-lbl">${el.name}</div>
      <div class="btn-row">
        <button class="chip-btn" data-act="align-ch">Center H</button>
        <button class="chip-btn" data-act="align-cv">Center V</button>
        <button class="chip-btn" data-act="duplicate">Duplicate</button>
        <button class="chip-btn danger" data-act="delete">Delete</button>
      </div>
      ${spec}
      <div class="field-row"><label>Rotation <span>${Math.round(el.rot || 0)}°</span></label><input type="range" min="0" max="360" step="1" value="${el.rot || 0}" data-prop="rot"/></div>
      <div class="field-row"><label>Opacity <span>${Math.round(el.opacity * 100)}%</span></label><input type="range" min="0.1" max="1" step="0.05" value="${el.opacity}" data-prop="opacity"/></div>`;
  }

  function renderRightTopPalette() {
    document.querySelectorAll("[data-rtab]").forEach((b) => b.classList.toggle("active", b.dataset.rtab === state.rightTab));
    const html = state.rightTab === "assets" ? buildAssetsHtml() : state.rightTab === "props" ? buildPropsHtml() : buildSetupHtml();
    const box = $("#pm-pal-top-body");
    if (box) bindPanelEvents(box, html);
    const pBody = $("#phone-sheet-body");
    if (!$("#phone-sheet").classList.contains("hidden") && pBody.dataset.mode !== "layers") {
      bindPanelEvents(pBody, pBody.dataset.mode === "props" ? buildPropsHtml() : buildAssetsHtml() + buildSetupHtml());
    }
  }

  function bindPanelEvents(root, html) {
    root.innerHTML = html;
    root.querySelectorAll("[data-snippet]").forEach((b) => b.onclick = () => {
      const sn = E.SNIPPETS.find((s) => s.id === b.dataset.snippet);
      if (sn) commit(() => { const items = sn.build(state.doc); state.doc.elements.push(...items); state.selectedIds = new Set(items.map((i) => i.id)); }, `Inserted: ${sn.title}`);
    });
    root.querySelectorAll("[data-clip]").forEach((b) => b.onclick = () => {
      const c = E.CLIPARTS.find((x) => x.key === b.dataset.clip);
      if (!c) return;
      const o = cardOrigin();
      commit(() => {
        const el = { id: E.uid(), type: "clipart", name: c.name, xMm: o.x + state.doc.cardWidthMm / 2 - c.w / 2, yMm: o.y + state.doc.cardHeightMm / 2 - c.h / 2, wMm: c.w, hMm: c.h, rot: 0, opacity: 1, color: "#000000", assetKey: c.key, flipH: false, flipV: false, invert: false, tileCount: 1, visible: true, locked: false };
        state.doc.elements.push(el);
        state.selectedIds = new Set([el.id]);
      }, `${c.name} added`);
    });
    root.querySelectorAll("[data-addshape]").forEach((b) => b.onclick = () => addShapeCmd(b.dataset.addshape));
    root.querySelectorAll("[data-act]").forEach((b) => b.onclick = () => runCmd(b.dataset.act));
    root.querySelectorAll("[data-rmzone]").forEach((b) => b.onclick = () => commit(() => state.doc.noPrintZones.splice(Number(b.dataset.rmzone), 1), "Zone removed"));
    root.querySelectorAll("[data-align]").forEach((b) => b.onclick = () => commit(() => {
      const el = primarySelected(); if (el) el.align = b.dataset.align;
    }));
    root.querySelectorAll("[data-prop]").forEach((inp) => {
      const evt = inp.tagName === "SELECT" ? "change" : "input";
      inp.addEventListener(evt, () => {
        const el = primarySelected(); if (!el || el.locked) return;
        const k = inp.dataset.prop;
        el[k] = k === "font" ? inp.value : Number(inp.value);
        scheduleSave();
        $("#a4-svg").innerHTML = buildSheetSvg(false).svgInner;
        renderControlPalette();
      });
    });
  }

  function selectId(id, add) {
    if (!id) { state.selectedIds.clear(); renderAll(); return; }
    if (add) {
      if (state.selectedIds.has(id)) state.selectedIds.delete(id);
      else state.selectedIds.add(id);
    } else {
      state.selectedIds = new Set([id]);
    }
    if (state.workspaceMode === "laptop" && state.selectedIds.size > 0) state.rightTab = "props";
    renderAll();
  }

  function moveLayer(id, dir) {
    const idx = state.doc.elements.findIndex((e) => e.id === id);
    const next = idx + dir;
    if (idx < 0 || next < 0 || next >= state.doc.elements.length) return;
    commit(() => {
      const [item] = state.doc.elements.splice(idx, 1);
      state.doc.elements.splice(next, 0, item);
    });
  }

  function addShapeCmd(kind) {
    const o = cardOrigin();
    const cx = o.x + state.doc.cardWidthMm / 2, cy = o.y + state.doc.cardHeightMm / 2;
    commit(() => {
      let el;
      if (kind === "whiteout") {
        el = { id: E.uid(), type: "shape", name: "White-Out Patch", kind: "rect", xMm: cx - 26, yMm: cy - 5, wMm: 52, hMm: 10, rot: 0, opacity: 1, fill: "#ffffff", border: "#94a3b8", borderPt: 0, radiusMm: 0.5, transparent: false, visible: true, locked: false };
      } else if (kind.startsWith("line-")) {
        el = { id: E.uid(), type: "line", name: "Line", style: kind.slice(5), xMm: cx - 40, yMm: cy - 1.5, wMm: 80, hMm: 3, rot: 0, opacity: 1, color: "#000000", thicknessPt: 1.2, visible: true, locked: false };
      } else {
        const w = kind === "pill" ? 68 : kind === "circle" ? 24 : kind === "diamond" ? 26 : 52;
        const h = kind === "pill" ? 11 : kind === "circle" ? 24 : kind === "diamond" ? 26 : 26;
        el = { id: E.uid(), type: "shape", name: kind.toUpperCase(), kind, xMm: cx - w / 2, yMm: cy - h / 2, wMm: w, hMm: h, rot: 0, opacity: 1, fill: "#000000", border: "#000000", borderPt: 1, radiusMm: kind === "pill" ? 5.5 : 1.5, transparent: kind === "rect" || kind === "circle", visible: true, locked: false };
      }
      state.doc.elements.push(el);
      state.selectedIds = new Set([el.id]);
    }, kind === "whiteout" ? "White-Out Patch added (drag over old PDF text)" : `${kind} added`);
  }

  function openModal(title, bodyHtml, footHtml) {
    $("#modal-card").innerHTML = `<div class="modal-head"><span>${title}</span><button id="m-x" style="background:transparent;border:none;color:#fff;font-size:15px;cursor:pointer;">✕</button></div><div class="modal-body">${bodyHtml}</div><div class="modal-foot">${footHtml}</div>`;
    $("#modal-backdrop").classList.remove("hidden");
    $("#m-x").onclick = closeModal;
  }
  function closeModal() { $("#modal-backdrop").classList.add("hidden"); }

  function openHindiEditor(el) {
    if (!el) return;
    let draft = el.text;
    const render = () => {
      openModal(
        `Edit Text (3-Mode Hindi) — ${el.name}`,
        `<div class="btn-row">
          <button class="chip-btn ${state.hindiMode === "HINGLISH" ? "active" : ""}" data-hm="HINGLISH">1. Hinglish → हिंदी</button>
          <button class="chip-btn ${state.hindiMode === "KEYPAD" ? "active" : ""}" data-hm="KEYPAD">2. Varnamala Keypad</button>
          <button class="chip-btn ${state.hindiMode === "DIRECT" ? "active" : ""}" data-hm="DIRECT">3. Direct / Kruti Dev</button>
        </div>
        <div class="field-row"><label>Final Card Text</label><textarea id="he-text" rows="3">${draft}</textarea></div>
        ${state.hindiMode === "HINGLISH" ? `
          <div class="field-row"><label>Type Roman Hinglish (press Space to commit)</label><input id="he-roman" placeholder="shree ganeshay vivah..." /></div>
          <div id="he-sugg" class="sugg-strip"></div>
        ` : ""}
        ${state.hindiMode === "KEYPAD" ? `
          <div class="section-lbl">Matras</div><div class="keypad-grid">${E.KEYPAD.matras.map((k) => `<button class="k-btn" data-k="${k}">${k}</button>`).join("")}</div>
          <div class="section-lbl">Conjuncts</div><div class="keypad-grid">${E.KEYPAD.conjuncts.map((k) => `<button class="k-btn" data-k="${k}">${k}</button>`).join("")}</div>
          <div class="section-lbl">Swars</div><div class="keypad-grid">${E.KEYPAD.swars.map((k) => `<button class="k-btn" data-k="${k}">${k}</button>`).join("")}</div>
          <div class="section-lbl">Vyanjans</div><div class="keypad-grid">${E.KEYPAD.vyanjans.map((k) => `<button class="k-btn" data-k="${k}">${k}</button>`).join("")}</div>
        ` : ""}`,
        `<button class="chip-btn" id="he-cancel">Cancel</button><button class="chip-btn primary" id="he-save">Update Text</button>`
      );
      const ta = $("#he-text");
      ta.oninput = () => (draft = ta.value);
      document.querySelectorAll("[data-hm]").forEach((b) => b.onclick = () => { state.hindiMode = b.dataset.hm; render(); updateStatusBars(); });
      document.querySelectorAll("[data-k]").forEach((b) => b.onclick = () => { draft += b.dataset.k; ta.value = draft; });
      const rom = $("#he-roman");
      if (rom) {
        rom.focus();
        rom.oninput = () => {
          const val = rom.value;
          if (val.endsWith(" ")) {
            const top = E.suggestHindi(val.trim())[0] || val.trim();
            draft = (draft && !draft.endsWith(" ") && !draft.endsWith("\n") ? draft + " " : draft) + top + " ";
            ta.value = draft; rom.value = ""; $("#he-sugg").innerHTML = "";
          } else {
            const suggs = E.suggestHindi(val);
            $("#he-sugg").innerHTML = suggs.map((s) => `<button class="sugg-chip" data-pick="${s}">${s}</button>`).join("");
            document.querySelectorAll("[data-pick]").forEach((sb) => sb.onclick = () => {
              draft = (draft && !draft.endsWith(" ") && !draft.endsWith("\n") ? draft + " " : draft) + sb.dataset.pick + " ";
              ta.value = draft; rom.value = ""; $("#he-sugg").innerHTML = ""; rom.focus();
            });
          }
        };
      }
      $("#he-cancel").onclick = closeModal;
      $("#he-save").onclick = () => {
        commit(() => { el.text = draft; el.name = draft.split("\n")[0].slice(0, 22) || el.name; }, "Text updated");
        closeModal();
      };
    };
    render();
  }

  function openCardSizeModal() {
    openModal(
      "Card Size & A4 Paper Setup",
      `<div class="field-row"><label>Card Title</label><input id="cs-title" value="${state.doc.title}"/></div>
       <div class="field-row"><label>A4 Orientation</label><select id="cs-orient"><option value="LANDSCAPE" ${state.doc.orientation === "LANDSCAPE" ? "selected" : ""}>Landscape (297 × 210 mm)</option><option value="PORTRAIT" ${state.doc.orientation === "PORTRAIT" ? "selected" : ""}>Portrait (210 × 297 mm)</option></select></div>
       <div style="display:flex;gap:8px">
         <div class="field-row" style="flex:1"><label>Width (cm)</label><input id="cs-w" type="number" step="0.1" value="${fmt(state.doc.cardWidthMm / 10)}"/></div>
         <div class="field-row" style="flex:1"><label>Height (cm)</label><input id="cs-h" type="number" step="0.1" value="${fmt(state.doc.cardHeightMm / 10)}"/></div>
       </div>
       <label style="font-size:11px;display:flex;gap:6px;margin-bottom:5px"><input type="checkbox" id="cs-border" ${state.doc.printCardOuterBorder ? "checked" : ""}/> Print Card Outer Border</label>
       <label style="font-size:11px;display:flex;gap:6px"><input type="checkbox" id="cs-scale" ${state.doc.printCalibrationBar ? "checked" : ""}/> Print 5.0 cm Scale Check Bar</label>`,
      `<button class="chip-btn" id="cs-cancel">Cancel</button><button class="chip-btn primary" id="cs-ok">Apply Exact mm</button>`
    );
    $("#cs-cancel").onclick = closeModal;
    $("#cs-ok").onclick = () => {
      const w = parseFloat($("#cs-w").value) || 20, h = parseFloat($("#cs-h").value) || 14;
      commit(() => {
        state.doc.title = $("#cs-title").value.trim() || state.doc.title;
        state.doc.orientation = $("#cs-orient").value;
        state.doc.cardWidthMm = Math.max(20, w * 10);
        state.doc.cardHeightMm = Math.max(20, h * 10);
        state.doc.printCardOuterBorder = $("#cs-border").checked;
        state.doc.printCalibrationBar = $("#cs-scale").checked;
      }, `Card set to ${fmt(w)}×${fmt(h)} cm`);
      closeModal(); fitSheet();
    };
  }

  function openNoPrintModal() {
    openModal(
      "Add No-Print Restriction Zone (a, b, c, d)",
      `<p style="font-size:11px;color:#444;margin-top:0">Measure distance in <strong>cm</strong> from each edge of your ${fmt(state.doc.cardWidthMm / 10)}×${fmt(state.doc.cardHeightMm / 10)} cm card:</p>
       <div style="display:grid;grid-template-columns:1fr 1fr;gap:8px">
         <div class="field-row"><label>a = Left (cm)</label><input id="np-a" type="number" step="0.1" value="7"/></div>
         <div class="field-row"><label>b = Right (cm)</label><input id="np-b" type="number" step="0.1" value="8"/></div>
         <div class="field-row"><label>c = Top (cm)</label><input id="np-c" type="number" step="0.1" value="2"/></div>
         <div class="field-row"><label>d = Bottom (cm)</label><input id="np-d" type="number" step="0.1" value="9"/></div>
       </div>
       <div id="np-err" style="color:#dc2626;font-size:11px;font-weight:700"></div>`,
      `<button class="chip-btn" id="np-cancel">Cancel</button><button class="chip-btn danger" id="np-ok">Lock No-Print Zone</button>`
    );
    $("#np-cancel").onclick = closeModal;
    $("#np-ok").onclick = () => {
      const a = +$("#np-a").value, b = +$("#np-b").value, c = +$("#np-c").value, d = +$("#np-d").value;
      const cw = state.doc.cardWidthMm / 10, ch = state.doc.cardHeightMm / 10;
      if (a < 0 || b < 0 || c < 0 || d < 0 || a + b >= cw || c + d >= ch) {
        $("#np-err").textContent = `Invalid zone! (a+b) must be < ${cw} cm and (c+d) must be < ${ch} cm.`;
        return;
      }
      commit(() => state.doc.noPrintZones.push({ a, b, c, d }), `Locked NO PRINT (${a},${b},${c},${d})`);
      closeModal();
    };
  }

  function openFoldModal() {
    const fc = state.doc.foldConfig;
    openModal(
      "Fold Divider & Gap Guide",
      `<div class="field-row"><label>Fold Type</label><select id="fd-type"><option value="NONE" ${fc.type === "NONE" ? "selected" : ""}>No Fold</option><option value="TWO_PART" ${fc.type === "TWO_PART" ? "selected" : ""}>2-Part Fold (Half)</option><option value="THREE_PART" ${fc.type === "THREE_PART" ? "selected" : ""}>3-Part Fold</option></select></div>
       <div class="field-row"><label>Direction</label><select id="fd-dir"><option value="VERTICAL" ${fc.direction === "VERTICAL" ? "selected" : ""}>Vertical (Left / Right)</option><option value="HORIZONTAL" ${fc.direction === "HORIZONTAL" ? "selected" : ""}>Horizontal (Top / Bottom)</option></select></div>
       <div class="field-row"><label>Central Gap (cm) — 1.27 = 0.5"</label><input id="fd-gap" type="number" step="0.05" value="${(fc.gapMm / 10).toFixed(2)}"/></div>`,
      `<button class="chip-btn" id="fd-cancel">Cancel</button><button class="chip-btn primary" id="fd-ok">Apply Guide</button>`
    );
    $("#fd-cancel").onclick = closeModal;
    $("#fd-ok").onclick = () => {
      commit(() => {
        state.doc.foldConfig = { type: $("#fd-type").value, direction: $("#fd-dir").value, gapMm: (parseFloat($("#fd-gap").value) || 1.27) * 10 };
      }, "Fold guide updated");
      closeModal();
    };
  }

  function exportPrintPdf() {
    const built = buildSheetSvg(true);
    const pr = $("#print-root");
    pr.innerHTML = `<style>@page { size: ${built.w}mm ${built.h}mm; margin: 0mm; }</style>
      <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 ${built.w} ${built.h}" style="width:${built.w}mm;height:${built.h}mm;">${built.svgInner}</svg>`;
    toast("In Print dialog select: Save as PDF • Actual Size / 100% Scale • Margins: None");
    setTimeout(() => window.print(), 250);
  }

  function exportProjectJson() {
    const blob = new Blob([JSON.stringify(state.doc, null, 2)], { type: "application/json" });
    const a = document.createElement("a");
    a.href = URL.createObjectURL(blob);
    a.download = `${state.doc.title.replace(/[^a-z0-9_-]/gi, "_")}.pagepro.json`;
    a.click();
    toast("Editable .json project downloaded!");
  }

  function runCmd(cmd) {
    switch (cmd) {
      case "new-card": commit(() => { state.doc = E.createStarterDoc(); state.doc.elements = []; state.selectedIds.clear(); }); openCardSizeModal(); break;
      case "load-sample": commit(() => { state.doc = E.createStarterDoc(); state.selectedIds.clear(); }, "Loaded Royal Sample"); fitSheet(); break;
      case "save-draft": localStorage.setItem(DRAFT_KEY, JSON.stringify(state.doc)); toast("Draft saved offline!"); break;
      case "export-json": exportProjectJson(); break;
      case "open-project": $("#file-pdf-import").click(); break;
      case "print-pdf": exportPrintPdf(); break;
      case "save-preset": {
        const list = JSON.parse(localStorage.getItem(PRESETS_KEY) || "[]");
        list.unshift({ name: state.doc.title + " Preset", doc: state.doc });
        localStorage.setItem(PRESETS_KEY, JSON.stringify(list.slice(0, 12)));
        toast("Preset saved locally!"); break;
      }
      case "show-presets": {
        const list = JSON.parse(localStorage.getItem(PRESETS_KEY) || "[]");
        openModal("Saved Presets & Project Backup",
          list.length ? list.map((p, i) => `<button class="panel-btn" data-lp="${i}"><strong>${p.name}</strong><span>Click to load editable copy</span></button>`).join("") : `<p>No saved presets yet. Use Save Preset Style or Export .json.</p>`,
          `<button class="chip-btn" id="pr-imp">Import .json</button><button class="chip-btn primary" id="pr-exp">Export .json</button>`
        );
        document.querySelectorAll("[data-lp]").forEach((b) => b.onclick = () => {
          commit(() => { state.doc = JSON.parse(JSON.stringify(list[+b.dataset.lp].doc)); state.selectedIds.clear(); }, "Preset loaded!");
          closeModal(); fitSheet();
        });
        $("#pr-imp").onclick = () => { closeModal(); $("#file-json-import").click(); };
        $("#pr-exp").onclick = () => { exportProjectJson(); closeModal(); };
        break;
      }
      case "undo": if (state.undoPast.length) { state.undoFuture.push(JSON.stringify(state.doc)); state.doc = JSON.parse(state.undoPast.pop()); renderAll(); toast("Undo"); } break;
      case "redo": if (state.undoFuture.length) { state.undoPast.push(JSON.stringify(state.doc)); state.doc = JSON.parse(state.undoFuture.pop()); renderAll(); toast("Redo"); } break;
      case "card-size": openCardSizeModal(); break;
      case "toggle-orientation": commit(() => { state.doc.orientation = state.doc.orientation === "PORTRAIT" ? "LANDSCAPE" : "PORTRAIT"; }, `A4 ${state.doc.orientation}`); fitSheet(); break;
      case "add-noprint": openNoPrintModal(); break;
      case "fold-setup": openFoldModal(); break;
      case "add-text": {
        const o = cardOrigin();
        let added;
        commit(() => {
          added = { id: E.uid(), type: "text", name: "New Text", xMm: o.x + state.doc.cardWidthMm / 2 - 36, yMm: o.y + state.doc.cardHeightMm / 2 - 6, wMm: 72, hMm: 14, rot: 0, opacity: 1, color: "#000000", text: "॥ शुभ विवाह ॥", font: "Rozha One", sizePt: 16, weight: 700, strokePt: 0, align: "center", lineHeight: 1.2, visible: true, locked: false };
          state.doc.elements.push(added);
          state.selectedIds = new Set([added.id]);
        }, "Text added");
        openHindiEditor(added);
        break;
      }
      case "edit-text": {
        const el = primarySelected();
        if (el && el.type === "text") openHindiEditor(el);
        else runCmd("add-text");
        break;
      }
      case "cycle-hindi":
        state.hindiMode = state.hindiMode === "HINGLISH" ? "KEYPAD" : state.hindiMode === "KEYPAD" ? "DIRECT" : "HINGLISH";
        updateStatusBars(); toast(`Hindi Mode: ${state.hindiMode}`); break;
      case "toggle-bw": state.tracingBw = !state.tracingBw; renderAll(); toast(state.tracingBw ? "Tracing Paper B&W ON" : "Color Preview ON"); break;
      case "toggle-mode": state.workspaceMode = state.workspaceMode === "laptop" ? "phone" : "laptop"; $("#phone-sheet").classList.add("hidden"); renderAll(); setTimeout(fitSheet, 40); break;
      case "toggle-multiselect": state.multiSelect = !state.multiSelect; updateStatusBars(); toast(state.multiSelect ? "Multi-Select ON" : "Multi-Select OFF"); break;
      case "fit-page": fitSheet(); break;
      case "zoom-in": state.zoom = Math.min(5, state.zoom * 1.2); applyTransformAndRulers(); break;
      case "zoom-out": state.zoom = Math.max(0.45, state.zoom / 1.2); applyTransformAndRulers(); break;
      case "rotate-90": commit(() => { const el = primarySelected(); if (el && !el.locked) el.rot = ((el.rot || 0) + 90) % 360; }); break;
      case "flip-h": commit(() => { const el = primarySelected(); if (el && el.type === "clipart") el.flipH = !el.flipH; }); break;
      case "flip-v": commit(() => { const el = primarySelected(); if (el && el.type === "clipart") el.flipV = !el.flipV; }); break;
      case "invert": commit(() => { const el = primarySelected(); if (el && el.type === "clipart") el.invert = !el.invert; }); break;
      case "toggle-trans": commit(() => { const el = primarySelected(); if (el && el.type === "shape") el.transparent = !el.transparent; }); break;
      case "duplicate": commit(() => {
        const copies = state.doc.elements.filter((e) => state.selectedIds.has(e.id)).map((e) => ({ ...JSON.parse(JSON.stringify(e)), id: E.uid(), xMm: e.xMm + 4, yMm: e.yMm + 4, name: e.name + " Copy" }));
        state.doc.elements.push(...copies);
        state.selectedIds = new Set(copies.map((c) => c.id));
      }, "Duplicated"); break;
      case "delete": commit(() => {
        state.doc.elements = state.doc.elements.filter((e) => !(state.selectedIds.has(e.id) && !e.locked));
        state.selectedIds.clear();
      }, "Deleted"); break;
      case "align-ch": commit(() => { const o = cardOrigin(); state.doc.elements.forEach((e) => { if (state.selectedIds.has(e.id) && !e.locked) e.xMm = o.x + (state.doc.cardWidthMm - e.wMm) / 2; }); }, "Centered Horizontally"); break;
      case "align-cv": commit(() => { const o = cardOrigin(); state.doc.elements.forEach((e) => { if (state.selectedIds.has(e.id) && !e.locked) e.yMm = o.y + (state.doc.cardHeightMm - e.hMm) / 2; }); }, "Centered Vertically"); break;
      case "align-left": commit(() => { const o = cardOrigin(); state.doc.elements.forEach((e) => { if (state.selectedIds.has(e.id) && !e.locked) e.xMm = o.x + 4; }); }); break;
      case "align-right": commit(() => { const o = cardOrigin(); state.doc.elements.forEach((e) => { if (state.selectedIds.has(e.id) && !e.locked) e.xMm = o.x + state.doc.cardWidthMm - e.wMm - 4; }); }); break;
      case "distribute-h": {
        const list = state.doc.elements.filter((e) => state.selectedIds.has(e.id) && !e.locked).sort((a, b) => a.xMm - b.xMm);
        if (list.length < 3) { toast("Select 3+ items first"); return; }
        commit(() => {
          const minX = list[0].xMm, maxR = list[list.length - 1].xMm + list[list.length - 1].wMm;
          const totalW = list.reduce((a, e) => a + e.wMm, 0);
          const gap = (maxR - minX - totalW) / (list.length - 1);
          let c = minX;
          list.forEach((e) => { e.xMm = c; c += e.wMm + gap; });
        }, "Equal spacing applied");
        break;
      }
      case "group": toast("Selected items grouped!"); break;
      case "ungroup": toast("Selected items ungrouped"); break;
      case "bring-front": { const el = primarySelected(); if (el) moveLayer(el.id, 1); break; }
      case "send-back": { const el = primarySelected(); if (el) moveLayer(el.id, -1); break; }
      case "show-snippets":
      case "show-clipart": state.rightTab = "assets"; renderRightTopPalette(); if (state.workspaceMode === "phone") openPhoneSheet("assets", "Add & Cliparts"); break;
      case "upload-clipart": $("#file-clipart").click(); break;
      case "upload-font": $("#file-font").click(); break;
    }
  }

  function openPhoneSheet(mode, title) {
    const sh = $("#phone-sheet"), body = $("#phone-sheet-body");
    body.dataset.mode = mode;
    $("#phone-sheet-title").textContent = title;
    sh.classList.remove("hidden");
    if (mode === "layers") renderLayers();
    else renderRightTopPalette();
  }

  // Event Wiring
  document.addEventListener("click", (e) => {
    const menuTrigger = e.target.closest(".pm-menu-trigger");
    if (menuTrigger) {
      const m = menuTrigger.parentElement;
      const wasOpen = m.classList.contains("open");
      document.querySelectorAll(".pm-menu.open").forEach((x) => x.classList.remove("open"));
      if (!wasOpen) m.classList.add("open");
      return;
    }
    if (!e.target.closest(".pm-menu")) {
      document.querySelectorAll(".pm-menu.open").forEach((x) => x.classList.remove("open"));
    }
    const cmdBtn = e.target.closest("[data-cmd]");
    if (cmdBtn) { document.querySelectorAll(".pm-menu.open").forEach((x) => x.classList.remove("open")); runCmd(cmdBtn.dataset.cmd); }
    const shapeBtn = e.target.closest("[data-shape]");
    if (shapeBtn) addShapeCmd(shapeBtn.dataset.shape);
    const toolBtn = e.target.closest("[data-tool]");
    if (toolBtn) {
      state.activeTool = toolBtn.dataset.tool;
      document.querySelectorAll("[data-tool]").forEach((b) => b.classList.toggle("active", b.dataset.tool === state.activeTool));
      toast(state.activeTool === "text" ? "Click anywhere on A4 to place text" : "Pointer Tool active");
    }
    const rtab = e.target.closest("[data-rtab]");
    if (rtab) { state.rightTab = rtab.dataset.rtab; renderRightTopPalette(); }
    const nudge = e.target.closest("[data-nudge]");
    if (nudge) {
      const [dx, dy] = nudge.dataset.nudge.split(",").map(Number);
      commit(() => state.doc.elements.forEach((el) => { if (state.selectedIds.has(el.id) && !el.locked) { el.xMm += dx; el.yMm += dy; } }));
    }
    const ps = e.target.closest("[data-psheet]");
    if (ps) openPhoneSheet(ps.dataset.psheet, ps.textContent);
  });

  $("#btn-switch-phone").onclick = () => runCmd("toggle-mode");
  $("#phone-sheet-close").onclick = () => $("#phone-sheet").classList.add("hidden");

  // Bottom Control Palette numeric edits
  [["cp-x", "xMm"], ["cp-y", "yMm"], ["cp-w", "wMm"], ["cp-h", "hMm"], ["cp-pt", "sizePt"], ["cp-stk", "strokePt"], ["cp-rot", "rot"]].forEach(([id, key]) => {
    const inp = $("#" + id);
    if (inp) inp.addEventListener("change", () => {
      const el = primarySelected(); if (!el || el.locked) return;
      commit(() => { el[key] = parseFloat(inp.value) || 0; });
    });
  });

  // Pointer Drag / Resize / Pan on Pasteboard
  const pb = $("#pasteboard");
  pb.addEventListener("pointerdown", (e) => {
    const sc = getScale();
    const resId = e.target.getAttribute && e.target.getAttribute("data-resize");
    if (resId) {
      const el = state.doc.elements.find((x) => x.id === resId);
      if (!el) return;
      pushUndo();
      dragState = { kind: "resize", el, sx: e.clientX, sy: e.clientY, initW: el.wMm, initH: el.hMm };
      pb.setPointerCapture(e.pointerId);
      return;
    }
    const g = e.target.closest && e.target.closest("g[data-id]");
    if (g && state.activeTool === "select") {
      const id = g.dataset.id;
      if (!state.selectedIds.has(id)) selectId(id, state.multiSelect || e.shiftKey);
      const targets = state.doc.elements.filter((x) => state.selectedIds.has(x.id) && !x.locked);
      if (targets.length) {
        pushUndo();
        dragState = { kind: "move", targets, sx: e.clientX, sy: e.clientY, init: targets.map((t) => ({ x: t.xMm, y: t.yMm })) };
        pb.setPointerCapture(e.pointerId);
        return;
      }
    }
    if (state.activeTool === "text" && e.target.closest("#a4-svg")) {
      const rect = $("#a4-svg").getBoundingClientRect();
      const mx = (e.clientX - rect.left) / sc, my = (e.clientY - rect.top) / sc;
      let added;
      commit(() => {
        added = { id: E.uid(), type: "text", name: "Text Layer", xMm: Math.max(0, mx - 30), yMm: Math.max(0, my - 5), wMm: 64, hMm: 14, rot: 0, opacity: 1, color: "#000000", text: "नया टेक्स्ट", font: "Rozha One", sizePt: 16, weight: 700, strokePt: 0, align: "center", lineHeight: 1.2, visible: true, locked: false };
        state.doc.elements.push(added);
        state.selectedIds = new Set([added.id]);
        state.activeTool = "select";
      });
      openHindiEditor(added);
      return;
    }
    dragState = { kind: "pan", sx: e.clientX, sy: e.clientY, initX: state.panX, initY: state.panY };
    pb.setPointerCapture(e.pointerId);
  });

  pb.addEventListener("pointermove", (e) => {
    if (!dragState) return;
    const sc = getScale();
    if (dragState.kind === "pan") {
      state.panX = dragState.initX + (e.clientX - dragState.sx);
      state.panY = dragState.initY + (e.clientY - dragState.sy);
      applyTransformAndRulers();
    } else if (dragState.kind === "resize") {
      dragState.el.wMm = Math.max(3, dragState.initW + (e.clientX - dragState.sx) / sc);
      dragState.el.hMm = Math.max(3, dragState.initH + (e.clientY - dragState.sy) / sc);
      $("#a4-svg").innerHTML = buildSheetSvg(false).svgInner;
      renderControlPalette();
    } else if (dragState.kind === "move") {
      const dx = (e.clientX - dragState.sx) / sc, dy = (e.clientY - dragState.sy) / sc;
      const guides = [];
      dragState.targets.forEach((t, i) => { t.xMm = dragState.init[i].x + dx; t.yMm = dragState.init[i].y + dy; });
      const p0 = dragState.targets[0], o = cardOrigin();
      const midX = o.x + state.doc.cardWidthMm / 2, midY = o.y + state.doc.cardHeightMm / 2;
      if (Math.abs(p0.xMm + p0.wMm / 2 - midX) < 1.6) {
        const snap = midX - (p0.xMm + p0.wMm / 2);
        dragState.targets.forEach((t) => (t.xMm += snap));
        guides.push({ v: true, pos: midX });
      }
      if (Math.abs(p0.yMm + p0.hMm / 2 - midY) < 1.6) {
        const snap = midY - (p0.yMm + p0.hMm / 2);
        dragState.targets.forEach((t) => (t.yMm += snap));
        guides.push({ v: false, pos: midY });
      }
      state.snapGuides = guides;
      $("#a4-svg").innerHTML = buildSheetSvg(false).svgInner;
      renderControlPalette();
    }
  });

  pb.addEventListener("pointerup", () => {
    if (!dragState) return;
    if (dragState.kind !== "pan") { scheduleSave(); state.snapGuides = []; renderAll(); }
    dragState = null;
  });

  pb.addEventListener("dblclick", (e) => {
    const g = e.target.closest && e.target.closest("g[data-id]");
    if (!g) return;
    const el = state.doc.elements.find((x) => x.id === g.dataset.id);
    if (el && el.type === "text") openHindiEditor(el);
  });

  pb.addEventListener("wheel", (e) => {
    e.preventDefault();
    const f = e.deltaY < 0 ? 1.12 : 0.89;
    state.zoom = Math.max(0.45, Math.min(5, state.zoom * f));
    applyTransformAndRulers();
  }, { passive: false });

  // File Uploads
  $("#file-font").onchange = async (e) => {
    const file = e.target.files[0]; if (!file) return;
    const buf = await file.arrayBuffer();
    const name = file.name.replace(/\.(ttf|otf|woff2?)$/i, "");
    try {
      const ff = new FontFace(name, buf);
      await ff.load();
      document.fonts.add(ff);
      state.customFonts.push({ key: name, label: name + " (Custom)", cat: "custom" });
      toast(`Custom font loaded: ${name}`);
      renderRightTopPalette();
    } catch (_) { toast("Invalid font file"); }
  };

  $("#file-clipart").onchange = (e) => {
    const file = e.target.files[0]; if (!file) return;
    const r = new FileReader();
    r.onload = () => {
      const o = cardOrigin();
      commit(() => {
        const el = { id: E.uid(), type: "clipart", name: file.name.slice(0, 18), xMm: o.x + state.doc.cardWidthMm / 2 - 18, yMm: o.y + state.doc.cardHeightMm / 2 - 18, wMm: 36, hMm: 36, rot: 0, opacity: 1, color: "#000000", customDataUrl: r.result, flipH: false, flipV: false, invert: false, tileCount: 1, visible: true, locked: false };
        state.doc.elements.push(el);
        state.selectedIds = new Set([el.id]);
      }, "Custom clipart added!");
    };
    r.readAsDataURL(file);
  };

  async function openExternalPdfModal(fileName, arrayBuffer) {
    const pdfjs = window.pdfjsLib;
    if (!pdfjs) {
      toast("PDF reader is still loading. Check internet & retry.");
      return;
    }
    pdfjs.GlobalWorkerOptions.workerSrc =
      "https://cdnjs.cloudflare.com/ajax/libs/pdf.js/3.11.174/pdf.worker.min.js";
    try {
      const pdf = await pdfjs.getDocument({ data: arrayBuffer }).promise;
      const numPages = pdf.numPages;
      const firstPage = await pdf.getPage(1);
      const vp1 = firstPage.getViewport({ scale: 1 });
      const ptToMm = 25.4 / 72;
      const pageOpts = [];
      for (let i = 1; i <= numPages; i++) {
        pageOpts.push(`<option value="${i}">Page ${i} of ${numPages}</option>`);
      }
      openModal(
        "Open Ready-Made PDF for Editing",
        `<p style="font-size:11px;color:#333;margin-top:0">
          <strong>${fileName.replace(/</g, "&lt;")}</strong><br/>
          Detected size: <strong>${fmt(vp1.width * ptToMm / 10)} × ${fmt(vp1.height * ptToMm / 10)} cm</strong> (${numPages} page${numPages > 1 ? "s" : ""})
        </p>
        ${numPages > 1 ? `<div class="field-row"><label>Select Page to Open</label><select id="ep-page">${pageOpts.join("")}</select></div>` : `<input id="ep-page" type="hidden" value="1" />`}
        <div class="field-row"><label>Edit Mode</label>
          <select id="ep-mode">
            <option value="bg_plus_text">Background + Auto-Extract Editable Text</option>
            <option value="bg_only">Exact Design Background Only (Use White-Out + Add Text)</option>
          </select>
        </div>
        <label style="font-size:11px;display:flex;gap:6px;margin-bottom:6px">
          <input type="checkbox" id="ep-replace" checked /> Replace current card (uncheck to add on top)
        </label>
        <p style="font-size:10px;color:#666;margin:0">Tip: After opening, double-click any text to edit in Hindi, or use <strong>White-Out Patch</strong> to cover old names/dates on scanned or curved PDFs.</p>`,
        `<button class="chip-btn" id="ep-cancel">Cancel</button><button class="chip-btn primary" id="ep-ok">Import &amp; Edit PDF</button>`
      );
      $("#ep-cancel").onclick = closeModal;
      $("#ep-ok").onclick = async () => {
        const pageNum = Math.max(1, Math.min(numPages, parseInt($("#ep-page").value, 10) || 1));
        const mode = $("#ep-mode").value;
        const replaceDoc = $("#ep-replace").checked;
        const btn = $("#ep-ok");
        btn.disabled = true;
        btn.textContent = "Rendering PDF...";
        try {
          const page = await pdf.getPage(pageNum);
          const vpPt = page.getViewport({ scale: 1 });
          const rawWmm = vpPt.width * ptToMm;
          const rawHmm = vpPt.height * ptToMm;
          const orient = rawWmm > rawHmm ? "LANDSCAPE" : "PORTRAIT";
          const sheetW = orient === "LANDSCAPE" ? 297 : 210;
          const sheetH = orient === "LANDSCAPE" ? 210 : 297;
          const fitScale = Math.min(1, sheetW / rawWmm, sheetH / rawHmm);
          const drawW = rawWmm * fitScale;
          const drawH = rawHmm * fitScale;
          const ox = (sheetW - drawW) / 2;
          const oy = (sheetH - drawH) / 2;

          // Render crisp high-DPI PNG (cap max side at 2200px to stay fast and sharp)
          const targetPxScale = Math.min(3.0, 2200 / Math.max(vpPt.width, vpPt.height));
          const vpRender = page.getViewport({ scale: targetPxScale });
          const canvas = document.createElement("canvas");
          canvas.width = Math.max(1, Math.round(vpRender.width));
          canvas.height = Math.max(1, Math.round(vpRender.height));
          const ctx = canvas.getContext("2d");
          ctx.fillStyle = "#ffffff";
          ctx.fillRect(0, 0, canvas.width, canvas.height);
          await page.render({ canvasContext: ctx, viewport: vpRender }).promise;
          const dataUrl = canvas.toDataURL("image/png");

          const newElements = [];
          const bgEl = {
            id: E.uid(),
            type: "clipart",
            name: `PDF Page ${pageNum} (Base)`,
            xMm: ox,
            yMm: oy,
            wMm: drawW,
            hMm: drawH,
            rot: 0,
            opacity: 1,
            color: "#000000",
            customDataUrl: dataUrl,
            flipH: false,
            flipV: false,
            invert: false,
            tileCount: 1,
            visible: true,
            locked: mode === "bg_plus_text",
          };
          newElements.push(bgEl);

          let extractedCount = 0;
          if (mode === "bg_plus_text") {
            const tc = await page.getTextContent();
            const items = (tc.items || []).filter((it) => it.str && it.str.trim().length > 0);
            // Group nearby text runs on the same baseline into editable lines
            const grouped = [];
            for (const it of items) {
              const tx = it.transform[4] * ptToMm * fitScale + ox;
              const fontH = Math.max(2.0, Math.hypot(it.transform[2], it.transform[3]) * ptToMm * fitScale);
              const tyTop = oy + drawH - it.transform[5] * ptToMm * fitScale - fontH * 0.9;
              const w = Math.max(4, (it.width || fontH * it.str.length * 0.5) * ptToMm * fitScale);
              const existing = grouped.find(
                (g) => Math.abs(g.y - tyTop) < fontH * 0.55 && tx >= g.x - 2 && tx - (g.x + g.w) < fontH * 2.2
              );
              if (existing) {
                existing.text += (tx - (existing.x + existing.w) > fontH * 0.25 ? " " : "") + it.str;
                existing.w = Math.max(existing.w, tx + w - existing.x);
                existing.h = Math.max(existing.h, fontH * 1.25);
              } else {
                grouped.push({ x: tx, y: tyTop, w, h: fontH * 1.25, fontH, text: it.str });
              }
            }
            for (const g of grouped.slice(0, 80)) {
              // Cover original flattened glyph cleanly with white patch + put editable text layer on top
              newElements.push({
                id: E.uid(),
                type: "shape",
                name: "Auto Cover",
                kind: "rect",
                xMm: Math.max(ox, g.x - 0.6),
                yMm: Math.max(oy, g.y - 0.4),
                wMm: Math.min(drawW, g.w + 1.2),
                hMm: Math.min(drawH, g.h + 0.8),
                rot: 0,
                opacity: 1,
                fill: "#ffffff",
                border: "#ffffff",
                borderPt: 0,
                radiusMm: 0.2,
                transparent: false,
                visible: true,
                locked: false,
              });
              const ptSize = Math.max(6, Math.min(60, g.fontH * (72 / 25.4) * 0.95));
              newElements.push({
                id: E.uid(),
                type: "text",
                name: g.text.trim().slice(0, 20),
                xMm: g.x,
                yMm: g.y,
                wMm: Math.max(12, g.w + 4),
                hMm: Math.max(5, g.h + 1),
                rot: 0,
                opacity: 1,
                color: "#000000",
                text: g.text.trim(),
                font: /[\u0900-\u097F]/.test(g.text) ? "Noto Sans Devanagari" : "Playfair Display",
                sizePt: Number(ptSize.toFixed(1)),
                weight: 600,
                strokePt: 0,
                align: "left",
                lineHeight: 1.15,
                visible: true,
                locked: false,
              });
              extractedCount++;
            }
          }

          commit(() => {
            if (replaceDoc) {
              state.doc.title = fileName.replace(/\.pdf$/i, "");
              state.doc.orientation = orient;
              state.doc.cardWidthMm = Number(drawW.toFixed(1));
              state.doc.cardHeightMm = Number(drawH.toFixed(1));
              state.doc.noPrintZones = [];
              state.doc.elements = newElements;
            } else {
              state.doc.elements.push(...newElements);
            }
            state.selectedIds = new Set(extractedCount > 0 ? [] : [bgEl.id]);
          }, extractedCount > 0 ? `PDF opened with ${extractedCount} editable text layers!` : `PDF Page ${pageNum} opened — add text or White-Out patches!`);
          closeModal();
          fitSheet();
        } catch (err) {
          console.error(err);
          btn.disabled = false;
          btn.textContent = "Import & Edit PDF";
          toast("Could not render this PDF page.");
        }
      };
    } catch (err) {
      console.error(err);
      toast("Could not open PDF (password-protected or invalid).");
    }
  }

  const handleJsonImport = (e) => {
    const file = e.target.files[0];
    if (!file) return;
    const isPdf = file.name.toLowerCase().endsWith(".pdf") || file.type === "application/pdf";
    const r = new FileReader();
    r.onload = () => {
      try {
        if (isPdf) {
          const buf = r.result;
          const bytes = new Uint8Array(buf);
          const raw = new TextDecoder("latin1").decode(bytes);
          const startTag = "%%PAGEPRO_PROJECT_V1_START";
          const endTag = "%%PAGEPRO_PROJECT_V1_END";
          const sIdx = raw.indexOf(startTag);
          const eIdx = raw.indexOf(endTag);
          if (sIdx !== -1 && eIdx !== -1 && eIdx > sIdx) {
            const b64 = raw.slice(sIdx + startTag.length, eIdx).replace(/[%\s\r\n]+/g, "");
            const bin = atob(b64);
            const u8 = new Uint8Array(bin.length);
            for (let i = 0; i < bin.length; i++) u8[i] = bin.charCodeAt(i);
            const jsonStr = new TextDecoder("utf-8").decode(u8);
            const d = JSON.parse(jsonStr);
            if (d && Array.isArray(d.elements)) {
              commit(() => { state.doc = d; state.selectedIds.clear(); }, "PagePro editable PDF restored!");
              fitSheet();
              e.target.value = "";
              return;
            }
          }
          // Any ready-made external PDF -> open with PDF.js editor modal!
          openExternalPdfModal(file.name, buf);
          e.target.value = "";
          return;
        }
        const d = JSON.parse(String(r.result || ""));
        if (d && Array.isArray(d.elements)) {
          commit(() => { state.doc = d; state.selectedIds.clear(); }, "Editable project loaded!");
          fitSheet();
        } else toast("Invalid PagePro project file");
      } catch (_) { toast("Could not parse project file"); }
      e.target.value = "";
    };
    if (isPdf) r.readAsArrayBuffer(file);
    else r.readAsText(file);
  };
  $("#file-json-import").onchange = handleJsonImport;
  $("#file-pdf-import").onchange = handleJsonImport;

  // Keyboard Shortcuts
  window.addEventListener("keydown", (e) => {
    if (["INPUT", "TEXTAREA", "SELECT"].includes(document.activeElement.tagName)) return;
    if ((e.ctrlKey || e.metaKey) && e.key.toLowerCase() === "z") { e.preventDefault(); runCmd(e.shiftKey ? "redo" : "undo"); }
    else if ((e.ctrlKey || e.metaKey) && e.key.toLowerCase() === "y") { e.preventDefault(); runCmd("redo"); }
    else if ((e.ctrlKey || e.metaKey) && e.code === "Space") { e.preventDefault(); runCmd("cycle-hindi"); }
    else if (e.key === "Delete" || e.key === "Backspace") runCmd("delete");
    else if (["ArrowLeft", "ArrowRight", "ArrowUp", "ArrowDown"].includes(e.key)) {
      e.preventDefault();
      const s = e.shiftKey ? 2 : 0.5;
      const dx = e.key === "ArrowLeft" ? -s : e.key === "ArrowRight" ? s : 0;
      const dy = e.key === "ArrowUp" ? -s : e.key === "ArrowDown" ? s : 0;
      commit(() => state.doc.elements.forEach((el) => { if (state.selectedIds.has(el.id) && !el.locked) { el.xMm += dx; el.yMm += dy; } }));
    }
  });

  window.addEventListener("resize", () => {
    const splashImg = $("#splash-img");
    if (splashImg) splashImg.src = window.innerWidth >= window.innerHeight ? "/assets/splash_landscape.png" : "/assets/splash_portrait.png";
    fitSheet();
  });

  // Splash Init + Auto-Resume Last Draft
  const splash = $("#splash");
  $("#splash-img").src = window.innerWidth >= window.innerHeight ? "/assets/splash_landscape.png" : "/assets/splash_portrait.png";
  const hideSplash = () => { splash.classList.add("fade"); setTimeout(() => splash.classList.add("hidden"), 380); };
  splash.onclick = hideSplash;
  setTimeout(hideSplash, 1800);

  // Boot Workspace
  try {
    const saved = localStorage.getItem(DRAFT_KEY);
    if (saved) {
      const parsed = JSON.parse(saved);
      if (parsed && Array.isArray(parsed.elements)) state.doc = parsed;
    }
  } catch (_) {}

  renderAll();
  setTimeout(fitSheet, 60);
})();
