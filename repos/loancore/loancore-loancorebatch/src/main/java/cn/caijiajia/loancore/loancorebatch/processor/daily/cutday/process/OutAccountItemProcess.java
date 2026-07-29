package cn.caijiajia.loancore.loancorebatch.processor.daily.cutday.process;

import cn.caijiajia.loancore.common.type.LoanEventEnum;
import cn.caijiajia.loancore.component.bo.cutday.CutDayResult;
import cn.caijiajia.loancore.component.bo.cutday.OutAccountBO;
import cn.caijiajia.loancore.component.bo.loancode.LoanEventMappingConfig;
import cn.caijiajia.loancore.component.config.Configs;
import cn.caijiajia.loancore.component.service.cutday.OutAccountService;
import cn.caijiajia.loancore.loancorebatch.context.CutDayContext;
import cn.caijiajia.loancore.loancorebatch.convert.CutDayContextConvert;
import cn.caijiajia.loancore.springbatch.ext.processor.AbstractBatchJobDataItemProcess;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Map;
import java.util.Objects;

/**
 * 出账事件执行
 *
 * @author zfl
 * @date 2024/10/29 14:45
 */
public class OutAccountItemProcess extends AbstractBatchJobDataItemProcess<CutDayContext, CutDayContext> {

    @Autowired
    private OutAccountService outAccountService;
    @Autowired
    private Configs configs;

    @Override
    protected CutDayContext doProcess(CutDayContext cutDayContext) {
        if (cutDayContext == null || cutDayContext.isPayOff()) {
            return cutDayContext;
        }
        Map<LoanEventEnum, LoanEventMappingConfig> loanEventMappingConfigMap = configs.getLoanEventMappingConfigMap();
        OutAccountBO outAccountBO = CutDayContextConvert.INSTANCE
                .convertOutAccountBo(cutDayContext, loanEventMappingConfigMap.get(LoanEventEnum.OUT_ACCOUNT));

        // ~ 执行出账
        CutDayResult cutDayResult = outAccountService.outAccount(outAccountBO);
        if (Objects.isNull(cutDayResult)) {
            return cutDayContext;
        }
        cutDayContext.addLoanCodeDOList(cutDayResult.getLoanCodeDOS());
        cutDayContext.addLoanLogDO(cutDayResult.getLoanLogDO());
        cutDayContext.addTermLogDOList(cutDayResult.getTermLogDOS());
        cutDayContext.addSubLoanLogDOList(cutDayResult.getSubLoanLogDOS());
        cutDayContext.addSubTermLogDOList(cutDayResult.getSubTermLogDOS());
        return cutDayContext;
    }
}
