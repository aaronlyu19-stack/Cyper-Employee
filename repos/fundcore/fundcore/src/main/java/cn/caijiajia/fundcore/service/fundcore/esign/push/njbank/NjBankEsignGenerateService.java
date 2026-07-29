package cn.caijiajia.fundcore.service.fundcore.esign.push.njbank;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.contract.common.req.BankContractCreatedReq;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.esign.push.ContractEsignGenerateService;
import cn.caijiajia.fundcore.service.fundcore.esign.push.IContractEsignGenerateService;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Map;

/**
 * Created by huangshimin on 2022-07-13.
 */
@Slf4j
@Service
@SupportBank(value = BankEnum.NJBANK)
public class NjBankEsignGenerateService implements IContractEsignGenerateService {

    @Autowired
    private ContractEsignGenerateService contractEsignGenerateService;

    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private Configs configs;

    @Override
    public BankContractCreatedReq encapsulateMsg(LendTransBo lendTransBo, ProcessContext processContext) {
        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(lendTransBo.getStageOrderNo());

        Map<String, Object> objectMap = configs.getBankProperties().get(lendTransBo.getBank());
        BankContractCreatedReq bankContractCreatedReq = contractEsignGenerateService.encapsulateMsg(lendTransBo, processContext);
        if (bankContractCreatedReq != null) {
            JSONObject guaranteeAccountName = (JSONObject) objectMap.get("guaranteeAccountName");
            BankContractCreatedReq.LendInfo lendInfo = bankContractCreatedReq.getLendInfo();
            lendInfo.setLoanNo(stageOrder.getTransSerial());
            // 担保公司名称
            lendInfo.setGuaranteeCpy(String.valueOf(guaranteeAccountName.getString(stageOrder.getAssetId())));
            BankContractCreatedReq.FeeRateInfo feeRateInfo = lendInfo.getFeeRateInfo();
            feeRateInfo.setInterestrate(new BigDecimal(feeRateInfo.getInterestrate()).divide(new BigDecimal(100)).toPlainString());
        }
        return bankContractCreatedReq;
    }
}
