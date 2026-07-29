package cn.caijiajia.hbloandeal.repay.resp;

import cn.caijiajia.repayengine.common.enums.DeductStatus;
import cn.caijiajia.repayengine.common.enums.RepayStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 还款申请结果
 * 包含两个重要状态：扣款单状态 还款结果状态
 *
 * @author hh～～
 * @date 2024-03-25 16:04
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RepayApplyResultStatusResp {

    /**
     * 扣款单状态
     *
     * @see DeductStatus
     */
    private String deductStatusStr;

    /**
     * 还款状态
     *
     * @see RepayStatus
     */
    private String repayStatusStr;

}
