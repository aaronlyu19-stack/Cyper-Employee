package cn.caijiajia.channelcoreapi.integration.contract;

import cn.caijiajia.channelcoreapi.domain.contract.*;
import cn.caijiajia.channelcoreapi.integration.IDelegator;

import java.util.List;

/**
 * @author 黄士民
 * @date 2025/3/3 16:54
 */
public interface IContractDelegator extends IDelegator {

    /**
     * 按场景获取静态协议模版列表-重资产
     * 协议预览场景
     *
     * @param contractListQueryBO 协议业务对象
     * @return 进件申请结果
     */
    StaticContractCatalogBO showStaticCatalogsV4(ContractListQueryBO contractListQueryBO);

    /**
     * 单个协议模版预览
     *
     * @param preLoanContractPreviewBO 协议预览参数
     * @return 协议预览结果
     */
    ContractPreviewBO staticContractByIds(PreLoanContractPreviewBO preLoanContractPreviewBO);

    /**
     * 按场景查询贷后签章协议列表
     *
     * @param uid        用户id
     * @param sceneCode  协议场景
     * @param apiChannel 渠道
     * @return 签章协议列表
     */
    List<SnapshotRespBO> querySnapShotsByScene(String uid,
                                               String sceneCode,
                                               String apiChannel);
    
    
    
    /**
     * 协议回传
     * 
     * @param rechargeList 列表
     * @return 回传协议信息
     */
    List<ContractRechargeBO> contractRecharge(List<ContractRechargeBO> rechargeList);
    
    /**
     * 签署后协议查询
     * 
     * @param bizSerial
     * @param scentType
     * @param scenePeriod
     * @return
     */
    List<ContractRechargeBO> queryContractCreated(String bizSerial , String scentType, String scenePeriod);
}
