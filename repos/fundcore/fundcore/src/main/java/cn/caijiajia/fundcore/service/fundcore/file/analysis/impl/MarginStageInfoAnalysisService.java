package cn.caijiajia.fundcore.service.fundcore.file.analysis.impl;

import cn.caijiajia.fundcore.annotation.FileGenType;
import cn.caijiajia.fundcore.enums.FileGenTypeEnum;
import cn.caijiajia.fundcore.service.fundcore.file.analysis.repay.margin.AbstractMarginStageInfoFileAnalysisService;
import cn.caijiajia.fundcore.util.ServiceSupportUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * 代偿后还款借据变更文件【订单纬度】
 * @author machi
 */
@Slf4j
@Component
@FileGenType(value = FileGenTypeEnum.MARGINORDERDETAIL)
public class MarginStageInfoAnalysisService extends FileAnalysisService {

    @Autowired
    private List<AbstractMarginStageInfoFileAnalysisService> services;

    @Override
    public String analysis(String bank, String fileStr) {
        return ServiceSupportUtils.getAnalysisService(services, BankEnum.valueOf(bank)).analysis(bank, fileStr);
    }

    @Override
    public String analysis(String bank, String fileStr, Map<String, Object> exts) {
        return ServiceSupportUtils.getAnalysisService(services, BankEnum.valueOf(bank)).analysis(bank, fileStr, exts);
    }
}
