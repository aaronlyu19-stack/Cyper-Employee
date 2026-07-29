// import { request } from '@/utils/request';
import { request } from '@/utils/repaymentRequest';

export function fetchQuickLend(params) {
  return request('/hbloandeal/lend/v2/convenient', {
    method: 'POST',
    body: params,
    options: { showLoading: false },
  });
}

// 数据存储接口
export function saveToRemote(params) {
  return request('/hbloandeal/repay/support/storage?type=quicklend', {
    method: 'POST',
    body: params,
    options: { showLoading: false },
  });
}
