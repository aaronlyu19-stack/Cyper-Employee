import { Loading, Toast } from '@shuhecomp/polyfill-js';
import { useEffect, useState } from 'react';

import { composeParams } from '@/utils/composeParams';

import { getMemory } from '../../services';
import type {
  IRepayResultWaitingTimeInfo,
  ISoldRepayResultData,
} from '../types';
import type { ICooperationResultDataSource } from './types';

interface UseResultInitResult {
  dataSource: ICooperationResultDataSource;
  repayLogId: string;
  handleInfo: IRepayResultWaitingTimeInfo | undefined;
  countdown: number | null;
  setCountdown: (val: number | null) => void;
}

export const useResultInit = (): UseResultInitResult => {
  const [dataSource, setDataSource] = useState<ICooperationResultDataSource>(
    {},
  );
  const [repayLogId, setRepayLogId] = useState('');
  const [handleInfo, setHandleInfo] = useState<
    IRepayResultWaitingTimeInfo | undefined
  >(undefined);
  const [countdown, setCountdown] = useState<number | null>(null);

  useEffect(() => {
    const allParams = composeParams();
    const { resultCacheKey = '', resultKey = '' } = allParams;

    const cacheKey = resultCacheKey || resultKey;

    const getMemorySuccess = ({
      data: memoryResult,
    }: {
      data: { key?: string };
    }) => {
      const { key = '{}' } = memoryResult || {};

      let data: Partial<ISoldRepayResultData> = {};
      try {
        data = JSON.parse(key) || {};
      } catch {
        console.warn('JSON.parse failed for memory key:', key);
        Toast.info('数据解析异常，请稍后重试');
        return;
      }

      setDataSource(data);
      setRepayLogId(data?.repayLogId || '');
      setHandleInfo(data?.repayResultWaitingTimeInfo);
      setCountdown(data?.repayResultWaitingTimeInfo?.waitingTime ?? null);
    };

    const getMemoryFail = (err: unknown) => {
      console.warn('getMemoryFail', err);
      Toast.info('数据获取失败，请稍后重试');
    };

    const getMemoryFinally = () => Loading.hide();

    getMemory(cacheKey)
      .then(getMemorySuccess, getMemoryFail)
      .finally(getMemoryFinally);
  }, []);

  return { dataSource, repayLogId, handleInfo, countdown, setCountdown };
};
