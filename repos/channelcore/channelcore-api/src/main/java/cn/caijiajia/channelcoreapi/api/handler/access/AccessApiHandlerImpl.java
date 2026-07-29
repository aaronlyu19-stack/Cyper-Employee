package cn.caijiajia.channelcoreapi.api.handler.access;

import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.channelcoreapi.api.handler.IApiHandler;
import cn.caijiajia.channelcoreapi.api.handler.bean.access.AccessReq;
import cn.caijiajia.channelcoreapi.api.handler.bean.access.AccessResp;
import cn.caijiajia.channelcoreapi.aspect.tracking.Tracking;
import cn.caijiajia.channelcoreapi.aspect.tracking.TrackingParam;
import cn.caijiajia.channelcoreapi.constants.Indicator;
import cn.caijiajia.channelcoreapi.constants.Method;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.access.AccessScene;
import cn.caijiajia.channelcoreapi.constants.access.AccessStatus;
import cn.caijiajia.channelcoreapi.constants.tracking.TrackingNode;
import cn.caijiajia.channelcoreapi.convertor.AccessMapping;
import cn.caijiajia.channelcoreapi.domain.access.AccessBO;
import cn.caijiajia.channelcoreapi.processor.access.AccessContext;
import cn.caijiajia.channelcoreapi.repository.CreditApplyRepository;
import cn.caijiajia.channelcoreapi.repository.po.CreditApplyRecord;
import cn.caijiajia.channelcoreapi.service.access.AccessService;
import cn.caijiajia.channelcoreapi.service.common.BizFlowService;
import cn.caijiajia.channelcoreapi.service.common.ChannelConfigService;
import cn.caijiajia.channelcoreapi.util.ValidateUtil;
import com.google.common.collect.Maps;
import org.apache.commons.lang3.StringUtils;
import org.springframework.aop.framework.AopContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * <pre>
 * 撞库接口服务
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/12/26
 */
@Service
public class AccessApiHandlerImpl implements IApiHandler<AccessReq, AccessResp> {

    @Autowired
    private BizFlowService bizFlowService;
    @Autowired
    private ChannelConfigService channelConfigService;
    @Autowired
    private AccessService accessService;
    @Autowired
    private CreditApplyRepository creditApplyRepository;

    @Override
    public String method() {
        return Method.ACCESS.getMethod();
    }

    /**
     * 撞库，渠道不会传流水号。无需做并发控制
     */
    @Override
    public AccessResp handle(AccessReq accessReq) {
        AccessApiHandlerImpl proxy = (AccessApiHandlerImpl) AopContext.currentProxy();
        return proxy.doAccess(accessReq);
    }

    /**
     * 撞库
     *
     * @param accessReq 撞库请求
     * @return AccessResp
     */
    @Tracking(trackingNode = TrackingNode.API_APPLY_ACCESS, respFunction = "fillTrackingByAccessResp")
    public AccessResp doAccess(@TrackingParam(method = "fillTrackingByAccessReq") AccessReq accessReq) {
        AccessContext accessContext = AccessMapping.INSTANCE.convertAccessContext(accessReq);
        ValidateUtil.validate(accessContext);

        // idNoMd5和mobileMd5不能同时为空
        final AccessBO accessBO = accessContext.getAccessBO();
        ValidateUtil.checkArgument(!StringUtils.isAllBlank(accessBO.getIdNoMd5(), accessBO.getMobileMd5(), accessBO.getNameIdNoMd5()), "idNoMd5、mobileMd5、nameIdNoMd5不能同时为空");

        // 幂等检查
        final AccessBO accessIdempotent = accessService.checkAccessIdempotent(accessBO.getChannel(), accessBO.getChannelAccessSerial());
        if (accessIdempotent != null) {
            return AccessMapping.INSTANCE.convertAccessRes(accessIdempotent);
        }

        // 如果允许通过授信记录判断是否为借款准入，则重置场景；
        resetAccessSceneIfNecessary(accessReq.getJudgeLendSceneByCredit(), accessBO);

        // 执行撞库业务流
        String accessBizFlowKey = channelConfigService.getBizFlowKeyMapping().get(this.method());
        BizflowResp<AccessContext> contextBizflowResp = bizFlowService.runBizFlowV5(accessBizFlowKey, accessBO.getChannelAccessSerial(), accessContext, Maps.newHashMap());
        AccessResp accessResp;
        if (contextBizflowResp == null) {
            accessResp = new AccessResp().setAccessStatus(AccessStatus.REJECT);
            accessResp.setCode(ResponseEnum.SYS_ERROR.getCode());
            accessResp.setMsg(ResponseEnum.SYS_ERROR.getMsg());
        } else {
            accessResp = AccessMapping.INSTANCE.convertAccessRes(accessBO);
        }
        return accessResp;
    }

    /**
     * 如果允许通过授信记录判断是否为借款准入，则重置场景；判断依据为：存在授信通过的记录则为借款准入
     *
     * @param judgeLendSceneByCredit 通过授信记录判断是否为借款准入
     * @param accessBO               撞库请求
     */
    private void resetAccessSceneIfNecessary(Indicator judgeLendSceneByCredit, AccessBO accessBO) {
        if (!Indicator.isTrue(judgeLendSceneByCredit)) {
            return;
        }
        final String channel = accessBO.getChannel();
        final String uid = accessService.getUidFromUserMapping(accessBO);
        if (StringUtils.isBlank(uid)) {
            return;
        }
        CreditApplyRecord creditApplyRecord = creditApplyRepository.findAcceptByChannelAndUid(channel, uid);
        if (creditApplyRecord != null) {
            accessBO.setAccessScene(AccessScene.LEND_SUBMIT);
        }
    }

    @Override
    public Class<AccessReq> requestClass() {
        return AccessReq.class;
    }

}
