package cn.caijiajia.loancore.loancorebatch.processor.daily.cutday.process;

import cn.caijiajia.loancore.component.bo.cutday.CutDayResult;
import cn.caijiajia.loancore.component.bo.cutday.PenaltyBO;
import cn.caijiajia.loancore.component.service.cutday.PenaltyService;
import cn.caijiajia.loancore.function.util.ExceptionUtils;
import cn.caijiajia.loancore.loancorebatch.context.CutDayContext;
import cn.caijiajia.loancore.loancorebatch.convert.CutDayContextConvert;
import cn.caijiajia.loancore.springbatch.ext.processor.AbstractBatchJobDataItemProcess;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Objects;

/**
 * 出罚息事件执行
 * @author zfl
 * @date 2024/10/29 14:45
 */
public class PenaltyDataItemProcess extends AbstractBatchJobDataItemProcess<CutDayContext, CutDayContext> {

    @Autowired
    private PenaltyService penaltyService;

    @Override
    protected CutDayContext doProcess(CutDayContext cutDayContext) {
        if(cutDayContext == null || cutDayContext.isPayOff()){
            return cutDayContext;
        }
        ExceptionUtils.checkNotNull(cutDayContext.getCutDayConfig(),"cutDayConfig is null");
        PenaltyBO penaltyBO = CutDayContextConvert.INSTANCE.convertPenaltyBO(cutDayContext);
        // ~ 执行出罚息
        CutDayResult cutDayResult = penaltyService.penalty(penaltyBO);
        if (Objects.isNull(cutDayResult)) {
            return cutDayContext;
        }
        cutDayContext.addLoanCodeDOList(cutDayResult.getLoanCodeDOS());
        cutDayContext.addLoanLogDO(cutDayResult.getLoanLogDO());
        cutDayContext.addTermLogDOList(cutDayResult.getTermLogDOS());
        cutDayContext.addSubLoanLogDOList( cutDayResult.getSubLoanLogDOS());
        cutDayContext.addSubTermLogDOList(cutDayResult.getSubTermLogDOS());
        return cutDayContext;
    }
}
