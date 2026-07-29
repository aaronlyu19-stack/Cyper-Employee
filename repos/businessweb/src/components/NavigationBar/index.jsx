import backIcon from '@/pages/dcp/images/back_icon.png';
import { NavigationBar as MPaaSNavigationBar } from '@shuhecomp/mobile-plus';
import ShuheAPI from '@shuhejs/shuheapi';
import React, { useEffect } from 'react';
import './style.less';

/**
 * 导航栏组件，兼容浏览器环境和mPaaS环境
 * 浏览器环境自己渲染导航栏，mPaaS环境使用”@shuhecomp/mobile-plus“中的”NavigationBar“组件
 *
 * @param {String} title 标题
 * @param {Boolean?} showBackIcon 是否显示后退按钮
 * @param {Array?} menus 右侧菜单
 * @param {Function?} onBackClick 自定义返回方法
 */
export default function NavigationBar(props) {
  const { isApp } = ShuheAPI.detectEnv();

  return isApp ? <MPaaSNavigationBar {...props} /> : <H5NavigationBar {...props} />;
}

const H5NavigationBar = (props) => {
  const { title, showBackIcon, menus = [], onBackClick } = props;

  const onBack = () => {
    if (typeof onBackClick === 'function') {
      onBackClick();
    } else {
      history.back();
    }
  };

  const onMenuClick = (menu) => {
    const { onClick } = menu;

    onClick && onClick();
  };

  useEffect(() => {
    document.title = title;
  }, []);

  return (
    <div className="navigation-bar-browser">
      <div className="navigation-bar-wrapper">
        <div className="navigation-bar-back">{showBackIcon && <img className="navigation-bar-back-icon" src={backIcon} alt="" onClick={onBack} />}</div>
        <div className="navigation-bar-title">{title}</div>
        <div className="navigation-bar-menus">
          {menus.map((menu, index) => (
            <div key={index} className="navigation-bar-menu" onClick={() => onMenuClick(menu)}>
              {menu.label}
            </div>
          ))}
        </div>
      </div>
      <div className="navigation-bar-placeholder" />
    </div>
  );
};
