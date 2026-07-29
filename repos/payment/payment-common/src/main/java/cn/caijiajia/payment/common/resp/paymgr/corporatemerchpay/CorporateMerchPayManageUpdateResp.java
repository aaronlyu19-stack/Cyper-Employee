package cn.caijiajia.payment.common.resp.paymgr.corporatemerchpay;

import cn.caijiajia.payment.common.resp.paymgr.constants.HandleStatus;
import lombok.Data;

/**
 * @author liMingLiang
 * @date 2019-04-28
 */
@Data
public class CorporateMerchPayManageUpdateResp {

    String id;

    HandleStatus status;
}
