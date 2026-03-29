import { LitElement, html } from "lit";
import { customElement, property, state } from "lit/decorators.js";

@customElement("relative-time")
export class RelativeTimeElement extends LitElement {
  @property({ type: Number }) instant = 0;
  @state() _displayText = "";

  private _timerId: ReturnType<typeof setTimeout> | null = null;

  createRenderRoot() {
    return this;
  }

  render() {
    return html`${this._displayText}`;
  }

  updated(changedProperties: Map<string, unknown>) {
    if (changedProperties.has("instant")) {
      this._cancelTimer();
      this._scheduleUpdate();
    }
  }

  disconnectedCallback() {
    super.disconnectedCallback();
    this._cancelTimer();
  }

  private _cancelTimer() {
    if (this._timerId !== null) {
      clearTimeout(this._timerId);
      this._timerId = null;
    }
  }

  private _scheduleUpdate() {
    const now = Date.now();
    const totalSeconds = Math.floor((now - this.instant) / 1000);
    this._displayText = formatRelative(totalSeconds);
    const sleepMs = computeSleepMs(totalSeconds);
    this._timerId = setTimeout(() => this._scheduleUpdate(), sleepMs);
  }
}

function formatRelative(totalSeconds: number): string {
  const past = totalSeconds >= 0;
  const abs = Math.abs(totalSeconds);

  if (abs < 1) return "just now";

  let value: number;
  let unit: string;

  if (abs < 60) {
    value = abs;
    unit = "second";
  } else if (abs < 3600) {
    value = Math.floor(abs / 60);
    unit = "minute";
  } else if (abs < 86400) {
    value = Math.floor(abs / 3600);
    unit = "hour";
  } else if (abs < 30 * 86400) {
    value = Math.floor(abs / 86400);
    unit = "day";
  } else if (abs < 365 * 86400) {
    value = Math.floor(abs / (30 * 86400));
    unit = "month";
  } else {
    value = Math.floor(abs / (365 * 86400));
    unit = "year";
  }

  const plural = value === 1 ? "" : "s";
  return past
    ? `${value} ${unit}${plural} ago`
    : `in ${value} ${unit}${plural}`;
}

function computeSleepMs(totalSeconds: number): number {
  const abs = Math.abs(totalSeconds);

  let sleepSeconds: number;
  if (abs < 60) {
    sleepSeconds = 1;
  } else if (abs < 3600) {
    const currentMinutes = Math.floor(abs / 60);
    const nextBoundary = (currentMinutes + 1) * 60;
    sleepSeconds = nextBoundary - abs;
  } else if (abs < 86400) {
    const currentHours = Math.floor(abs / 3600);
    const nextBoundary = (currentHours + 1) * 3600;
    sleepSeconds = nextBoundary - abs;
  } else if (abs < 30 * 86400) {
    const currentDays = Math.floor(abs / 86400);
    const nextBoundary = (currentDays + 1) * 86400;
    sleepSeconds = nextBoundary - abs;
  } else if (abs < 365 * 86400) {
    const currentMonths = Math.floor(abs / (30 * 86400));
    const nextBoundary = (currentMonths + 1) * 30 * 86400;
    sleepSeconds = nextBoundary - abs;
  } else {
    const currentYears = Math.floor(abs / (365 * 86400));
    const nextBoundary = (currentYears + 1) * 365 * 86400;
    sleepSeconds = nextBoundary - abs;
  }

  return Math.max(sleepSeconds * 1000, 1000);
}
