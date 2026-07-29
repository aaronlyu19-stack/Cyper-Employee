// 跨组件通信 订阅发布模式

class PubSub {
  constructor() {
    this.listenList = {};
    this.instance = null;
  }

  static getInstance() {
    if (!this.instance) {
      this.instance = new PubSub();
    }
    return this.instance;
  }

  trigger(key, ...rest) {
    const fnList = this.listenList[key] || [];
    if (!fnList.length) {
      return false;
    }
    fnList.forEach((fn) => fn.apply(this, rest));
    return true;
  }

  addListen(key, callback) {
    if (!this.listenList[key]) {
      this.listenList[key] = [];
    }
    this.listenList[key] = [callback];
  }

  removeListen(key) {
    this.listenList[key] = [];
  }
}

export default PubSub.getInstance();
