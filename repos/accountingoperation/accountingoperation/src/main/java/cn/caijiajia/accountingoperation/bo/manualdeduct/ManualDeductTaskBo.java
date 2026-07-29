package cn.caijiajia.accountingoperation.bo.manualdeduct;

import cn.caijiajia.accountingoperation.common.constants.manualdeduct.ManualDeductTaskStatus;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

/**
 * @Author: Xia Yu
 * @Description: 人工扣款任务对象
 * @Date:Create: in 2024/4/3 16:29
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ManualDeductTaskBo {

    /**
     * 请求流水号
     */
    private String requestSerial;

    /**
     * 扣款号
     */
    private String deductNo;

    /**
     * uid
     */
    private String uid;

    /**
     * 订单扣款金额
     */
    private Integer deductOrderAmount;

    /**
     * 账单扣款金额
     */
    private Integer deductBillAmount;

    /**
     * 扣款金额
     */
    private Integer deductAmount;

    /**
     * 状态
     */
    private ManualDeductTaskStatus manualDeductTaskStatus;
}
