package cn.caijiajia.channelcoreapi.integration.contract.impl;

import cn.caijiajia.channelcoreapi.constants.CallError;
import cn.caijiajia.channelcoreapi.convertor.ContractMapping;
import cn.caijiajia.channelcoreapi.domain.contract.*;
import cn.caijiajia.channelcoreapi.integration.BaseHbDelegator;
import cn.caijiajia.channelcoreapi.integration.contract.IContractDelegator;
import cn.caijiajia.contract.common.req.preview.ApiContractPreviewReq;
import cn.caijiajia.contract.common.req.show.ShowStaticCatalogReq;
import cn.caijiajia.contract.common.resp.ContractPreviewResp;
import cn.caijiajia.contract.common.resp.StaticContractCatalogV2Resp;
import cn.caijiajia.contract.feignclient.ContractFeignClient;
import cn.caijiajia.esign.common.bo.SnapshotResponse;
import cn.caijiajia.esign.feignclient.EsignFeignDelegator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * <pre>
 * 调用Contract & Esign应用相关接口委托类
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/12/25
 */
@Component
public class HbContractDelegator extends BaseHbDelegator implements IContractDelegator {

    /**
     * 协议来源
     */
    private static final String SOURCE_HB = "hb";
    /**
     * 协议查询来源
     */
    private static final String FROM_APP_API = "api";

    @Autowired
    private ContractFeignClient contractFeignClient;
    @Autowired
    private EsignFeignDelegator esignFeignDelegator;

    /**
     * 按场景获取静态协议模版列表-重资产
     * 协议预览场景
     *
     * @param contractListQueryBO 协议业务对象
     * @return 进件申请结果
     */
    @Override
    public StaticContractCatalogBO showStaticCatalogsV4(ContractListQueryBO contractListQueryBO) {
        return super.apply(() -> {
            ShowStaticCatalogReq showStaticCatalogReq = ContractMapping.INSTANCE.convertShowStaticCatalogReq(contractListQueryBO);
            StaticContractCatalogV2Resp staticContractCatalogV2Resp = contractFeignClient.showStaticCatalogsV4(showStaticCatalogReq);
            return ContractMapping.INSTANCE.convertStaticContractCatalogBO(staticContractCatalogV2Resp);
        });
    }

    /**
     * 单个协议模版预览
     *
     * @param preLoanContractPreviewBO 协议预览参数
     * @return 协议预览结果
     */
    @Override
    public ContractPreviewBO staticContractByIds(PreLoanContractPreviewBO preLoanContractPreviewBO) {
        return super.apply(() -> {
            ApiContractPreviewReq apiContractPreviewReq = ContractMapping.INSTANCE.convertApiContractPreviewReq(preLoanContractPreviewBO);
            ContractPreviewResp contractPreviewResp = contractFeignClient.staticContractByIds(apiContractPreviewReq);
            return ContractMapping.INSTANCE.convertContractPreviewBO(contractPreviewResp);
        });
    }

    /**
     * 按场景查询贷后签章协议列表
     *
     * @param uid        用户id
     * @param sceneCode  协议场景
     * @param apiChannel 渠道
     * @return 签章协议列表
     */
    @Override
    public List<SnapshotRespBO> querySnapShotsByScene(String uid,
                                                      String sceneCode,
                                                      String apiChannel) {
        return super.apply(() -> {
            List<SnapshotResponse> snapshotResponses = esignFeignDelegator.querySnapShotsByScene(SOURCE_HB, null, null, uid, sceneCode, FROM_APP_API, apiChannel);
            return ContractMapping.INSTANCE.convertSnapshotRespBOList(snapshotResponses);
        });
    }
    
    @Override
    public List<ContractRechargeBO> contractRecharge(List<ContractRechargeBO> rechargeList) {
        return null;
    }
    
    @Override
    public List<ContractRechargeBO> queryContractCreated(String bizSerial, String scentType,
            String scenePeriod) {
        return null;
    }

    @Override
    protected String callError() {
        return CallError.CALL_CONTRACT_ERROR.getMsg();
    }
}
