package cn.caijiajia.fundcore.service.fundcore.esign.push.byxj;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.contract.common.req.BankContractCreatedReq;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.esign.push.ContractEsignGenerateService;
import cn.caijiajia.fundcore.service.fundcore.esign.push.IContractEsignGenerateService;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

/**
 * Created by huangshimin on 2022-06-18.
 */
@Slf4j
@Service
@SupportBank(value = BankEnum.BYXJ)
public class ByxjEsignGenerateService implements IContractEsignGenerateService {

    @Autowired
    private ContractEsignGenerateService contractEsignGenerateService;

    @Override
    public BankContractCreatedReq encapsulateMsg(LendTransBo lendTransBo, ProcessContext processContext) {
        BankContractCreatedReq bankContractCreatedReq = contractEsignGenerateService.encapsulateMsg(lendTransBo, processContext);
        if (bankContractCreatedReq != null) {
            BankContractCreatedReq.FeeRateInfo feeRateInfo = bankContractCreatedReq.getLendInfo().getFeeRateInfo();
            String feeRate = feeRateInfo.getFeeRate();
            feeRateInfo.setDailyRate(StringUtils.isNotBlank(feeRate) ? new BigDecimal(feeRate).divide(new BigDecimal("360"), 6, BigDecimal.ROUND_HALF_UP).toPlainString() : null);
        }
        return bankContractCreatedReq;
    }
}
