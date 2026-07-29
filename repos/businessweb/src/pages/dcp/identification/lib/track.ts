import { EVENT_TYPE } from '@/constant';
import { FORM_FIELDS } from '@/pages/dcp/identification/components/CardForm';
import { CardStatus } from '@/pages/dcp/identification/components/CardForm/Card';
import ShuheApi from '@shuhejs/shuheapi';

import { ID_RECOGNITION } from '@/pages/dcp/identification/constant';

export const PAGE_NAME = '还享花-开户-身份验证⻚_H5';

/**
 * @description 身份证补件面埋点event key
 * http://moka.dmz.prod.caijj.net/emirrormgr/#/taskDetails?id=275
 */
export const EVENT_KEY = {
  PAGE_EXPLOSURE: 'de474c06-1992-4411-8b91-6bf19ae5d7c9', //{⻚⾯名称/pageName}_⻚⾯曝光
  BACK_CLICK: '27c91c3f-e2ba-4d22-b59f-8a1e008de563', // 还享花-开户-身份验证⻚_退出_点击
  CONSULT_CLICK: 'dd2cb309-9f6e-474c-be81-c04dd65c82e5', // 还享花-开户-身份验证⻚_在线客服_点击

  FRONT_CARD_CLICK: 'a2ff05b1-d274-49a4-add1-e5edc38af850', // 还享花-开户-身份验证⻚_正面拍摄_点击
  FRONT_CARD_RESULT: '2d7b45f6-24f2-45ff-988c-540382162dc4', // 还享花-开户-身份验证⻚_正面拍摄_返回结果_{结果}

  BACK_CARD_CLICK: '107d9db8-f925-4253-aef1-b181fe0ba07c', // 还享花-开户-身份验证⻚_反面拍摄_点击
  BACK_CARD_RESULT: 'aee5a081-ba6b-4b47-b1bf-c26ca4abc975', // 还享花-开户-身份验证⻚_反面拍摄_返回结果_{结果}

  QUESTION_CLICK: 'bf8d3b1b-cf50-4fa5-a42d-0e370a6e8078', // 还享花-开户-身份验证⻚_失败说明（拍摄遇到问题）_点击
  SUBMIT_CLICK: '2930bc82-5c95-4fd9-bd40-ae657ce80370', // 还享花-开户-身份验证⻚_提交_点击
  SUBMIT_RESULT: '40a5e72e-fda8-4cb1-818c-d145383326ab', // 还享花-开户-身份验证⻚_提交_返回结果_{结果}

  INFO_ERR_MODAL_EXPOSURE: '8f174e95-716a-4a0f-a063-de8833ec06da', // {⻚⾯名称/pageName}_{正/反}⾯拍摄失败弹窗_曝光
  INFO_ERR_MODAL_OK_CLICK: 'b86b4a0b-ddf5-4a13-9195-7b2f21549712', // {⻚⾯名称/pageName}_{正/反}⾯拍摄失败弹窗_重新识别_点击
  INFO_ERR_MODAL_CANCEL_CLICK: '4db87b29-d9bb-4188-857f-af1ab386e85b', // {⻚⾯名称/pageName}_{正/反}⾯拍摄失败弹窗_{按钮文案}_点击

  NAME_EDIT: 'c33b6132-0a5d-44bb-b0d5-2b77ed4a4309', // 还享花-开户-身份验证⻚_修改姓名_文本框编辑
  ISSURE_EDIT: '34aa96b9-ba1f-41c1-a7b4-ac6732feadea', // 还享花-开户-身份验证⻚_修改发证机关_文本框编辑

  //-------旧埋点事件--------
  LIST_EXPOSURE: '5349b35f-2145-4c7d-b2c6-51215799cce7', // 还享花-开户-身份验证⻚_识别方式列表框_曝光
  LIST_SELECT_CLICK: 'a941cd04-07cc-4573-b718-0fdbf3027aaa', // 还享花-开户-身份验证⻚_识别方式列表框_{自动识别证件/拍照上传识别/从相册中选择}_点击
  LIST_CANCEL_CLICK: '5f6ebb41-fd31-4a9e-a995-b5dd9c7b7856', // 还享花-开户-身份验证⻚_识别方式列表框_{取消}_点击

  CONFIRM_MODAL_EXPOSURE: '23847ec1-f198-4855-bd9a-d7cb4a9ef57e', // {页面名称}_信息确认弹窗_曝光
  CONFIRM_MODAL_CANCEL_CLICK: '8b70b1c9-bd3b-43d9-a65b-474550040e35', // {页面名称}_信息确认弹窗_去修改_点击
  CONFIRM_MODAL_OK_CLICK: 'a144384c-d7db-40d8-9cb5-8c4461040c6c', // {页面名称}_信息确认弹窗_确认无误_点击
};

export const onTrack = (params) => {
  const { eventKey, eventName, eventParams, eventTypeObj = EVENT_TYPE.CLICK } = params;
  let eventNameArr: string[] = [];
  eventNameArr.push(PAGE_NAME);
  eventNameArr.push(eventName);
  eventNameArr.push(eventTypeObj.label);
  ShuheApi.track({
    eventKey,
    eventName: eventNameArr.join('_'),
    eventParams,
    eventType: eventTypeObj.val,
  });
};

export const CardStatusTrackLabel = {
  [CardStatus?.RESCAN]: '重新上传',
  [CardStatus?.INIT]: '上传',
};

/**
 * 身份证卡片点击埋点：区分正反面、及识别状态
 */
export const cardClickTrack = (side, status) => {
  const trackStrategy = {
    [ID_RECOGNITION.ID_SIDE.front]: () => {
      onTrack({
        eventKey: EVENT_KEY.FRONT_CARD_CLICK,
        // eventName: `身份证人像面${CardStatusTrackLabel[status]}`,
        eventName: `正⾯拍摄`,
      });
    },
    [ID_RECOGNITION.ID_SIDE.back]: () => {
      onTrack({
        eventKey: EVENT_KEY.BACK_CARD_CLICK,
        // eventName: `身份证国徽面${CardStatusTrackLabel[status]}`,
        eventName: `反⾯拍摄`,
      });
    },
  };
  trackStrategy[side] && trackStrategy[side]();
};

/**
 * 识别结果埋点
 */
export const scanResultTrack = (side: number, status: CardStatus, resultType: number) => {
  const resultList = ['成功', '失败'];
  const trackStrategy = {
    [ID_RECOGNITION.ID_SIDE.front]: () => {
      ShuheApi.track({ eventName: `${PAGE_NAME}_正⾯拍摄_返回结果_${resultList[resultType - 1]}`, eventKey: EVENT_KEY.FRONT_CARD_RESULT, eventType: EVENT_TYPE.RESULT });
      // onTrack({
      //   eventKey: EVENT_KEY.FRONT_CARD_RESULT,
      //   // eventName: `身份证人像面${CardStatusTrackLabel[status]}`,
      //   eventName: `正⾯拍摄_返回结果_${resultList[resultType-1]}`,
      //   eventTypeObj: EVENT_TYPE.RESULT,
      // });
    },
    [ID_RECOGNITION.ID_SIDE.back]: () => {
      ShuheApi.track({ eventName: `${PAGE_NAME}_反⾯拍摄_返回结果_${resultList[resultType - 1]}`, eventKey: EVENT_KEY.BACK_CARD_RESULT, eventType: EVENT_TYPE.RESULT });
      // onTrack({
      //   eventKey: EVENT_KEY.BACK_CARD_RESULT,
      //   // eventName: `身份证国徽面${CardStatusTrackLabel[status]}`,
      //   eventName: `反⾯拍摄_返回结果_${resultList[resultType-1]}`,
      //   eventTypeObj: EVENT_TYPE.RESULT,
      // });
    },
  };
  trackStrategy[side] && trackStrategy[side]();
};

/**
 * 识别方式的点击埋点
 */
export const modeClickTrack = (side: number, status: CardStatus, modeLabel: string) => {
  const trackStrategy = {
    [ID_RECOGNITION.ID_SIDE.front]: () => {
      onTrack({
        eventKey: EVENT_KEY.FRONT_CARD_CLICK,
        // eventName: `身份证人像面${CardStatusTrackLabel[status]}_${modeLabel}`,
        eventName: `正⾯拍摄_${modeLabel}`,
      });
    },
    [ID_RECOGNITION.ID_SIDE.back]: () => {
      onTrack({
        eventKey: EVENT_KEY.BACK_CARD_CLICK,
        // eventName: `身份证国徽面${CardStatusTrackLabel[status]}_${modeLabel}`,
        eventName: `反⾯拍摄_${modeLabel}`,
      });
    },
  };
  trackStrategy[side] && trackStrategy[side]();
};

/**
 * 输入项聚焦埋点
 */
export const focusTrack = (field) => {
  const fieldStrategy = {
    [FORM_FIELDS.name.field]: () => {
      onTrack({
        eventKey: EVENT_KEY.NAME_EDIT,
        eventName: '修改' + FORM_FIELDS.name.label,
        eventTypeObj: EVENT_TYPE.INPUT_EDIT,
      });
    },
    [FORM_FIELDS.issueGroup.field]: () => {
      onTrack({
        eventKey: EVENT_KEY.ISSURE_EDIT,
        eventName: '修改' + FORM_FIELDS.issueGroup.label,
        eventTypeObj: EVENT_TYPE.INPUT_EDIT,
      });
    },
  };
  fieldStrategy[field] && fieldStrategy[field]();
};
