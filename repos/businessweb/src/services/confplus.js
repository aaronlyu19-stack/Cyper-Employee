import { device } from '@shuhejs/device';
import ShuheAPI from '@shuhejs/shuheapi';

// 获取confplus配置
import { request } from '@/utils/request';
import { onDebugTrack } from '@/utils/track-normal';

export const getConfplusConfig = (key) => {
  const {
    p_c,
    p_i,
    p_o,
    p_u,
    p_s,
    p_t,
    r_c,
    p_a,
    p_b,
    p_d,
    p_v,
    d_m,
    d_b,
    o_v,
    r_i,
    r_e,
    p_m,
    s_h,
    s_w,
    d_v,
    p_l,
    p_p,
  } = ShuheAPI.allParams() || ShuheAPI.getUrlParams();

  const commonParams = {
    p_c,
    p_i,
    p_o,
    p_u,
    p_s,
    p_t,
    r_c,
    p_a,
    p_b,
    p_d,
    p_v,
    d_m,
    d_b,
    o_v,
    r_i,
    r_e,
    p_m,
    s_h,
    s_w,
    d_v,
    p_l,
    p_p,
  };

  let params = { ...commonParams, key };

  // 如果是mpaas不用手动拼公参
  if (device.mpaas) {
    params = { key };
    if (p_d) {
      return request(`/clientface/getConfPlusValue?p_d=${p_d}`, { params });
    } else {
      // 打一个技术埋点看p_d，取不到的概率
      const trackEvent = `用于排查问题-debug-公参p_d不存在`;
      onDebugTrack({
        eventName: trackEvent,
        eventParams: {
          confPlusKey: key,
        },
      });
    }
  }

  return request('/clientface/getConfPlusValue', { params });
};

const confplus = {
  get: getConfplusConfig,
};

export default confplus;
