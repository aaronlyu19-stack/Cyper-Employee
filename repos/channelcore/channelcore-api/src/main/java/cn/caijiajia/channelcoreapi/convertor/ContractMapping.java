package cn.caijiajia.channelcoreapi.convertor;

import java.util.List;
import java.util.Optional;

import cn.caijiajia.channelcore.constants.contract.ContractEquityModel;
import cn.caijiajia.channelcore.constants.contract.ContractJointModel;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingInheritanceStrategy;
import org.mapstruct.Mappings;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;

import cn.caijiajia.channelcoreapi.api.handler.bean.contract.ContractListQueryReq;
import cn.caijiajia.channelcoreapi.api.handler.bean.contract.ContractPageUrlReq;
import cn.caijiajia.channelcoreapi.domain.contract.ContractListQueryBO;
import cn.caijiajia.channelcoreapi.domain.contract.ContractPageUrlBO;
import cn.caijiajia.channelcoreapi.domain.contract.ContractPreviewBO;
import cn.caijiajia.channelcoreapi.domain.contract.ContractRechargeBO;
import cn.caijiajia.channelcoreapi.domain.contract.PreLoanContractPreviewBO;
import cn.caijiajia.channelcoreapi.domain.contract.SnapshotRespBO;
import cn.caijiajia.channelcoreapi.domain.contract.StaticContractCatalogBO;
import cn.caijiajia.contract.common.req.preview.ApiContractPreviewReq;
import cn.caijiajia.contract.common.req.show.ShowStaticCatalogReq;
import cn.caijiajia.contract.common.resp.ContractPreviewResp;
import cn.caijiajia.contract.common.resp.StaticContractCatalogV2Resp;
import cn.caijiajia.esign.common.bo.ContractRechargeReq;
import cn.caijiajia.esign.common.bo.CreateSnapshotBySceneResp.ContractInfo;
import cn.caijiajia.esign.common.resp.ContractCreateResp.SnapshotResp;
import cn.caijiajia.esign.common.bo.SnapshotResponse;

/**
 * 协议参数对象转换
 *
 * @author 黄士民
 * @date 2025/2/28 16:56
 */
@Mapper(builder = @Builder(disableBuilder = true),
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        imports = {Optional.class, ContractJointModel.class, ContractEquityModel.class},
        uses = CommonMapping.class)
public interface ContractMapping {

    ContractMapping INSTANCE = Mappers.getMapper(ContractMapping.class);

    /**
     * 转换协议页面URL请求
     *
     * @param getContractPageUrlReq 协议页面URL请求
     * @return ContractPageUrlBO
     */
    ContractPageUrlBO convertContractPageUrlBO(ContractPageUrlReq getContractPageUrlReq);

    /**
     * 转换协议列表查询请求
     *
     * @param contractListQueryReq 协议列表查询请求
     * @return ContractListQueryBO
     */
    ContractListQueryBO convertContractListBO(ContractListQueryReq contractListQueryReq);

    /**
     * 转换协议列表查询请求
     *
     * @param contractListQueryBO 协议列表查询请求
     * @return ShowStaticCatalogReq
     */
    @Mappings({
            @Mapping(target = "sceneType", expression = "java(contractListQueryBO.getContractScene().getSceneCodes().get(0))"),
            @Mapping(target = "fromApp", constant = "api"),
            @Mapping(target = "equityModel", expression = "java(Optional.ofNullable(contractListQueryBO.getEquityModel()).orElse(ContractEquityModel.NO_EQUITY).getCode())"),
            @Mapping(target = "jointModel", expression = "java(Optional.ofNullable(contractListQueryBO.getJointModel()).orElse(ContractJointModel.NOT_JOINT).getCode())"),
    })
    ShowStaticCatalogReq convertShowStaticCatalogReq(ContractListQueryBO contractListQueryBO);

    /**
     * 转换静态协议列表
     *
     * @param staticContractCatalogV2Resp 静态协议列表
     * @return StaticContractCatalogBO
     */
    @Mappings({
            @Mapping(target = "templateList", source = "templates"),
    })
    StaticContractCatalogBO convertStaticContractCatalogBO(StaticContractCatalogV2Resp staticContractCatalogV2Resp);

    /**
     * 转换贷后签章协议响应
     *
     * @param snapshotResponseList 贷后签章协议响应
     * @return SnapshotRespBO
     */
    List<SnapshotRespBO> convertSnapshotRespBOList(List<SnapshotResponse> snapshotResponseList);

    /**
     * 转换协议预览请求
     *
     * @param preLoanContractPreviewBO 协议预览业务对象
     * @return 协议预览请求
     */
    ApiContractPreviewReq convertApiContractPreviewReq(PreLoanContractPreviewBO preLoanContractPreviewBO);

    /**
     * 转换协议预览响应
     *
     * @param contractPreviewResp 协议预览响应
     * @return 协议预览业务对象
     */
    ContractPreviewBO convertContractPreviewBO(ContractPreviewResp contractPreviewResp);
    
    /**
     * 协议回灌BO转请求对象
     * 
     * @param contractRechargeBOList 协议回灌
     * @return 请求对象
     */
    List<ContractRechargeReq> convertContractRecharge(List<ContractRechargeBO> contractRechargeBOList);
    
    /**
     * 协议回灌响应转BO
     * 
     * @param contractRechargeRespList 响应对象
     * @return 协议BO
     */
    List<ContractRechargeBO> convertContractRechargeResp(List<ContractInfo> contractRechargeRespList);
    
    /**
     * 签章后协议对象转BO
     * 
     * @param snapshotRespList 响应对象
     * @return 协议BO
     */
    List<ContractRechargeBO> convertContractSnapshotResp(List<SnapshotResp> snapshotRespList);
}
