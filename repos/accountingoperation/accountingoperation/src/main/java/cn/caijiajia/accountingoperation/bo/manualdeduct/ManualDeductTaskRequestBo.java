package cn.caijiajia.accountingoperation.bo.manualdeduct;

import cn.caijiajia.accountingoperation.common.constants.manualdeduct.ManualDeductEntranceEnum;
import cn.caijiajia.accountingoperation.common.constants.manualdeduct.ManualDeductRequestTypeEnum;
import cn.caijiajia.accountingoperation.common.constants.manualdeduct.ManualDeductTaskStatus;
import cn.caijiajia.accountingoperation.constant.manualdeduct.DeductTagEnum;
import lombok.*;

/**
 * @Author: Xia Yu
 * @Description:
 * @Date:Create: in 2024/4/2 10:07
 */

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ManualDeductTaskRequestBo {


    /**
     * 请求流水号
     */
    private String requestSerial;

    /**
     * 入口
     */
    private ManualDeductEntranceEnum entrance;

    /**
     * 请求类型
     */
    private ManualDeductRequestTypeEnum requestType;

    /**
     * 批次号
     */
    private String batchNo;

    /**
     * 操作人
     */
    private String operator;

    /**
     * 外部经办
     */
    private String extraOperator;

    /**
     * 扣款类型
     */
    private DeductTagEnum deductType;

    /**
     * 用户要求
     */
    private String userRequired;

    /**
     * 状态
     */
    private ManualDeductTaskStatus manualDeductTaskStatus;

}
