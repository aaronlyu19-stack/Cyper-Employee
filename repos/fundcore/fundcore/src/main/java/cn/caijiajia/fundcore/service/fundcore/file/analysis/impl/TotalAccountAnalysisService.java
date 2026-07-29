package cn.caijiajia.fundcore.service.fundcore.file.analysis.impl;

import cn.caijiajia.fundcore.annotation.FileGenType;
import cn.caijiajia.fundcore.bo.common.FileTransferBo;
import cn.caijiajia.fundcore.enums.FileGenTypeEnum;
import cn.caijiajia.fundcore.service.fundcore.file.analysis.totalaccount.AbstractTotalAccountAnalysisService;
import cn.caijiajia.fundcore.util.ServiceSupportUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;

/**
 * 生成总账文件
 * <p>
 *
 */
@Slf4j
@Component
@FileGenType(value = FileGenTypeEnum.TOTALACCOUNT)
public class TotalAccountAnalysisService extends FileAnalysisService {

    @Autowired
    private List<AbstractTotalAccountAnalysisService> services;

    /**
     * 查找实现类并执行具体的解析
     *
     * @param bank    资方名称
     * @param fileStr
     * @return
     */
    @Override
    public String analysis(String bank, String fileStr) {
        return ServiceSupportUtils.getAnalysisService(services, BankEnum.valueOf(bank)).analysis(bank, fileStr);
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
