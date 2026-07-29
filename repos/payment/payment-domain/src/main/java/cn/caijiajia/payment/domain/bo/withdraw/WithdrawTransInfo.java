package cn.caijiajia.payment.domain.bo.withdraw;

import cn.caijiajia.payment.common.constant.BizTypeEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.validation.constraints.NotBlank;
import java.util.Date;

/**
 * 提现交易信息
 */
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class WithdrawTransInfo {

    @NotBlank(message = "bizSerial不能为空")
    private String bizSerial;

    private Long amount;

    /**
     * 交易来源
     */
    private String transactionChannelSource;

    private Date transDate;

    /**
     * 交易类型
     */
    private BizTypeEnum bizTypeEnum = BizTypeEnum.WITHDRAW;

    /**
     * payment_trans.order_no
     */
    private String paymentTransOrderNoFullParam;

    /**
     * trans_log 主键
     */
    private String transLogTransSerialFullParam;

    /**
     * 代付交易流水号
     */
    private String thirdPartyMerchSerialFullParam;

}
