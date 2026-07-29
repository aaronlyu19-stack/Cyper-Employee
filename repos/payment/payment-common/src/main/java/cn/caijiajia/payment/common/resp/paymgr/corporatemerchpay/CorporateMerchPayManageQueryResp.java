package cn.caijiajia.payment.common.resp.paymgr.corporatemerchpay;

import cn.caijiajia.payment.common.resp.paging.BasePagingResultResp;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * @author liMingLiang
 * @date 2019-04-28
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class CorporateMerchPayManageQueryResp extends BasePagingResultResp {

    private List<CorporeteMerchPayComponentVo> records;
}
