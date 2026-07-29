import { fetchQuickLend, saveToRemote } from '../../services/hbloandeal';

export const FUSING_TIME = 5000; // 熔断时间

// http://wiki.caijj.net/pages/viewpage.action?pageId=269740690
export const checkQuickLend = async (params) => {
  try {
    const resp = await Promise.race([
      fetchQuickLend(params),
      new Promise((_, reject) => {
        setTimeout(() => reject(new Error('Request timeout')), FUSING_TIME); // 超时熔断
      }),
    ]);

    console.log('checkQuickLend success resp', resp); // { code, data, message }

    const { data: { nextStepConvenientEnum } = {} } = resp || {};

    if (nextStepConvenientEnum === 'NEXT_STEP_NORMAL') {
      const r = await saveToRemote({ key: JSON.stringify(resp.data) });
      console.log('saveToRemote success res', r); // { code, data, message }

      if (r && r.data && r.data.key) {
        return {
          status: 'NEXT_STEP_NORMAL',
          cacheKey: r.data.key,
        };
      }

      throw new Error('Save remote failed');
    } else {
      throw new Error(`Do not need show ${nextStepConvenientEnum}`);
    }
  } catch (err) {
    console.log('checkQuickLend failed err', err);
    throw err;
  }
};
