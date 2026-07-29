import type { FC } from 'react';
import { useEffect, useRef, useState } from 'react';

import styles from './index.module.less';

/**
 * 还款记录项数据类型
 */
interface RepayRecord {
  /** 业务流水号 */
  bizSerial: string;
  /** 还款时间 */
  repayTime?: string;
  /** 受让方名称 */
  soldToName?: string;
  /** 还款金额（分） */
  repayAmount?: number;
  /** 状态描述 */
  statusDesc?: string;
  /** 还款状态 */
  repayStatus?: string;
  /** 支付方式 */
  payMethod?: string;
  /** 银行图标 */
  bankIcon?: string;
  /** 银行卡尾号 */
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
 * 金额转换：分→元
 * @param amountInCent - 以分为单位的金额
 * @returns 以元为单位的金额，保留两位小数
 */
const formatAmount = (amountInCent?: number | null): string => {
  if (amountInCent === null || amountInCent === undefined) return '0.00';
  return (amountInCent / 100).toFixed(2);
};

interface RecordItemProps {
  /** 还款记录数据 */
  item: RepayRecord;
  /** 时间格式化函数 */
  formatRecordTime: (timeStr?: string) => string;
}

/**
 * 还款记录列表项组件
 * 成功状态的记录支持点击展开，展示详细还款信息
 */
const RecordItem: FC<RecordItemProps> = ({ item, formatRecordTime }) => {
  const [expanded, setExpanded] = useState(false);

  const {
    repayStatus,
    bankName,
    payMethod,
    bankIcon,
    bizSerial,
    cardNoTail,
    repayTime,
    soldToName,
    repayAmount,
    statusDesc = '-',
  } = item;

  const isSuccess = repayStatus === 'SUCCESS';
  const formattedTime = formatRecordTime(repayTime);

  const detailList = [
    { label: '还款金额', value: `¥${formatAmount(repayAmount)}` },
    { label: '还款方式', value: soldToName || payMethod || '-' },
    {
      label: '支付方式',
      value:
        (
          <>
            <img className={styles.methodIcon} src={bankIcon} />
            {bankName}({cardNoTail})
          </>
        ) || '-',
    },
    { label: '还款时间', value: repayTime || '-' },
  ];

  return (
    <div key={bizSerial} className={styles.item}>
      <div className={styles.itemBottom}>
        <div className={styles.itemBottomLeft}>
          <div className={styles.title}>
            <span>{payMethod || '还款至合作机构'}</span>
            <span>¥{formatAmount(repayAmount)}</span>
          </div>
          <div className={styles.subDesc}>
            <span>{formattedTime}</span>
            <span>{statusDesc}</span>
          </div>
        </div>
        {isSuccess && (
          <div
            className={`${styles.itemBottomRight} ${
              expanded ? styles.itemBottomRightExpend : ''
            }`}
            onClick={() => setExpanded((prev) => !prev)}
          >
            <div className={styles.icon} />
          </div>
        )}
      </div>
      {isSuccess && expanded && (
        <div className={styles.detail}>
          {detailList.map(({ label, value }) => (
            <div key={label} className={styles.detailRow}>
              <span className={styles.detailLabel}>{label}</span>
              <span className={styles.detailValue}>{value}</span>
            </div>
          ))}
        </div>
      )}
    </div>
  );
};

interface RecordListProps {
  /** 页面数据 */
  data?: {
    /** 还款记录列表 */
    repayRecordList?: RepayRecord[];
    /** 已还款总笔数 */
    totalRepaidCount?: number;
    /** 已还款总金额（分） */
    totalRepaidAmount?: number;
  } | null;
  /** 分组后的还款记录 */
  groupedRecords: GroupedRepayRecord[];
  /** 时间格式化函数 */
  formatRecordTime: (timeStr?: string) => string;
  /** 加载状态 */
  loading: boolean;
  /** 是否还有更多数据 */
  hasMore: boolean;
  /** 加载更多回调函数 */
  onLoadMore: () => void;
  /** 是否已经加载过 */
  hasLoaded: boolean;
}

/**
 * 还款记录列表组件
 * 展示历史还款记录，支持分页加载更多
 */
const RecordList: FC<RecordListProps> = ({
  data,
  groupedRecords,
  formatRecordTime,
  loading,
  hasMore,
  onLoadMore,
  hasLoaded,
}) => {
  const loadMoreRef = useRef<HTMLDivElement>(null);
  const isLoadingRef = useRef(false);

  /**
   * 自动触底加载
   * 使用 IntersectionObserver 监听"加载更多"元素是否进入视口
   * 通过 isLoadingRef 确保每次触底只加载一次，避免失败后重复触发
   * 只有当元素离开视口后再次进入时才会重新触发加载
   */
  useEffect(() => {
    const el = loadMoreRef.current;

    if (!el || !hasMore) {
      return;
    }

    const observer = new IntersectionObserver(
      (entries) => {
        const { isIntersecting } = entries[0];

        // 当元素进入视口且未在加载中时，触发加载
        if (isIntersecting && !isLoadingRef.current) {
          isLoadingRef.current = true;
          onLoadMore();
        }

        // 当元素离开视口时，重置加载标记（只有在加载完成后才重置）
        if (!isIntersecting && !loading) {
          isLoadingRef.current = false;
        }
      },
      {
        rootMargin: '10px',
      },
    );

    observer.observe(el);

    return () => {
      observer.disconnect();
    };
  }, [hasMore, onLoadMore, loading]);

  if (!data) return null;

  const { repayRecordList = [] } = data;

  if (repayRecordList.length === 0) {
    return (
      <div
        className={styles.empty}
        style={{ opacity: loading || !hasLoaded ? '0' : '' }}
      >
        <div className={styles.emptyIcon} />
        <div className={styles.emptyText}>暂无记录</div>
      </div>
    );
  }

  return (
    <>
      {!!data?.totalRepaidCount && (
        <div className={styles.statistic}>
          <span>已成功还款 {data?.totalRepaidCount || 0} 笔，共计</span>
          <span>¥{formatAmount(data?.totalRepaidAmount || 0)}</span>
        </div>
      )}
      <div className={styles.records}>
        {groupedRecords.map((group) => (
          <div className={styles.monthBill} key={group.monthTitle}>
            <div className={styles.mainTitle}>{group.monthTitle}</div>
            {group.records.map((item) => (
              <RecordItem
                key={item.bizSerial}
                item={item}
                formatRecordTime={formatRecordTime}
              />
            ))}
          </div>
        ))}
        <div
          ref={loadMoreRef}
          className={styles.bottomMore}
          onClick={onLoadMore}
        >
          {loading ? (
            <span>加载中...</span>
          ) : (
            <span>{hasMore ? '点击加载更多' : '没有更多了'}</span>
          )}
        </div>
      </div>
    </>
  );
};

export default RecordList;
