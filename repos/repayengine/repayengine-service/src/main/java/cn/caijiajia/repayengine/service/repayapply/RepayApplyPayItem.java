package cn.caijiajia.repayengine.service.repayapply;

import cn.caijiajia.repayengine.common.enums.PayType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author shehong
 * @date 2018/11/27
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RepayApplyPayItem {
    /**
     * 支付方式
     */
    private PayType payType;

    /**
     * 支付凭证号
     */
    private String payInstrumentNo;

    /**
     * 支付金额
     */
    private Integer payAmount;

    /**
     * 扩展信息
     */
    private String extInfo;
}
