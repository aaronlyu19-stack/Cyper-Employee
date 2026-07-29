import { request } from '@/utils/request';
import { commonRequest } from '@/services/api';

/**
 * 获取布局数据
 * @param {object} params 布局接口参数
 */
export async function getLayoutData(params) {
  return commonRequest({
    Api: '/clientview/h5/layouts',
    method: 'GET',
    params,
  });
}
