/**
 * useNavigationBar - 导航栏更新Hook
 * 用于统一管理页面导航栏的更新逻辑
 */

import { useMemoizedFn } from '@shuhecomp/hooks';
import device from '@shuhejs/device';
import ShuheAPI from '@shuhejs/shuheapi';
import { useRef } from 'react';

import { onlineConsultIcon } from '@/images/commonIcon';

/**
 * 导航栏配置选项
 */
export interface NavigationBarConfig {
  /**
   * 导航栏标题
   * @default document.title
   */
  navTitle?: string;

  /**
   * 是否显示客服按钮
   * @default true
   */
  showCustomerService?: boolean;

  /**
   * 客服页面URL
   * @default 'huanbei://onlineConsult?enterPageId=repayment_confirm&enterId=1'
   */
  customerServiceUrl?: string;

  /**
   * 自定义返回按钮处理函数
   * @default ShuheAPI.backToInvokeModule();
   */
  onBack?: () => void;
}

/**
 * useNavigationBar Hook
 *
 * 返回一个updateNav函数，可以在运行时动态更新导航栏配置
 *
 * 优势：
 * - 返回函数，灵活调用
 * - 运行时动态配置
 * - 自动环境检测
 * - 平台自动适配
 *
 * @example
 * ```typescript
 * // 1. 获取updateNav函数
 * const { updateNav } = useNavigationBar();
 *
 * // 2. 在需要时调用
 * useEffect(() => {
 *   updateNav({
 *     navTitle: viewName === 'INPUT' ? '输入金额' : '收银台',
 *     onBack: () => setView('CONFIRM'),
 *   });
 * }, [viewName]);
 *
 * // 3. 或直接调用
 * const handleEnterInput = () => {
 *   updateNav({ navTitle: '输入金额' });
 *   setView('INPUT');
 * };
 * ```
 */
export const useNavigationBar = () => {
  // 缓存最后一次配置，避免重复调用
  const lastConfigRef = useRef<string>('');

  /**
   * 更新导航栏
   */
  const updateNav = useMemoizedFn((config: NavigationBarConfig = {}) => {
    const {
      navTitle = document.title,
      showCustomerService = false,
      customerServiceUrl = NAV_CONFIGS.DEFAULT_CUSTOMER_SERVICE_URL,
      onBack,
    } = config;

    // 非app内直接更新document.title
    if (!device.isInApp) {
      document.title = navTitle;
      return;
    }

    // 配置去重，避免重复更新
    const configKey = JSON.stringify({
      navTitle,
      showCustomerService,
      customerServiceUrl,
    });
    if (configKey === lastConfigRef.current) {
      return;
    }

    lastConfigRef.current = configKey;

    // 返回按钮处理
    const backHandler = () => {
      if (onBack) {
        onBack();
      } else {
        ShuheAPI.backToInvokeModule();
      }
    };

    // 构建导航栏配置
    const navConfig: any = {
      backHandler,
      title: navTitle,
    };

    // 如果需要显示客服按钮
    if (showCustomerService) {
      const extraParams: any = {};

      // Android平台使用imageName
      if (device.android) {
        extraParams.imageName = 'icon_p2p_kefu';
      }

      // iOS/HOS平台使用base64图片
      if (device.ios || device.hos) {
        extraParams.label = `<img width=18 height=18 src="data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAADYAAAA2CAYAAACMRWrdAAAACXBIWXMAACE4AAAhOAFFljFgAAAAAXNSR0IArs4c6QAAAARnQU1BAACxjwv8YQUAAARHSURBVHgB7VpLbtswEB3bQdBdvc2q6q67yvmsq5yg8QnqnCDOCeKcoPYJ4pwgyqpLK7sA+cA5QdVVlnXX+bhvCgqgKUomJQqRUT9AkDWiZL4ZkvOhiNZYoxZoUAXwfb/NJxxeTrMYx2wKUAVwRozJNJvNo0ajEeAysHg0xhG9vLycgmNMjlCamESoj8s2lUMIgscuCLaoBEAqaLVaP0DqAJfvqDw+QUn9ra0tenx8vKISKGyxnZ2dI5yGeW3m8/kMp5nmVhvKWGbd8d3d3SEVRCFi29vbJ+jYION2BEKXm5ub4fX1dZz1Dh7CsHaAn2ztbxnNCpOzJgZLcUcuVDnIxBhGh7e3txFZAiQ9kByQhiAUOMQ7j8kSVsREByaUXsbPMen7mPQzKgGMhD6IfFflkO3bKsyKGKx1hlNPEZ9juPTIEUCuByJnijiG4jo2imuaNmRrkUKKhx9bihzi/v5+jNNIEXsY5j2ygDExXoZVGYZlt+zw0wHKGrDSZBms+JUsYExM8+Lo5uamknBIKEu1WtDpdD6QIYyIiWHoyTJo9JwqxOvr61iVQbldMoQRMQw5X/PHEVUIYbVIloHYZ8PHlxNjR6p54cxlwJoFKO8XpbrjG8WjG1k3RBx4gp8Bhp162/mCoQMUGisiH336DbczRZ9GYgXVQmsxDpmEIw6onvDZ14HgJMuCKWJL4sC6gUfVhe7GAjFe/VaIVIJgd3c3UIULxOCEA82DI0r7lLcCz61UQAxZKnhWh6KnXEeIA/sir6oDZlgwhlgtVR/qqQ2NI49Vw5rYqmFNbNXw3xLzqYaAv32/rI0aBMfKdRvx2E+N/E0Af+pxfEhKDAv5g9p2wWJwfCGlI3ePahIMI9zzSNMX9DtVuF0gxsmdLmSpM0BWu5mRmmOc4whyeWFURDUAk0K9caC7p000OR5DpB8iJeDK1BcSiwjHjHjZlHdEyAAiV+LUggtBnujM9Pn5+QpaDqkAuHqFd1ziCPOKqJVs/DFEBs6FTy+jCXcwtySO3HCINkeSiIPyfTJAJX5MysC9nGYetD/BKpe1IaEr3vwhQzgnxpsWlsnqeG9vL+Uvk2Esy6CIiAxRhcVSmwoinxvjCNUKLwPLdeoZOOEDTbuIDOGUGM8r0uzEoEMfeZ8LRxe/eY6oFeSA62qyAFY/ka9ZITYb8U6JqaWFZNNCru+zz4Gsm/csz1FKK+iUbPpCDsEhj3wNrT/oNi2EQ1W1/6+MxouJOkdZQXk1RB2qju6XBqsyxAo51tyyshbDKTF2voooEBsaCxAydU5lkRrZWovheo6lJjf7M3lhEI57onnc08g4yhlQATiPPHRphUAy10w/cmFS+0U3FjfIMdCZQ1huIlIMGTZf7Yy4nkkl4Hzx4BWPfZXOERsg4i8EypJiVBkEZ367ISPJGEQKEpEjVEYsQfIFjvBx8nCMIZ8+PT3FVWzQr7FGTfAX+OXMqLjYqFUAAAAASUVORK5CYII="/>`;
      }

      // 新版本app支持使用imageUrl
      if (device.innerVersion > 1053399) {
        delete extraParams.imageName;
        delete extraParams.label;
        extraParams.imageUrl = onlineConsultIcon;
      }

      navConfig.rightBarItem = {
        ...extraParams,
        callback: () => {
          ShuheAPI.openUrl(customerServiceUrl);
        },
      };
    }

    // 更新导航栏
    ShuheAPI.updateNavigationBar(navConfig);
  });

  return { updateNav };
};

/**
 * 导航栏配置常量
 */
export const NAV_CONFIGS = {
  // 默认客服URL
  DEFAULT_CUSTOMER_SERVICE_URL:
    'huanbei://onlineConsult?enterPageId=repayment_confirm&enterId=1',
} as const;
