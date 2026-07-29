package cn.caijiajia.channelcore.service.common.contract;

import java.util.List;
import java.util.Map;

import cn.caijiajia.channelcore.entity.webvo.defaults.contract.ContractListReq;
import cn.caijiajia.channelcore.service.Contract;
import cn.caijiajia.channelcore.service.bo.contract.ApiWebUserInfoResp;
import cn.caijiajia.channelcore.service.bo.contract.ContractVo;
import cn.caijiajia.channelcore.service.bo.contract.StaticContractContentBO;
import cn.caijiajia.contract.common.resp.ContractTemplateResp;

/**
 * @author xun.wang
 * @description IContractService
 * @date 2021/4/12
 */
public interface IContractService extends Contract {
    /**
     * 获取协议列表
     *
     * @param channel
     * @param contractListReq
     * @return
     */
    List<ContractVo> getContractList(String channel, ContractListReq contractListReq);

    /**
     * 获取协议列表 v2
     *
     * @param channel
     * @param contractListReq
     * @return
     */
    List<ContractVo> getContractListV2(String channel, ContractListReq contractListReq);

    /**
     * 协议详情
     *
     * @param channel
     * @param id
     * @return
     */
    ContractTemplateResp getStaticContractContent(String channel, String id);

    /**
     * 协议详情 v2
     *
     * @param channel
     * @param contractListReq
     * @return
     */
    ContractTemplateResp getStaticContractContentV2(String channel, ContractListReq contractListReq);
    
    /**
     * <strong> 协议详情 v4版本 </strong>
     * @param channel
     * @param jwt
     * @return
     */
    StaticContractContentBO getStaticContractContentV4(String channel, String jwt);

    /**
     * 获取api渠道用户信息
     *
     * @param channel
     * @param cuid
     * @param orderNo
     * @return
     */
    ApiWebUserInfoResp getContractUserInfo(String channel, String cuid, String orderNo);

    /**
     * 转换模板
     *
     * @param content
     * @param params
     * @return
     */
    String convertTemplate(String content, Map<String, String> params);

    /**
     * 获取协议列表
     * 贷后签章协议转换
     *
     * @param channel
     * @param orderNo
     * @return
     */
    List<ContractVo> convertSignList(String channel, String orderNo);


    Map<String, String> convertContractUserInfo(ApiWebUserInfoResp userInfoResp);

    /**
     * 同步渠道放款资方
     */
    void syncChannelAssetBank();
}
