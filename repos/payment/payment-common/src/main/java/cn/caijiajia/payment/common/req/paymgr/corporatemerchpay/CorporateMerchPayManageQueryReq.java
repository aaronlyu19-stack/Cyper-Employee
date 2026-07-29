package cn.caijiajia.payment.common.req.paymgr.corporatemerchpay;

import cn.caijiajia.payment.common.req.paging.BasePagingWithTimeReq;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author liMingLiang
 * @date 2019-04-28
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class CorporateMerchPayManageQueryReq extends BasePagingWithTimeReq {

    /**
     * 合作方「资金方」
     */
    private String assetBank;
}
