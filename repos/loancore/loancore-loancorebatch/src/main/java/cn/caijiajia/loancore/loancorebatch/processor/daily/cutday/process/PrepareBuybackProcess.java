package cn.caijiajia.loancore.loancorebatch.processor.daily.cutday.process;

import cn.caijiajia.loancore.component.bo.cutday.BuybackBO;
import cn.caijiajia.loancore.component.bo.cutday.CompensateBO;
import cn.caijiajia.loancore.component.service.cutday.BuybackService;
import cn.caijiajia.loancore.component.service.cutday.CompensateService;
import cn.caijiajia.loancore.function.util.ExceptionUtils;
import cn.caijiajia.loancore.loancorebatch.context.CutDayContext;
import cn.caijiajia.loancore.springbatch.ext.processor.AbstractBatchJobDataItemProcess;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 预回购处理
 *  先对即将回购订单打标，减少后续捞数耗时
 */
public class PrepareBuybackProcess extends AbstractBatchJobDataItemProcess<CutDayContext, CutDayContext> {

    @Autowired
    private BuybackService buybackService;

    @Override
    protected CutDayContext doProcess(CutDayContext cutDayContext) {
        if(cutDayContext == null || cutDayContext.isPayOff()){
            return cutDayContext;
        }
        ExceptionUtils.checkNotNull(cutDayContext.getCutDayConfig(),"cutDayConfig is null");
        BuybackBO buybackBO = BuybackBO.builder()
                .loanDO(cutDayContext.getLoanDO())
                .termDOList(cutDayContext.getTermDOList())
                .buybackConfig(cutDayContext.getCutDayConfig().getBuybackConfig())
                .build();
        // ~ 执行预回购
        buybackService.prepareBuyback(buybackBO);
        return cutDayContext;
    }
}
