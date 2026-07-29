package cn.caijiajia.paymentengine.domain.bo.pay;

import cn.caijiajia.payment.common.req.MerchPayReq;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author wuxiaoxing
 * @create 2019-02-18 17:09
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class BalanceWithdrawPayInfo {
    /**
     * MerchPay 请求参数
     */
    private MerchPayReq merchPayReq;
    /**
     * 账户编号
     */
    private String accountNo;
}
