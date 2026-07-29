package cn.caijiajia.fundcore.service.fundcore.contract.multi;

import cn.caijiajia.fundcore.bo.contract.ContractUrlResp;
import cn.caijiajia.fundcore.bo.contract.ListContractUrlReq;
import cn.caijiajia.fundcore.bo.contract.ListContractUrlResp;
import cn.caijiajia.fundcore.enums.StatusEnum;

import java.util.ArrayList;
import java.util.List;

public interface MultiContractUrlService {

    /**
     * 获取资方模板
     *
     * @param contractReq
     * @return
     */
    ListContractUrlResp buildMultiProtocolTemp(ListContractUrlReq contractReq);

    /**
     * 获取资方合同
     *
     * @param contractReq
     * @return
     */
    ListContractUrlResp buildMultiContractUrl(ListContractUrlReq contractReq);


    /**
     * 组装响应，单个协议查询结果转换成多个协议对应的响应类
     *
     * @param contractUrlResp 单个协议查询结果
     * @return 多个协议对应的响应类
     */
    default ListContractUrlResp assembleListContractUrlResp(ContractUrlResp contractUrlResp) {
        if (contractUrlResp == null || !StatusEnum.SUCCESS.equals(contractUrlResp.getStatus())) {
            return null;
        }
        ListContractUrlResp.Contract contract = new ListContractUrlResp.Contract();
        contract.setContractName(contractUrlResp.getContractName());
        contract.setUrl(contractUrlResp.getContractUrl());
        List<ListContractUrlResp.Contract> contractList = new ArrayList<>();
        contractList.add(contract);
        ListContractUrlResp resp = new ListContractUrlResp();
        resp.setContractList(contractList);
        resp.setStatus(contractUrlResp.getStatus());
        resp.setRetCode(contractUrlResp.getRetCode());
        resp.setRetMsg(contractUrlResp.getRetMsg());
        return resp;
    }
}
