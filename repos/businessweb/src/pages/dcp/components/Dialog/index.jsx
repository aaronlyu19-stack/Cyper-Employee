import './style.less';

import React, { useEffect, useState } from 'react';

import closeIcon from '@/pages/dcp/images/close.png';
import { jump } from '@/utils/index';

let inter;
function Dialog(props) {
  const { dialogInfo, bindPay } = props;
  const { title, content, subContent, closeData, buttonData } = dialogInfo;
  const [sTime, setSTime] = useState();

  const downTime = (second) => {
    let countTime = second;
    setSTime(countTime);
    const fun = () => {
      countTime--;
      setSTime(countTime);
      console.log(countTime);
      if (countTime <= 0) {
        clearInterval(inter);
        bindPay();
      }
    };
    inter = setInterval(fun, 1000);
  };

  useEffect(() => {
    let time = '';
    if (buttonData && buttonData.length === 2 && buttonData[1].isCountDown) {
      time = buttonData[1].isCountDown;
      downTime(time);
    }
  }, []);
  const btnClick = (obj, type) => {
    clearInterval(inter);
    if (obj.url) {
      jump(obj.url);
    }
    if (obj.callBack) {
      obj.callBack();
    }
  };

  return (
    <div className="dialog-bg">
      <div className="dialog-box">
        {closeData.isClose && (
          <img
            src={closeIcon}
            className="close-img"
            onClick={closeData.onClose}
          />
        )}
        {title && <div className="title">{title}</div>}
        <div className="content">{content}</div>
        {subContent && <div className="content">{subContent}</div>}
        {buttonData.length === 2 && (
          <div className="btn-box-verify">
            <button
              type="button"
              onClick={() => {
                btnClick(buttonData[0]);
              }}
            >
              {buttonData[0].buttonName}
            </button>
            <button
              type="button"
              onClick={() => {
                btnClick(buttonData[1]);
              }}
            >
              {buttonData[1].buttonName} {sTime > 0 && <span>({sTime}s)</span>}
            </button>
          </div>
        )}
        {buttonData.length === 1 && (
          <div className="btn-box-hint">
            <button
              type="button"
              onClick={() => {
                btnClick(buttonData[0]);
              }}
            >
              {buttonData[0].buttonName}
            </button>
          </div>
        )}
      </div>
    </div>
  );
}

export default Dialog;
