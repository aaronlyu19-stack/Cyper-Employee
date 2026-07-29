package cn.caijiajia.fundcore.service.fundcore.esign.push.impl.haiercash;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.contract.common.req.BankContractCreatedReq;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.common.CreditApplyResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.service.fundcore.esign.push.ContractEsignGenerateService;
import cn.caijiajia.fundcore.service.fundcore.esign.push.IContractEsignGenerateService;
import cn.caijiajia.fundcore.util.MoneyUtil;
import cn.caijiajia.loanutil.bo.StagePlanBo;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * 海尔消金协议参数，个性化设置
 */
@Slf4j
@Service
@SupportBank(BankEnum.HAIERCASH)
public class HaiercashContractEsignGenerateService implements IContractEsignGenerateService {

    @Autowired
    private ContractEsignGenerateService contractEsignGenerateService;

    @Override
    public BankContractCreatedReq encapsulateMsg(LendTransBo lendTransBo, ProcessContext processContext) {
        BankContractCreatedReq bankContractCreatedReq = contractEsignGenerateService.encapsulateMsg(lendTransBo, processContext);
        if (bankContractCreatedReq == null) {
            return bankContractCreatedReq;
        }

        if (lendTransBo.getLendForm() != null && lendTransBo.getLendForm().getAnnualFeeRate() != null) {
            BankContractCreatedReq.FeeRateInfo feeRateInfo = bankContractCreatedReq.getLendInfo().getFeeRateInfo();
            BigDecimal irrFeeRate = lendTransBo.getLendForm().getAnnualFeeRate().compareTo(new BigDecimal("24")) < 0 ? lendTransBo.getLendForm().getAnnualFeeRate() : new BigDecimal("23.99");
            irrFeeRate = irrFeeRate.setScale(3, BigDecimal.ROUND_HALF_UP);
            feeRateInfo.setIrrFeeRate(irrFeeRate.toString());

            // 展示为数字，如对客利率23.99%、LPR利率3.85%，则基点=（35.99%-3.85%）/0.01%=3214"
            feeRateInfo.setInterestrate(irrFeeRate.subtract(new BigDecimal(feeRateInfo.getLPRValue())).multiply(BigDecimal.valueOf(100)).setScale(0, BigDecimal.ROUND_HALF_UP).toString());
        }
        if (Objects.equals(lendTransBo.getLendForm().getAssetId(), "HAIERCASH_ZHXZD")) {
            BankContractCreatedReq.LendInfo lendInfo = bankContractCreatedReq.getLendInfo();
            List<StagePlanBo> planList = lendTransBo.getLendForm().getPlanList();
            lendInfo.setShuhefuwufeiall(planList.stream().mapToInt(StagePlanBo::getWarrentyFee).sum());
        }
        CreditApplyResult creditResult = lendTransBo.getLendProcess().getCreditResult();
        if(creditResult != null && creditResult.getRespJson() != null){
            BankContractCreatedReq.LendInfo lendInfo = bankContractCreatedReq.getLendInfo();
            lendInfo.setUnionLender(creditResult.getRespJson().getString("unionLender"));
        }
        return bankContractCreatedReq;
    }
}