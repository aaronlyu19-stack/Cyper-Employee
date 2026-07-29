package cn.caijiajia.channelcoreapi.integration.contract.impl;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import cn.caijiajia.channelcoreapi.constants.CallError;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.convertor.ContractMapping;
import cn.caijiajia.channelcoreapi.domain.contract.ContractListQueryBO;
import cn.caijiajia.channelcoreapi.domain.contract.ContractPreviewBO;
import cn.caijiajia.channelcoreapi.domain.contract.ContractRechargeBO;
import cn.caijiajia.channelcoreapi.domain.contract.PreLoanContractPreviewBO;
import cn.caijiajia.channelcoreapi.domain.contract.SnapshotRespBO;
import cn.caijiajia.channelcoreapi.domain.contract.StaticContractCatalogBO;
import cn.caijiajia.channelcoreapi.integration.BaseZhxDelegator;
import cn.caijiajia.channelcoreapi.integration.contract.IContractDelegator;
import cn.caijiajia.esign.common.bo.ContractRechargeReq;
import cn.caijiajia.esign.common.bo.CreateSnapshotBySceneResp;
import cn.caijiajia.esign.common.req.ContractCreatedQueryReq;
import cn.caijiajia.esign.common.resp.ContractCreateResp;
import cn.caijiajia.esign.feignclient.ContractSnapshotFeignClient;
import cn.caijiajia.esign.feignclient.EsignFeignDelegator;
import cn.hutool.core.date.DateUtil;

/**
 * 调用协议系统接口
 * 
 * @author shaowei.duan
 * @date 2025-06-12
 */
@Component
public class ZhxContractDelegator extends BaseZhxDelegator implements IContractDelegator{
    @Autowired
    private EsignFeignDelegator esignFeignDelegator;
    @Autowired
    private ContractSnapshotFeignClient contractSnapshotFeignClient;
    
    @Override
    public StaticContractCatalogBO showStaticCatalogsV4(ContractListQueryBO contractListQueryBO) {
        return null;
    }

    @Override
    public ContractPreviewBO staticContractByIds(PreLoanContractPreviewBO preLoanContractPreviewBO) {
        return null;
    }

    @Override
    public List<SnapshotRespBO> querySnapShotsByScene(String uid, String sceneCode, String apiChannel) {
        return null;
    }

    @Override
    public List<ContractRechargeBO> contractRecharge(List<ContractRechargeBO> rechargeList) {
        CreateSnapshotBySceneResp resp = super.apply(() -> {
            try {
                List<ContractRechargeReq> req = ContractMapping.INSTANCE.convertContractRecharge(rechargeList);
                if (CollectionUtils.isNotEmpty(req)) {
                    req.forEach(contract->{
                        contract.setAuthTime(DateUtil.date());
                        contract.setSealTime(DateUtil.date());
                    });
                }
                return esignFeignDelegator.contractRecharge(req);
            } catch (Exception e) {
                log.error("协议回灌调用异常",e);
                throw e;
            }
        });
        // esign没有枚举值 ，志诚约定固定code=100
        if (resp == null || 100 != resp.getResCode()) { 
            return rechargeList.stream().map( contract -> {
                contract.setCode(ResponseEnum.CALL_EXTERNAL_ERROR);
                contract.setMsg(ResponseEnum.CALL_EXTERNAL_ERROR.getMsg() );
                return contract;
            }).collect(Collectors.toList());
        } 
        List<ContractRechargeBO> rechargeBo = ContractMapping.INSTANCE.convertContractRechargeResp(resp.getContractInfoList());
        return rechargeBo.stream().map( contract -> {
            contract.setCode(ResponseEnum.SUCCESS);
            contract.setMsg(ResponseEnum.SUCCESS.getMsg());
            return contract;
        }).collect(Collectors.toList());
    }
    
    @Override
    public List<ContractRechargeBO> queryContractCreated(String bizSerial, String scentType,
            String scenePeriod) {
        ContractCreateResp resp = super.apply(() -> {
            try {
                ContractCreatedQueryReq req = new ContractCreatedQueryReq();
                req.setReqSerial(null);
                req.setBizSerial(bizSerial);
                req.setSceneType(scentType);
                req.setScenePeriod(scenePeriod);
                return contractSnapshotFeignClient.queryContractCreated(req);
            } catch (Exception e) {
                log.error("协议回灌调用异常",e);
                throw e;
            }
        });
        if (resp == null || CollectionUtils.isEmpty(resp.getSnapshotRespList())){
            return null;
        }
        
        List<ContractRechargeBO> rechargeBo = ContractMapping.INSTANCE.convertContractSnapshotResp(resp.getSnapshotRespList());
        return rechargeBo.stream().map( contract -> {
            contract.setCode(ResponseEnum.SUCCESS);
            contract.setMsg(ResponseEnum.SUCCESS.getMsg());
            return contract;
        }).collect(Collectors.toList());
    }
    
    @Override
    protected String callError() {
        return CallError.CALL_CONTRACT_ERROR.getMsg();
    }

}
