package cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.repay;

import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.annotation.FileGenType;
import cn.caijiajia.fundcore.config.groovy.GroovyScriptContentConfigs;
import cn.caijiajia.fundcore.config.groovy.GroovyScriptSupportOperationEnum;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.context.SpringApplicationContextManager;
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

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Map;

import static java.util.stream.Collectors.toList;

/**
 * 还款文件生成
 *
 * @Author wangjingyuan
 * @Date 2019-06-13 18:29
 * @Version 1.0
 **/
@Slf4j
@Service
@FileGenType(value = FileGenTypeEnum.REPAY)
public class RepayFileGenAndTransferService extends FileGenAndTransferFlowService {

    private static final String SPLIT_SYMBOL = "#";

    @Autowired
    private DefaultRepayFileResolveService defaultRepayFileResolveService;

    @Autowired
    private List<IRepayFileResolveService> repayFileResolveServices;

    @Resource
    private GroovyScriptContentConfigs groovyScriptContentConfigs;

    /**
     * 查询需要生成的还款计划
     *
     * @param bank
     * @param execDt
     * @return
     */
    @Override
    public List<String> getGenInfos(String bank, Date execDt) {
        IRepayFileResolveService service;
        Map<String, List<String>> scriptOpenedBankMap = groovyScriptContentConfigs.getGroovyScriptOpenedBankMap();
        if (scriptOpenedBankMap.containsKey(bank)
                && scriptOpenedBankMap.get(bank).contains(GroovyScriptSupportOperationEnum.GEN_REPAY_FILE.getOperation())) {
            log.info("为生成还款文件准备基础数据走groovy脚本实现的逻辑，bank=[{}]", bank);
            service = SpringApplicationContextManager.getGroovyTargetService(IRepayFileResolveService.class, BankEnum.valueOf(bank));
            if (service == null) {
                throw new CjjServerException(ErrorResponse.SYSTEM_ERROR_CODE, String.format("为生成还款文件准备基础数据的groovy脚本未找到合适的service，bank=[%s]", bank));
            }
        } else {
            service = ServiceSupportUtils.getAnalysisService(repayFileResolveServices, BankEnum.valueOf(bank), defaultRepayFileResolveService);
        }
        List<StagePlan> stagePlans = service.getRepayPlans(execDt);
        return stagePlans.stream().map(stagePlan ->
                new StringBuilder(stagePlan.getStageOrderNo()).append(SPLIT_SYMBOL).append(stagePlan.getStageNo()).toString())
                .collect(toList());
    }
}