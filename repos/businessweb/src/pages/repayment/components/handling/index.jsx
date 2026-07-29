/* eslint-disable */
import PropTypes from 'prop-types';
import React, { useEffect, useRef, useState } from 'react';
import { bizTrack } from '../../util';
import './style.less';

const prefixCls = 'handing-info';
let timer = 0;
let t = 0;
const unit = '秒';

function Handling({
  handleInfo,
  isHandling,
  track,
  computedCurrent,
  loop,
  payResult,
}) {
  const [num, setNum] = useState();
  const handlingRef = useRef();
  const { waitingTime, waitingStatusDesc, waitingTimeDesc } = handleInfo || {};
  handlingRef.current = isHandling;

  const resetRes = () => {
    clearInterval(timer);
    handlingRef.current();
  };

  const countDown = (time = 10) => {
    t = time;
    timer = setInterval(() => {
      if (t >= 1 && loop) {
        setNum(t);
        if ((t % 2 === 0 && t !== time) || t === 1) computedCurrent(t);
        t -= 1;
      } else {
        resetRes();
      }
    }, 1000);
  };

  useEffect(() => {
    if (waitingTime) {
      countDown(waitingTime);
      bizTrack(track);
    }

    return function cleanup() {
      clearInterval(timer); // 组件销毁时清除timer
    };
  }, [waitingTime]);

  return (
    <div>
      {typeof num === 'number' && num > 0 && (
        <div className="handing-container">
          {/* 面板消失时，加入淡出的动效 */}
          <div className={`${prefixCls} ${!loop ? 'hide_handing' : null}`}>
            {loop && (
              <div className={`${prefixCls}_num_container`}>
                {/* loading动效 */}
                <div className={`${prefixCls}_gif`}>
                  <div className={`${prefixCls}_gif_left`}></div>
                  <div className={`${prefixCls}_gif_right`}></div>
                  <div className={`${prefixCls}_gif_mask`}></div>
                </div>
                <div className={`${prefixCls}_circle`}>
                  <span className={`${prefixCls}_circle_num`}>{num}</span>
                  <span className={`${prefixCls}_circle_unit`}>{unit}</span>
                </div>
              </div>
            )}
            <div className={`${prefixCls}_describe`}>
              <div className={`${prefixCls}_describe_state`}>
                {waitingStatusDesc}
              </div>
              <div className={`${prefixCls}_describe_tip`}>
                {waitingTimeDesc}
              </div>
            </div>
          </div>
          {/* 还款结果在倒计时结束前返回时，为了衔接还款结果状态的icon的动画效果，先展示1秒中状态的icon */}
          {!loop && (
            <div className={`result_icon ${!loop ? 'result_icon_show' : null}`}>
              {/* 去除衔接动画 */}
              {/* <img className="result_icon_img" src={payResult.icon} alt="" /> */}
            </div>
          )}
        </div>
      )}
    </div>
  );
}

Handling.propTypes = {
  handleInfo: PropTypes.shape(),
  isHandling: PropTypes.func,
  track: PropTypes.string,
  loop: PropTypes.bool,
  computedCurrent: PropTypes.func,
  payResult: PropTypes.shape(),
};

export default Handling;
