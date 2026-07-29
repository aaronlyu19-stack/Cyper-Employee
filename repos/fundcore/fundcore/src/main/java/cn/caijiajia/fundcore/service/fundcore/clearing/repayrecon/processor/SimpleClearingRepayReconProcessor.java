package cn.caijiajia.fundcore.service.fundcore.clearing.repayrecon.processor;

import cn.caijiajia.fundcore.bo.clearing.ClearingRepayReconOperationContext;
import cn.caijiajia.fundcore.bo.common.RepayReconInfo;
import cn.caijiajia.fundcore.enums.clearing.ClearingReconProcessorLevel;
import org.springframework.stereotype.Service;

/**
 * @author MJC
 * @create 2021/12/13
 * @desc 常用的 还款对账解析器
 **/
@Service
public class SimpleClearingRepayReconProcessor extends AbstractClearingRepayReconProcessor {

    @Override
    public boolean ifParseCondition(RepayReconInfo repayReconInfo, ClearingRepayReconOperationContext context) {
        return true;
    }

    @Override
    public void process(RepayReconInfo repayReconInfo, ClearingRepayReconOperationContext context) {
        reconHandle(repayReconInfo,context);
    }

    @Override
    public ClearingReconProcessorLevel processorLevel() {
        return ClearingReconProcessorLevel.BASIC_LEVEL;
    }
}
