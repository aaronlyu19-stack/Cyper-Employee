package cn.caijiajia.fundcore.service.pipeline.proofapply.service;

import cn.caijiajia.fundcore.bo.proofapply.CertApplyGwTransBo;
import cn.caijiajia.fundcore.bo.proofapply.CertApplyResult;
import cn.caijiajia.fundcore.util.ServiceSupportUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @ClassName CertApplyProofFactory
 * @Description TODO
 * @Author wangweiye
 * @Date 2023/6/14 16:00
 * @Version 1.0
 **/
@Component
public class CertApplyProofFactory {

    @Autowired
    private DefaultApplyProofServiceImpl defaultSettleCertService;

    @Autowired
    private List<CertApplyProofService> services;

    public CertApplyResult getCertQueueResult(CertApplyGwTransBo bo) {
        BankEnum bankEnum = BankEnum.valueOf(bo.getBank());
        CertApplyProofService service = ServiceSupportUtils.getAnalysisService(services, bankEnum, defaultSettleCertService);
        return service.getApplyResults(bo);
    }

    public CertApplyResult getCertDownloadResult(CertApplyGwTransBo bo) {
        BankEnum bankEnum = BankEnum.valueOf(bo.getBank());
        CertApplyProofService service = ServiceSupportUtils.getAnalysisService(services, bankEnum, defaultSettleCertService);
        return service.getApplyDownload(bo);
    }

}
