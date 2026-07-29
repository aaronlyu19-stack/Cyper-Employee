package cn.caijiajia.repayengineapi.bo;

import cn.caijiajia.repayengine.common.enums.PayType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 支付工具
 * @description:
 * @author: wuqingwu
 * @create: 2024/09/25 16:01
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
