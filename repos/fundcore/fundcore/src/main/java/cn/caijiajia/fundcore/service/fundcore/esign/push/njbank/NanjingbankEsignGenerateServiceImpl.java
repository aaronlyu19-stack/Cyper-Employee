package cn.caijiajia.fundcore.service.fundcore.esign.push.njbank;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.contract.common.req.BankContractCreatedReq;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.service.fundcore.esign.push.ContractEsignGenerateService;
import cn.caijiajia.fundcore.service.fundcore.esign.push.IContractEsignGenerateService;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

/**
 * @author liuchenglong
 * @date 2024/02/19/19:06
 */
@Slf4j
@Service
@SupportBank(value = BankEnum.NANJINGBANK)
public class NanjingbankEsignGenerateServiceImpl implements IContractEsignGenerateService {

    @Autowired
    private ContractEsignGenerateService contractEsignGenerateService;

    @Override
    public BankContractCreatedReq encapsulateMsg(LendTransBo lendTransBo, ProcessContext processContext) {

        BankContractCreatedReq bankContractCreatedReq = contractEsignGenerateService.encapsulateMsg(lendTransBo, processContext);
        if (bankContractCreatedReq != null) {
            BankContractCreatedReq.LendInfo lendInfo = bankContractCreatedReq.getLendInfo();
            BankContractCreatedReq.FeeRateInfo feeRateInfo = lendInfo.getFeeRateInfo();
            feeRateInfo.setInterestrate(new BigDecimal(feeRateInfo.getInterestrate()).movePointLeft(2).toPlainString());
        }
        return bankContractCreatedReq;
    }
}
