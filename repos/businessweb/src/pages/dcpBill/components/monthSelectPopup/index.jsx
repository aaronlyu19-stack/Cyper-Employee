import React, { useEffect, useMemo, useRef, useState } from 'react';

import CLOSE_ICON from './img/closeIcon.png';
import styles from './style.less';

// 日期列表
const createDateMap = (moreDateArea) => {
  const date = new Date();
  const dateMap = [];
  const thisYear = date.getFullYear();
  const thisMonth = date.getMonth() + 1;
  const maxYear = moreDateArea
    ? Number(thisYear) + Number(moreDateArea)
    : thisYear;
  for (let i = 2018; i <= Number(maxYear); i++) {
    const monthList = [];
    for (
      let ii = 1;
      ii <= (!moreDateArea && i === Number(thisYear) ? Number(thisMonth) : 12);
      ii++
    ) {
      monthList.push({
        value: ii,
        text: `${ii}月`,
      });
    }
    dateMap.push({
      value: i,
      text: `${i}年`,
      children: monthList,
    });
  }
  return dateMap;
};

const matchSelected = (dateMap, data) => {
  const { year, month } = data || {};
  const thisYear = dateMap?.find((itm) => itm?.value === Number(year));
  const thisMonth = thisYear?.children?.find(
    (itm) => itm?.value === Number(month),
  );
  return [
    thisYear || dateMap[dateMap?.length - 1],
    thisMonth || dateMap[dateMap?.length - 1]?.children[0],
  ];
};

const ScrollItemsSelect = (props) => {
  const { list: orgList = [], onChangeSelect, initvalue } = props;
  // 前后拼接两个空item
  const list = [
    { text: '' },
    { text: '' },
    ...orgList,
    { text: '' },
    { text: '' },
  ];

  // console.log('debug-initv', initvalue);

  // 依据initvalue初始化时定位选中项，仅执行一次
  useEffect(() => {
    const realIndex = orgList?.findIndex(
      (item) => item?.value === initvalue?.value,
    );
    // console.log('debug-index', realIndex);
    if (realIndex > -1) {
      if (divRef.current) {
        divRef.current.scrollTop = 40 * realIndex;
      }
      setSelectd(orgList?.[realIndex]);
    }
  }, []);

  const divRef = useRef(null);
  const timerRef = useRef({ timer: null });
  const [selected, setSelectd] = useState({ value: '' });

  const handleScroll = (e) => {
    // 设置一个定时器，在滚动结束后0.1秒执行
    if (timerRef.current.timer) {
      clearInterval(timerRef.current.timer);
    }
    e.persist();
    const newTimer = setTimeout(() => {
      const top = e.target.scrollTop;
      const index = Math.round(top / 40);
      // console.log('debug-top', top, index);
      if (divRef.current) {
        divRef.current.scrollTop = 40 * index;
      }
      const realIndex = Math.max(Math.min(index + 2, list.length - 3), 2);
      setSelectd(list[realIndex]);
      onChangeSelect(list[realIndex]);
    }, 150);
    timerRef.current = { timer: newTimer };
  };

  return (
    <div
      className={styles.scrollListBox}
      style={{ height: '200px', minHeight: '200px', maxHeight: '200px' }}
      onScroll={handleScroll}
      ref={divRef}
    >
      <div className={styles.selectedLineTop} style={{ top: '95px' }} />
      <div className={styles.selectedLineBottom} style={{ top: '135px' }} />
      <div className={styles.scrollList}>
        {list.map((item, index) => {
          return (
            <div
              key={index}
              style={{
                height: '40px',
                minHeight: '40px',
                maxHeight: '40px',
                color: item.value === selected.value ? '#000000' : '',
                fontWeight: item.value === selected.value ? '500' : '',
              }}
              className={styles.scrollItem}
            >
              {item.text}
            </div>
          );
        })}
      </div>
    </div>
  );
};

const MonthSelectPopup = (props) => {
  const {
    visible,
    initValue,
    maskClosable,
    onClose,
    onSelectChange,
    moreDateArea,
  } = props;

  const dateMap = createDateMap(moreDateArea);

  const initSelected = useMemo(() => {
    return matchSelected(dateMap, initValue);
  }, [dateMap, initValue]);
  // console.log('debug-thisc', initSelected);

  const [year, setYear] = useState(initSelected[0] || dateMap[0]);
  const [month, setMonth] = useState(initSelected[1] || dateMap[0].children[0]);

  useEffect(() => {
    // console.log('');
    return () => {
      setYear(null);
      setMonth(null);
    };
  }, []);

  const onClickMask = () => {
    if (maskClosable) {
      onClose();
    }
  };

  const onConfirm = () => {
    onSelectChange(year?.value, month?.value);
    onClose();
  };

  return visible ? (
    <div className={styles.mainSelectPopupBox} onClick={onClickMask}>
      <div
        onClick={(e) => {
          e.stopPropagation();
        }}
        className={styles.mainPopupBoxContent}
      >
        <div className={styles.mainPopupBoxTitle}>
          请选择
          <div className={styles.mainPopupBoxTitleImg} onClick={onClose}>
            <img
              className={styles.mainPopupBoxTitleIcon}
              alt=""
              src={CLOSE_ICON}
            />
          </div>
        </div>
        <div
          className={styles.mainPopupBoxSelect}
          style={{ padding: '15px 30px' }}
        >
          <ScrollItemsSelect
            list={dateMap}
            onChangeSelect={(item) => {
              setYear(item);
            }}
            initvalue={initSelected?.[0]}
          />
          <ScrollItemsSelect
            list={year?.children || dateMap[0].children}
            onChangeSelect={(item) => {
              setMonth(item);
            }}
            initvalue={initSelected?.[1]}
          />
        </div>
        <div className={styles.mainPopupBoxButton} onClick={onConfirm}>
          确定
        </div>
      </div>
    </div>
  ) : null;
};

export default MonthSelectPopup;
