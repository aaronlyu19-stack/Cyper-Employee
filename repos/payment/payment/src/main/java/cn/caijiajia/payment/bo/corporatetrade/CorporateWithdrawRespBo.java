package cn.caijiajia.payment.bo.corporatetrade;

import cn.caijiajia.payment.common.constant.PayStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @program payment-parent
 * @description:
 * @author: moruihai
 * @create: 2019/05/23 18:30
 */

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CorporateWithdrawRespBo {

    /**
     * 业务流水号
     */
    private String bizSerial;
    /**
     * 业务状态
     */
    private PayStatus payStatus;
    /**
     * 业务描述
     */
    private String payDesc;
    /**
     * 金额
     */
    private Long amount;
}
