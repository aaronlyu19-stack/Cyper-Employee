import { request } from '@/utils/repaymentRequest';

const creditpayPrefix = UI_RUNTIME_ENV === 'local' ? '/apimock/' : '/';

/**
 * @description: 是否有还享花账号
 * @return {*}
 */
export function hasEnjoyPayAccount() {
  return request(
    `${creditpayPrefix}creditpay/dataCreditPay/user/account/judge`,
  );
}
