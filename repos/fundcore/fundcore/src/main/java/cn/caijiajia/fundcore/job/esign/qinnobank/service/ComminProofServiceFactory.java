package cn.caijiajia.fundcore.job.esign.qinnobank.service;

import cn.caijiajia.fundcore.util.ServiceSupportUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @ClassName ComminCertServiceFactory
 * @Description TODO
 * @Author wangweiye
 * @Date 2023/6/24 19:12
 * @Version 1.0
 **/
@Component
public class ComminProofServiceFactory {
    @Autowired
    private CommonProofBizFlowService commonCertiBizFlowService;

    @Autowired
    private List<CommonProofIficateService> services;


    /**
     * 获取实现类
     */
    public CommonProofIficateService getCertService(String bank) {
        BankEnum bankEnum = BankEnum.valueOf(bank);
       return ServiceSupportUtils.getAnalysisService(services, bankEnum, commonCertiBizFlowService);

    }


}
