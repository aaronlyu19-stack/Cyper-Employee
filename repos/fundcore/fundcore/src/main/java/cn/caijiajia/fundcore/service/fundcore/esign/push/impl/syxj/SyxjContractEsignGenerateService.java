package cn.caijiajia.fundcore.service.fundcore.esign.push.impl.syxj;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.contract.common.req.BankContractCreatedReq;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.service.fundcore.esign.push.ContractEsignGenerateService;
import cn.caijiajia.fundcore.service.fundcore.esign.push.IContractEsignGenerateService;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
/**
 * 盛银消金协议参数，个性化设置
 */
@Slf4j
@Service
@SupportBank(BankEnum.SYXJ)
public class SyxjContractEsignGenerateService implements IContractEsignGenerateService {

    @Autowired
    private ContractEsignGenerateService contractEsignGenerateService;

    @Override
    public BankContractCreatedReq encapsulateMsg(LendTransBo lendTransBo, ProcessContext processContext) {
        BankContractCreatedReq bankContractCreatedReq = contractEsignGenerateService.encapsulateMsg(lendTransBo, processContext);
        if(bankContractCreatedReq != null && BizSupportEnum.CREDIT == lendTransBo.getBizSupport()){
            BankContractCreatedReq.LendInfo lendInfo = bankContractCreatedReq.getLendInfo();
            lendInfo.setContractNoNew(getContractNo(lendTransBo.getDataJson()));
        }
        if (bankContractCreatedReq != null && BizSupportEnum.LEND == lendTransBo.getBizSupport()) {
            BankContractCreatedReq.LendInfo lendInfo = bankContractCreatedReq.getLendInfo();
            String loanNo = lendInfo.getLoanNo().replaceFirst("HT", "SYXJ_ZSPH".equals(lendTransBo.getLendForm().getAssetId()) ? "BZ" : "WB");
            lendInfo.setLoanNo(loanNo);//盛银消金协议重置借据号
        }
        return bankContractCreatedReq;
    }

    private String getContractNo(JSONObject dataJson) {
        if (dataJson != null && dataJson.containsKey("applCode")) {
            return dataJson.getString("applCode");
        }
        return "";
    }
}