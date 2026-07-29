package cn.caijiajia.loancore.component.processor.sync.fund;

import cn.caijiajia.loancore.common.type.LoanEventEnum;
import cn.caijiajia.loancore.component.bo.common.LoanBO;
import cn.caijiajia.loancore.component.bo.common.TermBO;
import cn.caijiajia.loancore.component.bo.loancode.LoanEventMappingConfig;
import cn.caijiajia.loancore.component.bo.sync.SyncTermBO;
import cn.caijiajia.loancore.component.processor.sync.SyncTermLoadCheckProcessor;
import cn.caijiajia.loancore.component.service.query.FundLoanQueryService;
import cn.caijiajia.loancore.component.service.query.TermFundQueryService;
import com.google.common.collect.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Component
public class FundSyncTermLoadCheckProcessor extends SyncTermLoadCheckProcessor {
    @Autowired
    private FundLoanQueryService loanQueryService;
    @Autowired
    private TermFundQueryService termQueryService;

    @Override
    protected Map<LoanEventEnum, LoanEventMappingConfig> loanEventMappingConfigMap() {
        return configsProxy.getFundLoanEventMappingConfigMap();
    }

    @Override
    protected Map<String, LoanBO> loanMap(SyncTermBO syncTermBO) {
        return loanQueryService.loadLoanMap(syncTermBO.getUid(), Lists.newArrayList(syncTermBO.getBillNo()));
    }

    @Override
    protected Map<String, List<TermBO>> termMap(SyncTermBO syncTermBO) {
        return termQueryService.loadTermMap(syncTermBO.getUid(), Lists.newArrayList(syncTermBO.getBillNo()));
    }

}
