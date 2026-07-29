package cn.caijiajia.fundcore.job.reconciliation.asm;

import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.config.groovy.GroovyBean;
import cn.caijiajia.fundcore.config.groovy.GroovyScriptContentConfigs;
import cn.caijiajia.fundcore.config.groovy.GroovyScriptSupportOperationEnum;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.constant.ReconciliationConstant;
import cn.caijiajia.fundcore.context.SpringApplicationContextManager;
import cn.caijiajia.fundcore.job.annotations.AutoGenerate;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.RepayResultReconService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 还款对账通用Job类，相当于模版，asm根据资方生成class并注册
 *
 * @author wangyue
 */
@AutoGenerate(autoDateSource = true)
@JobInfo
public class RepayReconJobAsm extends AbstractRepayReconJobAsm {

    private static final Logger logger = LoggerFactory.getLogger(RepayReconJobAsm.class);

    private RepayResultReconService repayResultReconService;

    @Resource
    private Map<String, RepayResultReconService> repayResultReconServiceMap;

    @Resource
    private GroovyScriptContentConfigs groovyScriptContentConfigs;

    @Override
    protected void executeInternal(String externalData) {
        Date date;
        if (StringUtils.isNotBlank(externalData)) {
            date = DateUtils.stringToDate(externalData, DateStyle.YYYYMMDD);
        } else {
            date = DateTime.now().plusDays(-1).withTimeAtStartOfDay().toDate();
        }

        String bank = DbKeyThreadlocalStore.getBankThreadLocal();
        Map<String, List<String>> scriptOpenedBankMap = groovyScriptContentConfigs.getGroovyScriptOpenedBankMap();
        if (scriptOpenedBankMap.containsKey(bank)
                && scriptOpenedBankMap.get(bank).contains(GroovyScriptSupportOperationEnum.REPAY_RECON.getOperation())) {
            logger.info("还款对账走Asm生成的Job逻辑，bank=[{}] className=[{}]", bank, this.getClass().getName());
            RepayResultReconService service = SpringApplicationContextManager.getGroovyTargetService(RepayResultReconService.class, BankEnum.valueOf(bank));
            if (service == null) {
                throw new CjjServerException(ErrorResponse.SYSTEM_ERROR_CODE, String.format("还款对账Job中未找到合适的groovy脚本实现的RepayResultReconService，bank=[%s]", bank));
            }
            service.begin(date, ReconciliationConstant.TYPE_REPAY);
            return;
        }
        if (repayResultReconService == null) {
            getRepayReconServiceByBank(bank);
        }
        if (repayResultReconService == null) {
            throw new CjjServerException(ErrorResponse.SYSTEM_ERROR_CODE, "还款对账Job未找到合适的service");
        }
        repayResultReconService.begin(date, ReconciliationConstant.TYPE_REPAY);
    }

    /**
     * 兼容老代码，根据bank获取合适的RepayReconService
     */
    private void getRepayReconServiceByBank(String bank) {
        if (MapUtils.isEmpty(repayResultReconServiceMap)) {
            return;
        }
        for (Map.Entry<String, RepayResultReconService> entry : repayResultReconServiceMap.entrySet()) {
            RepayResultReconService service = repayResultReconServiceMap.get(entry.getKey());
            if (service == null || service.getClass().isAnnotationPresent(GroovyBean.class)) {
                continue;
            }
            String clazzName = service.getClass().getSimpleName();
            logger.info("getRepayReconServiceByBank.clazzName=[{}] bank=[{}]", clazzName, bank);
            if (StringUtils.startsWithIgnoreCase(clazzName, bank)) {
                repayResultReconService = service;
                break;
            }
        }
    }

}
