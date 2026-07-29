package cn.caijiajia.loancore.loancorebatch.processor.daily.cutday.process;

import cn.caijiajia.loancore.component.bo.cutday.CompensateBO;
import cn.caijiajia.loancore.component.service.cutday.CompensateService;
import cn.caijiajia.loancore.function.util.ExceptionUtils;
import cn.caijiajia.loancore.loancorebatch.context.CutDayContext;
import cn.caijiajia.loancore.springbatch.ext.processor.AbstractBatchJobDataItemProcess;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 预代偿打标处理
 */
public class PrepareCompensateProcess extends AbstractBatchJobDataItemProcess<CutDayContext, CutDayContext> {

    @Autowired
    private CompensateService compensateService;

    @Override
    protected CutDayContext doProcess(CutDayContext cutDayContext) {
        if(cutDayContext == null || cutDayContext.isPayOff()){
            return cutDayContext;
        }
        ExceptionUtils.checkNotNull(cutDayContext.getCutDayConfig(),"cutDayConfig is null");
        CompensateBO compensateBO = CompensateBO.builder()
                .bizDate(cutDayContext.getBizDate())
                .loanDO(cutDayContext.getLoanDO())
                .termDOList(cutDayContext.getTermDOList())
                .subLoanDos(cutDayContext.getSubLoanDos())
                .subTemMap(cutDayContext.getSubTemMap())
                .compensateConfig(cutDayContext.getCutDayConfig().getCompensateConfig())
                .build();
        // ~ 执行预代偿
        compensateService.prepareCompensate(compensateBO);
        return cutDayContext;
    }
}
