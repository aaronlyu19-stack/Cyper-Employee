package cn.caijiajia.accountingoperation.common.bo.workorder;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * date 2019/8/22
 * time 下午1:46
 *
 * @author lilongsheng
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RemittanceBo {
    /**
     * 资方订单号
     */
    private String dockingOrderNo;
    /**
     * 合同号
     */
    private String contractNo;
    /**
     * 核心订单号
     */
    private String stageOrderNo;
    /**
     * 身份证号
     */
    private String identificationNo;
    /**
     * 退汇原因
     */
    private String remittanceReason;
    /**
     * 金额
     */
    private Integer amount;
}
