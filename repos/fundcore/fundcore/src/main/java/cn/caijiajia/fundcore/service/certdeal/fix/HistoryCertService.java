package cn.caijiajia.fundcore.service.certdeal.fix;


import cn.caijiajia.bankgateway.common.req.HistoryCertFixReq;
import cn.caijiajia.fundcore.bo.cert.CertExternalData;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.enums.CertTypeEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class HistoryCertService {


    @Autowired
    private Configs configs;
    @Autowired
    private CertDealFixService certDealFixService;


    public void historyCertFix(HistoryCertFixReq req) {
        String certType = req.getCertType();
        // 获取执行参数
        CertExternalData certExternalData = configs.getCertExternalDataMap().get(req.getBank());

        if (CertTypeEnum.COMPENSATION.name().equals(certType)) {
            // 处理代偿凭证
            certDealFixService.dealCompensationCert(certExternalData,req);
        } else if (CertTypeEnum.LOAN.name().equals(certType)) {
            // 处理放款凭证
            certDealFixService.dealLoanCert(certExternalData,req);
        } else if (CertTypeEnum.SETTLE.name().equals(certType)) {
            // 处理结清凭证
            certDealFixService.dealSettleCert(certExternalData,req);
        }
    }
}
