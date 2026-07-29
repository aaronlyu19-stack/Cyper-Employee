import { device } from '@shuhejs/device';

import { name as packageName } from '../../package.json';

function headInit() {
  // immigrate from web-start head.ftl
  const n = window.head || {};
  n.CONTEXT_PATH = `/${packageName}/`;
  const Log = function (str) {
    this.src = `${str}?`;
  };
  Log.prototype.log = function (str) {
    const url = `${this.src}&t=${+new Date()}&${str}`;
    setTimeout(() => {
      let img = new Image();
      img.onerror = function () {
        img = null;
      };
      img.onload = img.onerror;
      img.src = url;
    }, 0);
  };
  n.getLogger = function (str) {
    return new Log(str);
  };
  window.head = n;
  const r = new Log('/loanweb/logging');
  n.logger = r;
  const e = window.onerror;
  window.onerror = function (type, name, t) {
    if (!name) return !1;
    const i = encodeURIComponent([type, name, t].join('|'));
    r.log(`status=418&${i}`);
    return !!e && e(type, name, t);
  };
}

function readyDmlife() {
  // immigrate from web-start bridge.ftl
  function i() {
    if (window.dmlife) {
      console.log('**** dmlife is ready ****');
      e.bridge = d;
      for (let idx = 0; idx < n.length; idx++) d.apply(d, n[idx]);
    } else console.log('HEAD_BRIDGE_INIT_ERROR');
  }
  let n = [];
  const o = function () {
    n.push([].slice.call(arguments));
  };
  let e = window.head || {};
  e.bridge = o;
  window.head = e;
  let d = function () {
    const args = [].slice.call(arguments);
    const dm = window.dmlife;
    const name = args.shift();
    console.log(name, args);
    name in dm
      ? dm[name].apply(dm, args)
      : console.log('[FIXME: COMMAND NOT FOUND]', name, args);
  };
  d.sugar = function () {
    console.log('sugar');
  };
  d.ready = function (cb) {
    window.dmlife ? cb() : setTimeout(cb, 200);
  };
  d.has = function (name, cb1, cb2) {
    d.ready(() => {
      name in window.dmlife ? cb1() : cb2();
    });
  };
  if (window.androidWebBridge) {
    window.androidWebBridge.injectJS();
    // console.log('android injectJS');
    window.androidInjectSuccess = i;
    i();
  } else {
    i();
  }
}

export const dmlifeInit = () => {
  if (device.mpaas) return;
  headInit();
  readyDmlife();
};
