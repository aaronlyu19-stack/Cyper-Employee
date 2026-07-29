import React, { useContext, useEffect, useState } from 'react';

import Dialog from '@/components/Dialog';
import closeIcon from '@/pages/dcp/images/close.png';
import Context from '@/pages/dcp/lib/Context';

import styles from './index.less';

interface IBankCardProps {
  // cardPurpose: string;
  title: React.ReactNode | string;
  visible: boolean;
  mask?: boolean; // 是否显示蒙层
  maskClosable?: boolean; // 点击蒙层时是否关闭 dialog
  onClose: () => void;
  onSelect: (item: any) => void;
}

const Profession = (props: IBankCardProps) => {
  const { professionData = [] } = useContext<{ professionData: any[] }>(
    Context,
  );
  const {
    title,
    visible,
    onClose,
    onSelect,
    mask = true,
    maskClosable = true,
  } = props;

  const [pList, setPlist] = useState([]);

  const handleOnClose = () => {
    onClose();
  };

  const dialogTitle = title ? `选择${title}` : '';

  const setHeaderNode = () => {
    return (
      <div className={styles.modalHeader}>
        <div />
        {dialogTitle && (
          <div className={styles.modalTitle}>
            <span>{dialogTitle}</span>
          </div>
        )}
        <img
          src={closeIcon}
          className={styles.modalClose}
          onClick={handleOnClose}
        />
      </div>
    );
  };

  const handleOnClick = (item: any, i: number) => () => {
    const _key = item.key;
    const _list = pList;
    _list.forEach((o: any) => {
      const _k = o.key;
      o.selected = _k.key === _key.key;
    });
    setPlist([..._list]);
    onSelect && onSelect(item);
  };

  useEffect(() => {
    document.documentElement.style.overflow = visible ? 'hidden' : 'scroll';
  }, [visible]);

  useEffect(() => {
    const _list = professionData;
    // const _default = baseData.userProfessionBo.defaultUserProfession;
    // const _idx = professionData.findIndex((p: any) => {
    //   return p.label == _default;
    // });
    // if (_idx > -1) {
    //   _list.map((o: any, i: Number) => {
    //     o.selected = _idx == i ? true : false;
    //   });
    // }
    setPlist(_list);
  }, [professionData]);

  return (
    <Dialog
      // 配置
      visible={visible}
      mask={mask}
      maskClosable={maskClosable}
      destroyOnClose
      dialogAnimation="bottom-slide"
      markAnimation="fade"
      headerNode={setHeaderNode()}
      dialogClassName={styles.modalContainer}
      dialogWrapClassName={styles.modalWrap}
      // 操作
      onClose={handleOnClose}
    >
      <div className={styles.professionlist}>
        {pList.length > 0 &&
          pList.map((item: any, i) => (
            <p
              key={i}
              onClick={handleOnClick(item, i)}
              className={item.selected ? styles.selectedItem : ''}
            >
              {item.label}
              {item.selected}
              <i className={styles.statusIcon} />
            </p>
          ))}
      </div>
    </Dialog>
  );
};

export default Profession;
