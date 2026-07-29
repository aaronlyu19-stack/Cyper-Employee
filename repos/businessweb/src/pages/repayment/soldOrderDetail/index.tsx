/**
 * 出让订单合作机构还款详情页
 *
 * 功能说明：
 * 1. 展示合作机构信息（受让方、出让时间、联系电话等）
 * 2. 展示已还款统计信息（笔数、总金额）
 * 3. 展示还款记录列表，支持分页加载更多
 * 4. 提供发起还款功能
 *
 * 分页逻辑：
 * - pageNo 表示已加载到的页码，初始值 0 表示未加载
 * - fetchData 中计算 nextPageNo = pageNo + 1 并请求
 * - 请求成功后更新 pageNo，失败则保持不变
 * - 新数据合并到 repayRecordList 中
 * - 通过返回数据量判断是否还有更多（<pageSize 表示已到最后一页）
 *
 * @see {@link http://wiki.caijj.net/pages/viewpage.action?pageId=407808582 需求文档}
 */
import { useMemoizedFn } from '@shuhecomp/hooks';
import { Loading as Loader, Toast } from '@shuhecomp/polyfill-js';
import ShuheAPI from '@shuhejs/shuheapi';
import type { FC, ReactElement } from 'react';
import { useEffect, useMemo, useState } from 'react';

import { Dialog2 } from '@/components';
import { usePageVisibility } from '@/hooks/usePageVisibility';
import { composeParams } from '@/utils/composeParams';
import { isDev } from '@/utils/env';
import { openUrlByEnv } from '@/utils/openurlBaseEnv';

import { querySoldOrderDetail } from '../services';
import {
  BottomButton,
  InstitutionCard,
  Marquee,
  RecordList,
} from './components';
import styles from './index.module.less';

/**
 * 还款记录项数据类型
 */
interface RepayRecord {
  bizSerial: string;
  repayTime?: string;
  soldToName?: string;
  repayAmount?: number;
  statusDesc?: string;
  repayStatus?: string;
  payMethod?: string;
  bankIcon?: string;
  cardNoTail?: string;
}

/**
 * 分组后的还款记录数据类型
 */
interface GroupedRepayRecord {
  /** 月份标题，格式：xx年xx月 */
  monthTitle: string;
  /** 该月的还款记录列表 */
  records: RepayRecord[];
}

/**
 * 页面数据类型
 */
interface SoldOrderDetailData {
  /** 跑马灯文本 */
  marqueeText?: string;
  /** 受让方名称 */
  soldTo?: string;
  /** 受让方代码 */
  soldToCode?: string;
  /** 联系电话 */
  contactPhone?: string;
  /** 机构提示信息 */
  institutionTip?: string;
  /** 还款记录列表 */
  repayRecordList?: RepayRecord[];
  /** 已还款总笔数 */
  totalRepaidCount?: number;
  /** 已还款总金额（分） */
  totalRepaidAmount?: number;
  /** 是否显示还款按钮 */
  showRepayButton?: boolean;
  /** 最大还款金额 */
  maxRepayAmount?: number;
}

/**
 * 格式化时间为 "xx年xx月"
 * @param timeStr - 时间字符串，格式：YYYY-MM-DD HH:mm:ss
 * @returns 格式化后的月份，如 "2026年03月"，解析失败时返回原值或"未知日期"
 */
const formatMonthTitle = (timeStr?: string): string => {
  if (!timeStr) return '未知日期';
  try {
    const date = new Date(timeStr.replace(' ', 'T'));
    // 检查日期是否有效
    if (Number.isNaN(date.getTime())) {
      return timeStr; // 解析失败，返回原值
    }
    const year = date.getFullYear();
    const month = String(date.getMonth() + 1).padStart(2, '0');
    return `${year}年${month}月`;
  } catch (error) {
    return timeStr; // 发生异常，返回原值
  }
};

/**
 * 格式化时间为 "月-日 时:分:秒"
 * @param timeStr - 时间字符串，格式：YYYY-MM-DD HH:mm:ss
 * @returns 格式化后的时间，如 "03-25 17:20:04"，解析失败时返回原值或"-"
 */
const formatRecordTime = (timeStr?: string): string => {
  if (!timeStr) return '-';
  try {
    const date = new Date(timeStr.replace(' ', 'T'));
    // 检查日期是否有效
    if (Number.isNaN(date.getTime())) {
      return timeStr; // 解析失败，返回原值
    }
    const month = String(date.getMonth() + 1).padStart(2, '0');
    const day = String(date.getDate()).padStart(2, '0');
    const hours = String(date.getHours()).padStart(2, '0');
    const minutes = String(date.getMinutes()).padStart(2, '0');
    const seconds = String(date.getSeconds()).padStart(2, '0');
    return `${month}-${day} ${hours}:${minutes}:${seconds}`;
  } catch (error) {
    return timeStr; // 发生异常，返回原值
  }
};

/**
 * 按月分组还款记录
 * @param records - 还款记录列表
 * @returns 分组后的还款记录
 */
const groupRecordsByMonth = (records: RepayRecord[]): GroupedRepayRecord[] => {
  // 使用 Map 来保持月份的顺序
  const monthMap = new Map<string, RepayRecord[]>();

  records.forEach((record) => {
    const monthTitle = formatMonthTitle(record.repayTime);
    if (!monthMap.has(monthTitle)) {
      monthMap.set(monthTitle, []);
    }
    monthMap.get(monthTitle)!.push(record);
  });

  // 转换为数组格式
  return Array.from(monthMap.entries()).map(([monthTitle, items]) => ({
    monthTitle,
    records: items,
  }));
};

/**
 * 合并分组数据
 * 当新数据到达时，如果某个月份已存在，则合并到该月份的记录中
 * @param existingGroups - 已存在的分组数据
 * @param newRecords - 新的还款记录列表
 * @returns 合并后的分组数据
 */
const mergeGroupedRecords = (
  existingGroups: GroupedRepayRecord[],
  newRecords: RepayRecord[],
): GroupedRepayRecord[] => {
  // 将现有分组转换为 Map 便于查找
  const monthMap = new Map<string, RepayRecord[]>();
  existingGroups.forEach((group) => {
    monthMap.set(group.monthTitle, [...group.records]);
  });

  // 将新记录合并到对应月份
  newRecords.forEach((record) => {
    const monthTitle = formatMonthTitle(record.repayTime);
    if (!monthMap.has(monthTitle)) {
      monthMap.set(monthTitle, []);
    }
    monthMap.get(monthTitle)!.push(record);
  });

  // 转换回数组格式
  return Array.from(monthMap.entries()).map(([monthTitle, items]) => ({
    monthTitle,
    records: items,
  }));
};

const SoldOrderDetailPage: FC = () => {
  // 页面数据状态
  const [data, setData] = useState<SoldOrderDetailData | null>(null);
  // 加载状态
  const [loading, setLoading] = useState(false);
  const [hasLoaded, setHasLoaded] = useState(false);
  // 分页相关状态
  const [pageNo, setPageNo] = useState(0); // 当前已加载到的页码（0 表示未加载）
  const [pageSize] = useState(10); // 每页数量
  const [hasMore, setHasMore] = useState(true); // 是否还有更多数据
  // 分组后的还款记录
  const [groupedRecords, setGroupedRecords] = useState<GroupedRepayRecord[]>(
    [],
  );

  // 获取 URL 参数
  const {
    stageOrderNo,
    mockScenario,
    soldOrderInfo = '{}',
    totalPendingAmount,
  } = composeParams();

  // 此变量，用于合并详情接口返回的data和参数带过来的soldOrderInfo，以确保电话、文案等内容不缺失。
  const orderInfo: any = useMemo(() => {
    let info = {};
    try {
      const infoData = JSON.parse(soldOrderInfo);
      info = { ...infoData, ...(data || {}) };
    } catch (error) {
      info = {
        ...(data || {}),
      };
    }
    return info;
  }, [data, soldOrderInfo]);
  /**
   * 重置数据并刷新
   * 用于页面重新可见时重新加载数据
   */
  const resetAndRefresh = useMemoizedFn(() => {
    // 重置状态
    setPageNo(0);
    setHasMore(true);
    setData(null);
    setGroupedRecords([]);
    setHasLoaded(false);
  });

  /**
   * 加载数据
   *
   * 功能说明：
   * 1. 依据当前 pageNo 计算下一页页码（pageNo + 1）并请求
   * 2. 请求成功后更新 pageNo，合并数据
   * 3. 请求失败则保持当前状态，等待用户重试
   * 4. 加载中时不响应新的加载请求
   */
  const fetchData = useMemoizedFn(() => {
    if (loading || !hasMore) {
      return;
    }

    if (!stageOrderNo) {
      Toast.info('缺少订单号参数');
      setHasLoaded(true);
      return;
    }

    setLoading(true);
    const nextPageNo = pageNo + 1;

    // 仅第一次出现loading，后续仅做底部无感加载
    if (nextPageNo === 1) {
      Loader.show();
    }
    querySoldOrderDetail({
      stageOrderNo,
      pageNo: nextPageNo,
      pageSize,
      totalPendingAmount,
    })
      .then((res: any) => {
        const { data: resData } = res || {};
        const newRecordList = resData?.repayRecordList || [];

        // 合并数据
        setData((prevData) => ({
          ...resData,
          repayRecordList: [
            ...(prevData?.repayRecordList || []),
            ...newRecordList,
          ],
        }));

        // 如果是首页，直接分组；否则合并分组数据
        setGroupedRecords((prevGroups) =>
          nextPageNo === 1
            ? groupRecordsByMonth(newRecordList)
            : mergeGroupedRecords(prevGroups, newRecordList),
        );

        // 请求成功后更新 pageNo
        setPageNo(nextPageNo);

        // 判断是否还有更多数据
        setHasMore(newRecordList.length >= pageSize);
      })
      .catch((err: any) => {
        Toast.info(err?.message || '系统繁忙，请稍后重试');
      })
      .finally(() => {
        setLoading(false);
        setHasLoaded(true);
        Loader.hide();
      });
  });

  /**
   * 页面初始化
   * 设置页面标题并获取第一页数据
   */
  useEffect(() => {
    document.title = '合作机构还款详情';
    ShuheAPI.updateNavigationBar({
      navBarHidden: false,
      title: '合作机构还款详情',
    });
    fetchData();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  /**
   * 拨打电话
   * 弹窗确认后拨打合作机构联系电话
   */
  const handleCallPhone = (phone: string) => {
    Dialog2.show({
      content: (<div>确认拨打：{phone}</div>) as ReactElement,
      confirmText: '拨打',
      cancelText: '取消',
      onConfirm: () => {
        window.location.href = `tel:${phone}`;
      },
    });
  };

  /**
   * 页面可见性监听
   * 当 totalPendingAmount 有值时,页面重新可见时刷新数据
   */
  const { onVisibilityChange } = usePageVisibility();
  useEffect(() => {
    // 只有当 totalPendingAmount 有值时才启用页面可见性刷新
    if (!totalPendingAmount) {
      return;
    }

    onVisibilityChange((pageVisible) => {
      if (pageVisible) {
        // 页面可见时直接加载数据
        setTimeout(() => {
          fetchData();
        }, 50);
      } else {
        // 页面隐藏时重置状态,为下次加载做准备
        resetAndRefresh();
      }
    });
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [totalPendingAmount]);

  /**
   * 发起还款
   * 跳转到出让订单还款页面
   */
  const handleRepay = () => {
    openUrlByEnv({
      params: {
        stageOrderNo,
        soldToCode: orderInfo?.soldToCode,
        maxRepayAmount: orderInfo?.maxRepayAmount,
        mockScenario: isDev ? mockScenario : undefined, // 本地mock使用
      },
      webUrl: 'repayment-cooperationRepay',
    });
  };

  /**
   * 加载更多还款记录
   * 直接调用 fetchData 加载下一页
   */
  const handleLoadMore = () => {
    fetchData();
  };

  return (
    <div className={styles.page}>
      <div className={styles.content}>
        <Marquee text={orderInfo?.marqueeText} />
        <InstitutionCard data={orderInfo} onCallPhone={handleCallPhone} />
        <RecordList
          data={orderInfo}
          groupedRecords={groupedRecords}
          formatRecordTime={formatRecordTime}
          loading={loading}
          hasMore={hasMore}
          onLoadMore={handleLoadMore}
          hasLoaded={hasLoaded}
        />
      </div>
      <BottomButton
        data={orderInfo}
        show={orderInfo?.maxRepayAmount > 0}
        onRepay={handleRepay}
      />
    </div>
  );
};

export default SoldOrderDetailPage;
