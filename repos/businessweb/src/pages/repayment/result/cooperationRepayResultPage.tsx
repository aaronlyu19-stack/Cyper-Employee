import './style.less';

import { device } from '@shuhejs/device';
import ShuheAPI from '@shuhejs/shuheapi';

import { Handling, RepayResult } from '../components';
import { HeadInfoBox } from './components';
import { useResultInit } from './hooks/useResultInit';
import { useResultNavigationBar } from './hooks/useResultNavigationBar';
import { useResultPolling } from './hooks/useResultPolling';

const prefixCls = 'repayment-result';

const POP_WINDOW_LINK = 'huanbei://popWindow' as const;

export const CooperationRepayResultPage = () => {
  useResultNavigationBar();

  const { dataSource, repayLogId, handleInfo, countdown, setCountdown } =
    useResultInit();

  const {
    handling,
    changeHandling,
    loop,
    btnsBox,
    resultObj,
    resetResultInfo,
    successInfo,
  } = useResultPolling({ cachedData: dataSource, repayLogId, countdown });

  const renderQueryRepayStatusView = () => {
    return (
      <Handling
        handleInfo={handleInfo}
        isHandling={changeHandling}
        track={`还款结果页_还款处理中_loading`}
        computedCurrent={(time: number) => {
          setCountdown(time);
        }}
        loop={loop}
        payResult={resultObj}
      />
    );
  };

  const handleButtonClick = (url: string) => {
    if (url === POP_WINDOW_LINK) {
      ShuheAPI.popWindow();
      return;
    }
    const options = device.isInApp ? { dismissSelf: true } : { replace: true };
    ShuheAPI.openUrl(url, null, options);
  };

  const renderRepayResultView = () => {
    const renderBottomButtons = () => {
      return (
        btnsBox.length > 0 && (
          <div className={`${prefixCls}-btns`}>
            {btnsBox.filter(Boolean).map((itm, index) => (
              <button
                key={`${itm.url}-${index}`}
                type="button"
                className={`${
                  btnsBox.length === 2 && index === 0 ? 'gap' : ''
                } ${prefixCls}-btns_${itm.light ? 'on' : 'off'}`}
                onClick={() => handleButtonClick(itm.url)}
              >
                {itm.text}
              </button>
            ))}
          </div>
        )
      );
    };

    return (
      <>
        <div className={`${prefixCls}_mask`} />
        <div>
          <HeadInfoBox {...resultObj} desc={resetResultInfo.describe} />
          <RepayResult
            dataSource={dataSource}
            hasHervyLine
            successInfo={successInfo}
          />
          {renderBottomButtons()}
          <div className={`${prefixCls}-bottom-safaArea`} />
        </div>
      </>
    );
  };

  return (
    <div className={`${prefixCls}`}>
      {handling ? renderQueryRepayStatusView() : renderRepayResultView()}
    </div>
  );
};
