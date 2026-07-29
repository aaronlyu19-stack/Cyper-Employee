import './style.less';

import PropTypes from 'prop-types';
import React from 'react';

import { ADD_ICON } from '../../../../img';
import HalfPopup from '../index';

const prefixCls = 'card-list-popup';
function CardListPopup(props) {
  const {
    popup,
    visible,
    onCancel,
    cardDataSource,
    getSubCardList,
    addCardClick,
  } = props;
  const renderContent = () => {
    return (
      <>
        {/* {cardDataSource?.find((itm) => !itm.available) ? ( */}
        <>
          <div className={`${prefixCls}-card-tips`}>
            受资方限制，部分银行卡无法用于该笔还款
          </div>
          <div className={`${prefixCls}-card-tips-space`} />
        </>
        {/* ) : (
          ''
        )} */}
        <div className={`${prefixCls}-card-main-list`}>
          {cardDataSource?.map((itm) => getSubCardList(itm))}
        </div>
        <div className={`${prefixCls}-card-add`} onClick={addCardClick}>
          <div className={`${prefixCls}-card-add-text`}>
            <img
              src={ADD_ICON}
              alt=""
              className={`${prefixCls}-card-add-text-icon`}
            />
            添加储蓄卡
          </div>
        </div>
      </>
    );
  };
  return (
    <HalfPopup
      popup={popup}
      visible={visible}
      title={'选择还款银行卡'}
      onCancel={onCancel}
      content={renderContent()}
      onMaskClick={onCancel}
    />
  );
}

CardListPopup.propTypes = {
  popup: PropTypes.any,
  visible: PropTypes.bool,
  onCancel: PropTypes.func,
  content: PropTypes.any,
};

export default CardListPopup;
