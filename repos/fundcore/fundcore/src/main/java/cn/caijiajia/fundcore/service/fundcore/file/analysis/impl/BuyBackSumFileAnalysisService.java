package cn.caijiajia.fundcore.service.fundcore.file.analysis.impl;

import cn.caijiajia.fundcore.annotation.FileGenType;
import cn.caijiajia.fundcore.bo.common.FileTransferBo;
import cn.caijiajia.fundcore.enums.FileGenTypeEnum;
import cn.caijiajia.fundcore.job.buyback.AbstractBuyBackFileAnalysisService;
import cn.caijiajia.fundcore.job.buyback.AbstractBuyBackSumFileAnalysisService;
import cn.caijiajia.fundcore.util.ServiceSupportUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * Created by huangshimin on 2020-03-18.
 */
@Slf4j
@Component
@FileGenType(value = FileGenTypeEnum.BUYBACKFILE_SUM)
public class BuyBackSumFileAnalysisService extends FileAnalysisService {

    @Autowired
    private List<AbstractBuyBackSumFileAnalysisService> services;

    /**
     * 回购单还款详情
     *
     * @param bank     资方名称
     * @param evidence
     * @return
     */
    @Override
    public String analysis(String bank, String evidence) {

        return ServiceSupportUtils.getAnalysisService(services, BankEnum.valueOf(bank)).analysis(bank, evidence);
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
