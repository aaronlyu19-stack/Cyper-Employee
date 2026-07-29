/**
 * 2024.01.15
 * 自测发现，从核身小程序跳转会本页面后，在 iOS 中页面大概率会重新加载，在 Android 中不会重新加载，
 * 所以面向两种场景实现了继续核身流程功能。
 */
// @ts-ignore 无类型声明
import { Loading, Toast } from '@shuhecomp/polyfill-js';
import ShuheAPI from '@shuhejs/shuheapi';
import { RefObject, useCallback, useEffect, useRef, useState } from 'react';

// @ts-ignore 无类型声明
import { Contract, Dialog2 } from '@/components';
import { Handle as ContractHandle } from '@/components/Contract';

import {
  getIntentionResult,
  getIntentionSupplierList,
  getIntentionToken,
  getReductionContracts,
  getReductionInfo,
  noteContractLog,
} from '../services';
import styles from './index.less';
import StatusView from './statusView';
import {
  GetContractsHtmlParams,
  IntentionCache,
  ReductionContracts,
  ReductionInfo,
  SupplierListResponse,
  TokenInfo,
} from './types';

const getReductionNo = () => {
  const { reductionNo } = ShuheAPI.getUrlParams() as {
    reductionNo?: string;
  };
  return reductionNo;
};

const useContractsHtml = () => {
  const [contractsHtml, setContractsHtml] = useState('');
  const contractsHtmlCache = useRef<Record<string, string>>({});
  const orderNoRef = useRef('');
  const [loading, setLoading] = useState(false);

  const getContractsHtml = useCallback(
    async (params: GetContractsHtmlParams) => {
      orderNoRef.current = params.reductionNo;

      if (contractsHtmlCache.current[params.orderNo]) {
        setContractsHtml(contractsHtmlCache.current[params.orderNo]);
        return;
      }

      setLoading(true);

      try {
        const res = (await getReductionContracts(params))
          .data as ReductionContracts;

        if (params.reductionNo === orderNoRef.current) {
          // 为了保证每个订单的协议内容不同以触发协议的冲渲染，在尾部增加订单号注释
          const html = `${res.contractContentResp.contractContentList.join(
            '',
          )}<!-- ${params.orderNo}-->`;
          // eslint-disable-next-line require-atomic-updates
          contractsHtmlCache.current[params.orderNo] = html;
          setContractsHtml(html);
        }
      } catch (e: any) {
        if (params.reductionNo === orderNoRef.current) {
          setContractsHtml('');
          Toast.info(e?.message || '获取协议内容失败');
        }
      } finally {
        if (params.reductionNo === orderNoRef.current) {
          setLoading(false);
        }
      }
    },
    [],
  );

  return {
    contractsHtml,
    getContractsHtml,
    loadingContracts: loading,
  };
};

const useSupplier = () => {
  const supplierRef = useRef('');

  const getSupplier = useCallback(async () => {
    const { supplierList } = (await getIntentionSupplierList())
      .data as SupplierListResponse;
    supplierRef.current = supplierList[0] ?? '';
  }, []);

  return {
    supplierRef,
    getSupplier,
  };
};

const useTokenInfo = (supplierRef: React.MutableRefObject<string>) => {
  const tokenInfoRef = useRef<TokenInfo>();

  const getTokenInfo = useCallback(async () => {
    tokenInfoRef.current = (
      await getIntentionToken({
        supplier: supplierRef.current,
        bizSerialNo: getReductionNo(),
      })
    ).data as TokenInfo;
  }, [supplierRef]);

  return {
    tokenInfoRef,
    getTokenInfo,
  };
};

/** 等 ahooks 升级到 3.0 版本后用其 useMemoizedFn 替换本方法 */
const useMemoizedFn = <T extends (...args: any[]) => any>(fn: T) => {
  const fnRef = useRef(fn);
  fnRef.current = fn;

  return useCallback((...args: Parameters<T>) => {
    return fnRef.current!(...args) as ReturnType<T>;
  }, []);
};

const useSignContracts = ({
  setContractStatus,
  setStatusHint,
  contractCompRef,
}: {
  setContractStatus: (status: 'SIGNING_REDUCTION') => void;
  setStatusHint: (hint: string) => void;
  contractCompRef: RefObject<ContractHandle>;
}) => {
  const INTENTION_CACHE = 'intention-cache';
  /**
   * 用于控制协议组件内部签约按钮是否可点击，只是起到开关作用，未与协议组件内部状态同步，
   * 按钮是否可点击，最终要看协议组件内部状态。
   */
  const [canSignContracts, setCanSignContracts] = useState(false);
  const { supplierRef, getSupplier } = useSupplier();
  const { tokenInfoRef, getTokenInfo } = useTokenInfo(supplierRef);
  const needVerificationRef = useRef(true);

  const showFailDialog = useMemoizedFn((message?: string) => {
    Dialog2.show({
      title: '签约失败',
      confirmText: '再试一次',
      cancelText: '待会再说',
      content: message ?? '不要着急，再试一次',
      onConfirm: signContracts,
    });
  });

  const signContracts = useMemoizedFn(async () => {
    Loading.show();

    // 获取供应商信息
    if (!supplierRef.current) {
      try {
        await getSupplier();
      } catch (e: any) {
        Loading.hide();
        showFailDialog(e?.message);
        return;
      }
    }

    // 获取 token 信息
    if (!tokenInfoRef.current) {
      try {
        await getTokenInfo();
      } catch (e: any) {
        Loading.hide();
        showFailDialog(e?.message);
        return;
      }
    }

    Loading.hide();

    if (needVerificationRef.current) {
      // 记录本次核身相关数据，供核身完成页面 reload 后使用
      ShuheAPI.setStorage(INTENTION_CACHE, {
        reductionNo: getReductionNo()!,
        supplier: supplierRef.current,
        tokenInfo: tokenInfoRef.current!,
        expireTime: Date.now() + 180000,
      });

      // 调起核身 SDK
      ShuheAPI.openUrl('weapp://mp_ecard_sdk/face-verify/index', {
        eidToken: tokenInfoRef.current!.token,
      });

      ShuheAPI.pageDidBecomeVisible(
        () => {
          contractCompRef.current?.scrollBy({
            top: -1,
          });
          getIntentionResultAndCommitSignature();
        },
        {
          once: true,
        },
      );
    } else {
      getIntentionResultAndCommitSignature();
    }
    // eslint-disable-next-line react-hooks/exhaustive-deps
  });

  /** 获取核身结果并自动触发签署协议 */
  const getIntentionResultAndCommitSignature = useMemoizedFn(async () => {
    Loading.show();

    const askForRetryFromStart = () => {
      // 需要重新进行核身
      needVerificationRef.current = true;
      // eslint-disable-next-line require-atomic-updates
      tokenInfoRef.current = undefined;
      showFailDialog('不要着急，再试一次');
    };

    try {
      const res = await getIntentionResult({
        bizSerialNo: getReductionNo(),
        supplier: supplierRef.current,
        faceAuthLogSerialNo: tokenInfoRef.current!.faceAuthLogSerialNo,
        token: tokenInfoRef.current!.token,
      });

      if (res.code === 0) {
        setContractStatus('SIGNING_REDUCTION');
        setStatusHint('您已完成提交');
        noteContractLog({
          reductionNo: getReductionNo(),
          otp: res.data.otp,
        });
      } else {
        askForRetryFromStart();
      }
    } catch (e: any) {
      if (typeof e?.code === 'number') {
        askForRetryFromStart();
      } else {
        // 网络错误或其他未知异常，仅需重新获取核身结果
        needVerificationRef.current = false;
        showFailDialog('验证结果获取失败，请您再试一次');
      }
    } finally {
      Loading.hide();
      /**
       * 按理来说应该有这段代码来及时删除没用的缓存，但开发中遇到一个问题：
       * 只要这段代码存在，即使没有执行，页面 reload 后缓存就没了。
       */
      // 晚点删除缓存数据，以避免页面 reload 偏慢导致缓存数据被删除
      // setTimeout(() => {
      //   ShuheAPI.removeStorage(INTENTION_CACHE);
      // }, 1000);
    }
  });

  /** 如果有匹配的核身缓存，说明是完成核身返回页面后页面 reload 了，需要继续执行签署协议流程。 */
  const continueToSignContractsIfNecessary = useCallback(() => {
    ShuheAPI.getStorage(INTENTION_CACHE, (cache: IntentionCache | null) => {
      /**
       * 按理来说应该有这行代码来及时删除没用的缓存，但开发中遇到一个问题：
       * 只要这段代码存在，即使没有执行，页面 reload 后缓存就没了。
       */
      // ShuheAPI.removeStorage(INTENTION_CACHE);

      if (
        cache &&
        cache.reductionNo === getReductionNo() &&
        cache.expireTime > Date.now()
      ) {
        setCanSignContracts(true);
        supplierRef.current = cache.supplier;
        tokenInfoRef.current = cache.tokenInfo;
        getIntentionResultAndCommitSignature();
      }
    });
  }, [getIntentionResultAndCommitSignature, supplierRef, tokenInfoRef]);

  return {
    canSignContracts,
    signContracts,
    continueToSignContractsIfNecessary,
  };
};

const useSwitchOrder = ({
  setCurrentOrderNo,
  getContractsHtml,
  contractCodeList,
}: {
  setCurrentOrderNo: (orderNo: string) => void;
  getContractsHtml: (params: GetContractsHtmlParams) => Promise<void>;
  contractCodeList: string[];
}) => {
  return useCallback(
    (e) => {
      const { orderNo } = e.target.dataset;

      if (orderNo) {
        setCurrentOrderNo(orderNo);
        getContractsHtml({
          reductionNo: getReductionNo()!,
          contractCodeList,
          orderNo,
        });
      }
    },
    [contractCodeList, getContractsHtml, setCurrentOrderNo],
  );
};

const Reduction = () => {
  useEffect(() => {
    document.title = '赋强公证';
  }, []);

  const [contractStatus, setContractStatus] =
    useState<ReductionInfo['jumpStep']>();
  const [statusHint, setStatusHint] = useState('');
  const [contractCodeList, setContractCodeList] = useState<string[]>([]);
  const [orders, setOrders] = useState<ReductionInfo['orderBoList']>([]);
  const [currentOrderNo, setCurrentOrderNo] = useState<string>();
  const { contractsHtml, getContractsHtml, loadingContracts } =
    useContractsHtml();
  const contractCompRef = useRef<ContractHandle>(null);

  const {
    canSignContracts,
    signContracts,
    continueToSignContractsIfNecessary,
  } = useSignContracts({
    setContractStatus,
    setStatusHint,
    contractCompRef,
  });

  useEffect(() => {
    const init = async () => {
      const reductionNo = getReductionNo();
      const showAlert = (message: string) => {
        Dialog2.show({
          content: message,
          onConfirm() {
            ShuheAPI.openUrl('weapp://pages/home-page/index', {
              replace: true,
            });
          },
          confirmText: '我知道了',
          showCancelButton: false,
        });
      };

      if (reductionNo) {
        try {
          const {
            jumpStep,
            orderBoList,
            contractCodeList: _contractCodeList,
            reductionPageBo: { promptContent },
          } = (await getReductionInfo(reductionNo)).data as ReductionInfo;

          setContractStatus(jumpStep);
          setStatusHint(promptContent);
          setContractCodeList(_contractCodeList);

          if (jumpStep === 'SHOW_REDUCTION_INFO') {
            setOrders(orderBoList);
            setCurrentOrderNo(orderBoList[0].orderNo);
            getContractsHtml({
              reductionNo,
              contractCodeList: _contractCodeList,
              orderNo: orderBoList[0].orderNo,
            }).then(() => {
              // 获取协议内容后再执行后续逻辑，可以避免 iOS 中出现的协议内容无法滚动问题。
              // 为什么？不知道！
              continueToSignContractsIfNecessary();
            });
          } else if (
            ![
              'SIGNED_REDUCTION',
              'SIGN_REDUCTION_FAILED',
              'SIGNING_REDUCTION',
            ].includes(jumpStep)
          ) {
            showAlert(promptContent);
          }
        } catch (e: any) {
          showAlert(e?.message || '未知错误');
        }
      } else {
        showAlert('没有流水号');
      }
    };
    init();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  const switchOrder = useSwitchOrder({
    setCurrentOrderNo,
    getContractsHtml,
    contractCodeList,
  });

  const showStatusView =
    contractStatus === 'SIGNED_REDUCTION' ||
    contractStatus === 'SIGN_REDUCTION_FAILED' ||
    contractStatus === 'SIGNING_REDUCTION';

  return (
    <div className={styles.reduction}>
      {contractStatus === 'SHOW_REDUCTION_INFO' ? (
        <>
          <div className={styles.orders} onClick={switchOrder}>
            <span className={styles.prefix}>请您仔细阅读以下内容</span>
            {orders.map((order, idx) => {
              return (
                <span key={order.orderNo} className={styles.order}>
                  <span
                    className={`${styles['order-name']} ${
                      currentOrderNo === order.orderNo ? styles.active : ''
                    }`}
                    data-order-no={order.orderNo}
                  >
                    {order.text}：{order.orderNo}
                  </span>
                  {idx < orders.length - 1 ? '、' : null}
                </span>
              );
            })}
          </div>

          <Contract
            ref={contractCompRef}
            className={styles.contract}
            content={contractsHtml}
            loading={loadingContracts}
            disabled={!canSignContracts}
            onConfirm={signContracts}
          />
        </>
      ) : null}

      {showStatusView ? (
        <StatusView contractStatus={contractStatus} hint={statusHint} />
      ) : null}
    </div>
  );
};

export default Reduction;
