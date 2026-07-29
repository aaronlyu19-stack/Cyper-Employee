import { Toast } from '@shuhecomp/polyfill-js';

import confplus from '@/services/confplus';

// import ShuheAPI from '@shuhejs/shuheapi';
import * as Services from '../services';
import { BUTTON_TYPES, TAB_ITEMS } from './constant';
import { getRepayType } from './repayType';

const toastErrInfo = (err: any) => {
  const { message } = err;
  Toast.info(message || '系统忙不过来了');
};

export default {
  namespace: 'loanDetailStore',
  state: {
    // 页面数据
    dataSource: {},

    // 弹窗数据及状态
    // 1-提示弹窗
    modalConfig: {},
    modalVisible: false,
    // 2-规则弹窗
    ruleDialogConfig: {}, // 规则弹窗
    ruleDialogVisible: false,
    // 3-提前结清审核中弹窗
    repayDialogConfig: {}, // 提前结清拦截弹窗
    repayDialogContinueData: {},
    repayDialogVisible: false,
    // 4-提前结清挽留弹窗
    earlySettleDailogV1Config: {},
    earlySettleDailogV1Visible: false,
    earlySettleDailogV2Config: {},
    earlySettleDailogV2Visible: false,

    // 合并多期还款的弹窗状态
    overdueRepayModalVisible: false,
    overdueRepayModalConfig: {},

    // 计划和记录区域的状态
    currentTabKey: TAB_ITEMS[0].value, // 详情tab选中的key，默认为计划
    planExpand: false, // 计划栏是否展开结清项
    recordExpandState: {}, // 记录栏各项展开状态记录
    // 控制底部按钮样式的状态
    btnStyleMap: {
      [BUTTON_TYPES.EARLY_REPAY]: 'followed',
      [BUTTON_TYPES.CUSTOMER]: 'followed',
      [BUTTON_TYPES.NEGOTIATE_REPAY]: 'followed',
      [BUTTON_TYPES.REPAY_PROCESSING]: 'followed',
    },
    // 控制添加到日历的状态，添加成功后，先在本地隐藏，同时上报成功到后台
    needAddRepayNotice: true,
    // 添加日程相关数据
    calendarData: null,

    repayLogTabState: {
      // 还款记录tab网络错误状态
      repayLogError: false,
      // 还款记录tab是否有下一页
      hasNext: false,
      // 还款记录tab当前页码
      repayLogPageIndex: 1,
      // 还款记录tab扩展信息
      extendInfo: '',
      // 还款记录tab最后一条记录id
      lastId: '',
    },

    // 控制还款tab是否要走分页的逻辑
    enableRepayTabPagination: false,
    // 当前账单的资金包 - 在调用 loanDetail 接口后赋值
    assetId: undefined,
  },
  subscriptions: {},
  effects: {
    *initLoanDetailData({ payload }, { call, put, select }) {
      const { params } = payload || {};
      const { orderNo, repayType } = params || {};
      // onMonitor
      try {
        const { enableRepayTabPagination } = yield select(
          (state: any) => state.loanDetailStore,
        );

        const { data } = yield call(Services.queryLoanDetail, orderNo, {
          repayType,
        });
        yield put({
          type: 'applyReduce',
          payload: {
            assetId: data?.assetId,
          },
        });

        const dataSource = enableRepayTabPagination
          ? {
              ...data,
              repayLogItem: [],
            }
          : data;

        yield put({
          type: 'applyReduce',
          payload: {
            dataSource,
          },
        });

        // 若开启分页，则初始化还款记录tab数据
        if (enableRepayTabPagination) {
          yield put({
            type: 'fetchRepayLogPage',
            payload: {
              params: {
                orderNo,
                pageIndex: 1,
                lastId: '',
                extendInfo: '',
              },
            },
          });
        }
      } catch (error) {
        console.log('debug-initdataerr', error);
        toastErrInfo(error);
      }
    },
    *getCalendarData({ payload }, { call, put }) {
      const { params } = payload || {};
      try {
        const { data } = yield call(Services.getCalendarSettingInfo, params);
        yield put({
          type: 'applyReduce',
          payload: {
            calendarData: data,
          },
        });
      } catch (error) {
        console.log('debug-initCalendarDataerr', error);
        // toastErrInfo(error);
      }
    },
    *getRepayRuleDialogContent({ payload }, { call, put }) {
      const { params } = payload || {};
      try {
        const { data } = yield call(Services.getRepayRuleDialogContent, params);
        yield put({
          type: 'applyReduce',
          payload: {
            ruleDialogConfig: data,
          },
        });
      } catch (error) {
        console.log('debug-initRuleDataerr', error);
        // toastErrInfo(error);
      }
    },
    *getOverdueOrderInfo({ payload }, { call, put }) {
      const { params, callback } = payload || {};
      try {
        const { data } = yield call(Services.queryOverdueOrderInfo, params);
        callback && callback(data);
      } catch (error) {
        console.log('debug-OverdueOrderInfoerr', error);
        toastErrInfo(error);
      }
    },
    *repayCheckSubmit({ payload }, { call, put }) {
      console.log('debug-checksubmitdata', payload);
      const { params, callback } = payload || {};
      try {
        const { data } = yield call(
          Services.repaymentPendingCheckSubmit,
          params,
        );
        callback && callback(data);
      } catch (error) {
        console.log('debug-checksubmitdata', error);
        toastErrInfo(error);
      }
    },
    *setMemory({ payload }, { call, put }) {
      console.log('debug-setmemorydata', payload);
      const { params, callback } = payload || {};
      try {
        const { data } = yield call(Services.setMemory, params);
        callback && callback(data);
      } catch (error) {
        console.log('debug-setmemorydata', error);
        toastErrInfo(error);
      }
    },
    *submitToAuditWithOrderNoList({ payload }, { call, put }) {
      console.log('debug-submitToAuditWithOrderNoList', payload);
      const { params, callback } = payload || {};
      try {
        const res = yield call(
          Services.repaymentSubmitToAuditWithOrderNoList,
          params,
        );
        callback && callback(res);
      } catch (error) {
        console.log('debug-submitToAuditWithOrderNoList', error);
        toastErrInfo(error);
      }
    },
    *markUserSettingCalendarSuccess({ payload }, { call, put }) {
      console.log('debug-markUserSettingCalendarSuccess', payload);
      const { params } = payload || {};
      try {
        const res = yield call(Services.markUserSettingCalendarSuccess, params);
        console.log('debug-markUserSettingCalendarSuccess-res', res);
      } catch (error) {
        console.log('debug-markUserSettingCalendarSuccess-err', error);
        // toastErrInfo(error);
      }
    },
    *getLoanDetailConfig({ payload }, { call, put }) {
      try {
        const { data } = yield call(confplus.get, 'loan_detail_view_config');
        console.log('debug-res', data);
        const { btnStyleMap } = data;
        if (btnStyleMap && Object.keys(btnStyleMap)?.length) {
          yield put({
            type: 'applyReduce',
            payload: {
              btnStyleMap,
            },
          });
        }
      } catch (error) {
        // toastErrInfo(error);
      }
    },

    *fetchRepayLogPage({ payload }, { call, put, select }) {
      const { params } = payload || {};
      const { pageIndex } = params || {};
      // console.log('debug-fetchRepayLogPage', params);
      try {
        const repayType = getRepayType();
        const { assetId } = yield select((state: any) => state.loanDetailStore);
        const res = yield call(Services.queryRepayLog, {
          ...params,
          ...(assetId ? { assetId } : {}),
          ...(repayType ? { repayType } : {}),
        });
        const { data } = res || {};
        const {
          repayLogItem = [],
          hasNext = false,
          extendInfo = '',
          lastId = '',
        } = data || {};

        yield put({
          type: 'appendRepayLogData',
          payload: {
            repayLogItem: repayLogItem || [],
          },
        });

        yield put({
          type: 'updateRepayLogTabState',
          payload: {
            repayLogTabStateData: {
              repayLogError: false,
              hasNext,
              repayLogPageIndex: Number(pageIndex) + 1,
              extendInfo,
              lastId,
            },
          },
        });
      } catch {
        yield put({
          type: 'updateRepayLogTabState',
          payload: {
            repayLogTabStateData: {
              repayLogError: true,
              repayLogPageIndex: pageIndex,
              hasNext: false,
            },
          },
        });
      }
    },
  },
  reducers: {
    applyReduce(state: any, action: any) {
      return { ...state, ...action.payload };
    },

    appendRepayLogData(state: any, action: any) {
      const { repayLogItem = [] } = action.payload;
      // 如果新数据为空，直接返回原状态
      if (!repayLogItem.length) {
        return state;
      }

      // 如果原数据为空，直接设置新数组
      if (!state.dataSource?.repayLogItem) {
        return {
          ...state,
          dataSource: {
            ...state.dataSource,
            repayLogItem,
          },
        };
      }

      // 合并数组
      const newRepayLogItem =
        state.dataSource?.repayLogItem?.concat?.(repayLogItem) || [];

      return {
        ...state,
        dataSource: {
          ...state.dataSource,
          repayLogItem: newRepayLogItem,
        },
      };
    },

    updateRepayLogTabState(state: any, action: any) {
      // 如果传入的数据为空，直接返回原状态，避免不必要的对象创建
      if (!action.payload?.repayLogTabStateData) {
        return state;
      }

      const { repayLogTabState } = state;
      const { repayLogTabStateData } = action.payload;

      // 只有确实需要更新时才创建新对象
      return {
        ...state,
        repayLogTabState: { ...repayLogTabState, ...repayLogTabStateData },
      };
    },

    // clearRepayLogItem(state: any) {
    //   const { dataSource, ...restState } = state;
    //   const { repayLogItem, ...restDataSource } = dataSource || {};

    //   return {
    //     ...restState,
    //     dataSource: restDataSource,
    //   };
    // },
  },
};
