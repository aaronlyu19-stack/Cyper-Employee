package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis;

import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.config.groovy.GroovyScriptContentConfigs;
import cn.caijiajia.fundcore.config.groovy.GroovyScriptSupportOperationEnum;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.constant.ReconciliationConstant;
import cn.caijiajia.fundcore.context.SpringApplicationContextManager;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.MapUtils;
import org.bouncycastle.util.Strings;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

/**
 * 获取解析类
 *
 * @Author wangjingyuan
 * @Date 2019-07-03 15:26
 * @Version 1.0
 **/
@Slf4j
@Service
public class AnalysisCompositeService {

    @Autowired
    private Map<String, IAnalysisService> analysisServices;

    @Resource
    private GroovyScriptContentConfigs groovyScriptContentConfigs;

    /**
     * 获取解析类并解析文件
     *
     * @param fileStr
     * @param type
     * @return
     */
    public List<JSONObject> parseFile(String fileStr, String type) {
        return findAnalysisService(fileStr, type).parseFile(fileStr, type);
    }

    /**
     * 查找解析类
     *
     * @param fileStr
     * @param type
     * @return
     */
    public IAnalysisService findAnalysisService(String fileStr, String type) {
        String bank = DbKeyThreadlocalStore.getBankThreadLocal();
        IAnalysisService service;
        boolean result = confirmServiceBranch(bank, type);
        if (Boolean.TRUE.equals(result)) {
            log.info("对账文件解析走groovy脚本实现的逻辑，bank=[{}],type=[{}]", bank, type);
            service = SpringApplicationContextManager.getGroovyTargetService(IAnalysisService.class, BankEnum.valueOf(bank), type);
            if (service == null) {
                throw new CjjServerException(ErrorResponse.SYSTEM_ERROR_CODE, String.format("未找到合适的groovy脚本实现的对账文件解析service，bank=[%s]，type=[%s]", bank, type));
            }
        } else {
            // 获取解析类的bean名称
            String beanName = new StringBuilder(Strings.toLowerCase(bank))
                    .append(Strings.toUpperCase(type.substring(0, 1)))
                    .append(type.substring(1))
                    .append("AnalysisService").toString();
            service = analysisServices.get(beanName);
        }
        return service;

    }

    /**
     * 确定走groovy service还是java service的分支
     *
     * @param type
     * @return
     */
    private Boolean confirmServiceBranch(String bank, String type) {
        Map<String, List<String>> scriptOpenedBankMap = groovyScriptContentConfigs.getGroovyScriptOpenedBankMap();
        if (MapUtils.isEmpty(scriptOpenedBankMap)) {
            return Boolean.FALSE;
        }
        boolean result = scriptOpenedBankMap.containsKey(bank);
        if (Boolean.FALSE.equals(result)) {
            return Boolean.FALSE;
        }
        //放款对账并且fundcore_groovy_script_opened_bank配置了lendRecon
        if (ReconciliationConstant.TYPE_LEND.equals(type) && scriptOpenedBankMap.get(bank).contains(GroovyScriptSupportOperationEnum.LEND_RECON.getOperation())) {
            return Boolean.TRUE;
        }
        //还款对账并且fundcore_groovy_script_opened_bank配置了repayRecon
        if (ReconciliationConstant.TYPE_REPAY.equals(type) && scriptOpenedBankMap.get(bank).contains(GroovyScriptSupportOperationEnum.REPAY_RECON.getOperation())) {
            return Boolean.TRUE;
        }
        //代偿对账并且fundcore_groovy_script_opened_bank配置了compensatoryRecon
        if (ReconciliationConstant.TYPE_COMPENSATORY.equals(type) && scriptOpenedBankMap.get(bank).contains(GroovyScriptSupportOperationEnum.COMPENSATORY_RECON.getOperation())) {
            return Boolean.TRUE;
        }
        return Boolean.FALSE;
    }

}
