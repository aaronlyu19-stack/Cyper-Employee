package cn.caijiajia.fundcore.service.fundcore.file.analysis.impl;

import cn.caijiajia.fundcore.annotation.FileGenType;
import cn.caijiajia.fundcore.bo.common.FileTransferBo;
import cn.caijiajia.fundcore.enums.FileGenTypeEnum;
import cn.caijiajia.fundcore.service.fundcore.file.analysis.loanafter.customer.AbstractCustInfoAnalysisService;
import cn.caijiajia.fundcore.util.ServiceSupportUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 客户信息解析
 *
 * @Author wangjingyuan
 * @Date 2019-06-14 14:47
 * @Version 1.0
 **/
@Slf4j
@Service
@FileGenType(value = FileGenTypeEnum.CUSTINFO)
public class CustInfoAnalysisService extends FileAnalysisService {

    @Autowired
    private List<AbstractCustInfoAnalysisService> services;

    /**
     * 获取对应的内容
     *
     * @param bank 资方名称
     * @param uid
     * @return
     */
    @Override
    public String analysis(String bank, String uid) {
        return ServiceSupportUtils.getAnalysisService(services, BankEnum.valueOf(bank)).analysis(bank, uid);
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
