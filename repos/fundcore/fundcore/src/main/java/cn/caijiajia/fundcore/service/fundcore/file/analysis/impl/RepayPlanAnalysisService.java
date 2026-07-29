package cn.caijiajia.fundcore.service.fundcore.file.analysis.impl;

import cn.caijiajia.fundcore.annotation.FileGenType;
import cn.caijiajia.fundcore.bo.common.FileTransferBo;
import cn.caijiajia.fundcore.enums.FileGenTypeEnum;
import cn.caijiajia.fundcore.service.fundcore.file.analysis.repay.repayplan.AbstractRepayPlanAnalysisService;
import cn.caijiajia.fundcore.util.ServiceSupportUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 还款计划解析
 *
 * @Author wangjingyuan
 * @Date 2019-06-14 10:24
 * @Version 1.0
 **/
@Slf4j
@Service
@FileGenType(value = FileGenTypeEnum.REPAYPLAN)
public class RepayPlanAnalysisService extends FileAnalysisService {

    @Autowired
    private List<AbstractRepayPlanAnalysisService> services;

    /**
     * 根据订单生成还款计划文件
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