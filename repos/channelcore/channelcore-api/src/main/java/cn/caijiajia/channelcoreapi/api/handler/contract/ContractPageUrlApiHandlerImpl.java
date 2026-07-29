package cn.caijiajia.channelcoreapi.api.handler.contract;

import cn.caijiajia.channelcoreapi.api.handler.IApiHandler;
import cn.caijiajia.channelcoreapi.api.handler.bean.contract.ContractPageUrlReq;
import cn.caijiajia.channelcoreapi.api.handler.bean.contract.ContractPageUrlResp;
import cn.caijiajia.channelcoreapi.constants.Method;
import cn.caijiajia.channelcoreapi.convertor.ContractMapping;
import cn.caijiajia.channelcoreapi.domain.contract.ContractPageUrlBO;
import cn.caijiajia.channelcoreapi.service.contract.ContractQueryService;
import cn.caijiajia.channelcoreapi.util.RespUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 获取协议页面地址
 *
 * @author 黄士民
 * @date 2025/2/28 15:35
 */
@Service
public class ContractPageUrlApiHandlerImpl implements IApiHandler<ContractPageUrlReq, ContractPageUrlResp> {

    @Autowired
    private ContractQueryService contractQueryService;

    @Override
    public String method() {
        return Method.CONTRACT_PAGE_URL.getMethod();
    }

    @Override
    public ContractPageUrlResp handle(ContractPageUrlReq contractPageUrlReq) {
        ContractPageUrlBO contractPageUrlBO = ContractMapping.INSTANCE.convertContractPageUrlBO(contractPageUrlReq);
        String contractPageUrl = contractQueryService.getContractPageUrl(contractPageUrlBO);
        ContractPageUrlResp contractPageUrlResp = new ContractPageUrlResp()
                .setTitle(contractPageUrlReq.getContractPage().getDesc())
                .setContractPageUrl(contractPageUrl);
        return RespUtil.createSuccessResp(contractPageUrlResp);
    }

    @Override
    public Class<ContractPageUrlReq> requestClass() {
        return ContractPageUrlReq.class;
    }
}
