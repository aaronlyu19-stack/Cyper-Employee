package cn.caijiajia.fundcore.service.fundcore.contract.thridurl;

import cn.caijiajia.bankgateway.common.req.ContractReq;

public interface IContractUrlService {
    /**
     * 获取资方合同url
     * @param contractReq
     * @return
     */
    public String buildContractUrl(ContractReq contractReq);
}
