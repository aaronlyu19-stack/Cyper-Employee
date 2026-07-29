import './style.less';

import ShuheAPI from '@shuhejs/shuheapi';
import React, { useEffect, useState } from 'react';

import { EVENT_TYPE } from '@/constant';
import { useComponent } from '@/hooks';
import backIcon from '@/pages/dcp/images/back_icon.png';
import { back, getNavigationBarInfo, jump, useTrack } from '@/utils/index';

import { EVENT_KEY_V2 } from '../../dcphomeV2/constants';

/**
 * 导航栏组件：可配置导航栏背景色，返回icon, 右侧展示文本/图标
 * @param {object} componentDataSource
 * @param {function} onBack 自定义返回方法
 */
export default function NavigationBar(props) {
  const PAGE_NAME = '还享花主页';
  const track = useTrack(PAGE_NAME);

  const {
    pageName,
    componentDataSource,
    onBack,
    itemsData,
    isMenu,
    backMenu,
    onWindowBack,
  } = props;
  const { onTrack } = useComponent(componentDataSource);
  const [showMore, setShowMore] = useState(false);
  const [moreNavItems, setMoreNavItems] = useState([]);
  const [pName, setPName] = useState('');
  const [isIOSSystem, setIsIOSSystem] = useState(false);
  const { isApp } = ShuheAPI.detectEnv();

  const [barData, setBarData] = useState({
    statusBarHeight: 0,
    titleBarHeight: 0,
    navigationBarHeight: 0,
    titleStyle: {},
  });

  useEffect(() => {
    const { p_o: system } = ShuheAPI.allParams();
    setIsIOSSystem(system === 'i');
  }, []);

  useEffect(() => {
    setShowMore(isMenu);
  }, [isMenu]);

  useEffect(() => {
    setMoreNavItems(itemsData);
  }, [itemsData]);

  useEffect(() => {
    setPName(pageName);
  }, [pageName]);

  const onBackClick = () => {
    onTrack(`${pName}_导航栏_返回_点击`);
    if (typeof onBack === 'function') {
      onBack();
    } else {
      back();
    }
  };

  useEffect(() => {
    // 监听Android物理返回
    ShuheAPI.onWindowBack(onWindowBack);

    // 关闭ios左滑功能: 此方法需在 ShuheAPI.updateNavigationBar 之后调用, disableGoBack=false 会重置此方法结果
    ShuheAPI.setGestureBack(false);

    const initNavigationBarInfo = () => {
      getNavigationBarInfo().then((result) => {
        setBarData(result);
      });
    };
    initNavigationBarInfo();
  }, []);

  const resetMenuState = () => {
    setShowMore(!showMore);
    backMenu(!showMore);
  };

  const onItemClick = (itm) => {
    const { buttonName, jumpUrl } = itm;
    onTrack(`${pName}_快捷入口_${buttonName}_点击`);
    jump(jumpUrl);
    resetMenuState();
  };

  const onMoreClick = () => {
    onTrack(`${pName}_快捷入口_点击`);
    resetMenuState();
  };

  const getMenu = () => {
    return (
      <div className="menu">
        {moreNavItems.length > 0 && (
          <span className="menu-more" onClick={() => onMoreClick()}>
            ···
          </span>
        )}
        <div
          className="menu-more_list"
          style={{ top: `${(barData.titleBarHeight * 100) / 375}vw` }}
        >
          {showMore && (
            <>
              <span className="menu-more_list_triangle" />
              {moreNavItems.map((itm, index) => (
                <span
                  className={`menu-more_list_span ${
                    index === moreNavItems.length - 1 ? '' : 'span-line'
                  }`}
                  key={index}
                  onClick={() => onItemClick(itm)}
                >
                  {itm.buttonName}
                </span>
              ))}
            </>
          )}
        </div>
      </div>
    );
  };

  const getH5Menu = () => {
    // 在H5端，只显示在线客服菜单
    const handleOnlineConsulteInH5 = () => {
      track({
        eventKey: EVENT_KEY_V2.NAVIGATION_ONLINE_CONSULT_CLICK,
        eventType: EVENT_TYPE.CLICK.val,
        behaviorName: '右上角入口_元素点击',
      });

      jump('huanbei://onlineConsult');
    };
    return (
      <span className="menu-item-single" onClick={handleOnlineConsulteInH5}>
        在线客服
      </span>
    );
  };

  return (
    <div className="navigation-bar-container">
      <div className="navigation-bar-wrapper">
        <div
          className="status-bar-wrapper"
          style={{ height: `${(barData.statusBarHeight * 100) / 375}vw` }}
        />
        <div
          className="title-bar-wrapper"
          style={{ height: `${(barData.titleBarHeight * 100) / 375}vw` }}
        >
          <div className="other-info">
            <div className="icon icon-show" onClick={onBackClick}>
              <img src={backIcon} alt="" />
            </div>
            {isApp ? getMenu() : getH5Menu()}
          </div>
          <div
            className={`title-info${isIOSSystem ? ' bold-title' : ''}`}
            style={{
              ...barData.titleStyle,
              fontSize: `${(barData.titleStyle.fontSize * 100) / 375}vw`,
            }}
          >
            {pName}
          </div>
        </div>
      </div>
      <div
        style={{ height: `${(barData.navigationBarHeight * 100) / 375}vw` }}
      />
    </div>
  );
}
