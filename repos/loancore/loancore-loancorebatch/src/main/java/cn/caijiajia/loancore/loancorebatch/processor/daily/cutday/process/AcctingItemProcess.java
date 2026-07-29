package cn.caijiajia.loancore.loancorebatch.processor.daily.cutday.process;

import cn.caijiajia.loancore.common.type.LoanEventEnum;
import cn.caijiajia.loancore.component.bo.cutday.AcctingBO;
import cn.caijiajia.loancore.component.bo.cutday.CutDayResult;
import cn.caijiajia.loancore.component.bo.loancode.LoanEventMappingConfig;
import cn.caijiajia.loancore.component.config.Configs;
import cn.caijiajia.loancore.component.service.cutday.AcctingService;
import cn.caijiajia.loancore.dal.dao.domain.TermExtLogDO;
import cn.caijiajia.loancore.loancorebatch.context.CutDayContext;
import cn.caijiajia.loancore.loancorebatch.convert.CutDayContextConvert;
import cn.caijiajia.loancore.springbatch.ext.processor.AbstractBatchJobDataItemProcess;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 计提事件执行
 *
 * @author zfl
 * @date 2024/10/29 14:45
 */
@Slf4j
public class AcctingItemProcess extends AbstractBatchJobDataItemProcess<CutDayContext, CutDayContext> {


    @Autowired
    private AcctingService acctingService;
    @Autowired
    private Configs configs;

    @Override
    protected CutDayContext doProcess(CutDayContext cutDayContext) {
        if (cutDayContext == null || cutDayContext.isPayOff()) {
            return cutDayContext;
        }
        Map<LoanEventEnum, LoanEventMappingConfig> loanEventMappingConfigMap = configs.getLoanEventMappingConfigMap();
        log.info("【cut_day】,billNo:{},jpa:{}",
                cutDayContext.getLoanDO().getBillNo(), cutDayContext.getLoanDO().getJpaVersion());
        AcctingBO acctingBO = CutDayContextConvert.INSTANCE.convertAcctingBO(cutDayContext, loanEventMappingConfigMap.get(LoanEventEnum.ACCTING));

        // ~ 执行计提
        CutDayResult cutDayResult = acctingService.accting(acctingBO);
        if (Objects.isNull(cutDayResult)) {
            return cutDayContext;
        }
        cutDayContext.addLoanCodeDOList(cutDayResult.getLoanCodeDOS());
        cutDayContext.addLoanLogDO(cutDayResult.getLoanLogDO());
        cutDayContext.addTermLogDOList(cutDayResult.getTermLogDOS());
        cutDayContext.addSubLoanLogDOList(cutDayResult.getSubLoanLogDOS());
        cutDayContext.addSubTermLogDOList(cutDayResult.getSubTermLogDOS());
        List<TermExtLogDO> termExtLogDOList = cutDayResult.getTermExtLogDOList();
        cutDayContext.setTermExtLogDOList(termExtLogDOList);
        return cutDayContext;
    }
}
