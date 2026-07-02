/**
 * Chest UI layout derived from asset pixel dimensions.
 *
 * Background: 1250×483 px
 * Slot PNG source: 1920×1920 px (scaled down in CSS — not shown at native size)
 *
 * 100 px horizontal padding each side → inner width 1050 px → slot ≈ 116.67 px.
 */
export const CHEST_LAYOUT = {
  bgWidth: 1250,
  bgHeight: 483,
  cols: 9,
  rows: 3,
  slotSourceSize: 1920,
  /** Horizontal inset from background edge (each side). */
  horizontalPaddingPx: 100,
} as const

const { bgWidth, bgHeight, cols, rows, horizontalPaddingPx } = CHEST_LAYOUT

const innerWidth = bgWidth - horizontalPaddingPx * 2
const slotSize = innerWidth / cols
const gridWidth = slotSize * cols
const gridHeight = slotSize * rows
const gridTop = (bgHeight - gridHeight) / 2
const gridLeft = horizontalPaddingPx

export const CHEST_LAYOUT_PCT = {
  slotWidthPct: (slotSize / bgWidth) * 100,
  gridTopPct: (gridTop / bgHeight) * 100,
  gridLeftPct: (gridLeft / bgWidth) * 100,
  gridWidthPct: (gridWidth / bgWidth) * 100,
  gridHeightPct: (gridHeight / bgHeight) * 100,
} as const

export const CHEST_ASPECT_RATIO = `${bgWidth} / ${bgHeight}`

export function chestFrameCssVars(): Record<string, string> {
  return {
    aspectRatio: CHEST_ASPECT_RATIO,
    '--chest-grid-top': `${CHEST_LAYOUT_PCT.gridTopPct}%`,
    '--chest-grid-left': `${CHEST_LAYOUT_PCT.gridLeftPct}%`,
    '--chest-grid-width': `${CHEST_LAYOUT_PCT.gridWidthPct}%`,
    '--chest-grid-height': `${CHEST_LAYOUT_PCT.gridHeightPct}%`,
  }
}
