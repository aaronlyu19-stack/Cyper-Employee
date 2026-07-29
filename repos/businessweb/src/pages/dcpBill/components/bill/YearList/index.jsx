import './style.less';

import ShuheAPI from '@shuhejs/shuheapi';
import { device } from '@shuhejs/device';
import PropTypes from 'prop-types';
import React, { useEffect, useState } from 'react';

import { showToast } from '@/utils/index';

import { onTrack } from '../../../dcpBillUtils';
import { getMyHistoryBillData } from '../../../services';
import ListItemPro from '../../listitem/Pro';
import ModalPicker from '../../modal/Picker';

function YearList({ pageName, dataSource, maxYearNo, minYearNo, yearNo }) {
  const prefixCls = 'bill-year-list';

  const [yearData, setYearData] = useState(dataSource);
  const [currentYear, setCurrentYear] = useState(yearNo);
  const [isPickerVisible, setIsPickerVisible] = useState(false);
  const hasNext = currentYear < maxYearNo;
  const hasPrevious = currentYear > minYearNo;

  useEffect(() => {
    setYearData(dataSource);
  }, [dataSource]);

  const getYearData = (value) => {
    const currentYearTemp = currentYear;
    setCurrentYear(value);
    getMyHistoryBillData({ yearNo: value })
      .then(({ data = {} }) => {
        setYearData(data.monthBillInfoList || []);
      })
      .catch(({ msg }) => {
        setCurrentYear(currentYearTemp);
        showToast(msg || '系统忙不过来了，请稍候再试');
      });
  };

  const getYearListItem = (itm = {}) => {
    const {
      billMonthStr,
      cardTitle,
      billYearStr,
      billRepayAmountDesc,
      statusDesc,
    } = itm;
    const data = {
      name: cardTitle,
      value: billRepayAmountDesc,
      desc: statusDesc,
      onListClick: () => {
        onTrack(`${pageName}查看账单_点击`, { button_nam: billMonthStr });
        let url = `${window?.location?.origin}${window?.head?.CONTEXT_PATH}dcpBill-monthDetail?titleBarHidden=1`;
        if (device.mpaas) {
          url = 'huanbei://mPaaS/dcpBillMonthDetail?titleBarHidden=1';
        }
        ShuheAPI.openUrl(url, {
          pageNo: 0,
          year: currentYear,
          monthStr: billMonthStr,
        });
      },
    };

    return <ListItemPro key={`${billYearStr}-${billMonthStr}`} {...data} />;
  };

  const onYearClick = (type) => {
    onTrack(`${pageName}${type ? '上一年' : '下一年'}_点击`);
    const value = type ? Number(currentYear) - 1 : Number(currentYear) + 1;
    getYearData(value);
  };

  const onPickerOK = (value) => {
    onTrack(`${pageName}年份筛选_确认_点击`, { button_nam: value });
    getYearData(value);
    setIsPickerVisible(false);
  };

  return (
    <div className={`${prefixCls}`}>
      <div className={`${prefixCls}-title dcpBill-center-between`}>
        <div
          className={`${hasPrevious ? '' : 'dcpBill-opacity-0'}`}
          onClick={() => hasPrevious && onYearClick(true)}
        >
          上一年
        </div>
        <div
          className="current dcpBill-center-vertically"
          onClick={() => {
            if (hasPrevious || hasNext) {
              onTrack(`${pageName}年份筛选_点击`);
              onTrack(`${pageName}年份筛选_曝光`);
              setIsPickerVisible(true);
            }
          }}
        >
          {currentYear}年
          <div
            className={`triangle-down${
              hasPrevious || hasNext ? '' : ' dcpBill-display-none'
            }`}
          />
        </div>
        <div
          className={`${hasNext ? '' : 'dcpBill-opacity-0'}`}
          onClick={() => hasNext && onYearClick(false)}
        >
          下一年
        </div>
      </div>
      <div>{yearData.map((itm) => getYearListItem(itm))}</div>
      <ModalPicker
        visible={isPickerVisible}
        maxDate={maxYearNo.toString()}
        minDate={minYearNo.toString()}
        initDate={currentYear.toString()}
        popup
        onOk={onPickerOK}
        onCancel={() => {
          onTrack(`${pageName}年份筛选_取消_点击`);
          setIsPickerVisible(false);
        }}
      />
    </div>
  );
}

YearList.propTypes = {
  pageName: PropTypes.string,
  dataSource: PropTypes.arrayOf(PropTypes.object),
  maxYearNo: PropTypes.number,
  minYearNo: PropTypes.number,
  yearNo: PropTypes.number,
};

export default YearList;
