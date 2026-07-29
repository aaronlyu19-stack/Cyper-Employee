package cn.caijiajia.fundcore.service.fundcore.file.analysis.impl;

import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.annotation.FileGenType;
import cn.caijiajia.fundcore.bo.common.FileTransferBo;
import cn.caijiajia.fundcore.config.groovy.GroovyScriptContentConfigs;
import cn.caijiajia.fundcore.config.groovy.GroovyScriptSupportOperationEnum;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.context.SpringApplicationContextManager;
import cn.caijiajia.fundcore.enums.FileGenTypeEnum;
import cn.caijiajia.fundcore.service.fundcore.file.analysis.repay.repay.AbstractRepayAnalysisService;
import cn.caijiajia.fundcore.util.ServiceSupportUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 还款文件
 *
 * @Author wangjingyuan
 * @Date 2019-06-26 02:44
 * @Version 1.0
 **/
@Slf4j
@Component
@FileGenType(value = FileGenTypeEnum.REPAY)
public class RepayFileAnalysisService extends FileAnalysisService {

    @Autowired
    private List<AbstractRepayAnalysisService> services;

    @Resource
    private GroovyScriptContentConfigs groovyScriptContentConfigs;

    /**
     * 还款详情
     *
     * @param bank     资方名称
     * @param evidence
     * @return
     */
    @Override
    public String analysis(String bank, String evidence) {
        AbstractRepayAnalysisService fileAnalysisService;
        Map<String, List<String>> scriptOpenedBankMap = groovyScriptContentConfigs.getGroovyScriptOpenedBankMap();
        if (scriptOpenedBankMap.containsKey(bank)
                && scriptOpenedBankMap.get(bank).contains(GroovyScriptSupportOperationEnum.GEN_REPAY_FILE.getOperation())) {
            log.info("生成还款文件文本行内容走groovy脚本实现的逻辑，bank=[{}]", bank);
            fileAnalysisService = SpringApplicationContextManager.getGroovyTargetService(AbstractRepayAnalysisService.class, BankEnum.valueOf(bank));
            if (fileAnalysisService == null) {
                throw new CjjServerException(ErrorResponse.SYSTEM_ERROR_CODE, String.format("生成还款文件文本行内容的groovy脚本未找到合适的service，bank=[%s]", bank));
            }
        } else {
            fileAnalysisService = ServiceSupportUtils.getAnalysisService(services, BankEnum.valueOf(bank));
        }
        return fileAnalysisService.analysis(bank, evidence);
    }

    @Override
    public String analysis(String bank, String evidence, Map<String, Object> exts) {
        return ServiceSupportUtils.getAnalysisService(services, BankEnum.valueOf(bank)).analysis(bank, evidence, exts);
    }

    @Override
    public List<String> getSourceData(String bank, Date executeDate) {
        return ServiceSupportUtils.getAnalysisService(services, BankEnum.valueOf(bank)).getSourceData(bank, executeDate);
    }

    @Override
    public String assembleFileHead(FileTransferBo fileTransferBo) {
        return ServiceSupportUtils.getAnalysisService(services, BankEnum.valueOf(fileTransferBo.getBank())).assembleFileHead(fileTransferBo);
    }

    @Override
    public String assembleFileTail(FileTransferBo fileTransferBo) {
        return ServiceSupportUtils.getAnalysisService(services, BankEnum.valueOf(fileTransferBo.getBank())).assembleFileTail(fileTransferBo);
    }
}
