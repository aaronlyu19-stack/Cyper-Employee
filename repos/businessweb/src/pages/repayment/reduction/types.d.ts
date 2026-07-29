/**
 * @see http://wiki.caijj.net/pages/viewpage.action?pageId=276097883
 */
export interface ReductionInfo {
  /** 当前签约状态 */
  jumpStep:
    | 'SIGNED_REDUCTION' // 已签署赋强公正减免协议页
    | 'SIGN_REDUCTION_FAILED' // 签署赋强公正减免协议失败页
    | 'SIGNING_REDUCTION' // 签署赋强公正减免协议中间页
    | 'LINK_TIMEOUT' // 短链已经超时
    | 'NOT_REDUCTION_LOGIN' // 登录非减免用户
    | 'SHOW_REDUCTION_INFO'; // 展示减免信息（未签约）
  /** 已发起签约后的相关提示内容 */
  reductionPageBo: {
    promptContent: string;
  };
  /** 订单列表 */
  orderBoList: Array<{
    text: string;
    orderNo: string;
  }>;
  contractCodeList: string[];
}

/**
 * @see http://wiki.caijj.net/pages/viewpage.action?pageId=276097883
 */
export interface ReductionContracts {
  contractContentResp: {
    /** 协议内容符文本数组 */
    contractContentList: string[];
  };
}

/**
 * @see http://wiki.caijj.net/pages/viewpage.action?pageId=277050759
 */
export interface SupplierListResponse {
  /** 供应商列表 */
  supplierList: string[];
  /** 失败重试次数 */
  retryCount: number;
}

/**
 * @see http://wiki.caijj.net/pages/viewpage.action?pageId=277050759
 */
export interface TokenInfo {
  faceAuthLogSerialNo: string;
  token: string;
  url: string;
}

export interface GetContractsHtmlParams {
  reductionNo: string;
  contractCodeList: string[];
  orderNo: string;
}

export interface IntentionCache {
  reductionNo: string;
  supplier: string;
  tokenInfo: TokenInfo;
  /** 缓存有效期到期时间，单位 ms */
  expireTime: number;
}
