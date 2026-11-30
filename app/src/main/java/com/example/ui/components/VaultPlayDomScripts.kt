package com.example.ui.components

import java.util.Locale

internal fun buildVaultPlayEnhancementsScript(
    safeTopDp: Float,
    safeBottomDp: Float,
    safeLeftDp: Float,
    safeRightDp: Float,
    fontScale: Float = 1.0f
): String {
    val topStr = String.format(Locale.US, "%.1f", safeTopDp)
    val bottomStr = String.format(Locale.US, "%.1f", safeBottomDp)
    val leftStr = String.format(Locale.US, "%.1f", safeLeftDp)
    val rightStr = String.format(Locale.US, "%.1f", safeRightDp)
    val fontScaleStr = String.format(Locale.US, "%.3f", fontScale.coerceIn(0.8f, 1.5f))

    return """
(function() {
  try {
    var docEl = document.documentElement;
    window.__vpUpdateInsets = function(topDp, bottomDp, leftDp, rightDp, fontScaleVal) {
      try {
        window.__vpSafeTopDp = Number(topDp) || 0;
        window.__vpSafeBottomDp = Number(bottomDp) || 0;
        var fs = Number(fontScaleVal);
        if (isFinite(fs) && fs > 0) {
          var clampedFs = Math.min(1.5, Math.max(0.8, fs));
          window.__vpFontScale = clampedFs;
          docEl.style.setProperty('--vp-font-scale', String(clampedFs));
        }
        docEl.style.setProperty('--vp-safe-top', (topDp || 0) + 'px');
        docEl.style.setProperty('--vp-safe-bottom', (bottomDp || 0) + 'px');
        docEl.style.setProperty('--vp-safe-left', (leftDp || 0) + 'px');
        docEl.style.setProperty('--vp-safe-right', (rightDp || 0) + 'px');
        docEl.style.setProperty('--vp-top-clearance', 'calc(max(var(--vp-safe-top, 0px), env(safe-area-inset-top, 0px)) + 16px)');
        if (typeof enforceTopSafeArea === 'function') {
          requestAnimationFrame(enforceTopSafeArea);
        }
        if (typeof enforceBottomNavClearance === 'function' && typeof findBottomNav === 'function') {
          requestAnimationFrame(function() { enforceBottomNavClearance(findBottomNav()); });
        }
      } catch (_) {}
    };
    window.__vpUpdateInsets($topStr, $bottomStr, $leftStr, $rightStr, $fontScaleStr);

    var viewportMeta = document.querySelector('meta[name="viewport"]');
    var targetViewport = 'width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no, viewport-fit=cover';
    if (viewportMeta) {
      if (viewportMeta.getAttribute('content') !== targetViewport) {
        viewportMeta.setAttribute('content', targetViewport);
      }
    } else if (document.head) {
      viewportMeta = document.createElement('meta');
      viewportMeta.name = 'viewport';
      viewportMeta.content = targetViewport;
      document.head.appendChild(viewportMeta);
    }

    if (!document.getElementById('vaultplay-native-polish-style')) {
      var style = document.createElement('style');
      style.id = 'vaultplay-native-polish-style';
      style.textContent =
        '[data-netlify-badge], #netlify-badge, .netlify-badge, #netlify-drawer, [data-netlify-drawer], ' +
        'iframe[src*="netlify" i], iframe[title*="netlify" i], a[href*="netlify.com"], ' +
        'a[href*="netlify.app"]:not([href*="moonlit-trifle-74edc5"]), img[alt*="Netlify" i], ' +
        '[aria-label*="Powered by Netlify" i] { ' +
        '  display: none !important; visibility: hidden !important; opacity: 0 !important; pointer-events: none !important; ' +
        '} ' +
        '*, *::before, *::after { ' +
        '  -webkit-tap-highlight-color: transparent; -webkit-touch-callout: none; ' +
        '  user-select: none; -webkit-user-select: none; ' +
        '} ' +
        'input, textarea, [contenteditable="true"] { ' +
        '  user-select: text; -webkit-user-select: text; -webkit-touch-callout: default; ' +
        '} ' +
        '*::-webkit-scrollbar { display: none; width: 0; height: 0; } ' +
        ':root { ' +
        '  --font-sans: system-ui, -apple-system, BlinkMacSystemFont, sans-serif; ' +
        '  --default-font-family: system-ui, -apple-system, BlinkMacSystemFont, sans-serif; ' +
        '} ' +
        'html { ' +
        '  background-color: #040604; ' +
        '  font-size: calc(16px * var(--vp-font-scale, 1)) !important; ' +
        '  font-family: system-ui, -apple-system, BlinkMacSystemFont, sans-serif !important; ' +
        '} ' +
        'html, body { ' +
        '  margin: 0 !important; padding: 0 !important; width: 100% !important; max-width: none !important; ' +
        '  min-height: 100dvh !important; border: none !important; ' +
        '  font-family: system-ui, -apple-system, BlinkMacSystemFont, sans-serif !important; ' +
        '  overscroll-behavior: none; overflow-x: hidden !important; ' +
        '} ' +
        'h1, h2, h3, h4, h5, h6, p, button, input, select, textarea, label, [class*="font-sans" i] { ' +
        '  font-family: system-ui, -apple-system, BlinkMacSystemFont, sans-serif !important; ' +
        '} ' +
        '#root, #app { ' +
        '  width: 100% !important; max-width: none !important; min-height: 100dvh !important; ' +
        '  margin: 0 !important; padding: 0 !important; border: none !important; border-radius: 0 !important; ' +
        '  box-shadow: none !important; ' +
        '} ' +
        '.vp-edge-to-edge-shell { ' +
        '  box-sizing: border-box !important; width: 100% !important; max-width: none !important; min-height: 100dvh !important; ' +
        '  margin: 0 !important; border-radius: 0 !important; border: none !important; border-width: 0 !important; box-shadow: none !important; outline: none !important; ' +
        '  padding-left: var(--vp-safe-left, env(safe-area-inset-left, 0px)) !important; ' +
        '  padding-right: var(--vp-safe-right, env(safe-area-inset-right, 0px)) !important; ' +
        '} ' +
        '.vp-edge-to-edge-inner { ' +
        '  box-sizing: border-box !important; width: 100% !important; max-width: none !important; ' +
        '  margin-left: 0 !important; margin-right: 0 !important; ' +
        '  border-radius: 0 !important; border: none !important; border-width: 0 !important; box-shadow: none !important; outline: none !important; ' +
        '} ' +
        '.vp-nav-untrap-ancestor { ' +
        '  transform: none !important; translate: none !important; ' +
        '  filter: none !important; backdrop-filter: none !important; -webkit-backdrop-filter: none !important; ' +
        '  perspective: none !important; contain: none !important; will-change: auto !important; ' +
        '} ' +
        '.vp-play-shell-expand { ' +
        '  min-height: 100dvh !important; align-items: stretch !important; justify-content: flex-start !important; ' +
        '  padding-bottom: 0 !important; ' +
        '} ' +
        '.vp-play-frameless-host, .vp-play-frameless-ancestor, .vp-play-outer-edge-stripped { ' +
        '  box-sizing: border-box !important; width: 100% !important; max-width: none !important; ' +
        '  margin: 0 !important; ' +
        '  border: none !important; border-width: 0 !important; border-radius: 0 !important; ' +
        '  box-shadow: none !important; outline: none !important; ' +
        '  transform: none !important; translate: none !important; ' +
        '  filter: none !important; backdrop-filter: none !important; -webkit-backdrop-filter: none !important; ' +
        '  perspective: none !important; contain: none !important; will-change: auto !important; ' +
        '} ' +
        '.vp-play-frameless-host::before, .vp-play-frameless-host::after, ' +
        '.vp-play-frameless-ancestor::before, .vp-play-frameless-ancestor::after, ' +
        '.vp-play-outer-edge-stripped::before, .vp-play-outer-edge-stripped::after, ' +
        '.vp-play-inner-card-stripped::before, .vp-play-inner-card-stripped::after { ' +
        '  display: none !important; content: none !important; ' +
        '} ' +
        '.vp-play-inner-card-stripped { ' +
        '  border: none !important; border-width: 0 !important; border-radius: 0 !important; ' +
        '  box-shadow: none !important; outline: none !important; ' +
        '  background: transparent !important; background-color: transparent !important; ' +
        '  background-image: none !important; backdrop-filter: none !important; -webkit-backdrop-filter: none !important; ' +
        '  transform: none !important; translate: none !important; filter: none !important; contain: none !important; will-change: auto !important; ' +
        '} ' +
        '.vp-locked-bottom-nav-pin { ' +
        '  position: fixed !important; left: max(var(--vp-locked-nav-side, 12px), var(--vp-safe-left, 0px)) !important; ' +
        '  right: max(var(--vp-locked-nav-side, 12px), var(--vp-safe-right, 0px)) !important; ' +
        '  bottom: var(--vp-locked-nav-bottom, 10px) !important; top: auto !important; ' +
        '  margin: 0 auto !important; max-width: 560px !important; z-index: 9990 !important; ' +
        '} ' +
        '#vp-fallback-bottom-nav { ' +
        '  position: fixed; left: max(12px, var(--vp-safe-left, 0px)); right: max(12px, var(--vp-safe-right, 0px)); ' +
        '  bottom: 10px; z-index: 9990; margin: 0 auto; max-width: 560px; ' +
        '  display: flex; align-items: center; justify-content: space-between; gap: 4px; padding: 6px 8px; ' +
        '  border-radius: 999px; background: rgba(6, 10, 7, 0.94); ' +
        '  border: 1px solid rgba(var(--vp-accent-rgb, 0, 255, 102), 0.24); ' +
        '  box-shadow: 0 10px 28px rgba(0, 0, 0, 0.55); backdrop-filter: blur(12px); -webkit-backdrop-filter: blur(12px); ' +
        '} ' +
        '#vp-fallback-bottom-nav[data-vp-light="1"] { ' +
        '  background: rgba(246, 252, 248, 0.95); border-color: rgba(var(--vp-accent-rgb, 0, 255, 102), 0.30); ' +
        '  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.14); ' +
        '} ' +
        '.vp-fb-nav-tab { ' +
        '  flex: 1; display: flex; flex-direction: column; align-items: center; justify-content: center; gap: 3px; ' +
        '  padding: 7px 6px; border-radius: 999px; border: 1px solid transparent; background: transparent; ' +
        '  color: rgba(220, 232, 224, 0.72); font-size: 11px; font-weight: 500; cursor: pointer; min-height: 48px; ' +
        '} ' +
        '#vp-fallback-bottom-nav[data-vp-light="1"] .vp-fb-nav-tab { color: rgba(12, 24, 16, 0.68); } ' +
        '.vp-fb-nav-tab[data-vp-active="1"] { ' +
        '  background: rgba(var(--vp-accent-rgb, 0, 255, 102), 0.14); ' +
        '  border-color: rgba(var(--vp-accent-rgb, 0, 255, 102), 0.45); ' +
        '  color: var(--vp-accent, #00FF66) !important; font-weight: 600; ' +
        '} ' +
        '.vp-top-safe-clearance { ' +
        '  padding-top: var(--vp-top-clearance, calc(var(--vp-safe-top, 0px) + 16px)) !important; ' +
        '  box-sizing: border-box !important; ' +
        '} ' +
        '.vp-content-bottom-clear { ' +
        '  padding-bottom: calc(var(--vp-nav-height, 68px) + 96px) !important; ' +
        '} ' +
        'main, section, ul, ol, [role="list"], [class*="overflow-y" i], [class*="scroll" i], ' +
        '[class*="overflow-y" i] li, [class*="overflow-y" i] button, [class*="scroll" i] li, [class*="scroll" i] button, ' +
        'ul li, ul button, #vp-device-library-card .vp-track-list, #vp-song-info-card { ' +
        '  touch-action: pan-y !important; -webkit-overflow-scrolling: touch; overscroll-behavior-y: contain; ' +
        '} ' +
        'input[type="range"], [role="slider"], .vp-waveform-isolated, .vp-waveform-isolated *, .vp-scale-range { ' +
        '  touch-action: pan-x !important; ' +
        '} ' +
        '#root input[type="checkbox"] { ' +
        '  accent-color: var(--vp-accent, #00FF66); color-scheme: dark; ' +
        '} ' +
        'button, [role="button"], a, .vp-artist-trigger, .vp-title-trigger { ' +
        '  touch-action: manipulation; ' +
        '  -webkit-tap-highlight-color: transparent; ' +
        '  transition: scale 200ms cubic-bezier(0.34, 1.56, 0.64, 1), opacity 140ms cubic-bezier(0.22, 1, 0.36, 1) !important; ' +
        '} ' +
        '.vp-pressed { ' +
        '  scale: 0.93 !important; ' +
        '} ' +
        '.vp-slim-miniplayer { ' +
        '  contain: layout style; ' +
        '} ' +
        '.vp-title-more-btn { ' +
        '  background: transparent; color: inherit; opacity: 0.78; border: none; border-radius: 999px; ' +
        '  width: 34px; height: 34px; font-size: 18px; line-height: 1; cursor: pointer; ' +
        '  display: inline-flex; align-items: center; justify-content: center; flex-shrink: 0; ' +
        '} ' +
        '.vp-waveform-isolated { ' +
        '  contain: layout style; ' +
        '} ' +
        '.vp-artist-trigger, .vp-title-trigger { cursor: pointer !important; } ' +
        '@keyframes vpScreenFadeForward { ' +
        '  from { opacity: 0.42; transform: translate3d(14px, 0, 0); } ' +
        '  to { opacity: 1; transform: translate3d(0, 0, 0); } ' +
        '} ' +
        '@keyframes vpScreenFadeBackward { ' +
        '  from { opacity: 0.42; transform: translate3d(-14px, 0, 0); } ' +
        '  to { opacity: 1; transform: translate3d(0, 0, 0); } ' +
        '} ' +
        '@keyframes vpScreenFadeUp { ' +
        '  from { opacity: 0.45; transform: translate3d(0, 10px, 0); } ' +
        '  to { opacity: 1; transform: translate3d(0, 0, 0); } ' +
        '} ' +
        '.vp-screen-enter-fwd { ' +
        '  animation: vpScreenFadeForward 220ms cubic-bezier(0.22, 1, 0.36, 1) both; ' +
        '  will-change: transform, opacity; ' +
        '} ' +
        '.vp-screen-enter-back { ' +
        '  animation: vpScreenFadeBackward 220ms cubic-bezier(0.22, 1, 0.36, 1) both; ' +
        '  will-change: transform, opacity; ' +
        '} ' +
        '.vp-screen-enter-up { ' +
        '  animation: vpScreenFadeUp 210ms cubic-bezier(0.22, 1, 0.36, 1) both; ' +
        '  will-change: transform, opacity; ' +
        '} ' +
        '@keyframes vpBackdropIn { from { opacity: 0; } to { opacity: 1; } } ' +
        '@keyframes vpBackdropOut { from { opacity: 1; } to { opacity: 0; } } ' +
        '@keyframes vpCardSlideIn { ' +
        '  from { opacity: 0; transform: translate3d(0, 26px, 0) scale(0.97); } ' +
        '  to { opacity: 1; transform: translate3d(0, 0, 0) scale(1); } ' +
        '} ' +
        '@keyframes vpCardSlideOut { ' +
        '  from { opacity: 1; transform: translate3d(0, 0, 0) scale(1); } ' +
        '  to { opacity: 0; transform: translate3d(0, 20px, 0) scale(0.97); } ' +
        '} ' +
        '#vp-song-info-backdrop { ' +
        '  position: fixed; inset: 0; z-index: 99999; background: rgba(4, 6, 4, 0.82); ' +
        '  backdrop-filter: blur(8px); -webkit-backdrop-filter: blur(8px); ' +
        '  display: flex; align-items: flex-end; justify-content: center; ' +
        '  padding: 16px 16px calc(16px + var(--vp-safe-bottom, 0px)); ' +
        '  animation: vpBackdropIn 180ms cubic-bezier(0.22, 1, 0.36, 1) both; ' +
        '  will-change: opacity; ' +
        '} ' +
        '#vp-song-info-backdrop.vp-closing { ' +
        '  animation: vpBackdropOut 170ms cubic-bezier(0.4, 0, 1, 1) both; ' +
        '} ' +
        '#vp-song-info-card { ' +
        '  width: 100%; max-width: 480px; max-height: 78vh; overflow-y: auto; ' +
        '  background: rgba(8, 13, 10, 0.96); border: 1px solid rgba(var(--vp-accent-rgb, 16, 185, 129), 0.34); ' +
        '  border-radius: 22px; padding: 18px 20px 22px; color: #F5FFF8; ' +
        '  box-shadow: 0 16px 48px rgba(0, 0, 0, 0.72); font-family: inherit; ' +
        '  animation: vpCardSlideIn 240ms cubic-bezier(0.22, 1, 0.36, 1) both; ' +
        '  will-change: transform, opacity; ' +
        '} ' +
        '#vp-song-info-backdrop.vp-closing #vp-song-info-card { ' +
        '  animation: vpCardSlideOut 170ms cubic-bezier(0.4, 0, 1, 1) both; ' +
        '} ' +
        '#vp-song-info-card[data-vp-light="1"] { ' +
        '  background: rgba(246, 252, 248, 0.97); border-color: rgba(var(--vp-accent-rgb, 16, 185, 129), 0.40); color: #08120B; ' +
        '} ' +
        '#vp-device-library-card { ' +
        '  background: var(--vp-card-bg, rgba(8, 13, 10, 0.90)); border: 1px solid var(--vp-card-border, rgba(var(--vp-accent-rgb, 16, 185, 129), 0.28)); ' +
        '  border-radius: var(--vp-card-radius, 20px); padding: 14px; margin: 12px 0 14px; color: var(--vp-card-text, #F5FFF8); ' +
        '  contain: layout style; ' +
        '} ' +
        '#vp-device-library-card[data-vp-light="1"] { ' +
        '  background: var(--vp-card-bg, rgba(244, 248, 246, 0.95)); border-color: var(--vp-card-border, rgba(var(--vp-accent-rgb, 16, 185, 129), 0.36)); color: #08120B; ' +
        '} ' +
        '.vp-scan-btn { ' +
        '  background: var(--vp-accent, #00FF66); color: var(--vp-accent-contrast, #040604); border: none; border-radius: 999px; ' +
        '  padding: 9px 15px; font-weight: 700; font-size: 13px; cursor: pointer; ' +
        '} ' +
        '.vp-scan-btn-secondary { ' +
        '  background: rgba(var(--vp-accent-rgb, 16, 185, 129), 0.14); color: var(--vp-accent, #00FF66); border: 1px solid rgba(var(--vp-accent-rgb, 16, 185, 129), 0.38); ' +
        '  border-radius: 12px; padding: 8px 12px; font-weight: 600; font-size: 12px; cursor: pointer; ' +
        '} ' +
        '.vp-track-row { ' +
        '  display: flex; align-items: center; justify-content: space-between; gap: 10px; ' +
        '  padding: 9px 6px; border-bottom: 1px solid rgba(255, 255, 255, 0.06); cursor: pointer; ' +
        '} ' +
        '.vp-track-row:last-child { border-bottom: none; } ' +
        '#vp-ui-scale-settings-card { ' +
        '  position: relative; z-index: 1; box-sizing: border-box; width: 100%; flex-shrink: 0; clear: both; ' +
        '  background: var(--vp-card-bg, rgba(12, 17, 14, 0.92)); ' +
        '  border: 1px solid rgba(var(--vp-accent-rgb, 16, 185, 129), 0.30); ' +
        '  border-radius: 18px; padding: 16px; margin: 14px 0 calc(var(--vp-nav-height, 68px) + 88px); ' +
        '  color: var(--vp-card-text, #F5FFF8); contain: layout style; ' +
        '} ' +
        '#vp-ui-scale-settings-card[data-vp-light="1"] { ' +
        '  background: rgba(244, 248, 246, 0.96); ' +
        '  border-color: rgba(var(--vp-accent-rgb, 16, 185, 129), 0.38); ' +
        '  color: #08120B; ' +
        '} ' +
        '.vp-settings-opaque-surface { ' +
        '  background-color: #040604 !important; isolation: isolate !important; ' +
        '} ' +
        '.vp-settings-opaque-surface[data-vp-light="1"] { ' +
        '  background-color: #F4F8F6 !important; ' +
        '} ' +
        '.vp-settings-vertical-list { ' +
        '  display: flex !important; flex-direction: column !important; align-items: stretch !important; position: relative !important; ' +
        '} ' +
        '.vp-switch-track { ' +
        '  position: relative; width: 48px; height: 28px; border-radius: 999px; border: none; padding: 0; ' +
        '  cursor: pointer; flex-shrink: 0; transition: background-color 180ms cubic-bezier(0.22, 1, 0.36, 1); ' +
        '} ' +
        '.vp-switch-thumb { ' +
        '  position: absolute; top: 3px; left: 3px; width: 22px; height: 22px; border-radius: 999px; ' +
        '  transition: transform 200ms cubic-bezier(0.34, 1.56, 0.64, 1), background-color 180ms ease; ' +
        '} ' +
        '.vp-scale-range { ' +
        '  width: 100%; height: 6px; border-radius: 999px; cursor: pointer; ' +
        '  accent-color: var(--vp-accent, #00FF66); ' +
        '}';
      (document.head || document.documentElement).appendChild(style);
    }

    if (!window.__vpPointerBound) {
      window.__vpPointerBound = true;
      var activePressedEl = null;
      var downX = 0;
      var downY = 0;
      var clearPressed = function() {
        if (activePressedEl) {
          activePressedEl.classList.remove('vp-pressed');
          activePressedEl = null;
        }
      };
      document.addEventListener('pointerdown', function(ev) {
        downX = ev.clientX || 0;
        downY = ev.clientY || 0;
        var target = ev.target && ev.target.closest ? ev.target.closest('button, [role="button"], .vp-artist-trigger, .vp-title-trigger') : null;
        if (!target) return;
        if (target.classList && target.classList.contains('vp-track-row')) return;
        var tr = target.getBoundingClientRect ? target.getBoundingClientRect() : null;
        var vw = window.innerWidth || 400;
        if (tr && tr.width >= vw * 0.72 && tr.height >= 44 && target.closest && target.closest('ul, ol, [class*="overflow-y" i], [class*="scroll" i]')) {
          return;
        }
        clearPressed();
        activePressedEl = target;
        target.classList.add('vp-pressed');
        target.classList.add('vp-tap-glow');
        setTimeout(function() {
          if (target && target.classList) target.classList.remove('vp-tap-glow');
        }, 240);
      }, { passive: true, capture: true });
      document.addEventListener('pointermove', function(ev) {
        if (!activePressedEl) return;
        var dx = Math.abs((ev.clientX || 0) - downX);
        var dy = Math.abs((ev.clientY || 0) - downY);
        if (dx > 6 || dy > 6) clearPressed();
      }, { passive: true, capture: true });
      document.addEventListener('pointerup', clearPressed, { passive: true, capture: true });
      document.addEventListener('pointercancel', clearPressed, { passive: true, capture: true });
      document.addEventListener('pointerleave', clearPressed, { passive: true, capture: true });
    }

    var hideEl = function(el) {
      if (!el || !el.style) return;
      if (el.dataset && el.dataset.vpHidden === '1') return;
      if (el.dataset) el.dataset.vpHidden = '1';
      el.style.setProperty('display', 'none', 'important');
      el.style.setProperty('visibility', 'hidden', 'important');
      el.style.setProperty('opacity', '0', 'important');
      el.style.setProperty('pointer-events', 'none', 'important');
    };

    var parseColorChannels = function(str) {
      if (!str) return null;
      var s = String(str).trim();
      var m = s.match(/rgba?\((\d+),\s*(\d+),\s*(\d+)(?:,\s*([\d.]+))?\)/i);
      if (m) {
        return {
          r: parseInt(m[1], 10),
          g: parseInt(m[2], 10),
          b: parseInt(m[3], 10),
          a: m[4] !== undefined ? parseFloat(m[4]) : 1
        };
      }
      var hx = s.match(/^#([0-9a-f]{6})$/i);
      if (hx) {
        return {
          r: parseInt(hx[1].substr(0, 2), 16),
          g: parseInt(hx[1].substr(2, 2), 16),
          b: parseInt(hx[1].substr(4, 2), 16),
          a: 1
        };
      }
      return null;
    };

    var isVividColor = function(c) {
      if (!c || c.a < 0.4) return false;
      var spread = Math.max(c.r, c.g, c.b) - Math.min(c.r, c.g, c.b);
      return spread >= 36;
    };

    var isScanButtonEl = function(el) {
      if (!el) return false;
      var txt = (el.innerText || el.textContent || '').replace(/\s+/g, ' ').trim().toLowerCase();
      if (!txt || txt.length > 36) return false;
      return txt === 'scan' || txt === 'rescan' ||
        txt.indexOf('scan music') !== -1 || txt.indexOf('rescan music') !== -1 ||
        txt.indexOf('scanning') === 0 || txt.indexOf('scan audio') !== -1 ||
        txt.indexOf('scan folder') !== -1;
    };

    var isGreenChannel = function(c) {
      return !!(c && c.a >= 0.25 && c.g > c.r * 1.28 && c.g > c.b * 1.28 && c.g >= 95);
    };

    var parseBgLuminance = function(el) {
      if (!el || !window.getComputedStyle) return -1;
      var c = parseColorChannels(window.getComputedStyle(el).backgroundColor || '');
      if (!c || c.a < 0.25) return -1;
      return (0.2126 * c.r + 0.7152 * c.g + 0.0722 * c.b) / 255;
    };

    var isPageLightMode = function() {
      var targets = [
        document.querySelector('main'),
        document.querySelector('#root > div > div'),
        document.querySelector('#root > div'),
        document.getElementById('root')
      ];
      for (var i = 0; i < targets.length; i++) {
        var lum = parseBgLuminance(targets[i]);
        if (lum >= 0) return lum > 0.52;
      }
      if (window.getComputedStyle) {
        var textProbe = document.querySelector('#root h1, #root h2, #root p');
        if (textProbe) {
          var tc = parseColorChannels(window.getComputedStyle(textProbe).color || '');
          if (tc && tc.a >= 0.4) {
            var tLum = (0.2126 * tc.r + 0.7152 * tc.g + 0.0722 * tc.b) / 255;
            if (tLum > 0.65) return false;
            if (tLum < 0.32) return true;
          }
        }
      }
      var bodyLum = parseBgLuminance(document.body);
      if (bodyLum >= 0 && bodyLum <= 0.45) return false;
      return false;
    };

    var lastLightTopSent = null;
    var lastLightBottomSent = null;
    var syncSystemBarContrast = function(bottomNav) {
      var lightTop = isPageLightMode();
      var lightBottom = lightTop;
      if (bottomNav && bottomNav.el) {
        var navLum = parseBgLuminance(bottomNav.el);
        if (navLum >= 0) lightBottom = navLum > 0.52;
      }
      if (lightTop !== lastLightTopSent || lightBottom !== lastLightBottomSent) {
        lastLightTopSent = lightTop;
        lastLightBottomSent = lightBottom;
        if (window.VaultPlayAndroid && window.VaultPlayAndroid.setLightSystemBars) {
          window.VaultPlayAndroid.setLightSystemBars(lightTop, lightBottom);
        }
      }
    };

    var detectAndApplyTheme = function(bottomNav) {
      var accent = null;
      var cssVarNames = ['--accent', '--primary', '--theme-accent', '--theme-color', '--color-primary', '--brand-color', '--accent-color'];
      if (window.getComputedStyle) {
        var rootStyle = window.getComputedStyle(docEl);
        var bodyStyle = document.body ? window.getComputedStyle(document.body) : null;
        for (var v = 0; v < cssVarNames.length; v++) {
          var val = (rootStyle.getPropertyValue(cssVarNames[v]) || (bodyStyle && bodyStyle.getPropertyValue(cssVarNames[v])) || '').trim();
          var parsedVar = parseColorChannels(val);
          if (isVividColor(parsedVar)) {
            accent = parsedVar;
            break;
          }
        }
      }

      if (!accent && bottomNav && bottomNav.el && window.getComputedStyle) {
        var navTabs = bottomNav.el.querySelectorAll('button, a, [role="tab"]');
        for (var t = 0; t < navTabs.length; t++) {
          var tab = navTabs[t];
          var tc = parseColorChannels(window.getComputedStyle(tab).color);
          if (isVividColor(tc)) { accent = tc; break; }
          var tb = parseColorChannels(window.getComputedStyle(tab).borderColor);
          if (isVividColor(tb)) { accent = tb; break; }
          var tbg = parseColorChannels(window.getComputedStyle(tab).backgroundColor);
          if (isVividColor(tbg)) { accent = tbg; break; }
          var tabSvg = tab.querySelector && tab.querySelector('svg');
          if (tabSvg) {
            var tsc = parseColorChannels(window.getComputedStyle(tabSvg).color);
            if (isVividColor(tsc)) { accent = tsc; break; }
            var tss = parseColorChannels(window.getComputedStyle(tabSvg).stroke);
            if (isVividColor(tss)) { accent = tss; break; }
          }
        }
      }

      if (!accent && window.getComputedStyle) {
        var accentEls = document.querySelectorAll('#root button, #root svg, #root [class*="text-"], #root [class*="bg-"]');
        for (var i = 0; i < accentEls.length; i++) {
          var el = accentEls[i];
          if (!el || (el.closest && (el.closest('#vp-song-info-backdrop') || el.closest('#vp-device-library-card') || el.closest('#vp-ui-scale-settings-card')))) continue;
          if (el.dataset && el.dataset.vpThemeAdapted === '1') continue;
          if (isScanButtonEl(el)) continue;
          var elParentBtn = el.closest && el.closest('button');
          if (elParentBtn && isScanButtonEl(elParentBtn)) continue;
          var cs = window.getComputedStyle(el);
          var bg = parseColorChannels(cs.backgroundColor);
          if (isVividColor(bg)) { accent = bg; break; }
          var fg = parseColorChannels(cs.color);
          if (isVividColor(fg)) { accent = fg; break; }
          var bd = parseColorChannels(cs.borderColor);
          if (isVividColor(bd)) { accent = bd; break; }
        }
      }

      if (!accent) {
        accent = { r: 0, g: 255, b: 102, a: 1 };
      }

      var accentCss = 'rgb(' + accent.r + ', ' + accent.g + ', ' + accent.b + ')';
      var accentRgb = accent.r + ', ' + accent.g + ', ' + accent.b;
      var lum = (0.2126 * accent.r + 0.7152 * accent.g + 0.0722 * accent.b) / 255;
      var contrast = lum > 0.50 ? '#040604' : '#FFFFFF';
      var isAccentGreen = accent.g > accent.r * 1.3 && accent.g > accent.b * 1.3;

      window.__vpTheme = {
        accentCss: accentCss,
        accentRgb: accentRgb,
        contrast: contrast,
        isLight: isPageLightMode()
      };
      docEl.style.setProperty('--vp-accent', accentCss);
      docEl.style.setProperty('--vp-accent-rgb', accentRgb);
      docEl.style.setProperty('--vp-accent-contrast', contrast);

      var btns = document.querySelectorAll('#root button');
      for (var bIdx = 0; bIdx < btns.length; bIdx++) {
        var btn = btns[bIdx];
        if (!btn || (btn.closest && (btn.closest('#vp-device-library-card') || btn.closest('#vp-ui-scale-settings-card')))) continue;
        if (!isScanButtonEl(btn)) continue;
        var bCs = window.getComputedStyle ? window.getComputedStyle(btn) : null;
        var bBg = bCs ? parseColorChannels(bCs.backgroundColor) : null;
        var bFg = bCs ? parseColorChannels(bCs.color) : null;
        var bBd = bCs ? parseColorChannels(bCs.borderColor) : null;
        var hasGreenStyle = isGreenChannel(bBg) || isGreenChannel(bFg) || isGreenChannel(bBd);
        if ((btn.dataset && btn.dataset.vpThemeAdapted === '1') || (hasGreenStyle && !isAccentGreen)) {
          btn.dataset.vpThemeAdapted = '1';
          var isFilled = bBg && bBg.a >= 0.45 && (bBg.r + bBg.g + bBg.b) > 90;
          if (isFilled) {
            btn.style.setProperty('background', accentCss, 'important');
            btn.style.setProperty('background-color', accentCss, 'important');
            btn.style.setProperty('color', contrast, 'important');
            btn.style.setProperty('border-color', accentCss, 'important');
            btn.style.setProperty('box-shadow', '0 4px 18px rgba(' + accentRgb + ', 0.28)', 'important');
          } else {
            btn.style.setProperty('background', 'rgba(' + accentRgb + ', 0.14)', 'important');
            btn.style.setProperty('background-color', 'rgba(' + accentRgb + ', 0.14)', 'important');
            btn.style.setProperty('color', accentCss, 'important');
            btn.style.setProperty('border-color', 'rgba(' + accentRgb + ', 0.42)', 'important');
          }
          var svgs = btn.querySelectorAll('svg');
          for (var sIdx = 0; sIdx < svgs.length; sIdx++) {
            var sTargetColor = isFilled ? contrast : accentCss;
            svgs[sIdx].style.setProperty('color', sTargetColor, 'important');
            svgs[sIdx].style.setProperty('stroke', sTargetColor, 'important');
          }
        }

        var scanCard = btn.parentElement;
        while (scanCard && scanCard !== document.body && scanCard.id !== 'root') {
          var scRect = scanCard.getBoundingClientRect ? scanCard.getBoundingClientRect() : null;
          if (scRect && scRect.height >= 48 && scRect.height <= 360 && scRect.width >= 180) {
            var scCs = window.getComputedStyle ? window.getComputedStyle(scanCard) : null;
            var scBd = scCs ? parseColorChannels(scCs.borderColor) : null;
            var scBg = scCs ? parseColorChannels(scCs.backgroundColor) : null;
            var scLum = scBg && scBg.a >= 0.45 ? ((0.2126 * scBg.r + 0.7152 * scBg.g + 0.0722 * scBg.b) / 255) : -1;
            var hasWhiteBox = !window.__vpTheme.isLight && scLum > 0.62;
            if ((scanCard.dataset && scanCard.dataset.vpThemeAdapted === '1') || hasWhiteBox || ((isGreenChannel(scBd) || isGreenChannel(scBg)) && !isAccentGreen)) {
              scanCard.dataset.vpThemeAdapted = '1';
              if (scBd && scBd.a > 0.05) {
                scanCard.style.setProperty('border-color', 'rgba(' + accentRgb + ', 0.36)', 'important');
              }
              if (hasWhiteBox) {
                scanCard.style.setProperty('background-color', 'var(--vp-card-bg, rgba(8, 13, 10, 0.90))', 'important');
                scanCard.style.setProperty('color', '#F5FFF8', 'important');
              } else if (isGreenChannel(scBg)) {
                scanCard.style.setProperty('background-color', 'rgba(' + accentRgb + ', 0.10)', 'important');
              }
              var cardChildren = scanCard.querySelectorAll('span, p, div, svg');
              for (var cc = 0; cc < cardChildren.length; cc++) {
                var childEl = cardChildren[cc];
                if (!childEl || childEl === btn || btn.contains(childEl)) continue;
                var cCs = window.getComputedStyle ? window.getComputedStyle(childEl) : null;
                var cFg = cCs ? parseColorChannels(cCs.color) : null;
                var cBg = cCs ? parseColorChannels(cCs.backgroundColor) : null;
                var cBgLum = cBg && cBg.a >= 0.45 ? ((0.2126 * cBg.r + 0.7152 * cBg.g + 0.0722 * cBg.b) / 255) : -1;
                if (!window.__vpTheme.isLight && cBgLum > 0.65) {
                  childEl.dataset.vpThemeBgAdapted = '1';
                  childEl.style.setProperty('background-color', 'rgba(' + accentRgb + ', 0.14)', 'important');
                  childEl.style.setProperty('color', '#F5FFF8', 'important');
                } else if ((childEl.dataset && childEl.dataset.vpThemeAdapted === '1') || (isGreenChannel(cFg) && !isAccentGreen)) {
                  childEl.dataset.vpThemeAdapted = '1';
                  childEl.style.setProperty('color', accentCss, 'important');
                }
                if ((childEl.dataset && childEl.dataset.vpThemeBgAdapted === '1') || (isGreenChannel(cBg) && !isAccentGreen)) {
                  childEl.dataset.vpThemeBgAdapted = '1';
                  childEl.style.setProperty('background-color', accentCss, 'important');
                }
              }
              break;
            }
          }
          scanCard = scanCard.parentElement;
        }
      }
    };

    var getSystemBottomInsetPx = function() {
      var probe = document.getElementById('vp-safe-bottom-probe');
      if (!probe) {
        probe = document.createElement('div');
        probe.id = 'vp-safe-bottom-probe';
        probe.style.cssText = 'position:fixed;bottom:0;left:0;height:env(safe-area-inset-bottom, 0px);width:0;pointer-events:none;visibility:hidden;';
        var targetParent = document.body || document.documentElement;
        if (targetParent) targetParent.appendChild(probe);
      }
      var envBottom = (probe && probe.getBoundingClientRect) ? probe.getBoundingClientRect().height : 0;
      var nativeBottom = Number(window.__vpSafeBottomDp) || 0;
      return Math.max(envBottom, nativeBottom);
    };

    var applyVerticalLift = function(el, liftPx) {
      if (!el || !el.style) return;
      var usesTranslateProp = 'translate' in el.style;
      if (liftPx > 0) {
        el.dataset.vpLiftPx = String(liftPx);
        if (usesTranslateProp) {
          el.style.setProperty('translate', '0px -' + liftPx + 'px');
        } else {
          el.style.setProperty('transform', 'translate3d(0, -' + liftPx + 'px, 0)');
        }
      } else {
        el.dataset.vpLiftPx = '0';
        if (usesTranslateProp) {
          el.style.removeProperty('translate');
        } else {
          el.style.removeProperty('transform');
        }
      }
    };

    var enforceBottomNavClearance = function(bottomNav) {
      var navEl = bottomNav && bottomNav.el;
      if (!navEl || !navEl.getBoundingClientRect) return;
      var vh = window.innerHeight || 800;
      var sysBottom = getSystemBottomInsetPx();

      var liftTarget = navEl;
      var navPos = window.getComputedStyle ? window.getComputedStyle(navEl).position : '';
      if (navPos !== 'fixed' && navPos !== 'sticky') {
        var cur = navEl.parentElement;
        while (cur && cur !== document.body && cur !== document.documentElement && cur.id !== 'root') {
          var pPos = window.getComputedStyle ? window.getComputedStyle(cur).position : '';
          var pr = cur.getBoundingClientRect ? cur.getBoundingClientRect() : null;
          if ((pPos === 'fixed' || pPos === 'sticky') && pr && pr.height <= 190 && pr.top >= vh * 0.55) {
            liftTarget = cur;
            break;
          }
          cur = cur.parentElement;
        }
      }

      var prevLift = Number(liftTarget.dataset.vpLiftPx || 0) || 0;
      var curRect = navEl.getBoundingClientRect();
      var naturalBottom = curRect.bottom + prevLift;
      var naturalTop = curRect.top + prevLift;

      var neededLift = 0;
      if (sysBottom > 0.5) {
        var desiredMaxBottom = vh - sysBottom - 6;
        if (naturalBottom > desiredMaxBottom) {
          neededLift = Math.ceil(naturalBottom - desiredMaxBottom);
        }
      }

      applyVerticalLift(liftTarget, neededLift);

      var liftedNavTop = naturalTop - neededLift;
      var minis = document.querySelectorAll('.vp-slim-miniplayer');
      for (var m = 0; m < minis.length; m++) {
        var miniEl = minis[m];
        if (!miniEl || liftTarget.contains(miniEl)) continue;
        var prevMiniLift = Number(miniEl.dataset.vpLiftPx || 0) || 0;
        var mr = miniEl.getBoundingClientRect();
        var naturalMiniBottom = mr.bottom + prevMiniLift;
        var miniLift = 0;
        if (neededLift > 0 && naturalMiniBottom > liftedNavTop - 6) {
          miniLift = Math.ceil(naturalMiniBottom - (liftedNavTop - 6));
        }
        applyVerticalLift(miniEl, miniLift);
      }

      var effectiveNavHeight = Math.max(Math.round(curRect.height), Math.round(vh - liftedNavTop));
      docEl.style.setProperty('--vp-nav-height', effectiveNavHeight + 'px');
    };

    var enforceTopSafeArea = function() {
      var safeTop = Number(window.__vpSafeTopDp) || 0;
      if (safeTop <= 0) {
        safeTop = parseFloat(getComputedStyle(docEl).getPropertyValue('--vp-safe-top')) || 0;
      }
      if (safeTop <= 0) return;
      var minTop = safeTop + 16;

      var topNodes = document.querySelectorAll('#root h1, #root h2, #root h3, #root header, #root main > div:first-child, #root button, #root [class*="rounded" i]');
      var topmostEl = null;
      var topmostY = 9999;
      for (var i = 0; i < topNodes.length; i++) {
        var n = topNodes[i];
        if (!n || (n.closest && (n.closest('#vp-song-info-backdrop') || n.closest('#vp-device-library-card') || n.closest('#vp-ui-scale-settings-card') || n.closest('#vp-fallback-bottom-nav')))) continue;
        if (cachedNavEl && (n === cachedNavEl || cachedNavEl.contains(n))) continue;
        var r = n.getBoundingClientRect ? n.getBoundingClientRect() : null;
        if (!r || r.width < 16 || r.height < 12) continue;
        if (r.top >= -12 && r.top < 180 && r.top < topmostY) {
          topmostY = r.top;
          topmostEl = n;
        }
      }

      if (!topmostEl || topmostY >= minTop - 2) return;

      var cur = topmostEl;
      var appliedTarget = null;
      while (cur && cur !== document.body && cur !== document.documentElement) {
        var pos = window.getComputedStyle ? window.getComputedStyle(cur).position : '';
        if (pos === 'fixed' || pos === 'sticky' || pos === 'absolute') {
          var cr = cur.getBoundingClientRect ? cur.getBoundingClientRect() : null;
          if (cr && cr.top < minTop) {
            appliedTarget = cur;
            break;
          }
        }
        cur = cur.parentElement;
      }

      var emptyCheck = (document.body && document.body.innerText || '').toLowerCase();
      var inSettingsNow = typeof isSettingsView === 'function' && isSettingsView();
      var isEmptyOnboarding = !inSettingsNow && (emptyCheck.indexOf('load local audio') !== -1 || emptyCheck.indexOf('pick local audio') !== -1);

      if (!appliedTarget) {
        if (isEmptyOnboarding) {
          var wrapper = topmostEl.parentElement;
          while (wrapper && wrapper.parentElement && wrapper.parentElement.id !== 'root' && wrapper.parentElement !== document.body) {
            var wr = wrapper.parentElement.getBoundingClientRect ? wrapper.parentElement.getBoundingClientRect() : null;
            if (!wr || wr.height > (window.innerHeight || 800) * 0.85) break;
            wrapper = wrapper.parentElement;
          }
          appliedTarget = document.querySelector('#root > div') || wrapper || document.getElementById('root');
        } else if (inSettingsNow && typeof findSettingsRoot === 'function') {
          appliedTarget = findSettingsRoot() || document.querySelector('#root > div') || document.querySelector('main') || document.getElementById('root');
        } else {
          appliedTarget = document.querySelector('#root > div') || document.querySelector('main') || document.getElementById('root');
        }
      }

      if (appliedTarget && !appliedTarget.classList.contains('vp-top-safe-clearance')) {
        appliedTarget.classList.add('vp-top-safe-clearance');
      } else if (appliedTarget) {
        var innerScroll = document.querySelector('main') || document.querySelector('#root > div > div');
        if (innerScroll && innerScroll !== appliedTarget && !innerScroll.classList.contains('vp-top-safe-clearance')) {
          var mr = innerScroll.getBoundingClientRect ? innerScroll.getBoundingClientRect() : null;
          if (mr && mr.top < minTop) {
            innerScroll.classList.add('vp-top-safe-clearance');
          }
        }
      }

      var checkRect = topmostEl.getBoundingClientRect ? topmostEl.getBoundingClientRect() : null;
      if (checkRect && checkRect.top < minTop - 2) {
        var targetPadEl = document.querySelector('#root > div > div') || document.querySelector('#root > div');
        if (targetPadEl && !targetPadEl.classList.contains('vp-top-safe-clearance')) {
          targetPadEl.classList.add('vp-top-safe-clearance');
        }
        var postRect = topmostEl.getBoundingClientRect ? topmostEl.getBoundingClientRect() : null;
        if (isEmptyOnboarding && postRect && postRect.top < minTop - 2) {
          var extraGap = Math.ceil(minTop - postRect.top + 8);
          var prevMt = parseFloat(topmostEl.dataset.vpExtraTopMt || '0') || 0;
          var nextMt = Math.min(96, prevMt + extraGap);
          topmostEl.dataset.vpExtraTopMt = String(nextMt);
          topmostEl.style.setProperty('margin-top', nextMt + 'px', 'important');
        }
      }
    };

    var enforceEdgeToEdgeShell = function() {
      var vh = window.innerHeight || 800;
      var vw = window.innerWidth || 380;
      var inSettingsNow = typeof isSettingsView === 'function' && isSettingsView();
      var settingsRoot = inSettingsNow && typeof findSettingsRoot === 'function' ? findSettingsRoot() : null;
      var containers = document.querySelectorAll('#root > div, #root > div > div, #root > div > div > div, #root > div > div > div > div, #root > div > div > div > div > div, #root main, #root main > div, #root section, #app > div, #app > div > div, body > div');
      var appliedShell = false;
      for (var i = 0; i < containers.length; i++) {
        var el = containers[i];
        if (!el || el.id === 'vp-song-info-backdrop' || el.id === 'vp-device-library-card' || el.id === 'vp-ui-scale-settings-card' || el.id === 'vp-safe-bottom-probe' || el.id === 'vp-fallback-bottom-nav') continue;
        if (settingsRoot && el === settingsRoot) continue;
        if (cachedNavEl && (el === cachedNavEl || (el.contains(cachedNavEl) && el.getBoundingClientRect().height <= 180))) continue;
        if (!el.getBoundingClientRect) continue;
        var rect = el.getBoundingClientRect();
        if (rect.height < vh * 0.62 || rect.width < vw * 0.58) continue;

        if (!appliedShell) {
          el.classList.add('vp-edge-to-edge-shell');
          appliedShell = true;
        } else {
          el.classList.add('vp-edge-to-edge-inner');
        }
      }
      var mainEl = document.querySelector('main');
      if (mainEl) {
        mainEl.classList.add('vp-content-bottom-clear');
      }
      enforceTopSafeArea();
    };

    var lastFullBadgeScan = 0;
    var hideNetlifyBadges = function(forceTextScan) {
      var directMatches = document.querySelectorAll(
        '[data-netlify-badge], #netlify-badge, .netlify-badge, #netlify-drawer, [data-netlify-drawer], ' +
        'iframe[src*="netlify" i], iframe[title*="netlify" i], a[href*="netlify.com"], ' +
        'img[alt*="Netlify" i], [aria-label*="Powered by Netlify" i]'
      );
      for (var d = 0; d < directMatches.length; d++) {
        hideEl(directMatches[d]);
      }

      var now = Date.now();
      if (!forceTextScan && now - lastFullBadgeScan < 2000) return;
      lastFullBadgeScan = now;

      var leafCandidates = document.querySelectorAll('a, footer, aside, [class*="badge" i], [id*="badge" i], body > div > div');
      for (var i = 0; i < leafCandidates.length; i++) {
        var el = leafCandidates[i];
        if (!el || el.id === 'root' || el.id === 'app' || el.id === 'vp-song-info-backdrop' || el.id === 'vp-device-library-card' || el.id === 'vp-fallback-bottom-nav') continue;
        if (el.closest && (el.closest('#vp-song-info-backdrop') || el.closest('#vp-device-library-card') || el.closest('#vp-fallback-bottom-nav'))) continue;
        var rawText = (el.innerText || el.textContent || '').replace(/\s+/g, ' ').trim();
        if (!rawText || rawText.length > 72) continue;
        if (rawText.toLowerCase().indexOf('powered by netlify') !== -1) {
          var rect = el.getBoundingClientRect ? el.getBoundingClientRect() : null;
          if (!rect || rect.height <= 110) {
            hideEl(el);
          }
        }
      }
    };

    var restoreHiddenEqualizer = function(el) {
      if (!el || !el.style) return;
      if (el.dataset) {
        delete el.dataset.vpHiddenEq;
        delete el.dataset.vpHidden;
      }
      el.style.removeProperty('display');
      el.style.removeProperty('visibility');
      el.style.removeProperty('opacity');
      el.style.removeProperty('pointer-events');
    };

    var removeDuplicateEqualizerEntries = function() {
      var inSettings = typeof isSettingsView === 'function' ? isSettingsView() : false;
      var previouslyHidden = document.querySelectorAll('[data-vp-hidden-eq="1"]');
      if (inSettings) {
        for (var p = 0; p < previouslyHidden.length; p++) {
          var prevEl = previouslyHidden[p];
          var inFloatingMenu = !!(prevEl.closest && prevEl.closest('[role="menu"], [class*="dropdown" i], [class*="popover" i]'));
          if (!inFloatingMenu) {
            restoreHiddenEqualizer(prevEl);
          }
        }
      }

      var candidates = document.querySelectorAll('button, [role="button"], [role="menuitem"], [role="option"], a, li');
      for (var i = 0; i < candidates.length; i++) {
        var el = candidates[i];
        if (!el || !el.getBoundingClientRect) continue;
        if (el.closest && (
          el.closest('#vp-song-info-backdrop') ||
          el.closest('#vp-device-library-card') ||
          el.closest('#vp-ui-scale-settings-card') ||
          el.closest('#vp-fallback-bottom-nav')
        )) continue;
        if (cachedNavEl && (el === cachedNavEl || cachedNavEl.contains(el))) continue;

        var txt = (el.innerText || el.textContent || '').replace(/\s+/g, ' ').trim().toLowerCase();
        var aria = (el.getAttribute('aria-label') || el.getAttribute('title') || '').trim().toLowerCase();
        var isEqMatch = (txt && txt.length <= 36 && (
          txt === 'equalizer' || txt === 'audio equalizer' || txt === 'open equalizer' ||
          txt === 'eq' || /^equalizer\b/.test(txt)
        )) || aria.indexOf('equalizer') !== -1;

        if (!isEqMatch) continue;

        var rect = el.getBoundingClientRect();
        if (rect.height > 110) continue;

        var inMenuPopup = !!(el.closest && el.closest('[role="menu"], [class*="dropdown" i], [class*="popover" i]'));
        if (!inSettings || inMenuPopup) {
          el.dataset.vpHiddenEq = '1';
          hideEl(el);
        }
      }
    };

    var cachedNavEl = null;
    var cachedNavTop = 0;
    var removeFallbackBottomNav = function() {
      var fb = document.getElementById('vp-fallback-bottom-nav');
      if (fb && fb.parentElement) fb.parentElement.removeChild(fb);
    };
    var renderFallbackBottomNav = function() {
      var existing = document.getElementById('vp-fallback-bottom-nav');
      var isLight = isPageLightMode();
      if (!existing) {
        existing = document.createElement('nav');
        existing.id = 'vp-fallback-bottom-nav';
        existing.setAttribute('aria-label', 'Primary navigation');
        var tabs = [
          { id: 'play', label: 'Play', active: true, svg: '<svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><polygon points="19 5 5 12 19 19 19 5"></polygon></svg>' },
          { id: 'playlists', label: 'Playlists', active: false, svg: '<svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><line x1="8" y1="6" x2="21" y2="6"></line><line x1="8" y1="12" x2="21" y2="12"></line><line x1="8" y1="18" x2="21" y2="18"></line><line x1="3" y1="6" x2="3.01" y2="6"></line><line x1="3" y1="12" x2="3.01" y2="12"></line><line x1="3" y1="18" x2="3.01" y2="18"></line></svg>' },
          { id: 'library', label: 'Library', active: false, svg: '<svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M4 19.5v-15"></path><path d="M9 19.5v-15"></path><path d="M14 4.5l4 15"></path></svg>' },
          { id: 'community', label: 'Community', active: false, svg: '<svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M16 21v-2a4 4 0 0 0-4-4H6a4 4 0 0 0-4 4v2"></path><circle cx="9" cy="7" r="4"></circle><path d="M22 21v-2a4 4 0 0 0-3-3.87"></path><path d="M16 3.13a4 4 0 0 1 0 7.75"></path></svg>' }
        ];
        for (var i = 0; i < tabs.length; i++) {
          (function(tab) {
            var btn = document.createElement('button');
            btn.type = 'button';
            btn.className = 'vp-fb-nav-tab';
            btn.setAttribute('data-vp-fb-tab', tab.id);
            if (tab.active) btn.setAttribute('data-vp-active', '1');
            btn.innerHTML = tab.svg + '<span>' + tab.label + '</span>';
            btn.addEventListener('click', function() {
              var all = existing.querySelectorAll('.vp-fb-nav-tab');
              for (var k = 0; k < all.length; k++) all[k].removeAttribute('data-vp-active');
              btn.setAttribute('data-vp-active', '1');
              if (tab.id === 'library' && window.VaultPlayAndroid) {
                var st = window.__vpLibraryState || {};
                if (!st.hasPermission && window.VaultPlayAndroid.requestAudioPermission) {
                  window.VaultPlayAndroid.requestAudioPermission();
                } else if (window.VaultPlayAndroid.rescanMusic) {
                  window.VaultPlayAndroid.rescanMusic();
                }
              }
            });
            existing.appendChild(btn);
          })(tabs[i]);
        }
        document.body.appendChild(existing);
      }
      if (isLight) existing.setAttribute('data-vp-light', '1');
      else existing.removeAttribute('data-vp-light');
      var r = existing.getBoundingClientRect();
      return { el: existing, top: r.top, height: r.height };
    };
    var lockBottomNavPosition = function(navEl) {
      if (!navEl || !navEl.getBoundingClientRect) return;
      var vh = window.innerHeight || 800;
      var cs = window.getComputedStyle ? window.getComputedStyle(navEl) : null;
      var pos = cs ? cs.position : '';
      var prevLift = Number(navEl.dataset.vpLiftPx || 0) || 0;
      var nr = navEl.getBoundingClientRect();
      var naturalBottom = nr.bottom + prevLift;
      var isParentFixed = false;
      if (pos !== 'fixed') {
    var untrapFixedNavAncestors = function(navEl) {
      if (!navEl) return;
      var p = navEl.parentElement;
      while (p && p !== document.body && p !== document.documentElement) {
        if (p.classList) {
          p.classList.remove('vp-screen-enter-fwd', 'vp-screen-enter-back', 'vp-screen-enter-up');
        }
        var pCs = window.getComputedStyle ? window.getComputedStyle(p) : null;
        if (pCs) {
          var tr = pCs.transform || 'none';
          var tl = pCs.translate || 'none';
          var fl = pCs.filter || 'none';
          var bf = pCs.backdropFilter || pCs.webkitBackdropFilter || 'none';
          var pr = pCs.perspective || 'none';
          var ct = pCs.contain || 'none';
          var wc = pCs.willChange || 'auto';
          if (tr !== 'none' || tl !== 'none' || fl !== 'none' || bf !== 'none' || pr !== 'none' || ct !== 'none' || (wc !== 'auto' && wc.indexOf('transform') !== -1)) {
            p.classList.add('vp-nav-untrap-ancestor');
          }
        }
        p = p.parentElement;
      }
    };

    var getLiveActiveTabName = function(navEl) {
      if (!navEl) return lastActiveTabName || '';
      var tabs = navEl.querySelectorAll('button, a, [role="tab"]');
      for (var i = 0; i < tabs.length; i++) {
        var t = tabs[i];
        var ariaCurrent = t.getAttribute('aria-current');
        var ariaSelected = t.getAttribute('aria-selected');
        var vpActive = t.getAttribute('data-vp-active');
        var cls = (t.className || '').toString().toLowerCase();
        var tCs = window.getComputedStyle ? window.getComputedStyle(t) : null;
        var color = tCs ? tCs.color : '';
        var tBgColor = tCs ? tCs.backgroundColor : '';
        if (ariaCurrent === 'page' || ariaSelected === 'true' || vpActive === '1' ||
            cls.indexOf('active') !== -1 || cls.indexOf('selected') !== -1 ||
            isVividColor(parseColorChannels(color)) || isVividColor(parseColorChannels(tBgColor))) {
          var name = (t.innerText || '').trim().toLowerCase();
          if (name) {
            lastActiveTabName = name;
            return name;
          }
        }
      }
      return lastActiveTabName || '';
    };

    var lockBottomNavPosition = function(navEl) {
      if (!navEl || !navEl.getBoundingClientRect) return;
      untrapFixedNavAncestors(navEl);
      var vh = window.innerHeight || 800;
      var activeTab = getLiveActiveTabName(navEl);
      if (activeTab !== 'play') {
        navEl.classList.remove('vp-locked-bottom-nav-pin');
      }
      var cs = window.getComputedStyle ? window.getComputedStyle(navEl) : null;
      var pos = cs ? cs.position : '';
      var prevLift = Number(navEl.dataset.vpLiftPx || 0) || 0;
      var nr = navEl.getBoundingClientRect();
      var naturalBottom = nr.bottom + prevLift;

      if ((activeTab === 'playlists' || activeTab === 'library' || activeTab === 'community') && naturalBottom > vh * 0.85 && (vh - naturalBottom) <= 36) {
        var refBottom = Math.max(6, Math.min(24, Math.round(vh - naturalBottom)));
        var refSide = Math.max(8, Math.min(24, Math.round(nr.left)));
        window.__vpRefNavBottomPx = refBottom;
        window.__vpRefNavSidePx = refSide;
        docEl.style.setProperty('--vp-locked-nav-bottom', refBottom + 'px');
        docEl.style.setProperty('--vp-locked-nav-side', refSide + 'px');
      }

      var isParentFixed = false;
      if (pos !== 'fixed') {
        var p = navEl.parentElement;
        while (p && p !== document.body && p !== document.documentElement && p.id !== 'root') {
          var pCs = window.getComputedStyle ? window.getComputedStyle(p) : null;
          var pr = p.getBoundingClientRect ? p.getBoundingClientRect() : null;
          if (pCs && pCs.position === 'fixed' && pr && pr.height <= 190 && pr.top >= vh * 0.55) {
            isParentFixed = true;
            break;
          }
          p = p.parentElement;
        }
      }
      if ((!isParentFixed && pos !== 'fixed') || naturalBottom < vh - 24 || nr.top < vh * 0.62 || activeTab === 'play') {
        navEl.classList.add('vp-locked-bottom-nav-pin');
      }
    };
    var findBottomNav = function() {
      var vh = window.innerHeight || 800;
      var vw = window.innerWidth || 380;
      if (cachedNavEl && document.contains(cachedNavEl) && cachedNavEl.getBoundingClientRect) {
        var cr = cachedNavEl.getBoundingClientRect();
        if (cr.height >= 40 && cr.height <= 145 && cr.width >= vw * 0.60) {
          removeFallbackBottomNav();
          lockBottomNavPosition(cachedNavEl);
          cr = cachedNavEl.getBoundingClientRect();
          cachedNavTop = cr.top;
          docEl.style.setProperty('--vp-nav-height', Math.round(cr.height) + 'px');
          return { el: cachedNavEl, top: cachedNavTop, height: cr.height };
        }
      }
      var candidates = document.querySelectorAll('nav, footer, div');
      var bestEl = null;
      var bestHeight = 9999;
      for (var i = 0; i < candidates.length; i++) {
        var el = candidates[i];
        if (!el.getBoundingClientRect || el.id === 'vp-song-info-backdrop' || el.id === 'vp-device-library-card' || el.id === 'vp-ui-scale-settings-card' || el.id === 'vp-safe-bottom-probe' || el.id === 'vp-fallback-bottom-nav') continue;
        var rect = el.getBoundingClientRect();
        if (rect.height < 40 || rect.height > 145 || rect.width < vw * 0.60) continue;
        var txt = (el.innerText || '').toLowerCase();
        if (txt.indexOf('play') !== -1 && txt.indexOf('playlists') !== -1 &&
            txt.indexOf('library') !== -1 && txt.indexOf('community') !== -1 && txt.length <= 120) {
          if (rect.height <= bestHeight) {
            bestEl = el;
            bestHeight = rect.height;
          }
        }
      }
      cachedNavEl = bestEl;
      if (bestEl) {
        removeFallbackBottomNav();
        lockBottomNavPosition(bestEl);
        var finalRect = bestEl.getBoundingClientRect();
        cachedNavTop = finalRect.top;
        docEl.style.setProperty('--vp-nav-height', Math.round(finalRect.height) + 'px');
        return { el: bestEl, top: finalRect.top, height: finalRect.height };
      }
      return renderFallbackBottomNav();
    };

    var lastActiveTabIdx = -1;
    var lastActiveTabName = '';
    var triggerScreenTransition = function(direction, bottomNavEl) {
      var rootEl = document.getElementById('root') || document.getElementById('app') || document.body;
      if (!rootEl) return;
      var candidates = rootEl.querySelectorAll('main, section, [role="tabpanel"], #root > div > div');
      var target = null;
      var vh = window.innerHeight || 800;
      for (var i = 0; i < candidates.length; i++) {
        var c = candidates[i];
        if (!c || c === bottomNavEl || (bottomNavEl && c.contains(bottomNavEl))) continue;
        if (c.id === 'vp-song-info-backdrop' || c.classList.contains('vp-slim-miniplayer')) continue;
        var r = c.getBoundingClientRect ? c.getBoundingClientRect() : null;
        if (r && r.height >= vh * 0.45 && r.width >= (window.innerWidth || 360) * 0.8) {
          target = c;
          break;
        }
      }
      if (!target) return;
      target.classList.remove('vp-screen-enter-fwd', 'vp-screen-enter-back', 'vp-screen-enter-up');
      void target.offsetWidth;
      var cls = direction > 0 ? 'vp-screen-enter-fwd' : (direction < 0 ? 'vp-screen-enter-back' : 'vp-screen-enter-up');
      target.classList.add(cls);
      setTimeout(function() {
        if (target && target.classList) {
          target.classList.remove('vp-screen-enter-fwd', 'vp-screen-enter-back', 'vp-screen-enter-up');
        }
      }, 240);
    };

    var enhanceBottomNavTabs = function(bottomNav) {
      var navEl = bottomNav && bottomNav.el;
      if (!navEl) return;
      var staleIndicator = document.getElementById('vp-nav-indicator');
      if (staleIndicator && staleIndicator.parentElement) {
        staleIndicator.parentElement.removeChild(staleIndicator);
      }
      var tabs = navEl.querySelectorAll('button, a, [role="tab"]');
      if (!tabs || tabs.length < 2) return;

      var activeIdx = -1;
      for (var i = 0; i < tabs.length; i++) {
        var t = tabs[i];
        var ariaCurrent = t.getAttribute('aria-current');
        var ariaSelected = t.getAttribute('aria-selected');
        var cls = (t.className || '').toString().toLowerCase();
        var tCs = window.getComputedStyle ? window.getComputedStyle(t) : null;
        var color = tCs ? tCs.color : '';
        var tBgColor = tCs ? tCs.backgroundColor : '';
        if (ariaCurrent === 'page' || ariaSelected === 'true' ||
            cls.indexOf('active') !== -1 || cls.indexOf('selected') !== -1 ||
            isVividColor(parseColorChannels(color)) || isVividColor(parseColorChannels(tBgColor))) {
          activeIdx = i;
          lastActiveTabName = (t.innerText || '').trim().toLowerCase();
        }
        if (!t.dataset.vpTabBound) {
          t.dataset.vpTabBound = '1';
          (function(idx, tabEl) {
            tabEl.addEventListener('click', function() {
              var dir = lastActiveTabIdx >= 0 ? (idx - lastActiveTabIdx) : 0;
              lastActiveTabIdx = idx;
              lastActiveTabName = (tabEl.innerText || '').trim().toLowerCase();
              requestAnimationFrame(function() {
                triggerScreenTransition(dir, navEl);
                setTimeout(function() { applyStructuralEnhancements(true); }, 60);
              });
            }, { passive: true });
          })(i, t);
        }
      }

      if (activeIdx >= 0) {
        lastActiveTabIdx = activeIdx;
      }
    };

    var enhanceMiniPlayer = function(bottomNav) {
      var vw = window.innerWidth || 400;
      var navTop = bottomNav.top;
      var candidates = document.querySelectorAll('div, section, aside');
      for (var i = 0; i < candidates.length; i++) {
        var el = candidates[i];
        if (el === bottomNav.el || (bottomNav.el && el.contains(bottomNav.el))) continue;
        if (el.id === 'vp-nav-indicator' || el.id === 'vp-song-info-backdrop' || el.id === 'vp-device-library-card' || el.id === 'vp-ui-scale-settings-card' || el.id === 'vp-safe-bottom-probe') continue;
        if (!el.getBoundingClientRect) continue;
        var rect = el.getBoundingClientRect();
        if (rect.height < 40 || rect.height > 135) continue;
        if (rect.width < vw * 0.75) continue;
        if (rect.bottom > navTop + 24 || rect.bottom < navTop - 120) continue;

        var stylePos = window.getComputedStyle ? window.getComputedStyle(el).position : '';
        var parentPos = (el.parentElement && window.getComputedStyle) ? window.getComputedStyle(el.parentElement).position : '';
        if (stylePos !== 'fixed' && stylePos !== 'sticky' && parentPos !== 'fixed' && parentPos !== 'sticky') {
          continue;
        }

        var btns = el.querySelectorAll('button');
        if (btns.length < 1 || btns.length > 5) continue;

        el.classList.add('vp-slim-miniplayer');

        var queueTrigger = el.querySelector('[aria-label*="queue" i]');
        var children = el.querySelectorAll('button, span, div, p, small');
        for (var j = 0; j < children.length; j++) {
          var child = children[j];
          var txt = (child.innerText || child.textContent || '').replace(/\s+/g, ' ').trim().toLowerCase();
          if (txt === 'queue') {
            if (!queueTrigger) {
              queueTrigger = child.closest('button') || child;
            }
            hideEl(child);
          } else if (txt === '' && child.children.length === 0 && child.getBoundingClientRect) {
            var cr = child.getBoundingClientRect();
            if (cr.width >= 20 && cr.width <= 84 && cr.height >= 2 && cr.height <= 9) {
              hideEl(child);
            }
          }
        }

        if (queueTrigger && !el.dataset.vpQueueBound) {
          el.dataset.vpQueueBound = '1';
          el.addEventListener('click', function(ev) {
            var target = ev.target;
            if (!target) return;
            var clickedBtn = target.closest && target.closest('button');
            if (clickedBtn && clickedBtn !== queueTrigger && el.contains(clickedBtn)) {
              return;
            }
            if (typeof queueTrigger.click === 'function') {
              queueTrigger.click();
            }
          }, false);
        }
      }
    };

    var formatSecs = function(sec) {
      if (!isFinite(sec) || sec <= 0) return '';
      var m = Math.floor(sec / 60);
      var s = Math.floor(sec % 60);
      return m + ':' + (s < 10 ? '0' : '') + s;
    };

    var isExtraMetaSegment = function(seg) {
      var s = (seg || '').replace(/\u2026|\.\.\./g, '').trim().toLowerCase();
      if (!s) return true;
      if (s.indexOf('local recording') !== -1 || s.indexOf('local file') !== -1) return true;
      if (/^\d+(\.\d+)?x$/.test(s)) return true;
      if (/^\d+s\s*(fad|crossfad)/i.test(s)) return true;
      if (/^(mp3|wav|flac|m4a|aac|ogg|opus|webm)$/.test(s)) return true;
      if (/^\d+\s*kbps$/.test(s)) return true;
      return false;
    };

    var lookupScannedTrack = function(titleHint) {
      var tracks = (window.__vpLibraryState && window.__vpLibraryState.tracks) ? window.__vpLibraryState.tracks : [];
      var norm = (titleHint || '').trim().toLowerCase();
      if (!norm) return null;
      for (var i = 0; i < tracks.length; i++) {
        var tr = tracks[i];
        var t = (tr.title || '').trim().toLowerCase();
        if (t === norm || norm.indexOf(t) !== -1 || t.indexOf(norm) !== -1) {
          return tr;
        }
      }
      return null;
    };

    var lookupStoredTrack = function(titleHint) {
      var result = {};
      try {
        var normTitle = (titleHint || '').trim().toLowerCase();
        for (var i = 0; i < localStorage.length; i++) {
          var raw = localStorage.getItem(localStorage.key(i));
          if (!raw || (raw[0] !== '{' && raw[0] !== '[')) continue;
          var parsed = JSON.parse(raw);
          var stack = Array.isArray(parsed) ? parsed.slice() : [parsed];
          while (stack.length > 0) {
            var item = stack.shift();
            if (!item || typeof item !== 'object') continue;
            if (Array.isArray(item)) {
              for (var k = 0; k < item.length; k++) stack.push(item[k]);
              continue;
            }
            var t = (item.title || item.name || item.trackTitle || '').toString().trim().toLowerCase();
            if (normTitle && t === normTitle) {
              return item;
            }
            for (var prop in item) {
              if (item[prop] && typeof item[prop] === 'object') {
                stack.push(item[prop]);
              }
            }
          }
        }
      } catch (_) {}
      return result;
    };

    var openSongInfoModal = function(info, mode) {
      var existing = document.getElementById('vp-song-info-backdrop');
      if (existing && existing.parentElement) existing.parentElement.removeChild(existing);

      var backdrop = document.createElement('div');
      backdrop.id = 'vp-song-info-backdrop';
      backdrop.setAttribute('role', 'dialog');
      backdrop.setAttribute('aria-modal', 'true');

      var lightModal = isPageLightMode();
      var th = window.__vpTheme || { accentCss: '#00FF66', accentRgb: '16, 185, 129', contrast: '#040604' };
      var card = document.createElement('div');
      card.id = 'vp-song-info-card';
      if (lightModal) card.setAttribute('data-vp-light', '1');

      var header = document.createElement('div');
      header.style.cssText = 'display:flex;align-items:center;justify-content:space-between;margin-bottom:14px;padding-bottom:10px;border-bottom:1px solid rgba(' + th.accentRgb + ',0.25);';

      var hTitle = document.createElement('div');
      hTitle.textContent = mode === 'artist' ? 'Artist & Song Info' : 'Song Info';
      hTitle.style.cssText = 'font-size:17px;font-weight:700;color:' + th.accentCss + ';letter-spacing:0.2px;';

      var closeBtn = document.createElement('button');
      closeBtn.type = 'button';
      closeBtn.textContent = '✕';
      closeBtn.setAttribute('aria-label', 'Close info');
      closeBtn.style.cssText = 'background:rgba(' + th.accentRgb + ',0.14);color:' + th.accentCss + ';border:1px solid rgba(' + th.accentRgb + ',0.35);border-radius:999px;width:32px;height:32px;font-size:14px;cursor:pointer;display:flex;align-items:center;justify-content:center;';

      header.appendChild(hTitle);
      header.appendChild(closeBtn);
      card.appendChild(header);

      var addRow = function(label, val) {
        if (!val) return;
        var row = document.createElement('div');
        row.style.cssText = 'padding:8px 0;border-bottom:1px solid ' + (lightModal ? 'rgba(0,0,0,0.08)' : 'rgba(255,255,255,0.06)') + ';';
        var lbl = document.createElement('div');
        lbl.textContent = label;
        lbl.style.cssText = 'font-size:11px;text-transform:uppercase;letter-spacing:0.7px;color:' + th.accentCss + ';margin-bottom:2px;font-weight:600;';
        var v = document.createElement('div');
        v.textContent = val;
        v.style.cssText = 'font-size:14px;color:' + (lightModal ? '#08120B' : '#F5FFF8') + ';word-break:break-word;white-space:pre-wrap;';
        row.appendChild(lbl);
        row.appendChild(v);
        card.appendChild(row);
      };

      addRow('Song Title', info.trackSummary || info.title || 'Unknown Track');
      addRow('Artist', info.artist || 'Unknown Artist');
      if (info.artistDetails) {
        addRow('Artist Details', info.artistDetails);
      }
      addRow('Album', info.album || 'Device Audio');
      addRow('Release Year', info.releaseYear || 'Unknown');
      addRow('Genre', info.genre || 'Unknown');
      addRow('Duration', info.duration || '—');
      addRow('Format / Bitrate', info.techDetails || 'Local Audio');
      addRow('File Path / Location', info.source || info.folder || 'Device Storage');

      if (info.playCount !== undefined && info.playCount !== null) {
        addRow('Play Count', String(info.playCount));
      }
      if (info.notes) {
        addRow('Lyrics / Notes', info.notes);
      }

      backdrop.appendChild(card);
      document.body.appendChild(backdrop);

      var isClosing = false;
      var closeModal = function() {
        if (isClosing) return;
        isClosing = true;
        document.removeEventListener('keydown', onKey);
        backdrop.classList.add('vp-closing');
        setTimeout(function() {
          if (backdrop.parentElement) backdrop.parentElement.removeChild(backdrop);
        }, 175);
      };
      var onKey = function(ev) {
        if (ev.key === 'Escape') closeModal();
      };
      closeBtn.addEventListener('click', closeModal);
      backdrop.addEventListener('click', function(ev) {
        if (ev.target === backdrop) closeModal();
      });
      document.addEventListener('keydown', onKey);
    };

    var gatherSongInfo = function(playBox, titleText, artistText, extraMetaText) {
      var ms = (navigator.mediaSession && navigator.mediaSession.metadata) ? navigator.mediaSession.metadata : null;
      var resolvedTitle = titleText || (ms && ms.title) || 'Unknown Track';
      var scanned = lookupScannedTrack(resolvedTitle);
      var stored = lookupStoredTrack(resolvedTitle);
      var audioEl = document.querySelector('audio');

      var durationText = '';
      if (audioEl && isFinite(audioEl.duration) && audioEl.duration > 0) {
        durationText = formatSecs(audioEl.duration);
      } else if (scanned && scanned.duration) {
        durationText = scanned.duration;
      } else if (stored.duration) {
        durationText = typeof stored.duration === 'number' ? formatSecs(stored.duration) : String(stored.duration);
      } else if (playBox) {
        var timeMatches = (playBox.innerText || '').match(/\b\d{1,2}:\d{2}\b/g);
        if (timeMatches && timeMatches.length >= 2) {
          durationText = timeMatches[timeMatches.length - 1];
        }
      }

      var resolvedArtist = artistText || (scanned && scanned.artist) || (ms && ms.artist) || stored.artist || 'Unknown Artist';
      var resolvedAlbum = (scanned && scanned.album) || (ms && ms.album) || stored.album || 'Device Audio';

      var yearVal = (scanned && scanned.releaseYear > 0) ? String(scanned.releaseYear)
        : (stored.releaseYear || stored.year || '');
      if (yearVal === 0 || yearVal === '0') yearVal = '';

      var resolvedGenre = (scanned && scanned.genre) || stored.genre || '';
      var artistExtra = [];
      if (scanned && scanned.albumArtist && scanned.albumArtist !== resolvedArtist) {
        artistExtra.push('Album Artist: ' + scanned.albumArtist);
      }
      if (scanned && scanned.composer) {
        artistExtra.push('Composer: ' + scanned.composer);
      }

      var trackSummary = resolvedTitle;
      if (scanned && scanned.trackNumber > 0) {
        trackSummary = '#' + scanned.trackNumber + ' · ' + resolvedTitle;
      }

      var techParts = [];
      if (scanned && scanned.format) techParts.push(scanned.format);
      else if (stored.format || stored.mimeType || stored.codec) techParts.push(stored.format || stored.mimeType || stored.codec);
      else if (extraMetaText) techParts.push(extraMetaText);

      if (scanned && scanned.bitrateKbps > 0) techParts.push(scanned.bitrateKbps + ' kbps');
      if (scanned && scanned.size) techParts.push(scanned.size);

      var folderName = (scanned && scanned.folder) || stored.folder || 'Device Storage';
      var sourcePath = (scanned && (scanned.filePath || scanned.folder)) ||
        stored.filePath || stored.path || stored.fileName || stored.source ||
        (audioEl && audioEl.currentSrc && audioEl.currentSrc.indexOf('blob:') !== 0 ? audioEl.currentSrc : '') ||
        (extraMetaText && extraMetaText.toLowerCase().indexOf('local') !== -1 ? 'Local Recording (Device Storage)' : 'VaultPlay Offline Vault');

      var plays = stored.playCount !== undefined ? stored.playCount :
        (stored.plays !== undefined ? stored.plays : stored.count);

      var notes = stored.lyrics || stored.notes || stored.description || '';

      return {
        title: resolvedTitle,
        artist: resolvedArtist,
        artistDetails: artistExtra.join(' · '),
        album: resolvedAlbum,
        releaseYear: yearVal ? String(yearVal) : '',
        genre: resolvedGenre,
        trackSummary: trackSummary,
        duration: durationText,
        folder: folderName,
        source: sourcePath,
        techDetails: techParts.join(' · '),
        playCount: plays,
        notes: notes
      };
    };

    var bindSongInfoTrigger = function(el, playBox, titleEl, artistTargetEl, titleGuess, artistName, metaRaw, triggerClass, modalMode) {
      if (!el) return;
      el.classList.add(triggerClass);
      el.dataset.vpTitleHint = titleGuess || '';
      el.dataset.vpArtistHint = artistName || '';
      el.dataset.vpExtraMeta = metaRaw || '';
      if (!el.dataset.vpSongInfoBound) {
        el.dataset.vpSongInfoBound = '1';
        el.addEventListener('click', function(ev) {
          ev.stopPropagation();
          var liveTitle = (titleEl && document.contains(titleEl))
            ? (titleEl.innerText || titleEl.textContent || '').replace(/\s+/g, ' ').trim()
            : '';
          var liveArtist = (artistTargetEl && document.contains(artistTargetEl))
            ? (artistTargetEl.innerText || artistTargetEl.textContent || '').replace(/\s+/g, ' ').trim()
            : '';
          var info = gatherSongInfo(
            playBox,
            liveTitle || el.dataset.vpTitleHint || '',
            liveArtist || el.dataset.vpArtistHint || '',
            el.dataset.vpExtraMeta || ''
          );
          openSongInfoModal(info, modalMode);
        }, false);
      }
    };

    var enhancePlayScreenMetadata = function(playBox) {
      if (!playBox) return;

      var allTextEls = playBox.querySelectorAll('p, span, div, h1, h2, h3, h4, small');
      var metaEl = null;
      var metaRaw = '';

      for (var i = 0; i < allTextEls.length; i++) {
        var el = allTextEls[i];
        if (el.dataset && el.dataset.vpArtistClone === '1') continue;
        if (el.closest && el.closest('#vp-song-info-backdrop')) continue;
        if (el.querySelector && el.querySelector('h1, h2, h3, h4, button')) continue;
        if (el.children && el.children.length > 0) {
          var childHasMeta = false;
          for (var c = 0; c < el.children.length; c++) {
            var ct = (el.children[c].innerText || el.children[c].textContent || '').toLowerCase();
            if (ct.indexOf('local recording') !== -1 || /\b\d+(\.\d+)?x\b/.test(ct)) {
              childHasMeta = true;
              break;
            }
          }
          if (childHasMeta) continue;
        }

        var txt = (el.innerText || el.textContent || '').replace(/\s+/g, ' ').trim();
        if (!txt || txt.length > 140) continue;

        var lower = txt.toLowerCase();
        var hasMetaMarker =
          lower.indexOf('local recording') !== -1 ||
          (/\b\d+(\.\d+)?x\b/.test(lower) && txt.indexOf('·') !== -1) ||
          (/\b\d+s\s*fad/i.test(lower));

        if (hasMetaMarker) {
          metaEl = el;
          metaRaw = txt;
          break;
        }
      }

      var titleGuess = '';
      var titleEl = null;
      var headings = playBox.querySelectorAll(
        'h1, h2, h3, [class*="title" i], [class*="font-bold" i], [class*="font-semibold" i], ' +
        '[class*="font-extrabold" i], [class*="text-lg" i], [class*="text-xl" i], [class*="text-2xl" i]'
      );
      for (var h = 0; h < headings.length; h++) {
        var candidate = headings[h];
        if (candidate.closest && (candidate.closest('button') || candidate.closest('#vp-song-info-backdrop'))) continue;
        if (candidate.querySelector && candidate.querySelector('button, input, canvas')) continue;
        var ht = (candidate.innerText || '').replace(/\s+/g, ' ').trim();
        if (ht && ht !== metaRaw && ht.length <= 90 &&
            ht.toLowerCase().indexOf('local recording') === -1 &&
            !/^\d{1,2}:\d{2}$/.test(ht)) {
          titleGuess = ht;
          titleEl = candidate;
          break;
        }
      }

      var artistTargetEl = null;
      var artistName = '';

      if (metaEl) {
        var parts = metaRaw.split('·').map(function(p) { return p.trim(); }).filter(Boolean);
        var nonMetaParts = parts.filter(function(p) { return !isExtraMetaSegment(p); });

        if (nonMetaParts.length > 0) {
          artistName = nonMetaParts.join(' · ');
          hideEl(metaEl);
          var existingClone = metaEl.parentElement && metaEl.parentElement.querySelector('[data-vp-artist-clone="1"]');
          if (!existingClone) {
            existingClone = document.createElement('span');
            existingClone.setAttribute('data-vp-artist-clone', '1');
            existingClone.className = (metaEl.className || '') + ' vp-artist-trigger';
            existingClone.style.cssText = 'display:inline-block;cursor:pointer;';
            metaEl.insertAdjacentElement('afterend', existingClone);
          }
          if (existingClone.textContent !== artistName) {
            existingClone.textContent = artistName;
          }
          artistTargetEl = existingClone;
        } else {
          hideEl(metaEl);
          var prev = metaEl.previousElementSibling;
          if (prev) {
            var prevTxt = (prev.innerText || prev.textContent || '').replace(/\s+/g, ' ').trim();
            if (prevTxt && prevTxt !== titleGuess) {
              artistTargetEl = prev;
              artistName = prevTxt;
            }
          }
        }
      }

      if (!artistTargetEl && titleEl) {
        var checkSibling = function(startNode) {
          var s = startNode ? startNode.nextElementSibling : null;
          while (s) {
            var isHidden = s.style && s.style.display === 'none';
            var isBtn = s.tagName === 'BUTTON' || (s.querySelector && s.querySelector('button'));
            if (!isHidden && !isBtn) {
              var sTxt = (s.innerText || s.textContent || '').replace(/\s+/g, ' ').trim();
              if (sTxt && sTxt.length <= 72 && !/^\d{1,2}:\d{2}$/.test(sTxt)) {
                return { el: s, txt: sTxt };
              }
            }
            s = s.nextElementSibling;
          }
          return null;
        };
        var foundArtist = checkSibling(titleEl) || checkSibling(titleEl.parentElement);
        if (foundArtist) {
          artistTargetEl = foundArtist.el;
          artistName = foundArtist.txt;
        }
      }

      if (titleEl) {
        bindSongInfoTrigger(titleEl, playBox, titleEl, artistTargetEl, titleGuess, artistName, metaRaw, 'vp-title-trigger', 'track');
        var titleRow = titleEl.parentElement;
        if (titleRow && titleRow.parentElement && !titleRow.querySelector('[data-vp-more-btn="1"]')) {
          var existingBtns = titleRow.querySelectorAll('button');
          var hasMoreBtn = false;
          for (var bIdx = 0; bIdx < existingBtns.length; bIdx++) {
            var al = (existingBtns[bIdx].getAttribute('aria-label') || '').toLowerCase();
            var tx = (existingBtns[bIdx].innerText || '').trim();
            if (al.indexOf('more') !== -1 || al.indexOf('option') !== -1 || al.indexOf('menu') !== -1 || al.indexOf('info') !== -1 || tx === '⋮' || tx === '...') {
              hasMoreBtn = true;
              break;
            }
          }
          if (!hasMoreBtn && existingBtns.length >= 1) {
            var moreBtn = document.createElement('button');
            moreBtn.type = 'button';
            moreBtn.className = 'vp-title-more-btn';
            moreBtn.setAttribute('data-vp-more-btn', '1');
            moreBtn.setAttribute('aria-label', 'Track options and info');
            moreBtn.textContent = '⋮';
            moreBtn.addEventListener('click', function(ev) {
              ev.stopPropagation();
              var lt = (titleEl && document.contains(titleEl)) ? (titleEl.innerText || titleEl.textContent || '').replace(/\s+/g, ' ').trim() : titleGuess;
              var la = (artistTargetEl && document.contains(artistTargetEl)) ? (artistTargetEl.innerText || artistTargetEl.textContent || '').replace(/\s+/g, ' ').trim() : artistName;
              openSongInfoModal(gatherSongInfo(playBox, lt, la, metaRaw), 'track');
            });
            titleRow.appendChild(moreBtn);
          }
        }
      }
      if (artistTargetEl) {
        bindSongInfoTrigger(artistTargetEl, playBox, titleEl, artistTargetEl, titleGuess, artistName, metaRaw, 'vp-artist-trigger', 'artist');
      }
    };

    var clearPlayFramelessClasses = function() {
      var hosts = document.querySelectorAll('.vp-play-frameless-host, .vp-play-frameless-ancestor, .vp-play-outer-edge-stripped, .vp-play-shell-expand, .vp-play-inner-card-stripped, .vp-play-root-dark-bg, .vp-play-stack-top-arranged');
      for (var i = 0; i < hosts.length; i++) {
        hosts[i].classList.remove('vp-play-frameless-host', 'vp-play-frameless-ancestor', 'vp-play-outer-edge-stripped', 'vp-play-shell-expand', 'vp-play-inner-card-stripped', 'vp-play-root-dark-bg', 'vp-play-stack-top-arranged');
      }
    };

    var isPlayArtworkBox = function(el, vw, vh) {
      if (!el || el.tagName === 'IMG' || el.tagName === 'SVG') return true;
      var hasControls = !!(el.querySelector && el.querySelector('input[type="range"], [role="slider"], canvas'));
      if (hasControls) return false;
      var btns = el.querySelectorAll ? el.querySelectorAll('button') : [];
      if (btns.length >= 2) return false;
      var r = el.getBoundingClientRect ? el.getBoundingClientRect() : null;
      if (!r || r.height > vh * 0.58) return false;
      var hasVisual = !!(el.querySelector && el.querySelector('img, svg'));
      var txt = (el.innerText || '').trim();
      return (hasVisual && txt.length <= 24) || (r.width >= 100 && r.height >= 100 && Math.abs(r.width - r.height) <= 40 && btns.length === 0 && txt.length <= 24);
    };

    var stripPlayStrayMarksAndPatches = function(playRoot, bottomNavEl, vw, vh) {
      if (!playRoot) return;
      var nodes = playRoot.querySelectorAll('div, section, article, hr, span');
      for (var i = 0; i < nodes.length; i++) {
        var el = nodes[i];
        if (!el || el === bottomNavEl || (bottomNavEl && (el.contains(bottomNavEl) || bottomNavEl.contains(el)))) continue;
        if (el.id === 'vp-song-info-backdrop' || el.id === 'vp-device-library-card' || el.id === 'vp-ui-scale-settings-card' || el.id === 'vp-fallback-bottom-nav') continue;
        if (el.closest && el.closest('.vp-waveform-isolated')) continue;
        if (isPlayArtworkBox(el, vw, vh)) continue;
        if (!el.getBoundingClientRect) continue;

        if (el.tagName === 'HR') {
          hideEl(el);
          continue;
        }

        var r = el.getBoundingClientRect();
        var cs = window.getComputedStyle ? window.getComputedStyle(el) : null;
        var hasText = ((el.innerText || el.textContent || '').trim().length > 0);
        var hasMedia = !!(el.querySelector && el.querySelector('img, svg, canvas, button, input'));

        if (!hasText && !hasMedia && el.children.length === 0) {
          if ((r.height >= 0.5 && r.height <= 3 && r.width >= 36) || (r.width >= 0.5 && r.width <= 3 && r.height >= 36)) {
            hideEl(el);
            continue;
          }
        }

        if (cs && cs.pointerEvents === 'none' && !hasText && !hasMedia && r.width >= vw * 0.5 && r.height >= 24) {
          el.classList.add('vp-play-inner-card-stripped');
          continue;
        }

        if (el.tagName !== 'SPAN' && r.width >= vw * 0.55 && r.height >= vh * 0.24 && el.querySelector) {
          var innerBtns = el.querySelectorAll('button');
          var nonNavInnerBtns = 0;
          for (var ib = 0; ib < innerBtns.length; ib++) {
            if (bottomNavEl && bottomNavEl.contains(innerBtns[ib])) continue;
            nonNavInnerBtns++;
          }
          var hasScrubberInside = !!el.querySelector('input[type="range"], [role="slider"], canvas, .vp-waveform-isolated');
          if ((hasScrubberInside && nonNavInnerBtns >= 1) || (nonNavInnerBtns >= 3 && r.height >= vh * 0.32)) {
            var bgC = cs ? parseColorChannels(cs.backgroundColor) : null;
            var bdW = cs ? (parseFloat(cs.borderTopWidth) || parseFloat(cs.borderRightWidth) || parseFloat(cs.borderBottomWidth) || parseFloat(cs.borderLeftWidth) || 0) : 0;
            var hasRadius = cs && parseFloat(cs.borderRadius) >= 6;
            if ((bgC && bgC.a >= 0.03) || bdW > 0 || hasRadius || (cs && cs.boxShadow && cs.boxShadow !== 'none')) {
              el.classList.add('vp-play-inner-card-stripped');
            }
          }
        }
      }
    };

    var stripPlayOuterAndInnerFrames = function(bottomNavEl, playMatch, vw, vh) {
      var rootEl = document.getElementById('root') || document.getElementById('app');
      var topAppShell = rootEl ? rootEl.firstElementChild : null;
      var candidates = document.querySelectorAll('#root div, #root main, #root section, #root article, #app div, #app main, #app section, body > div');

      if (topAppShell && topAppShell.id !== 'vp-fallback-bottom-nav') {
        topAppShell.classList.add('vp-play-outer-edge-stripped');
        topAppShell.classList.add('vp-play-shell-expand');
      }

      for (var i = 0; i < candidates.length; i++) {
        var el = candidates[i];
        if (!el || el === rootEl || el === bottomNavEl || (bottomNavEl && bottomNavEl.contains(el))) continue;
        if (el.id === 'vp-song-info-backdrop' || el.id === 'vp-device-library-card' || el.id === 'vp-ui-scale-settings-card' || el.id === 'vp-safe-bottom-probe' || el.id === 'vp-fallback-bottom-nav') continue;
        if (el.closest && (el.closest('#vp-song-info-backdrop') || el.closest('#vp-device-library-card') || el.closest('.vp-waveform-isolated'))) continue;
        if (isPlayArtworkBox(el, vw, vh)) continue;
        if (!el.getBoundingClientRect) continue;

        var r = el.getBoundingClientRect();
        if (r.width < vw * 0.62 || r.height < vh * 0.42) continue;

        var wrapsPlayOrNav = (bottomNavEl && el.contains(bottomNavEl)) || (playMatch && (el === playMatch || el.contains(playMatch)));
        var cs = window.getComputedStyle ? window.getComputedStyle(el) : null;
        var bdW = cs ? (parseFloat(cs.borderTopWidth) || parseFloat(cs.borderRightWidth) || parseFloat(cs.borderBottomWidth) || parseFloat(cs.borderLeftWidth) || 0) : 0;
        var hasRadius = cs && parseFloat(cs.borderRadius) >= 8;
        var hasShadow = cs && cs.boxShadow && cs.boxShadow !== 'none';
        var hasInsetOrBezel = r.left >= 4 || (vw - r.right) >= 4 || r.bottom <= vh - 16;

        if (wrapsPlayOrNav || bdW > 0 || hasRadius || hasShadow || hasInsetOrBezel) {
          el.classList.add('vp-play-outer-edge-stripped');
          if (el !== topAppShell) {
            var bgC = cs ? parseColorChannels(cs.backgroundColor) : null;
            if (bdW > 0 || hasRadius || hasShadow || (bgC && bgC.a >= 0.03) || (cs && cs.backdropFilter && cs.backdropFilter !== 'none')) {
              el.classList.add('vp-play-inner-card-stripped');
            }
          }
        }
      }
    };

    var arrangePlayViewLayout = function(bottomNav) {
      clearPlayFramelessClasses();
      if (typeof isSettingsView === 'function' && isSettingsView()) return;
      var activeTab = getLiveActiveTabName(bottomNav && bottomNav.el);
      if (activeTab === 'playlists' || activeTab === 'library' || activeTab === 'community') return;

      var vh = window.innerHeight || 800;
      var vw = window.innerWidth || 400;
      var containers = document.querySelectorAll('main, section, article, div');
      var deepestMatch = null;
      var outerBezelMatch = null;
      var matchedScrubber = null;

      for (var i = 0; i < containers.length; i++) {
        var box = containers[i];
        if (box === bottomNav.el || (bottomNav.el && bottomNav.el.contains(box))) continue;
        if (box.id === 'vp-nav-indicator' || box.id === 'vp-song-info-backdrop' || box.id === 'vp-device-library-card' || box.id === 'vp-ui-scale-settings-card' || box.id === 'vp-safe-bottom-probe' || box.id === 'vp-fallback-bottom-nav') continue;
        if (!box.getBoundingClientRect) continue;
        var rect = box.getBoundingClientRect();
        if (rect.height < vh * 0.34 || rect.width < vw * 0.62) continue;

        var buttons = box.querySelectorAll('button');
        var nonNavBtnCount = 0;
        for (var bt = 0; bt < buttons.length; bt++) {
          if (bottomNav.el && bottomNav.el.contains(buttons[bt])) continue;
          nonNavBtnCount++;
        }
        if (nonNavBtnCount < 3 || nonNavBtnCount > 48) continue;

        var hasScrubber = box.querySelector('input[type="range"], [role="slider"], canvas');
        if (!hasScrubber) {
          var svgs = box.querySelectorAll('svg');
          for (var sIdx = 0; sIdx < svgs.length; sIdx++) {
            var sr = svgs[sIdx].getBoundingClientRect ? svgs[sIdx].getBoundingClientRect() : null;
            if (sr && sr.width >= vw * 0.45 && sr.height >= 14 && sr.height <= 120) {
              hasScrubber = svgs[sIdx];
              break;
            }
          }
        }
        if (!hasScrubber) {
          var multiBars = box.querySelectorAll('div');
          for (var b = 0; b < multiBars.length; b++) {
            if (multiBars[b].children && multiBars[b].children.length >= 10) {
              var br = multiBars[b].getBoundingClientRect ? multiBars[b].getBoundingClientRect() : null;
              if (br && br.height >= 14 && br.height <= 120 && br.width >= vw * 0.45) {
                hasScrubber = multiBars[b];
                break;
              }
            }
          }
        }
        if (!hasScrubber) {
          var timeTxt = (box.innerText || '').match(/\b\d{1,2}:\d{2}\b/g);
          if (timeTxt && timeTxt.length >= 2) {
            hasScrubber = box;
          }
        }
        if (!hasScrubber) continue;

        var hasLargeArtwork = false;
        var artCandidates = box.querySelectorAll('img, svg, div');
        for (var a = 0; a < artCandidates.length; a++) {
          var artEl = artCandidates[a];
          if (artEl.tagName === 'DIV' && artEl.querySelector && artEl.querySelector('input[type="range"], ul, ol')) continue;
          var ar = artEl.getBoundingClientRect ? artEl.getBoundingClientRect() : null;
          if (ar && ar.width >= 96 && ar.width <= vw * 0.96 && ar.height >= 96 && ar.height <= vh * 0.58) {
            hasLargeArtwork = true;
            break;
          }
        }
        if (!hasLargeArtwork) continue;

        if (!outerBezelMatch) {
          outerBezelMatch = box;
        }
        if (!(bottomNav.el && box.contains(bottomNav.el))) {
          deepestMatch = box;
        } else if (!deepestMatch) {
          deepestMatch = box;
        }
        matchedScrubber = hasScrubber;
      }

      if (deepestMatch || activeTab === 'play') {
        stripPlayOuterAndInnerFrames(bottomNav.el, deepestMatch, vw, vh);
      }

      if (deepestMatch) {
        var rootEl = document.getElementById('root') || document.getElementById('app');
        var topAppShell = rootEl ? rootEl.firstElementChild : null;

        if (deepestMatch !== rootEl && deepestMatch !== topAppShell) {
          deepestMatch.classList.add('vp-play-inner-card-stripped');
        } else {
          deepestMatch.classList.add('vp-play-frameless-host');
        }

        if (outerBezelMatch && outerBezelMatch !== deepestMatch && outerBezelMatch !== bottomNav.el) {
          if (outerBezelMatch !== rootEl && outerBezelMatch !== topAppShell) {
            outerBezelMatch.classList.add('vp-play-frameless-ancestor');
          }
        }

        var anc = deepestMatch.parentElement;
        while (anc && anc !== document.body && anc !== document.documentElement && anc !== rootEl && anc !== topAppShell) {
          if (anc !== bottomNav.el) {
            anc.classList.add('vp-play-frameless-ancestor');
          }
          anc = anc.parentElement;
        }

        if (matchedScrubber && matchedScrubber !== deepestMatch && matchedScrubber.classList) {
          matchedScrubber.classList.add('vp-waveform-isolated');
        }
        stripPlayStrayMarksAndPatches(deepestMatch, bottomNav.el, vw, vh);
        enhancePlayScreenMetadata(deepestMatch);
      }
    };

    var playTrackFromBridge = function(track) {
      if (!track || !track.streamUrl) return;
      var fileInput = document.querySelector('input[type="file"][accept*="audio"], input[type="file"]');
      fetch(track.streamUrl).then(function(res) {
        if (!res.ok) throw new Error('Stream HTTP ' + res.status);
        return res.blob();
      }).then(function(blob) {
        var ext = (track.format || 'mp3').toLowerCase();
        var fileName = (track.title || 'track').replace(/[^\w\s.-]/g, '') + '.' + ext;
        var relPath = (track.folder ? (track.folder + '/') : 'Device Music/') + fileName;
        if (fileInput && typeof DataTransfer !== 'undefined') {
          var file = new File([blob], fileName, { type: track.mimeType || 'audio/mpeg' });
          try {
            Object.defineProperty(file, 'webkitRelativePath', { value: relPath, configurable: true });
          } catch (_) {}
          var dt = new DataTransfer();
          dt.items.add(file);
          fileInput.files = dt.files;
          fileInput.dispatchEvent(new Event('change', { bubbles: true }));
          return;
        }
        var audioEl = document.querySelector('audio');
        if (!audioEl) {
          audioEl = document.createElement('audio');
          audioEl.style.display = 'none';
          document.body.appendChild(audioEl);
        }
        audioEl.src = track.streamUrl;
        audioEl.play().catch(function() {});
      }).catch(function() {
        var audioEl = document.querySelector('audio');
        if (audioEl) {
          audioEl.src = track.streamUrl;
          audioEl.play().catch(function() {});
        }
      });
    };

    var syncScannedTracksToWebApp = function() {
      var st = window.__vpLibraryState;
      if (!st || !st.tracks || st.tracks.length === 0 || window.__vpSyncInProgress) return;
      var fileInput = document.querySelector('input[type="file"][webkitdirectory], input[type="file"][accept*="audio"], input[type="file"]');
      if (!fileInput || typeof DataTransfer === 'undefined') return;

      var sigKey = '__vp_imported_track_sigs_v1';
      var imported = {};
      try {
        imported = JSON.parse(localStorage.getItem(sigKey) || '{}') || {};
      } catch (_) {
        imported = {};
      }

      var bodyTxt = (document.body && document.body.innerText) ? document.body.innerText : '';
      if (/\b0\s+tracks?\b/i.test(bodyTxt) && /\b0\s+songs?\b/i.test(bodyTxt)) {
        imported = {};
      }

      var pending = [];
      for (var i = 0; i < st.tracks.length; i++) {
        var tr = st.tracks[i];
        var sig = String(tr.id || '') + ':' + String(tr.sizeBytes || 0);
        if (!imported[sig] && tr.streamUrl) {
          pending.push({ track: tr, sig: sig });
        }
      }
      if (pending.length === 0) {
        window.__vpSyncProgress = null;
        return;
      }

      window.__vpSyncInProgress = true;
      window.__vpSyncProgress = { done: 0, total: pending.length };
      var fetchBatchSize = 14;
      var dispatchChunkTarget = 56;
      var cursor = 0;
      var queuedFiles = [];

      var flushQueuedFiles = function() {
        if (queuedFiles.length === 0) return;
        if (!fileInput || !document.contains(fileInput)) {
          fileInput = document.querySelector('input[type="file"][webkitdirectory], input[type="file"][accept*="audio"], input[type="file"]');
        }
        if (!fileInput) {
          queuedFiles = [];
          return;
        }
        var dt = new DataTransfer();
        for (var f = 0; f < queuedFiles.length; f++) {
          dt.items.add(queuedFiles[f]);
        }
        queuedFiles = [];
        window.__vpPauseObserver = true;
        try {
          fileInput.files = dt.files;
          fileInput.dispatchEvent(new Event('change', { bubbles: true }));
        } catch (_) {}
        setTimeout(function() {
          window.__vpPauseObserver = false;
        }, 32);
      };

      var runNextBatch = function() {
        var slice = pending.slice(cursor, cursor + fetchBatchSize);
        if (slice.length === 0) {
          flushQueuedFiles();
          window.__vpSyncInProgress = false;
          window.__vpSyncProgress = null;
          try { localStorage.setItem(sigKey, JSON.stringify(imported)); } catch (_) {}
          requestAnimationFrame(function() {
            if (typeof renderDeviceLibraryPanel === 'function') renderDeviceLibraryPanel();
          });
          return;
        }
        Promise.all(slice.map(function(entry) {
          var tr = entry.track;
          return fetch(tr.streamUrl).then(function(res) {
            if (!res.ok) return null;
            return res.blob().then(function(blob) {
              var ext = (tr.format || 'mp3').toLowerCase();
              var cleanTitle = (tr.title || 'track').replace(/[^\w\s.-]/g, '').trim() || 'track';
              var fileName = cleanTitle + '.' + ext;
              var relPath = (tr.folder ? (tr.folder + '/') : 'Device Music/') + fileName;
              var file = new File([blob], fileName, { type: tr.mimeType || 'audio/mpeg' });
              try {
                Object.defineProperty(file, 'webkitRelativePath', { value: relPath, configurable: true });
              } catch (_) {}
              imported[entry.sig] = 1;
              return file;
            });
          }).catch(function() { return null; });
        })).then(function(files) {
          for (var i = 0; i < files.length; i++) {
            if (files[i]) queuedFiles.push(files[i]);
          }
          cursor += fetchBatchSize;
          window.__vpSyncProgress = { done: Math.min(cursor, pending.length), total: pending.length };
          if (queuedFiles.length >= dispatchChunkTarget) {
            flushQueuedFiles();
          }
          requestAnimationFrame(runNextBatch);
        }).catch(function() {
          flushQueuedFiles();
          window.__vpSyncInProgress = false;
          window.__vpSyncProgress = null;
        });
      };

      runNextBatch();
    };

    var bindWebScanMusicButtons = function() {
      var btns = document.querySelectorAll('button');
      for (var i = 0; i < btns.length; i++) {
        var b = btns[i];
        if (!b || (b.closest && b.closest('#vp-device-library-card'))) continue;
        if (b.dataset && b.dataset.vpNativeScanBound === '1') continue;
        var txt = (b.innerText || b.textContent || '').replace(/\s+/g, ' ').trim().toLowerCase();
        if (txt === 'scan music' || txt === 'rescan music' || txt === 'pick local audio & recordings') {
          b.dataset.vpNativeScanBound = '1';
          b.addEventListener('click', function(ev) {
            if (window.VaultPlayAndroid) {
              ev.preventDefault();
              ev.stopPropagation();
              if (ev.stopImmediatePropagation) ev.stopImmediatePropagation();
              var st = window.__vpLibraryState || {};
              if (!st.hasPermission && window.VaultPlayAndroid.requestAudioPermission) {
                window.VaultPlayAndroid.requestAudioPermission();
              } else if (window.VaultPlayAndroid.rescanMusic) {
                try { localStorage.removeItem('__vp_imported_track_sigs_v1'); } catch (_) {}
                window.VaultPlayAndroid.rescanMusic();
              }
            }
          }, true);
        }
      }
    };

    var sampleLibraryCardStyle = function(isLightCard, th) {
      var fallback = {
        bg: isLightCard ? 'rgba(244, 248, 246, 0.96)' : 'rgba(8, 13, 10, 0.90)',
        border: 'rgba(' + th.accentRgb + ', 0.28)',
        radius: '20px'
      };
      if (!window.getComputedStyle) return fallback;
      var cards = document.querySelectorAll('#root [class*="rounded" i]');
      for (var i = 0; i < cards.length; i++) {
        var c = cards[i];
        if (!c || (c.closest && (c.closest('#vp-device-library-card') || c.closest('#vp-ui-scale-settings-card') || c.closest('#vp-song-info-backdrop')))) continue;
        if (cachedNavEl && (c === cachedNavEl || c.contains(cachedNavEl))) continue;
        var t = (c.innerText || '').toLowerCase();
        if (t.indexOf('all music') === -1 && t.indexOf('folders') === -1 && t.indexOf('artist') === -1 && t.indexOf('album') === -1) continue;
        var r = c.getBoundingClientRect ? c.getBoundingClientRect() : null;
        if (!r || r.width < 110 || r.height < 110 || r.height > 320) continue;
        var cs = window.getComputedStyle(c);
        var bgC = parseColorChannels(cs.backgroundColor || '');
        if (bgC && bgC.a >= 0.3) {
          var bgLum = (0.2126 * bgC.r + 0.7152 * bgC.g + 0.0722 * bgC.b) / 255;
          if (!isLightCard && bgLum > 0.45) continue;
          fallback.bg = cs.backgroundColor;
        }
        var bdC = parseColorChannels(cs.borderColor || '');
        if (bdC && bdC.a >= 0.15) {
          fallback.border = cs.borderColor;
        }
        if (cs.borderRadius) fallback.radius = cs.borderRadius;
        break;
      }
      return fallback;
    };

    var renderDeviceLibraryPanel = function() {
      var st = window.__vpLibraryState;
      if (!st) return;

      var isLibraryView = lastActiveTabName === 'library';
      if (!isLibraryView) {
        var headings = document.querySelectorAll('h1, h2, h3');
        for (var i = 0; i < headings.length; i++) {
          var ht = (headings[i].innerText || '').trim().toLowerCase();
          if (ht.indexOf('offline lib') !== -1 || ht === 'library' || ht.indexOf('music library') !== -1 || ht.indexOf('your library') !== -1) {
            isLibraryView = true;
            break;
          }
        }
      }

      var existing = document.getElementById('vp-device-library-card');
      if (!isLibraryView) {
        if (existing && existing.parentElement) existing.parentElement.removeChild(existing);
        return;
      }

      bindWebScanMusicButtons();

      var host = document.querySelector('main') || document.querySelector('#root > div > div') || document.body;
      if (!host) return;

      if (!existing) {
        existing = document.createElement('div');
        existing.id = 'vp-device-library-card';
        host.appendChild(existing);
      } else if (existing.parentElement === host && host.lastElementChild !== existing) {
        host.appendChild(existing);
      }

      var syncProg = window.__vpSyncProgress;
      var statusText = !st.hasPermission
        ? 'Audio permission needed'
        : (st.isScanning
          ? 'Scanning all device audio…'
          : (syncProg ? ('Importing ' + syncProg.done + ' / ' + syncProg.total + ' tracks…') : (st.count + ' tracks synced from device')));

      var isLightCard = isPageLightMode();
      var th = window.__vpTheme || { accentCss: '#00FF66', accentRgb: '16, 185, 129', contrast: '#040604' };
      var sampled = sampleLibraryCardStyle(isLightCard, th);
      docEl.style.setProperty('--vp-card-bg', sampled.bg);
      docEl.style.setProperty('--vp-card-border', sampled.border);
      docEl.style.setProperty('--vp-card-radius', sampled.radius);

      if (isLightCard) existing.setAttribute('data-vp-light', '1');
      else existing.removeAttribute('data-vp-light');

      var tracks = st.tracks || [];
      var visibleLimit = Number(existing.dataset.vpVisibleLimit || 60) || 60;
      var firstId = tracks.length > 0 ? String(tracks[0].id || '') : '';
      var lastId = tracks.length > 0 ? String(tracks[tracks.length - 1].id || '') : '';
      var renderSig = [
        st.hasPermission ? 1 : 0,
        st.isScanning ? 1 : 0,
        st.autoScanEnabled ? 1 : 0,
        st.count || 0,
        tracks.length,
        visibleLimit,
        syncProg ? syncProg.done : -1,
        firstId,
        lastId,
        isLightCard ? 1 : 0,
        th.accentCss,
        th.contrast,
        sampled.bg,
        sampled.border
      ].join('|');
      if (existing.dataset.vpRenderSig === renderSig) {
        return;
      }
      existing.dataset.vpRenderSig = renderSig;
      existing.innerHTML = '';

      var topRow = document.createElement('div');
      topRow.style.cssText = 'display:flex;align-items:center;justify-content:space-between;gap:10px;margin-bottom:10px;';

      var titleWrap = document.createElement('div');
      titleWrap.style.cssText = 'min-width:0;flex:1;';
      var titleEl = document.createElement('div');
      titleEl.textContent = 'Device Folders & Auto-Scan';
      titleEl.style.cssText = 'font-size:0.95rem;font-weight:700;color:' + (isLightCard ? '#08120B' : '#F5FFF8') + ';';
      var subEl = document.createElement('div');
      subEl.textContent = statusText;
      subEl.style.cssText = 'font-size:0.75rem;color:' + th.accentCss + ';margin-top:2px;';
      titleWrap.appendChild(titleEl);
      titleWrap.appendChild(subEl);

      var autoWrap = document.createElement('div');
      autoWrap.style.cssText = 'display:flex;align-items:center;gap:8px;flex-shrink:0;';
      var autoLbl = document.createElement('span');
      autoLbl.textContent = 'Auto-scan';
      autoLbl.style.cssText = 'font-size:0.75rem;color:' + (isLightCard ? '#141A16' : '#DCE6E0') + ';font-weight:600;';

      var autoSwitch = document.createElement('button');
      autoSwitch.type = 'button';
      autoSwitch.className = 'vp-switch-track';
      autoSwitch.setAttribute('role', 'switch');
      autoSwitch.setAttribute('aria-checked', st.autoScanEnabled ? 'true' : 'false');
      autoSwitch.setAttribute('aria-label', 'Toggle Auto-scan');
      autoSwitch.style.backgroundColor = st.autoScanEnabled ? th.accentCss : (isLightCard ? 'rgba(0,0,0,0.20)' : 'rgba(255,255,255,0.16)');
      var autoThumb = document.createElement('span');
      autoThumb.className = 'vp-switch-thumb';
      autoThumb.style.backgroundColor = st.autoScanEnabled ? th.contrast : '#FFFFFF';
      autoThumb.style.transform = st.autoScanEnabled ? 'translateX(20px)' : 'translateX(0px)';
      autoSwitch.appendChild(autoThumb);
      autoSwitch.addEventListener('click', function() {
        var next = !st.autoScanEnabled;
        if (window.VaultPlayAndroid && window.VaultPlayAndroid.setAutoScan) {
          window.VaultPlayAndroid.setAutoScan(next);
        }
      });
      autoWrap.appendChild(autoLbl);
      autoWrap.appendChild(autoSwitch);

      topRow.appendChild(titleWrap);
      topRow.appendChild(autoWrap);
      existing.appendChild(topRow);

      var actionsRow = document.createElement('div');
      actionsRow.style.cssText = 'display:flex;flex-wrap:wrap;gap:8px;margin-bottom:10px;';

      var scanBtn = document.createElement('button');
      scanBtn.type = 'button';
      scanBtn.className = 'vp-scan-btn';
      scanBtn.textContent = st.isScanning ? 'Scanning…' : (st.count > 0 ? 'Rescan Music' : 'Scan Music');
      scanBtn.addEventListener('click', function() {
        if (window.VaultPlayAndroid) {
          if (!st.hasPermission && window.VaultPlayAndroid.requestAudioPermission) {
            window.VaultPlayAndroid.requestAudioPermission();
          } else if (window.VaultPlayAndroid.rescanMusic) {
            try { localStorage.removeItem('__vp_imported_track_sigs_v1'); } catch (_) {}
            window.VaultPlayAndroid.rescanMusic();
          }
        }
      });
      actionsRow.appendChild(scanBtn);

      if (!st.hasPermission) {
        var permBtn = document.createElement('button');
        permBtn.type = 'button';
        permBtn.className = 'vp-scan-btn-secondary';
        permBtn.textContent = 'Allow Audio Access';
        permBtn.addEventListener('click', function() {
          if (window.VaultPlayAndroid && window.VaultPlayAndroid.requestAudioPermission) {
            window.VaultPlayAndroid.requestAudioPermission();
          }
        });
        actionsRow.appendChild(permBtn);
      }
      existing.appendChild(actionsRow);

      if (tracks.length > 0) {
        var list = document.createElement('div');
        list.className = 'vp-track-list';
        list.style.cssText = 'max-height:220px;overflow-y:auto;border-top:1px solid ' + (isLightCard ? 'rgba(0,0,0,0.08)' : 'rgba(255,255,255,0.06)') + ';padding-top:4px;';
        var limit = Math.min(tracks.length, visibleLimit);
        var frag = document.createDocumentFragment();
        for (var t = 0; t < limit; t++) {
          (function(track) {
            var row = document.createElement('div');
            row.className = 'vp-track-row';

            var meta = document.createElement('div');
            meta.style.cssText = 'min-width:0;flex:1;';
            var tName = document.createElement('div');
            tName.textContent = track.title || 'Unknown Track';
            tName.style.cssText = 'font-size:0.82rem;font-weight:600;color:' + (isLightCard ? '#08120B' : '#F5FFF8') + ';white-space:nowrap;overflow:hidden;text-overflow:ellipsis;';
            var tSub = document.createElement('div');
            var subParts = [track.artist || 'Unknown Artist', track.folder || '', track.duration || ''].filter(Boolean);
            tSub.textContent = subParts.join(' · ');
            tSub.style.cssText = 'font-size:0.70rem;color:' + (isLightCard ? '#3B5C47' : '#8CA396') + ';white-space:nowrap;overflow:hidden;text-overflow:ellipsis;';
            meta.appendChild(tName);
            meta.appendChild(tSub);

            var infoBtn = document.createElement('button');
            infoBtn.type = 'button';
            infoBtn.className = 'vp-scan-btn-secondary';
            infoBtn.textContent = 'Info';
            infoBtn.addEventListener('click', function(ev) {
              ev.stopPropagation();
              var tech = [track.format, track.bitrateKbps > 0 ? (track.bitrateKbps + ' kbps') : '', track.size].filter(Boolean).join(' · ');
              var artistExtra = [];
              if (track.albumArtist && track.albumArtist !== track.artist) artistExtra.push('Album Artist: ' + track.albumArtist);
              if (track.composer) artistExtra.push('Composer: ' + track.composer);
              openSongInfoModal({
                title: track.title,
                artist: track.artist,
                artistDetails: artistExtra.join(' · '),
                album: track.album,
                releaseYear: track.releaseYear > 0 ? String(track.releaseYear) : '',
                genre: track.genre || '',
                trackSummary: track.trackNumber > 0 ? ('#' + track.trackNumber + ' · ' + track.title) : track.title,
                folder: track.folder || 'Device Storage',
                source: track.filePath || track.folder,
                duration: track.duration,
                techDetails: tech
              }, 'artist');
            });

            row.addEventListener('click', function() {
              playTrackFromBridge(track);
            });

            row.appendChild(meta);
            row.appendChild(infoBtn);
            frag.appendChild(row);
          })(tracks[t]);
        }
        list.appendChild(frag);
        if (tracks.length > limit) {
          var moreWrap = document.createElement('div');
          moreWrap.style.cssText = 'display:flex;justify-content:center;padding:8px 0 2px;';
          var moreTracksBtn = document.createElement('button');
          moreTracksBtn.type = 'button';
          moreTracksBtn.className = 'vp-scan-btn-secondary';
          moreTracksBtn.textContent = 'Show More (' + (tracks.length - limit) + ' remaining)';
          moreTracksBtn.addEventListener('click', function(ev) {
            ev.stopPropagation();
            existing.dataset.vpVisibleLimit = String(limit + 100);
            renderDeviceLibraryPanel();
          });
          moreWrap.appendChild(moreTracksBtn);
          list.appendChild(moreWrap);
        }
        existing.appendChild(list);
      }
    };

    var UI_SCALE_STORAGE_KEY = '__vp_ui_scale_prefs_v1';
    var loadUiScalePrefs = function() {
      var def = { enabled: false, scalePct: 100 };
      try {
        var raw = localStorage.getItem(UI_SCALE_STORAGE_KEY);
        if (!raw) return def;
        var parsed = JSON.parse(raw);
        if (!parsed || typeof parsed !== 'object') return def;
        var pct = Math.round(Number(parsed.scalePct));
        if (!isFinite(pct) || pct < 80 || pct > 130) pct = 100;
        return { enabled: !!parsed.enabled, scalePct: pct };
      } catch (_) {
        return def;
      }
    };

    var saveUiScalePrefs = function(prefs) {
      try {
        localStorage.setItem(UI_SCALE_STORAGE_KEY, JSON.stringify({
          enabled: !!prefs.enabled,
          scalePct: Math.min(130, Math.max(80, Math.round(Number(prefs.scalePct) || 100)))
        }));
      } catch (_) {}
    };

    var scalePropFromBase = function(el, cssProp, baseKey, factor, minPx, maxPx) {
      if (!el || !el.style || !window.getComputedStyle) return;
      var scaledAttr = 'vpScaled_' + baseKey;
      if (Math.abs(factor - 1) < 0.01) {
        if (el.dataset && el.dataset[scaledAttr] === '1') {
          el.style.removeProperty(cssProp);
          delete el.dataset[scaledAttr];
        }
        return;
      }
      var baseStoreKey = 'vpBase_' + baseKey;
      var baseVal = parseFloat(el.dataset ? el.dataset[baseStoreKey] : '');
      if (!isFinite(baseVal)) {
        if (el.classList && (el.classList.contains('vp-pressed') || el.classList.contains('vp-screen-enter-fwd') || el.classList.contains('vp-screen-enter-back') || el.classList.contains('vp-screen-enter-up'))) {
          return;
        }
        var comp = parseFloat(window.getComputedStyle(el).getPropertyValue(cssProp));
        if (!isFinite(comp) || comp <= 0) return;
        baseVal = comp;
        if (el.dataset) el.dataset[baseStoreKey] = String(baseVal);
      }
      var nextVal = Math.min(maxPx, Math.max(minPx, baseVal * factor));
      el.style.setProperty(cssProp, nextVal.toFixed(1) + 'px', 'important');
      if (el.dataset) el.dataset[scaledAttr] = '1';
    };

    var applyUiScaleStyles = function(bottomNav) {
      var prefs = loadUiScalePrefs();
      var scaleFactor = prefs.enabled ? Math.min(1.30, Math.max(0.80, prefs.scalePct / 100)) : 1.0;
      if (!prefs.enabled || Math.abs(scaleFactor - 1) < 0.01) {
        docEl.style.setProperty('--vp-ui-scale', '1.00');
        docEl.removeAttribute('data-vp-ui-scaled');
      } else {
        docEl.style.setProperty('--vp-ui-scale', scaleFactor.toFixed(2));
        docEl.setAttribute('data-vp-ui-scaled', '1');
      }

      if (bottomNav && bottomNav.el) {
        var navEl = bottomNav.el;
        scalePropFromBase(navEl, 'padding-top', 'navPt', scaleFactor, 3, 24);
        scalePropFromBase(navEl, 'padding-bottom', 'navPb', scaleFactor, 3, 24);
        scalePropFromBase(navEl, 'min-height', 'navMinH', scaleFactor, 46, 108);
        scalePropFromBase(navEl, 'border-top-width', 'navBt', scaleFactor, 0.75, 2.5);
        scalePropFromBase(navEl, 'border-bottom-width', 'navBb', scaleFactor, 0.75, 2.5);
        var navTabs = navEl.querySelectorAll('button, a, [role="tab"]');
        for (var nt = 0; nt < navTabs.length; nt++) {
          scalePropFromBase(navTabs[nt], 'padding-top', 'tabPt', scaleFactor, 3, 18);
          scalePropFromBase(navTabs[nt], 'padding-bottom', 'tabPb', scaleFactor, 3, 18);
        }
      }

      var minis = document.querySelectorAll('.vp-slim-miniplayer');
      for (var m = 0; m < minis.length; m++) {
        var mini = minis[m];
        scalePropFromBase(mini, 'padding-top', 'miniPt', scaleFactor, 4, 20);
        scalePropFromBase(mini, 'padding-bottom', 'miniPb', scaleFactor, 4, 20);
        scalePropFromBase(mini, 'min-height', 'miniMinH', scaleFactor, 44, 100);
        scalePropFromBase(mini, 'border-top-width', 'miniBt', scaleFactor, 0.75, 2.5);
        scalePropFromBase(mini, 'border-bottom-width', 'miniBb', scaleFactor, 0.75, 2.5);
      }

      var vw = window.innerWidth || 400;
      var vh = window.innerHeight || 800;
      var uiBoxes = document.querySelectorAll(
        '#root button, #root [role="button"], #root input[type="search"], #root input[type="text"], ' +
        '#root [class*="rounded" i], #vp-device-library-card, #vp-ui-scale-settings-card'
      );
      for (var i = 0; i < uiBoxes.length; i++) {
        var el = uiBoxes[i];
        if (!el || !el.getBoundingClientRect) continue;
        if (el.closest && (el.closest('#vp-song-info-backdrop') || el.closest('.vp-waveform-isolated'))) continue;
        if (bottomNav && bottomNav.el && (el === bottomNav.el || bottomNav.el.contains(el))) continue;
        if (el.classList && (el.classList.contains('vp-switch-track') || el.classList.contains('vp-switch-thumb') || el.classList.contains('vp-scale-range') || el.classList.contains('vp-play-frameless-host') || el.classList.contains('vp-play-frameless-ancestor') || el.classList.contains('vp-play-outer-edge-stripped') || el.classList.contains('vp-play-inner-card-stripped') || el.classList.contains('vp-nav-untrap-ancestor') || el.classList.contains('vp-fb-nav-tab'))) continue;

        var r = el.getBoundingClientRect();
        if (r.width < 28 || r.height < 24 || r.height > vh * 0.65) continue;

        var isBtn = el.tagName === 'BUTTON' || el.getAttribute('role') === 'button' || el.tagName === 'INPUT';
        if (isBtn) {
          scalePropFromBase(el, 'padding-top', 'btnPt', scaleFactor, 4, 26);
          scalePropFromBase(el, 'padding-bottom', 'btnPb', scaleFactor, 4, 26);
          scalePropFromBase(el, 'min-height', 'btnMinH', scaleFactor, 28, 84);
          if (r.width <= vw * 0.45 && r.height >= 36 && r.height <= 76 && Math.abs(r.width - r.height) <= 10) {
            scalePropFromBase(el, 'width', 'btnW', scaleFactor, 32, 86);
            scalePropFromBase(el, 'height', 'btnH', scaleFactor, 32, 86);
          }
          scalePropFromBase(el, 'border-top-width', 'btnBt', scaleFactor, 0.75, 2.5);
          scalePropFromBase(el, 'border-bottom-width', 'btnBb', scaleFactor, 0.75, 2.5);
        } else if (r.width >= 96 && r.height >= 44) {
          scalePropFromBase(el, 'padding-top', 'boxPt', scaleFactor, 6, 32);
          scalePropFromBase(el, 'padding-bottom', 'boxPb', scaleFactor, 6, 32);
          scalePropFromBase(el, 'border-top-width', 'boxBt', scaleFactor, 0.75, 2.6);
          scalePropFromBase(el, 'border-right-width', 'boxBr', scaleFactor, 0.75, 2.6);
          scalePropFromBase(el, 'border-bottom-width', 'boxBb', scaleFactor, 0.75, 2.6);
          scalePropFromBase(el, 'border-left-width', 'boxBl', scaleFactor, 0.75, 2.6);
        }
      }
    };

    var isSettingsView = function() {
      var path = (window.location && (window.location.pathname + ' ' + window.location.hash)).toLowerCase();
      if (path.indexOf('setting') !== -1) return true;
      var headings = document.querySelectorAll('#root h1, #root h2, #root h3');
      for (var i = 0; i < headings.length; i++) {
        var h = headings[i];
        if (!h || (h.closest && (h.closest('#vp-ui-scale-settings-card') || h.closest('#vp-device-library-card') || h.closest('#vp-song-info-backdrop')))) continue;
        var ht = (h.innerText || h.textContent || '').trim().toLowerCase();
        if (ht === 'settings' || ht.indexOf('settings') === 0 || ht === 'preferences' || ht === 'vaultplay preferences') {
          return true;
        }
      }
      var rootEl = document.getElementById('root') || document.body;
      if (rootEl) {
        var txt = (rootEl.innerText || '').toLowerCase();
        if ((txt.indexOf('sleep timer') !== -1 || txt.indexOf('background brightness') !== -1 || txt.indexOf('app text color') !== -1 || txt.indexOf('theme & mirror glass') !== -1) &&
            (txt.indexOf('theme') !== -1 || txt.indexOf('brightness') !== -1 || txt.indexOf('reset theme') !== -1 || txt.indexOf('settings') !== -1)) {
          return true;
        }
      }
      return false;
    };

    var findSettingsRoot = function() {
      var vh = window.innerHeight || 800;
      var vw = window.innerWidth || 380;
      var anchors = document.querySelectorAll('#root h1, #root h2, #root h3, #root div, #root section, body > div div');
      var seed = null;
      for (var i = 0; i < anchors.length; i++) {
        var a = anchors[i];
        if (!a || (a.closest && (a.closest('#vp-ui-scale-settings-card') || a.closest('#vp-device-library-card') || a.closest('#vp-song-info-backdrop') || a.closest('#vp-fallback-bottom-nav')))) continue;
        if (cachedNavEl && (a === cachedNavEl || cachedNavEl.contains(a))) continue;
        var at = (a.innerText || a.textContent || '').trim().toLowerCase();
        if (at.length > 140) continue;
        if (at === 'theme & mirror glass' || at === 'app text color' || at === 'vaultplay preferences' ||
            at === 'adapt to device system theme' || at.indexOf('background brightness') === 0) {
          seed = a;
          break;
        }
      }

      if (seed) {
        var cur = seed.parentElement;
        var best = null;
        while (cur && cur !== document.body && cur !== document.documentElement && cur.id !== 'root') {
          var ct = (cur.innerText || '').toLowerCase();
          var hasEmpty = ct.indexOf('load local audio') !== -1 || ct.indexOf('pick local audio') !== -1;
          if (hasEmpty) break;
          var r = cur.getBoundingClientRect ? cur.getBoundingClientRect() : null;
          if (r && r.width >= vw * 0.72 && r.height >= vh * 0.40 &&
              (ct.indexOf('theme') !== -1 || ct.indexOf('brightness') !== -1) &&
              (ct.indexOf('settings') !== -1 || ct.indexOf('reset theme') !== -1 || ct.indexOf('app text color') !== -1)) {
            best = cur;
          }
          cur = cur.parentElement;
        }
        if (best) return best;
      }

      var fallbacks = document.querySelectorAll('#root > div, #root > div > div, body > div');
      for (var f = 0; f < fallbacks.length; f++) {
        var fb = fallbacks[f];
        if (!fb || fb.id === 'vp-song-info-backdrop' || fb.id === 'vp-fallback-bottom-nav' || !fb.getBoundingClientRect) continue;
        var fr = fb.getBoundingClientRect();
        if (fr.width < vw * 0.72 || fr.height < vh * 0.45) continue;
        var ft = (fb.innerText || '').toLowerCase();
        if (ft.indexOf('theme & mirror glass') !== -1 || ft.indexOf('app text color') !== -1 || ft.indexOf('background brightness') !== -1) {
          return fb;
        }
      }
      return null;
    };

    var restoreHiddenBehindSettings = function() {
      var hidden = document.querySelectorAll('[data-vp-hidden-behind-settings="1"]');
      for (var i = 0; i < hidden.length; i++) {
        var el = hidden[i];
        if (el.dataset) delete el.dataset.vpHiddenBehindSettings;
        if (el.style) {
          el.style.removeProperty('display');
          el.style.removeProperty('visibility');
          el.style.removeProperty('opacity');
          el.style.removeProperty('pointer-events');
        }
      }
      var opaques = document.querySelectorAll('.vp-settings-opaque-surface');
      for (var j = 0; j < opaques.length; j++) {
        opaques[j].classList.remove('vp-settings-opaque-surface');
        opaques[j].removeAttribute('data-vp-light');
      }
    };

    var separateSettingsFromEmptyState = function() {
      if (!isSettingsView()) {
        restoreHiddenBehindSettings();
        return;
      }

      var settingsRoot = findSettingsRoot();
      var isLight = isPageLightMode();
      if (settingsRoot) {
        var prevOpaques = document.querySelectorAll('.vp-settings-opaque-surface');
        for (var o = 0; o < prevOpaques.length; o++) {
          if (prevOpaques[o] !== settingsRoot) {
            prevOpaques[o].classList.remove('vp-settings-opaque-surface');
            prevOpaques[o].removeAttribute('data-vp-light');
          }
        }
        settingsRoot.classList.add('vp-settings-opaque-surface');
        if (isLight) settingsRoot.setAttribute('data-vp-light', '1');
        else settingsRoot.removeAttribute('data-vp-light');
      }

      var vh = window.innerHeight || 800;
      var vw = window.innerWidth || 380;
      var allBlocks = document.querySelectorAll('#root div, #root section, #root main, body > div');
      for (var i = 0; i < allBlocks.length; i++) {
        var blk = allBlocks[i];
        if (!blk || blk.id === 'root' || blk.id === 'vp-song-info-backdrop' || blk.id === 'vp-device-library-card' || blk.id === 'vp-ui-scale-settings-card' || blk.id === 'vp-fallback-bottom-nav') continue;
        if (cachedNavEl && (blk === cachedNavEl || blk.contains(cachedNavEl))) continue;
        if (settingsRoot && (blk === settingsRoot || blk.contains(settingsRoot) || settingsRoot.contains(blk))) continue;
        var bt = (blk.innerText || '').toLowerCase();
        if (!bt) continue;
        var hasEmptyText = bt.indexOf('load local audio') !== -1 || bt.indexOf('pick local audio & recordings') !== -1;
        var hasSettingsText = bt.indexOf('theme & mirror glass') !== -1 || bt.indexOf('app text color') !== -1 || bt.indexOf('background brightness') !== -1 || bt.indexOf('reset theme') !== -1;
        if (hasEmptyText && !hasSettingsText) {
          var r = blk.getBoundingClientRect ? blk.getBoundingClientRect() : null;
          if (r && r.width >= vw * 0.45 && r.height >= vh * 0.20) {
            if (blk.dataset) blk.dataset.vpHiddenBehindSettings = '1';
            blk.style.setProperty('display', 'none', 'important');
            blk.style.setProperty('visibility', 'hidden', 'important');
            blk.style.setProperty('pointer-events', 'none', 'important');
          }
        }
      }
    };

    var findSleepTimerBlock = function(host) {
      if (!host) return null;
      var vw = window.innerWidth || 380;
      var candidates = host.querySelectorAll('section, div, article, fieldset');
      var best = null;
      var bestHeight = 9999;
      for (var i = 0; i < candidates.length; i++) {
        var el = candidates[i];
        if (!el || el.id === 'vp-ui-scale-settings-card' || el.id === 'vp-device-library-card') continue;
        if (cachedNavEl && (el === cachedNavEl || el.contains(cachedNavEl))) continue;
        var t = (el.innerText || '').toLowerCase();
        if (t.indexOf('sleep timer') === -1 || t.length > 420) continue;
        var r = el.getBoundingClientRect ? el.getBoundingClientRect() : null;
        if (!r || r.height < 48 || r.height > 420 || r.width < vw * 0.70) continue;
        if (r.height < bestHeight) {
          bestHeight = r.height;
          best = el;
        }
      }
      return best;
    };

    var findLastSettingsCard = function(host) {
      if (!host) return null;
      var vw = window.innerWidth || 380;
      var candidates = host.querySelectorAll('section, div, article, fieldset');
      var cardMatches = [];
      var cardKeywords = ['background brightness', 'mirror & glass', 'adapt to device', 'app text color', 'theme & mirror glass', 'crossfade', 'playback speed', 'equalizer'];
      for (var i = 0; i < candidates.length; i++) {
        var el = candidates[i];
        if (!el || el.id === 'vp-ui-scale-settings-card' || el.id === 'vp-device-library-card') continue;
        if (cachedNavEl && (el === cachedNavEl || el.contains(cachedNavEl))) continue;
        var t = (el.innerText || '').toLowerCase();
        if (!t || t.length > 460) continue;
        var matched = false;
        for (var k = 0; k < cardKeywords.length; k++) {
          if (t.indexOf(cardKeywords[k]) !== -1) {
            matched = true;
            break;
          }
        }
        if (!matched) continue;
        var r = el.getBoundingClientRect ? el.getBoundingClientRect() : null;
        if (!r || r.height < 48 || r.height > 420 || r.width < vw * 0.70) continue;
        cardMatches.push({ el: el, rect: r });
      }
      if (cardMatches.length === 0) return null;

      // Keep tightest (leaf-level) cards so we don't accidentally pick an outer list wrapper
      var leafCards = [];
      for (var a = 0; a < cardMatches.length; a++) {
        var isOuter = false;
        for (var b = 0; b < cardMatches.length; b++) {
          if (a !== b && cardMatches[a].el.contains(cardMatches[b].el)) {
            isOuter = true;
            break;
          }
        }
        if (!isOuter) leafCards.push(cardMatches[a]);
      }
      if (leafCards.length === 0) leafCards = cardMatches;

      var lastCard = leafCards[0];
      for (var m = 1; m < leafCards.length; m++) {
        if (leafCards[m].rect.bottom >= lastCard.rect.bottom) {
          lastCard = leafCards[m];
        }
      }
      return lastCard.el;
    };

    var renderSettingsUiScalePanel = function() {
      var existing = document.getElementById('vp-ui-scale-settings-card');
      if (!isSettingsView()) {
        if (existing && existing.parentElement) existing.parentElement.removeChild(existing);
        return;
      }

      var settingsRoot = findSettingsRoot();
      var host = settingsRoot || document.querySelector('main') || document.querySelector('#root > div > div') || document.querySelector('#root > div') || document.body;
      var sleepBlock = findSleepTimerBlock(host);
      var lastCard = sleepBlock || findLastSettingsCard(host);
      var targetParent = (lastCard && lastCard.parentElement) ? lastCard.parentElement : host;
      if (!targetParent) return;

      if (lastCard && lastCard.parentElement === targetParent) {
        targetParent.classList.add('vp-settings-vertical-list');
      }

      var prefs = loadUiScalePrefs();
      var isLightCard = isPageLightMode();
      var th = window.__vpTheme || { accentCss: '#00FF66', accentRgb: '16, 185, 129', contrast: '#040604' };

      if (!existing) {
        existing = document.createElement('div');
        existing.id = 'vp-ui-scale-settings-card';
      }

      if (sleepBlock && sleepBlock.parentElement === targetParent) {
        if (sleepBlock.nextElementSibling !== existing) {
          sleepBlock.insertAdjacentElement('afterend', existing);
        }
      } else if (existing.parentElement !== targetParent || targetParent.lastElementChild !== existing) {
        targetParent.appendChild(existing);
      }

      if (isLightCard) existing.setAttribute('data-vp-light', '1');
      else existing.removeAttribute('data-vp-light');

      var cardSig = [
        prefs.enabled ? 1 : 0,
        prefs.scalePct,
        isLightCard ? 1 : 0,
        th.accentCss,
        th.contrast
      ].join('|');

      if (existing.dataset.vpCardSig === cardSig) return;
      existing.dataset.vpCardSig = cardSig;
      existing.innerHTML = '';

      var headerRow = document.createElement('div');
      headerRow.style.cssText = 'display:flex;align-items:center;justify-content:space-between;gap:12px;margin-bottom:12px;';

      var titleWrap = document.createElement('div');
      titleWrap.style.cssText = 'min-width:0;flex:1;';
      var titleEl = document.createElement('div');
      titleEl.textContent = 'UI Bar & Box Size / Thickness';
      titleEl.style.cssText = 'font-size:0.95rem;font-weight:700;color:' + (isLightCard ? '#08120B' : '#F5FFF8') + ';';
      var subEl = document.createElement('div');
      subEl.textContent = 'Custom UI Size & Bar Thickness';
      subEl.style.cssText = 'font-size:0.75rem;color:' + th.accentCss + ';margin-top:2px;font-weight:600;';
      titleWrap.appendChild(titleEl);
      titleWrap.appendChild(subEl);

      var switchBtn = document.createElement('button');
      switchBtn.type = 'button';
      switchBtn.className = 'vp-switch-track';
      switchBtn.setAttribute('role', 'switch');
      switchBtn.setAttribute('aria-checked', prefs.enabled ? 'true' : 'false');
      switchBtn.setAttribute('aria-label', 'Enable Custom UI Size and Bar Thickness');
      switchBtn.style.backgroundColor = prefs.enabled ? th.accentCss : (isLightCard ? 'rgba(0,0,0,0.20)' : 'rgba(255,255,255,0.18)');

      var switchThumb = document.createElement('span');
      switchThumb.className = 'vp-switch-thumb';
      switchThumb.style.backgroundColor = prefs.enabled ? th.contrast : '#FFFFFF';
      switchThumb.style.transform = prefs.enabled ? 'translateX(20px)' : 'translateX(0px)';
      switchBtn.appendChild(switchThumb);

      headerRow.appendChild(titleWrap);
      headerRow.appendChild(switchBtn);
      existing.appendChild(headerRow);

      var sliderHead = document.createElement('div');
      sliderHead.style.cssText = 'display:flex;align-items:center;justify-content:space-between;margin-bottom:8px;';

      var descEl = document.createElement('span');
      descEl.textContent = prefs.enabled ? 'Scale bars, buttons & cards' : 'Default size active (toggle to customize)';
      descEl.style.cssText = 'font-size:0.75rem;color:' + (isLightCard ? '#3B5C47' : '#9EB3A7') + ';';

      var badgeEl = document.createElement('span');
      badgeEl.textContent = prefs.enabled ? (prefs.scalePct + '%') : 'Off · 100%';
      badgeEl.style.cssText = 'font-size:0.75rem;font-weight:700;padding:3px 9px;border-radius:999px;background:rgba(' + th.accentRgb + ',0.16);color:' + th.accentCss + ';border:1px solid rgba(' + th.accentRgb + ',0.35);';

      sliderHead.appendChild(descEl);
      sliderHead.appendChild(badgeEl);
      existing.appendChild(sliderHead);

      var slider = document.createElement('input');
      slider.type = 'range';
      slider.className = 'vp-scale-range';
      slider.min = '80';
      slider.max = '130';
      slider.step = '1';
      slider.value = String(prefs.scalePct);
      slider.setAttribute('aria-label', 'UI Size and Bar Thickness percentage');
      slider.style.opacity = prefs.enabled ? '1' : '0.62';
      existing.appendChild(slider);

      var ticksRow = document.createElement('div');
      ticksRow.style.cssText = 'display:flex;align-items:center;justify-content:space-between;margin-top:8px;font-size:0.70rem;color:' + (isLightCard ? '#4B6956' : '#8CA396') + ';';
      var tSlim = document.createElement('span');
      tSlim.textContent = 'Compact 80%';
      var tMid = document.createElement('span');
      tMid.textContent = '100%';
      var tLarge = document.createElement('span');
      tLarge.textContent = 'Large 130%';
      ticksRow.appendChild(tSlim);
      ticksRow.appendChild(tMid);
      ticksRow.appendChild(tLarge);
      existing.appendChild(ticksRow);

      var applyLiveScale = function(nextPrefs, rebuildCard) {
        saveUiScalePrefs(nextPrefs);
        badgeEl.textContent = nextPrefs.enabled ? (nextPrefs.scalePct + '%') : 'Off · 100%';
        descEl.textContent = nextPrefs.enabled ? 'Scale bars, buttons & cards' : 'Default size active (toggle to customize)';
        switchBtn.setAttribute('aria-checked', nextPrefs.enabled ? 'true' : 'false');
        switchBtn.style.backgroundColor = nextPrefs.enabled ? th.accentCss : (isLightCard ? 'rgba(0,0,0,0.20)' : 'rgba(255,255,255,0.18)');
        switchThumb.style.backgroundColor = nextPrefs.enabled ? th.contrast : '#FFFFFF';
        switchThumb.style.transform = nextPrefs.enabled ? 'translateX(20px)' : 'translateX(0px)';
        slider.style.opacity = nextPrefs.enabled ? '1' : '0.62';
        if (rebuildCard) {
          existing.dataset.vpCardSig = [
            nextPrefs.enabled ? 1 : 0,
            nextPrefs.scalePct,
            isLightCard ? 1 : 0,
            th.accentCss,
            th.contrast
          ].join('|');
        }
        requestAnimationFrame(function() {
          var nav = findBottomNav();
          applyUiScaleStyles(nav);
          enforceBottomNavClearance(nav);
        });
      };

      switchBtn.addEventListener('click', function() {
        var cur = loadUiScalePrefs();
        cur.enabled = !cur.enabled;
        applyLiveScale(cur, true);
      });

      slider.addEventListener('input', function() {
        var val = Math.min(130, Math.max(80, Math.round(Number(slider.value) || 100)));
        var cur = loadUiScalePrefs();
        cur.enabled = true;
        cur.scalePct = val;
        applyLiveScale(cur, true);
      });
    };

    window.__vpOnLibraryUpdate = function(payload) {
      try {
        window.__vpLibraryState = typeof payload === 'string' ? JSON.parse(payload) : payload;
        renderDeviceLibraryPanel();
        syncScannedTracksToWebApp();
        window.dispatchEvent(new CustomEvent('vaultplay:library-updated', { detail: window.__vpLibraryState }));
      } catch (_) {}
    };

    if (!window.__vpLibraryState && window.VaultPlayAndroid && window.VaultPlayAndroid.getLibraryStateJson) {
      try {
        window.__vpLibraryState = JSON.parse(window.VaultPlayAndroid.getLibraryStateJson());
      } catch (_) {}
    }

    var lastApplyTime = 0;
    var applyStructuralEnhancements = function(force) {
      if (!force && window.__vpIsScrolling) return;
      var now = Date.now();
      if (!force && now - lastApplyTime < 220) return;
      lastApplyTime = now;

      var bottomNav = findBottomNav();
      separateSettingsFromEmptyState();
      detectAndApplyTheme(bottomNav);
      enforceEdgeToEdgeShell();
      hideNetlifyBadges(!!force);
      removeDuplicateEqualizerEntries();
      enhanceBottomNavTabs(bottomNav);
      enhanceMiniPlayer(bottomNav);
      arrangePlayViewLayout(bottomNav);
      renderDeviceLibraryPanel();
      renderSettingsUiScalePanel();
      applyUiScaleStyles(bottomNav);
      enforceBottomNavClearance(bottomNav);
      syncScannedTracksToWebApp();
      syncSystemBarContrast(bottomNav);
    };

    applyStructuralEnhancements(true);
    setTimeout(function() { applyStructuralEnhancements(true); }, 250);
    setTimeout(function() { applyStructuralEnhancements(true); }, 900);

    if (!window.__vpScrollGuardBound) {
      window.__vpScrollGuardBound = true;
      var scrollTimer = null;
      var touchStartX = 0;
      var touchStartY = 0;
      var activeScrollList = null;

      var findScrollableSongList = function(startNode) {
        var cur = startNode;
        while (cur && cur !== document.body && cur !== document.documentElement) {
          if (cur.closest && (cur.closest('.vp-waveform-isolated') || cur.closest('input[type="range"]'))) {
            return null;
          }
          if (cur.scrollHeight > cur.clientHeight + 2) {
            var ovY = window.getComputedStyle ? window.getComputedStyle(cur).overflowY : '';
            if (ovY === 'auto' || ovY === 'scroll' || cur.tagName === 'UL' || cur.tagName === 'OL' || cur.tagName === 'MAIN' || cur.classList.contains('vp-track-list')) {
              return cur;
            }
          }
          cur = cur.parentElement;
        }
        return null;
      };

      window.addEventListener('scroll', function() {
        window.__vpIsScrolling = true;
        if (scrollTimer) clearTimeout(scrollTimer);
        scrollTimer = setTimeout(function() {
          window.__vpIsScrolling = false;
        }, 160);
      }, { passive: true, capture: true });

      document.addEventListener('touchstart', function(ev) {
        if (!ev.touches || ev.touches.length !== 1) return;
        touchStartX = ev.touches[0].clientX;
        touchStartY = ev.touches[0].clientY;
        activeScrollList = findScrollableSongList(ev.target);
        if (activeScrollList && activeScrollList.id !== 'root' && activeScrollList.dataset && !activeScrollList.dataset.vpTouchScrollBound) {
          activeScrollList.dataset.vpTouchScrollBound = '1';
          activeScrollList.addEventListener('touchmove', function(mvEv) {
            if (!mvEv.touches || mvEv.touches.length !== 1) return;
            var dx = Math.abs(mvEv.touches[0].clientX - touchStartX);
            var dy = Math.abs(mvEv.touches[0].clientY - touchStartY);
            if (dy > 6 && dy > dx * 1.15) {
              window.__vpIsScrolling = true;
              if (scrollTimer) clearTimeout(scrollTimer);
              scrollTimer = setTimeout(function() {
                window.__vpIsScrolling = false;
              }, 180);
              mvEv.stopPropagation();
            }
          }, { passive: true, capture: false });
        }
      }, { passive: true, capture: true });

      document.addEventListener('touchend', function() {
        activeScrollList = null;
      }, { passive: true, capture: true });

      document.addEventListener('touchcancel', function() {
        activeScrollList = null;
      }, { passive: true, capture: true });
    }

    if (!window.__vpThemeEventBound) {
      window.__vpThemeEventBound = true;
      var scheduleThemeSync = function(ev) {
        var tgt = ev && ev.target;
        if (tgt && tgt.closest && tgt.closest('#vp-ui-scale-settings-card')) return;
        setTimeout(function() { applyStructuralEnhancements(true); }, 45);
        setTimeout(function() { applyStructuralEnhancements(true); }, 180);
      };
      document.addEventListener('click', scheduleThemeSync, { passive: true });
      document.addEventListener('change', scheduleThemeSync, { passive: true });
      window.addEventListener('storage', scheduleThemeSync, { passive: true });
    }

    if (!window.__vpResizeBound) {
      window.__vpResizeBound = true;
      window.addEventListener('resize', function() {
        requestAnimationFrame(function() {
          var nav = findBottomNav();
          enforceTopSafeArea();
          applyUiScaleStyles(nav);
          enforceBottomNavClearance(nav);
          syncSystemBarContrast(nav);
        });
      }, { passive: true });
    }

    if (!window.__vaultPlayObserver) {
      var scheduled = false;
      window.__vaultPlayObserver = new MutationObserver(function(mutations) {
        if (window.__vpPauseObserver || window.__vpIsScrolling) return;
        var hasStructuralChange = false;
        for (var i = 0; i < mutations.length; i++) {
          var m = mutations[i];
          var tgt = m.target;
          if (tgt && tgt.closest && (
            tgt.closest('#vp-song-info-backdrop') ||
            tgt.closest('#vp-device-library-card') ||
            tgt.closest('#vp-ui-scale-settings-card') ||
            tgt.closest('#vp-fallback-bottom-nav') ||
            tgt.closest('.vp-waveform-isolated') ||
            tgt.id === 'vp-nav-indicator' ||
            tgt.id === 'vp-safe-bottom-probe'
          )) {
            continue;
          }
          if (m.addedNodes && m.addedNodes.length > 0) {
            for (var a = 0; a < m.addedNodes.length; a++) {
              var node = m.addedNodes[a];
              if (node && node.nodeType === 1 && node.id !== 'vp-song-info-backdrop' &&
                  node.id !== 'vp-device-library-card' && node.id !== 'vp-ui-scale-settings-card' &&
                  node.id !== 'vp-fallback-bottom-nav' &&
                  node.id !== 'vp-nav-indicator' && node.id !== 'vp-safe-bottom-probe' &&
                  !(node.dataset && (node.dataset.vpArtistClone === '1' || node.dataset.vpMoreBtn === '1'))) {
                hasStructuralChange = true;
                break;
              }
            }
          }
          if (!hasStructuralChange && m.removedNodes && m.removedNodes.length > 0) {
            for (var r = 0; r < m.removedNodes.length; r++) {
              var rnode = m.removedNodes[r];
              if (rnode && rnode.nodeType === 1 && rnode.id !== 'vp-song-info-backdrop' &&
                  rnode.id !== 'vp-device-library-card' && rnode.id !== 'vp-ui-scale-settings-card' &&
                  rnode.id !== 'vp-fallback-bottom-nav' &&
                  rnode.id !== 'vp-nav-indicator' && rnode.id !== 'vp-safe-bottom-probe' &&
                  !(rnode.dataset && (rnode.dataset.vpArtistClone === '1' || rnode.dataset.vpMoreBtn === '1'))) {
                hasStructuralChange = true;
                break;
              }
            }
          }
          if (hasStructuralChange) break;
        }
        if (!hasStructuralChange || scheduled) return;
        scheduled = true;
        requestAnimationFrame(function() {
          scheduled = false;
          applyStructuralEnhancements(false);
        });
      });
      window.__vaultPlayObserver.observe(document.documentElement, {
        childList: true,
        subtree: true
      });
    }
  } catch (_) {}
})();
"""
}
