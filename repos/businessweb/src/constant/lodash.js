/*
 * @description Lodash options
 *
 * wait: 节流时间 1000ms
 * [options.leading=true] (boolean): 是否节流开始前调用
 * [options.trailing=true] (boolean): 是否节流结束后调用
 *
 */
const LODASH_CONFIG = {
  wait: 1000,
  options: {
    leading: true,
    trailing: false,
  },
};

export { LODASH_CONFIG };
