package cn.caijiajia.feecalculator.common.v3.bizflow.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;


/**
 * <pre>
 *  sparkling策略输出
 * </pre>
 * Created by maxinyu on 2021-05-29.
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RepayOutputBo {

    /**
     * 输出订单信息
     */
    private List<SparklOrderInfoBo> orderInfo;

    /**
     * 输出扣款单信息
     */
    private List<SparklDeductInfoBo> deduct;

    /**
     * 异常执行日志
     */
    private List<String> errLog;

}
