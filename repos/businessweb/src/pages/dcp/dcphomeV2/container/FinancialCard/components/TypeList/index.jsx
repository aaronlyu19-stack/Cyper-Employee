import './styles.less';

import ShuheAPI from '@shuhejs/shuheapi';
import { parseUrl } from '@shuhejs/utils';
import React, { useEffect, useRef, useState } from 'react';

import { TipsModal } from '@/components';
import { EVENT_TYPE } from '@/constant';
import {
  getStageDetais,
  updateTradeStage,
} from '@/pages/dcp/dcphomeV2/services';
import { showToast, useTrack } from '@/utils/index';

import { EVENT_KEY_V2 } from '../../../../constants';
import { StageModal } from '../../components'; // eslint-disable-line

const PAGE_NAME = '还享花主页';

const ENTRY_MAP = {
  MY_BILL: 'MY_BILL',
  TRANS_LOG: 'TRANS_LOG',
  SET_STAGE: 'SET_STAGE',
  COUPON: 'COUPON',
};

const TypeList = ({ dataSource = {} }) => {
  const prefixCls = 'typeListWrapperV2';
  const track = useTrack(PAGE_NAME);

  const [typeList, setTypeList] = useState([]);
  const [modalShow, setModalShow] = useState(false);
  const [stageInfo, setStageInfo] = useState({});
  const [tipsModalVisible, setTipsModalVisible] = useState(false);
  const tipsModalConfig = useRef({});

  const generateTypeList = () => {
    const { fastEntryList = [] } = dataSource || {};

    const generateTypeListItm = (itm) => {
      const {
        contentValue = '',
        entryItem = '',
        topRightTag = '',
        jumpUrl = '',
        queryBillMonth = '',
        itemCode = '',
      } = itm || {};
      let jmpUrl = '';
      if (jumpUrl) {
        const { url: resUrl } = parseUrl(jumpUrl, {
          billMonthStr: queryBillMonth,
        });
        jmpUrl = resUrl;
      }
      const btnObj = {
        buttonDesc: contentValue,
        content: entryItem,
        topRightTag,
        url: jmpUrl,
        itemCode,
      };

      return btnObj;
    };

    const entryList = fastEntryList.map(generateTypeListItm);
    setTypeList(entryList);
  };

  useEffect(generateTypeList, [dataSource]);

  useEffect(() => {
    if (Object.keys(stageInfo).length > 0) {
      setModalShow(true);
    }
  }, [stageInfo]);

  const getStageModalInfo = () => {
    getStageDetais({ fromH5: true }, { showLoading: true })
      .then(({ data = {} }) => {
        setStageInfo(data);
      })
      .catch(({ message }) => {
        showToast(message || '系统忙不过来了，请稍后重试');
      });
  };

  const updateStage = (stage) => {
    updateTradeStage({ stage })
      .then(({ data = {} }) => {
        showToast('分期设置成功，下笔订单生效');
        setTypeList((prev) => {
          const newStageDesc = data.stageContent;
          const newVal = Array.from(prev);
          newVal[0].buttonDesc = newStageDesc;
          return newVal;
        });
      })
      .catch(({ message }) => {
        showToast(message || '系统忙不过来了，请稍后重试');
      });
  };

  const modalConfig = {
    ...stageInfo,
    position: 'bottom',
    visible: modalShow,
    onOk: (stage) => updateStage(stage),
    onCancel: () => setModalShow(false),
    onIconClick: ({ message }) => {
      console.log('onIconClick message: ', message);
      tipsModalConfig.current = {
        position: 'center',
        content: message,
        btns: [
          {
            text: '我知道了',
            onClick: () => setTipsModalVisible(false),
          },
        ],
      };
      setTipsModalVisible(true);
    },
  };

  const renderFastEntryListItm = (itm, index, origin) => {
    const itmPrefixCls = `${prefixCls}__item`;

    const itmNum = origin.length > 0 ? origin.length : 4;
    const itmWidthPoint = 1 / itmNum;
    const itmWidth = itmWidthPoint * 100;

    const {
      buttonDesc = '',
      content = '',
      topRightTag = '',
      itemCode = '',
    } = itm || {};

    const onFastEntryClick = (itemData) => {
      const { url } = itemData;
      if (!url) {
        track({
          eventKey: EVENT_KEY_V2.TYPE_LIST_STAGE_CLICK,
          eventType: EVENT_TYPE.CLICK.val,
          behaviorName: '分期设置_元素点击',
        });

        getStageModalInfo();
      } else {
        console.log('jumpUrl: ', url);

        let trackObj = {};

        switch (itemCode) {
          case ENTRY_MAP.MY_BILL:
            trackObj = {
              eventKey: EVENT_KEY_V2.TYPE_LIST_BILL_CLICK,
              eventType: EVENT_TYPE.CLICK.val,
              behaviorName: '查看账单_元素点击',
            };
            break;
          case ENTRY_MAP.COUPON:
            trackObj = {
              eventKey: EVENT_KEY_V2.TYPE_LIST_COUPON_CLICK,
              eventType: EVENT_TYPE.CLICK.val,
              behaviorName: '优惠券_元素点击',
            };
            break;
          case ENTRY_MAP.TRANS_LOG:
            trackObj = {
              eventKey: EVENT_KEY_V2.TYPE_LIST_RECODE_CLICK,
              eventType: EVENT_TYPE.CLICK.val,
              behaviorName: '查看交易记录_元素点击',
            };
            break;
          default:
            break;
        }

        track(trackObj);

        ShuheAPI.openUrl(url);
      }
    };

    return (
      <div
        className={itmPrefixCls}
        key={index}
        style={{ width: `${itmWidth}%` }}
        onClick={() => onFastEntryClick(itm)}
      >
        {buttonDesc && (
          <div
            className={`${itmPrefixCls}-title`}
            dangerouslySetInnerHTML={{ __html: buttonDesc }}
          />
        )}
        {content && (
          <div
            className={`${itmPrefixCls}-content`}
            dangerouslySetInnerHTML={{ __html: content }}
          />
        )}
        {topRightTag && (
          <div className={`${itmPrefixCls}-corner`}>
            <div className={`${itmPrefixCls}-corner__text`}>{topRightTag}</div>
          </div>
        )}
      </div>
    );
  };

  return (
    <>
      <div className={prefixCls}>{typeList.map(renderFastEntryListItm)}</div>
      {modalShow && <StageModal {...modalConfig} />}
      {tipsModalVisible && <TipsModal {...tipsModalConfig.current} />}
    </>
  );
};

export default TypeList;
