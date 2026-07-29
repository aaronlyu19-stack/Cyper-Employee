import './style.less';

import { device } from '@shuhejs/device';
import ShuheAPI from '@shuhejs/shuheapi';
import PropTypes from 'prop-types';
import React, { useEffect, useRef, useState } from 'react';

import adaptAPI from '@/lib/adaptAPI';

import { onTrack } from '../../dcpBillUtils';
import { useTitleBarData } from '../../hooks';
import blackIcon from './img/returnBlack.png';
import whiteIcon from './img/returnWhite.png';

const widthRatio = (document.body.clientWidth || 375) / 100;

function TitleBar({ pageName, title, scrollYNow, onPageReturn }) {
  const { titleBarData = {}, titleBarHeight = 0 } = useTitleBarData();
  const {
    rightBarItem = {},
    navHeight = 0,
    statusBarHeight = 0,
  } = titleBarData;

  const [titleBarClass, setTitleBarClass] = useState('white');
  const titleCoverRef = useRef(null);

  const { label = '', callback } = rightBarItem;

  useEffect(() => {
    if (titleBarHeight) {
      let totalHeight = titleBarHeight;
      if (device.mpaas) {
        totalHeight += statusBarHeight;
      }
      document.body.style.paddingTop = `${totalHeight / widthRatio}vw`;
    }
  }, [titleBarHeight]);

  useEffect(() => {
    const onScroll = () => {
      if (scrollYNow < 30) {
        setTitleBarClass('white');
        titleCoverRef.style.cssText = `opacity: ${scrollYNow * 0.005}`;
      } else if (scrollYNow > 30 && scrollYNow < 50) {
        setTitleBarClass('black');
        titleCoverRef.style.cssText = `opacity: ${scrollYNow * 0.02}`;
      } else {
        setTitleBarClass('black');
        titleCoverRef.style.cssText = 'opacity: 1';
      }
    };

    if (
      scrollYNow >= 0 &&
      scrollYNow <= navHeight + statusBarHeight + 10 &&
      titleCoverRef
    ) {
      onScroll();
    }
  }, []);

  const onBack = () => {
    if (onPageReturn) {
      onPageReturn();
    } else {
      onTrack(`${pageName}退出_点击`);
      adaptAPI.callbackToInvokeModule();
      // android mpaas环境下callbackToInvokeModule不关闭页面
      (device.android || device.hos) && ShuheAPI.popWindow();
    }
  };

  useEffect(() => {
    // mpaas环境下安卓支持手势退出页面
    if (device.mpaas && (device.android || device.hos)) {
      ShuheAPI.onWindowBack(ShuheAPI.popWindow);
    }
  }, []);

  return titleBarHeight ? (
    <div
      className={`dcpBill-title-bar-container${
        scrollYNow > 0
          ? ' dcpBill-position-fixed'
          : ' dcpBill-position-absolute'
      }`}
    >
      <div
        className="dcpBill-status-bar"
        style={{ height: `${statusBarHeight / widthRatio}vw` }}
      />
      <div
        className={`dcpBill-title-bar ${titleBarClass}`}
        style={{ height: `${navHeight / widthRatio}vw` }}
      >
        <div className="cover" ref={titleCoverRef} />
        <div className="title">{title}</div>
        <div className="left" onClick={onBack}>
          <img
            src={`${titleBarClass === 'white' ? whiteIcon : blackIcon}`}
            alt=""
          />
        </div>
        <div className="right" onClick={() => callback && callback()}>
          {label}
        </div>
      </div>
    </div>
  ) : null;
}

TitleBar.propTypes = {
  pageName: PropTypes.string,
  title: PropTypes.string,
  scrollYNow: PropTypes.number,
  onPageReturn: PropTypes.func,
};

TitleBar.defaultProps = {
  pageName: '',
  title: '',
  scrollYNow: -1,
};

export default TitleBar;
