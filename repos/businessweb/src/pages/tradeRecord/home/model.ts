import { Toast } from '@shuhecomp/polyfill-js';

import confplus from '@/services/confplus';

import * as Services from '../services';
import { TAB_ITEMS } from './constant';

const toastErrInfo = (err: any) => {
  // eslint-disable-next-line @typescript-eslint/no-unused-vars
  const { message, developerMessage } = err;
  Toast.info(message || '系统忙不过来了');
};

const mergeRepayLogList = (oldList = [], newList = []) => {
  // 遍历旧列表， 合并‘相同月’账单数据， 并添加剩余数据
  const copyOldList = JSON.parse(JSON.stringify(oldList));
  const copyNewList = JSON.parse(JSON.stringify(newList));
  const oldListRes: any = [];
  const newListRes: any = [];
  copyOldList?.forEach((oldItem: any) => {
    let newOldItem = { ...oldItem };
    const { monthTitle, repayDetails } = oldItem || {};
    copyNewList.forEach((newItem: any) => {
      const { monthTitle: newMonthTitle, repayDetails: newRepayDetails } =
        newItem || {};
      // 如果月标题在之前已经存在，那么直接合并repayDetails并添加到 oldListRes，并在newItem中添加标记，表示已合并
      if (newMonthTitle === monthTitle) {
        newOldItem = {
          ...oldItem,
          repayDetails: [...repayDetails, ...newRepayDetails],
        };
        newItem.hasMergeData = true;
      }
    });
    oldListRes.push(newOldItem);
  });
  // 遍历新列表，将未合并过的数据添加到 newListRes
  copyNewList.forEach((newItem: any) => {
    const { monthTitle, repayDetails, hasMergeData = false } = newItem || {};
    if (!hasMergeData) {
      newListRes.push({
        monthTitle,
        repayDetails,
      });
    }
  });

  // console.log('debug-endList', [...oldListRes, ...newListRes]);
  return [...oldListRes, ...newListRes];
};

/* LogBizSerial 同步机制 */
interface ISerialInfo {
  serialNo: string;
  requestId: string | number;
}
let globalLendLogBizSerial: ISerialInfo | null = null;
const serialInfoRequesters: Array<(serialInfo: ISerialInfo) => void> = [];
/* 设置 globalLendLogBizSerial */
export const setBizSerialInfo = (
  serialNo: string,
  requestId: string | number,
) => {
  const thisInfo = {
    serialNo,
    requestId,
  };
  globalLendLogBizSerial = thisInfo;
  console.info('[lendRecord-init] 更新serialNo成功。');
  const requesters = serialInfoRequesters.slice();
  serialInfoRequesters.length = 0;
  requesters.forEach((requesterResolve) => {
    requesterResolve(thisInfo);
  });
};
/* 清除 globalLendLogBizSerial */
export const clearBizSerialInfo = () => {
  globalLendLogBizSerial = null;
  console.info('[lendRecord-init] 清空serialNo成功。');
};
/* 获取 globalLendLogBizSerial */
export const getBizSerialInfo: () => Promise<ISerialInfo> = () => {
  return new Promise((resolve) => {
    if (globalLendLogBizSerial) {
      resolve(globalLendLogBizSerial);
    } else {
      console.warn(
        '[tradeRecord-waiting] lendLogBizSerial 为空，等待调用 setBizSerialInfo 进行更新操作。',
      );
      serialInfoRequesters.push(resolve);
    }
  });
};

export default {
  namespace: 'tradeRecordHomeStore',
  state: {
    // 借款记录-页面数据
    loanRecord: {},
    repayRecord: {
      hasNext: false,
    },
    loanRecordExpandData: {},
    // 当前tab
    currentTabKey: TAB_ITEMS[0].value, // 详情tab选中的key，默认为'借款记录'
    loanRecordExpandState: {}, // ‘借款记录’展开状态

    // 弹窗状态
    modalConfig: {},
    modalVisible: false,

    // 是否开启dcp月记录吸顶功能
    enableFixedDcpRecord: false,

    // 借款/还款tab是否加载失败
    lendTabIsError: false,
    repayTabIsError: false,

    // 借款记录加载状态, 解决条件竞争问题
    fetchingLoanRecord: false,
    currentLoanRecordRequestId: null,

    // 还款记录加载状态, 解决条件竞争问题
    fetchingRepayRecord: false,
    currentRepayRecordRequestId: null,
  },
  subscriptions: {},
  effects: {
    *fetchLoanRecord({ payload }, { call, put, select }) {
      // onMonitor
      try {
        // 生成唯一的请求id
        const requestId = Date.now();

        // 检查是否正在请求中
        const thisState = yield select((s) => s.tradeRecordHomeStore);
        const { fetchingLoanRecord = false } = thisState || {};
        if (fetchingLoanRecord) {
          return;
        }

        // 设置请求状态和请求id
        yield put({
          type: 'applyReduce',
          payload: {
            fetchingLoanRecord: true,
            currentLoanRecordRequestId: requestId,
          },
        });

        const { data: loanRecord } = yield call(Services.queryLoanRecord);

        // 如果当前请求id与当前请求id不一致，则直接返回
        const currentState = yield select((s) => s.tradeRecordHomeStore);
        const { currentLoanRecordRequestId } = currentState || {};
        if (currentLoanRecordRequestId !== requestId) {
          return;
        }

        // 借款记录请求成功后，获取 lendLogBizSerial 更新当前本地存储的 BizSerial
        const { lendLogBizSerial } = loanRecord || {};
        setBizSerialInfo(lendLogBizSerial, requestId);

        // 设置借款记录数据
        yield put({
          type: 'applyReduce',
          payload: {
            loanRecord,
            lendTabIsError: false,
          },
        });
      } catch (error) {
        console.log('debug-initdata-err', error);
        toastErrInfo(error);
        yield put({
          type: 'applyReduce',
          payload: {
            lendTabIsError: true,
          },
        });
      } finally {
        // 请求结束
        yield put({
          type: 'applyReduce',
          payload: {
            fetchingLoanRecord: false,
          },
        });
      }
    },
    *fetchRepayRecord({ payload }, { call, put, select }) {
      const { params } = payload || {};
      const { pageIndex } = params || {};
      try {
        // 生成唯一的请求id
        const requestId = Date.now();

        const _thisState = yield select((s) => s.tradeRecordHomeStore);

        const { fetchingRepayRecord = false } = _thisState || {};

        console.log('debug-fetchRepayRecord', _thisState, pageIndex);

        const isFirstPage = pageIndex === 1;

        // 新开pageIndex为1时，不新开页面请求流
        if (fetchingRepayRecord && isFirstPage) {
          return;
        }

        // 设置请求状态和请求id
        yield put({
          type: 'applyReduce',
          payload: {
            fetchingRepayRecord: true,
            currentRepayRecordRequestId: requestId,
          },
        });

        // 此处同步获取借款记录的 lendLogBizSerial 和 requestId。
        const bizSerialInfo = yield call(getBizSerialInfo);
        const { serialNo } = bizSerialInfo || {};
        const { data: newRepayRecord } = yield call(Services.queryRepayRecord, {
          ...params,
          lendLogBizSerial: serialNo,
        });

        const currentState = yield select((s) => s.tradeRecordHomeStore);
        const { currentRepayRecordRequestId } = currentState || {};

        // 如果当前请求id与请求id不一致，则直接返回
        if (currentRepayRecordRequestId !== requestId) {
          return;
        }

        console.log('debug-initdata2-res', params, newRepayRecord);
        const { repayRecord } = currentState || {};
        const { repayLogList: oldRepayLogList = [] } = repayRecord || {};
        const { repayLogList: newRepayLogList = [] } = newRepayRecord || {};

        const preRepayLogList = isFirstPage ? [] : oldRepayLogList;

        yield put({
          type: 'applyReduce',
          payload: {
            repayRecord: {
              currentPageIndex: pageIndex,
              ...newRepayRecord,
              repayLogList: mergeRepayLogList(preRepayLogList, newRepayLogList), // [...oldRepayLogList, ...newRepayLogList],
            },
            repayTabIsError: false,
          },
        });
      } catch (error) {
        console.log('debug-initdata2-err', error);
        toastErrInfo(error);
        yield put({
          type: 'applyReduce',
          payload: {
            repayTabIsError: pageIndex === 1,
          },
        });
      } finally {
        // 请求结束
        yield put({
          type: 'applyReduce',
          payload: {
            fetchingRepayRecord: false,
          },
        });
      }
    },
    *getEnjoyPayRecordData({ payload }, { call, put, select }) {
      const { params, callback } = payload || {};
      const { billMonth, pageIndex } = params;
      try {
        const { data: newExpandData } = yield call(
          Services.queryEnjoypayOrderList,
          params,
        );
        const {
          // hasNextPage, // 是否有下一页
          // bottomTips, // 底部提示信息
          // pageIndex, // 当前页码
          transDetailsList = [],
        } = newExpandData || {};
        console.log('debug-expenddata', newExpandData, billMonth, pageIndex);
        // 获取旧的列表数据并组装新的数据
        const thisState = yield select((s) => s.tradeRecordHomeStore);
        const { loanRecordExpandData = {} } = thisState || {};
        const oldExpandData = loanRecordExpandData?.[billMonth];
        const { transDetailsList: oldExpandDataList = [] } =
          oldExpandData || {};
        // 当前billMonth的新数据
        const newMonthData = {
          ...oldExpandData,
          ...newExpandData,
          transDetailsList: [...oldExpandDataList, ...transDetailsList],
        };
        yield put({
          type: 'applyReduce',
          payload: {
            loanRecordExpandData: {
              ...loanRecordExpandData,
              [billMonth]: newMonthData,
            },
          },
        });
        callback && callback(newMonthData);
      } catch (error) {
        console.log('debug-initdata-err', error);
        toastErrInfo(error);
      }
    },
    // 借款记录点击时，调用借款详情接口(兼容大地保险拦截逻辑，当接口报错时，弹窗提示，并不跳转到借款详情)
    *initLoanDetailData({ payload }, { call, put }) {
      const { params, callback } = payload || {};
      const { orderNo } = params || {};
      try {
        const res = yield call(Services.queryLoanDetail, orderNo, {
          repayType: 'NORMAL', // 表示查询借款详情信息 （理论上可以不加，这里只是查询能不能跳转借款详情，正常来说有“综合详情”就可以有“非amc详情")
        });
        callback && callback(res);
      } catch (error) {
        callback && callback(error);
        // toastErrInfo(error);
      }
    },
    *getRecordsPageConfig({ payload }, { call, put }) {
      try {
        const { data } = yield call(
          confplus.get,
          'loan_repay_records_page_view_config',
        );
        const { enableFixedDcpRecord = false } = data;
        yield put({
          type: 'applyReduce',
          payload: {
            enableFixedDcpRecord,
          },
        });
      } catch (error) {
        // toastErrInfo(error);
      }
    },
    *pullRefresh({ payload }, { put, select }) {
      const thisState = yield select((s) => s.tradeRecordHomeStore);

      const { currentTabKey, repayRecord: oldRepayRecord } = thisState || {};

      console.log('debug-pullRefresh', currentTabKey);
      try {
        if (currentTabKey === TAB_ITEMS[0].value) {
          yield put({
            type: 'fetchLoanRecord',
          });
          // 清空借款记录缓存记录
          clearBizSerialInfo();
          // 在借款记录主动刷新时，为保持还款记录与借款记录匹配，触发还款记录刷新逻辑。
          yield put({
            type: 'applyReduce',
            payload: {
              repayRecord: {
                ...oldRepayRecord,
                currentPageIndex: 0,
                hasNext: false,
                lastId: '',
                extendInfo: '',
              },
            },
          });
        } else {
          console.log('debug-pullRefresh-repay');
          yield put({
            type: 'applyReduce',
            payload: {
              repayRecord: {
                ...oldRepayRecord,
                currentPageIndex: 0,
                hasNext: false,
                lastId: '',
                extendInfo: '',
              },
            },
          });
        }
      } catch (error) {
        toastErrInfo(error);
      }
    },
  },
  reducers: {
    applyReduce(state: any, action: any) {
      return { ...state, ...action.payload };
    },
  },
};
