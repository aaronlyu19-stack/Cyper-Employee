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
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.LendReconService;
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
 * 放款对账通用Job类，相当于模版，asm根据资方生成class并注册
 *
 * @author wangyue
 */
@AutoGenerate(autoDateSource = true)
@JobInfo
public class LendReconJobAsm extends AbstractLendReconJobAsm {

    private static final Logger logger = LoggerFactory.getLogger(LendReconJobAsm.class);

    private LendReconService lendReconService;

    @Resource
    private Map<String, LendReconService> lendReconServiceMap;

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
                && scriptOpenedBankMap.get(bank).contains(GroovyScriptSupportOperationEnum.LEND_RECON.getOperation())) {
            logger.info("放款对账走Asm生成的Job逻辑，bank=[{}] className=[{}]", bank, this.getClass().getName());
            LendReconService lendReconServiceGroovy = SpringApplicationContextManager.getGroovyTargetService(LendReconService.class, BankEnum.valueOf(bank));
            if (lendReconServiceGroovy == null) {
                throw new CjjServerException(ErrorResponse.SYSTEM_ERROR_CODE, String.format("放款对账Job中未找到合适的groovy脚本实现的LendReconService，bank=[%s]", bank));
            }
            lendReconServiceGroovy.begin(date, ReconciliationConstant.TYPE_LEND);
            return;
        }
        if (lendReconService == null) {
            getLendReconServiceByBank(bank);
        }
        if (lendReconService == null) {
            throw new CjjServerException(ErrorResponse.SYSTEM_ERROR_CODE, String.format("放款对账Job未找到合适的service，bank=[%s]", bank));
        }
        lendReconService.begin(date, ReconciliationConstant.TYPE_LEND);
    }

    /**
     * 兼容老代码，根据bank获取合适的LendReconService
     */
    private void getLendReconServiceByBank(String bank) {
        if (MapUtils.isEmpty(lendReconServiceMap)) {
            return;
        }
        for (Map.Entry<String, LendReconService> entry : lendReconServiceMap.entrySet()) {
            LendReconService service = lendReconServiceMap.get(entry.getKey());
            if (service == null || service.getClass().isAnnotationPresent(GroovyBean.class)) {
                continue;
            }
            String clazzName = service.getClass().getSimpleName();
            logger.info("getLendReconServiceByBank.clazzName=[{}] bank=[{}]", clazzName, bank);
            if (StringUtils.startsWithIgnoreCase(clazzName, bank)
                    && StringUtils.containsAny(clazzName.toLowerCase(), "lendrecon", "loanrecon")) {
                lendReconService = service;
                break;
            }
        }
    }

}
