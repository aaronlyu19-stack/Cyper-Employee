package cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.repayplan;

import cn.caijiajia.fundcore.annotation.FileGenType;
import cn.caijiajia.fundcore.enums.FileGenTypeEnum;
import cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.FileGenAndTransferFlowService;
import cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.repayplan.resolve.DefaultRepayPlanResolveService;
import cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.repayplan.resolve.IRepayPlanResolveService;
import cn.caijiajia.fundcore.util.ServiceSupportUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * 还款计划
 *
 * @Author wangjingyuan
 * @Date 2019-06-13 18:30
 * @Version 1.0
 **/
@Slf4j
@Service
@FileGenType(value = FileGenTypeEnum.REPAYPLAN)
public class RepayPlanFileGenAndTransferService extends FileGenAndTransferFlowService {

    @Autowired
    private DefaultRepayPlanResolveService defaultRepayPlanResolveService;

    @Autowired
    private List<IRepayPlanResolveService> repayPlanResolveServices;

    /**
     * 获取需要生成还款计划的数据
     *
     * @param bank
     * @param execDt
     * @return
     */
    @Override
    public List<String> getGenInfos(String bank, Date execDt) {
        IRepayPlanResolveService service = ServiceSupportUtils.getAnalysisService(repayPlanResolveServices, BankEnum.valueOf(bank), defaultRepayPlanResolveService);
        return service.getStageOrder(execDt);
    }
}
