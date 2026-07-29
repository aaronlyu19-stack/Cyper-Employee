import ShuheAPI from '@shuhejs/shuheapi';
import { jump } from '@/utils';

/**
 * ios 侧滑返回
 * http://wiki.caijj.net/pages/viewpage.action?pageId=117010792
 * @param gestureBack {Boolean}
 */
export const setGestureBack = (gestureBack) => {
  ShuheAPI.setGestureBack(gestureBack);
};

/**
 * 开启业务流, beginflow
 */
export const beginBusinessFlow = ({ url, params, options, callback }) => {
  url && jump(url, params, options, callback);
};
