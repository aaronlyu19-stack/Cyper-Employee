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
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.CompensatoryReconService;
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
 * 代偿对账通用Job类，相当于模版，asm根据资方生成class并注册
 *
 * @author wangyue
 */
@AutoGenerate(autoDateSource = true)
@JobInfo
public class CompensatoryReconJobAsm extends AbstractCompensatoryReconJobAsm {

    private static final Logger logger = LoggerFactory.getLogger(CompensatoryReconJobAsm.class);

    private CompensatoryReconService compensatoryReconService;

    @Resource
    private Map<String, CompensatoryReconService> compensatoryReconServiceMap;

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
                && scriptOpenedBankMap.get(bank).contains(GroovyScriptSupportOperationEnum.COMPENSATORY_RECON.getOperation())) {
            logger.info("代偿对账走Asm生成的Job逻辑，bank=[{}] className=[{}]", bank, this.getClass().getName());
            CompensatoryReconService service = SpringApplicationContextManager.getGroovyTargetService(CompensatoryReconService.class, BankEnum.valueOf(bank));
            if (service == null) {
                throw new CjjServerException(ErrorResponse.SYSTEM_ERROR_CODE, String.format("代偿对账Job中未找到合适的groovy脚本实现的CompensatoryReconService，bank=[%s]", bank));
            }
            service.begin(date, ReconciliationConstant.TYPE_COMPENSATORY);
            return;
        }

        if (compensatoryReconService == null) {
            getCompensatoryReconServiceByBank(bank);
        }
        if (compensatoryReconService == null) {
            throw new CjjServerException(ErrorResponse.SYSTEM_ERROR_CODE, "代偿对账Job未找到合适的service");
        }
        compensatoryReconService.begin(date, ReconciliationConstant.TYPE_COMPENSATORY);
    }

    /**
     * 兼容老代码，根据bank获取合适的CompensatoryReconService
     */
    private void getCompensatoryReconServiceByBank(String bank) {
        if (MapUtils.isEmpty(compensatoryReconServiceMap)) {
            return;
        }
        for (Map.Entry<String, CompensatoryReconService> entry : compensatoryReconServiceMap.entrySet()) {
            CompensatoryReconService service = compensatoryReconServiceMap.get(entry.getKey());
            if (service == null || service.getClass().isAnnotationPresent(GroovyBean.class)) {
                continue;
            }
            String clazzName = service.getClass().getSimpleName();
            logger.info("getCompensatoryReconServiceByBank.clazzName=[{}] bank=[{}]", clazzName, bank);
            if (StringUtils.startsWithIgnoreCase(clazzName, bank)) {
                compensatoryReconService = service;
                break;
            }
        }
    }

}
