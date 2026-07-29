package cn.caijiajia.payment.service.configmanage.payconfig;

import cn.caijiajia.payment.domain.bo.manage.mgr.BizCodeConfigDetailBo;
import cn.caijiajia.payment.domain.bo.manage.mgr.BizTypeAndMerchantIdBo;
import cn.caijiajia.payment.domain.bo.manage.mgr.MerchantIdInfoBo;
import cn.caijiajia.payment.domain.bo.manage.mgr.PayChannelInfoBo;
import cn.caijiajia.payment.domain.bo.manage.mgr.PayChannelMerchantIdInfoBo;
import cn.caijiajia.payment.domain.bo.manage.req.SaveBizCodeConfigReq;
import cn.caijiajia.payment.domain.bo.manage.resp.BizCodeConfigListRep;
import cn.caijiajia.payment.domain.dto.manage.MerchantIdInfo;
import cn.caijiajia.payment.repository.dto.QueryBizCodeConfigReq;

import java.util.List;

/**
 * Created by zengxiaojie on 2019/6/20.
 */
public interface IPayConfigMgrService {

    /**
     * 根据渠道名称获取渠道信息
     *
     * @param payChannelName 可为空,如果为空,查询所有
     * @return
     */
    List<PayChannelInfoBo> getPayChannels(String payChannelName);

    /**
     * 根据渠道查询渠道详情
     * @param payChannel
     * @return
     */
    PayChannelInfoBo getPayChannelDetail(String payChannel);

    /**
     * 新增商户号
     *
     * @param merchantIdInfo
     */
    void addMerchantId(MerchantIdInfo merchantIdInfo);

    /**
     * 修改商户号
     *
     * @param merchantIdInfo
     */
    void updateMerchantId(MerchantIdInfo merchantIdInfo);

    /**
     * 根据渠道查询商户列表
     *
     * @param payChannelName
     * @return
     */
    List<PayChannelMerchantIdInfoBo> queryMerchantIdList(String payChannelName);


    /**
     * 查询商户号详情
     *
     * @param payChannelName
     * @param merchantId
     */
    MerchantIdInfoBo getMerchantIdDetail(String payChannelName, String merchantId);

    /**
     * 查询业务类型和商户号
     *
     * @param payChannelName
     * @return
     */
    BizTypeAndMerchantIdBo getBizTypeAndMerchantId(String payChannelName);

    /**
     * 保存bizCode配置
     *
     * @param req
     */
    void addBizCodeConfig(SaveBizCodeConfigReq req);

    /**
     * 修改bizCode配置
     *
     * @param req
     */
    void updateBizCodeConfig(SaveBizCodeConfigReq req);

    /**
     * 查询bizCode列表
     *
     * @param req
     * @return
     */
    BizCodeConfigListRep getBizCodeConfigList(QueryBizCodeConfigReq req);

    /**
     * 获取配置详情
     *
     * @param bizCode
     * @return
     */
    BizCodeConfigDetailBo getBizCodeConfigDetail(String bizCode);

}
