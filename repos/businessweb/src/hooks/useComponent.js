import { useState, useEffect } from 'react';
import ShuheAPI from '@shuhejs/shuheapi';
import { getComponentURL } from '@/pages/dcp/dcphome/services';
import { showToast } from '@/utils/index';

/**
 * 组件hook
 * @param {string} componentDataUrl 获取组件url
 * @param {string} componentStyle 组件样式
 * @param {string} componentType 组件类型
 * @param {number} componentOrder 组件序号
 * @returns {object} dataSource component接口返回值, 默认是空
 * @returns {function} onTrack 埋点
 */

export default function useComponent({ componentDataUrl, componentType }) {
  const [dataSource, setDataSource] = useState(null);

  useEffect(() => {
    if (!componentDataUrl) return;
    /**获取组件数据 */
    getComponentURL(`/${componentDataUrl}`)
      .then((response) => {
        const { code, data } = response;
        if (code === 0) setDataSource(data);
      })
      .catch((message) => {
        showToast(message || '系统忙不过来了，请稍后重试');
      });
  }, [componentDataUrl]);

  /**
   * 组件埋点
   */
  const onTrack = (data) => {
    ShuheAPI.track({ eventName: data });
  };

  return {
    dataSource,
    onTrack,
  };
}
