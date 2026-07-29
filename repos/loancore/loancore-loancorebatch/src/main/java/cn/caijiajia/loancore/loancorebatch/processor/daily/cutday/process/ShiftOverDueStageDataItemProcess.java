package cn.caijiajia.loancore.loancorebatch.processor.daily.cutday.process;

import cn.caijiajia.loancore.component.bo.cutday.CutDayResult;
import cn.caijiajia.loancore.component.bo.cutday.ShiftOverDueStageBO;
import cn.caijiajia.loancore.component.service.cutday.ShiftOverDueStageService;
import cn.caijiajia.loancore.loancorebatch.context.CutDayContext;
import cn.caijiajia.loancore.loancorebatch.convert.CutDayContextConvert;
import cn.caijiajia.loancore.springbatch.ext.processor.AbstractBatchJobDataItemProcess;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Objects;

/**
 * 逾期结转事件执行
 * @author zfl
 * @date 2024/10/29 14:45
 */
public class ShiftOverDueStageDataItemProcess extends AbstractBatchJobDataItemProcess<CutDayContext, CutDayContext> {

    @Autowired
    private ShiftOverDueStageService shiftOverDueStageService;

    @Override
    protected CutDayContext doProcess(CutDayContext cutDayContext) {
        if(cutDayContext == null || cutDayContext.isPayOff()){
            return cutDayContext;
        }
        ShiftOverDueStageBO shiftOverDueStageBO = CutDayContextConvert.INSTANCE.convertShiftOverDueStageBO(cutDayContext);
        // ~ 执行预期结转
        CutDayResult cutDayResult = shiftOverDueStageService.shiftOverdueStage(shiftOverDueStageBO);
        if(Objects.isNull(cutDayResult)){
            return cutDayContext;
        }
        // ~ 添加变更日志
        cutDayContext.addLoanCodeDOList(cutDayResult.getLoanCodeDOS());
        cutDayContext.addLoanLogDO(cutDayResult.getLoanLogDO());
        cutDayContext.addTermLogDOList(cutDayResult.getTermLogDOS());
        cutDayContext.addSubLoanLogDOList( cutDayResult.getSubLoanLogDOS());
        cutDayContext.addSubTermLogDOList(cutDayResult.getSubTermLogDOS());
        return cutDayContext;
    }
}
