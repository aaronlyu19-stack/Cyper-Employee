package cn.caijiajia.paymentengine.feign.impl;

import cn.caijiajia.contract.common.req.ContractCreatedReq;
import cn.caijiajia.contract.common.req.ContractInfoQueryReqV2;
import cn.caijiajia.contract.common.req.create.CommonContractCreatedV2Req;
import cn.caijiajia.contract.common.resp.ContractCreatedRespV2;
import cn.caijiajia.contract.feignclient.ContractFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2023/12/07 13:54
 */
@Component
@Slf4j
public class ContractSignFeignClient {

    @Autowired
    private ContractFeignClient contractFeignClient;

    /**
     * 协议生成
     * @param contractCreatedReq
     * @return
     */
    public ContractCreatedRespV2 commonContract(ContractCreatedReq contractCreatedReq){
        return contractFeignClient.commonContract(contractCreatedReq);
    }

    /**
     * 通用协议生成v2
     * @param contractCreatedReq 协议参数
     * @return
     */
    public ContractCreatedRespV2 commonContractV2(CommonContractCreatedV2Req contractCreatedReq){
        return contractFeignClient.commonContractV2(contractCreatedReq);
    }

    /**
     * 查询协议生成结果
     * @param querySnapshotsInfo 查询参数
     * @return 协议
     */
    public ContractCreatedRespV2 querySnapshotsInfo(String uid,String reqSerial){
        ContractInfoQueryReqV2 contractCreatedReq = new ContractInfoQueryReqV2();
        contractCreatedReq.setUid(uid);
        contractCreatedReq.setReqSerial(reqSerial);
        return contractFeignClient.querySnapshotsInfo(contractCreatedReq);
    }
}


