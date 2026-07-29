package cn.caijiajia.payment.service.paychannel.yqb.service.caps.bo.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 信用卡还款请求
 *
 * @author liMingLiang
 * @date 2019-01-10
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreditCardRepaySubmitReq {
    /**
     * 商户请求还款流水号
     */
    private String reqSerial;
    /**
     * 商户id
     */
    private String merchantId;
    /**
     * 信用卡号
     */
    private String creditCardNo;
    /**
     * 信用卡用户姓名
     */
    private String creditCardUserName;
    /**
     * 是否替他人还款
     */
    private String otherRepayment;
    /**
     * 还款金额
     */
    private BigDecimal repaymentAmt;
    /**
     * 营销补贴金额
     */
    private BigDecimal bonusAmt;
    /**
     * 服务费金额
     */
    private BigDecimal feeAmt;
    /**
     * 交易关单时间
     */
    private String orderCloseTime;
    /**
     * 签约信息
     * 此字段格式为json
     * signType：签约类型，FAST_NOREG快捷签约未注册,FAST_REG快捷签约已注册; 签约类型为FAST_NOREG传递
     * fpNo：fp协议号
     * 签约类型为FAST_REG传递customerId和bindCardId
     * 示例：
     * {"signType":"FAST_NOREG",
     * "fpNo":"FP121212332222"}
     * {"signType":"FAST_REG",
     * "customerId":"1000010276399036",
     * bindCardId:” 137283100”}
     */
    private String signInfo;
}
