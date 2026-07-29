package cn.caijiajia.fundcore.service.fundcore.esign.push;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.contract.common.req.BankContractCreatedReq;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;

public interface IContractEsignGenerateService {
     BankContractCreatedReq encapsulateMsg(LendTransBo lendTransBo, ProcessContext processContext);
}
