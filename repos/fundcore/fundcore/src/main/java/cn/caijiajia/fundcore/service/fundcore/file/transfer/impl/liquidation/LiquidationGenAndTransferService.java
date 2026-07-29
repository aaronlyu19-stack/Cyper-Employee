package cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.liquidation;

import cn.caijiajia.fundcore.annotation.FileGenType;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.FileGenTypeEnum;
import cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.FileGenAndTransferFlowService;
import cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.repay.resolve.DefaultRepayFileResolveService;
import cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.repay.resolve.IRepayFileResolveService;
import cn.caijiajia.fundcore.util.ServiceSupportUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

import static java.util.stream.Collectors.toList;

/**
 * 还款清算文件
 * @author liuhai
 * @Date : 2023/5/15
 */
@Slf4j
@Service
@FileGenType(value = FileGenTypeEnum.LIQUIDATION)
public class LiquidationGenAndTransferService extends FileGenAndTransferFlowService {
    private static final String SPLIT_SYMBOL = "#";
    @Autowired
    private List<IRepayFileResolveService> repayFileResolveServices;
    @Autowired
    private DefaultRepayFileResolveService defaultRepayFileResolveService;
    @Override
    public List<String> getGenInfos(String bank, Date execDt) {
        IRepayFileResolveService service;
        service = ServiceSupportUtils.getAnalysisService(repayFileResolveServices, BankEnum.valueOf(bank), defaultRepayFileResolveService);
        List<StagePlan> stagePlans = service.getRepayPlans(execDt);
        //蓝海的还款需要包括提前还款的数据
        if(BankEnum.LANHAIBANK.name().equals(bank)){
            List<StagePlan> earlyStagePlans=service.getEarlyRepayPlans(execDt);
            stagePlans.addAll(earlyStagePlans);
        }
        return stagePlans.stream().map(stagePlan ->
                        new StringBuilder(stagePlan.getStageOrderNo()).append(SPLIT_SYMBOL).append(stagePlan.getStageNo()).toString())
                .collect(toList());
    }
}
