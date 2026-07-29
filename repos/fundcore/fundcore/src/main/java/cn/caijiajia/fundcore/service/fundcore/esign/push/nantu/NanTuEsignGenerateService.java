package cn.caijiajia.fundcore.service.fundcore.esign.push.nantu;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.contract.common.req.BankContractCreatedReq;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.service.fundcore.esign.push.ContractEsignGenerateService;
import cn.caijiajia.fundcore.service.fundcore.esign.push.IContractEsignGenerateService;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

/**
 * Created by huangshimin on 2022-12-06.
 */
@Slf4j
@Service
@SupportBank(value = BankEnum.NANTU)
public class NanTuEsignGenerateService implements IContractEsignGenerateService {

    @Autowired
    private ContractEsignGenerateService contractEsignGenerateService;

    @Override
    public BankContractCreatedReq encapsulateMsg(LendTransBo lendTransBo, ProcessContext processContext) {

        BankContractCreatedReq bankContractCreatedReq = contractEsignGenerateService.encapsulateMsg(lendTransBo, processContext);
        if (bankContractCreatedReq != null) {
            BankContractCreatedReq.LendInfo lendInfo = bankContractCreatedReq.getLendInfo();
            LendForm lendForm = lendTransBo.getLendForm();
            JSONObject extField = lendForm != null && lendForm.getExtField() != null ? lendForm.getExtField() : new JSONObject();
            lendInfo.setCompanyName(extField.getString("payEeName"));
            lendInfo.setCompanyCardNo(extField.getString("payEeCardNo"));
            BankContractCreatedReq.FeeRateInfo feeRateInfo = lendInfo.getFeeRateInfo();
            if (lendForm != null && lendForm.getAnnualFeeRate() != null) {
                feeRateInfo.setIrrMonthlyFeeRate(lendForm.getAnnualFeeRate().divide(new BigDecimal("12"), 2,BigDecimal.ROUND_HALF_EVEN).toPlainString());
            }
        }
        return bankContractCreatedReq;
    }
}
