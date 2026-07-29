import device from '@shuhejs/device';
import { useEffect, useState } from 'react';

import Dialog from '@/components/Dialog';
import closeIcon from '@/pages/dcp/images/close.png';

import BankCardList, { IBankCardListProps } from './BankCardList';
import styles from './index.less';

interface IBankCardProps {
  cardPurpose: string;
  title: React.ReactNode | string;
  visible: boolean;
  bankCardListProps: IBankCardListProps;
  mask?: boolean; // 是否显示蒙层
  maskClosable?: boolean; // 点击蒙层时是否关闭 dialog
  onClose: () => void;
  notice?: string;
  jumpToAddBank: () => void;
}

export default function BankCard(props: IBankCardProps) {
  const {
    title,
    visible,
    onClose,
    mask = true,
    maskClosable = true,
    bankCardListProps,
    notice,
    jumpToAddBank,
  } = props;
  const [defaultData, setDefaultData] = useState(
    bankCardListProps.defaultValue,
  );
  const handleOnClose = () => {
    onClose();
  };

  // 判断是否是非App环境
  // const isNotApp = useMemo(() => {
  //   const { isApp } = ShuheAPI.detectEnv();
  //   return !isApp;
  // }, []);

  useEffect(() => {
    document.documentElement.style.overflow = visible ? 'hidden' : 'scroll';
  }, [visible]);

  useEffect(() => {
    setDefaultData(bankCardListProps.defaultValue);
  }, [bankCardListProps.defaultValue]);

  const dialogTitle = title ? `选择${title}` : '';

  const setHeaderNode = () => {
    return (
      <div className={styles.modalHeader}>
        <div className={styles.modalBack} />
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

  const setFooterNode = () => {
    // TODO，添加储蓄卡功能有mPaaS离线版本，但没有HTTP H5版本，产品确认在非App环境中暂时隐藏此入口，待以后有H5版本后再开放
    // creditweb绑卡功能已接入微信小程序，当环境为微信小程序时展示添加储蓄卡功能
    if (device?.wechat && device?.weWebview !== true) {
      return <></>;
    }

    return (
      <>
        <div className={styles.addBankRow} onClick={jumpToAddBank}>
          <div className={styles.addBankRowCircleIcon} />
          <span className={styles.addBankRowTxt}>{`添加${title}`}</span>
          <div className={styles.addBankRowArrowIcon} />
        </div>
        {/* <div className={styles.supportBanks} onClick={handleJump}>
          查看支持银行
        </div> */}
      </>
    );
  };

  // const handleJump = () => {
  //   // const jumUrl = getAvailableBanksUrl(loanLifeToken);
  //   // onDevelopTrack(`${dialogTitle}_支持银行卡_点击`, { jumUrl });
  //   // ShuheApi.openUrl(jumUrl);
  // };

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
      footerNode={setFooterNode()}
      dialogClassName={styles.modalContainer}
      dialogWrapClassName={styles.modalWrap}
      // 操作
      onClose={handleOnClose}
    >
      {notice}
      <BankCardList
        {...{ ...bankCardListProps, ...{ defaultValue: defaultData } }}
      />
    </Dialog>
  );
}
