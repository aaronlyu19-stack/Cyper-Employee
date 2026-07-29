import { useEffect, useState } from 'react';

import {
  getMembershipEntryInfo,
  GetMembershipEntryInfoResponse,
} from '@/components/Member/services';

interface UseInsuranceDataParams {
  pageType: string;
  scene: string;
}

interface UseInsuranceDataResult {
  /** 完整的响应数据 */
  data: GetMembershipEntryInfoResponse['data'] | null;
  /** 设置数据 */
  setData: (data: GetMembershipEntryInfoResponse['data'] | null) => void;
  /** 是否正在加载 */
  loading: boolean;
  /** 错误信息 */
  error: Error | null;
}

/**
 * 获取保险搭售数据的 Hook
 * 负责数据获取和状态管理
 */
export const useInsuranceData = (
  params: UseInsuranceDataParams,
): UseInsuranceDataResult => {
  const [data, setData] = useState<
    GetMembershipEntryInfoResponse['data'] | null
  >(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<Error | null>(null);

  const { pageType, scene } = params;

  useEffect(() => {
    if (!pageType || !scene) {
      return;
    }

    setLoading(true);
    setError(null);

    getMembershipEntryInfo({ pageType, scene })
      .then((res: GetMembershipEntryInfoResponse) => {
        setData(res.data || null);
      })
      .catch((err) => {
        setError(err instanceof Error ? err : new Error(String(err)));
        setData(null);
      })
      .finally(() => {
        setLoading(false);
      });
  }, [pageType, scene]);

  return {
    data,
    setData,
    loading,
    error,
  };
};
