package cn.caijiajia.fundcore.service.fundcore.clearing.repayrecon.processor;

import cn.caijiajia.fundcore.bo.clearing.ClearingRepayReconOperationContext;
import cn.caijiajia.fundcore.bo.common.RepayReconInfo;
import cn.caijiajia.fundcore.enums.clearing.ClearingReconProcessorLevel;

/**
 * @author MJC
 * @create 2021/12/13
 * @desc 二清对账 处理员
 **/
public interface IClearingRepayReconProcessor {

    /**
     * 是否符合解析条件
     * @param repayReconInfo
     * @param context
     * @return
     */
    boolean ifParseCondition(RepayReconInfo repayReconInfo, ClearingRepayReconOperationContext context);

    /**
     * 开始解析
     * @param repayReconInfo
     * @param context
     */
    void process(RepayReconInfo repayReconInfo, ClearingRepayReconOperationContext context);

    /**
     * 等级
     * @return
     */
    ClearingReconProcessorLevel processorLevel();
}
