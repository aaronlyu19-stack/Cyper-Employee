package cn.caijiajia.payment.service.paychannel.yqb.bo.resp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author liMingLiang
 * @date 2019-01-22
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class YqbMerchantAmountResp {
    /**
     * 响应编码
     */
    private String respCode;
    /**
     * 响应信息
     */
    private String respMsg;
    /**
     * 商户号
     */
    private String merchantNo;
    /**
     * 商户现金户余额
     */
    private Long cashAccount;
    /**
     * 商户付款户余额
     */
    private Long paymentAccount;
    /**
     * 商户结算户余额
     */
    private Long settlementAccount;
}
