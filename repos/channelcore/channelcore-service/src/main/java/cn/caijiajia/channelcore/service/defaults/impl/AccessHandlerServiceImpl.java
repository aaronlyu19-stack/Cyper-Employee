package cn.caijiajia.channelcore.service.defaults.impl;

import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.channelcore.constants.Constants;
import cn.caijiajia.channelcore.entity.webvo.CommonExtendInfo;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.access.AccessExtendRequest;
import cn.caijiajia.channelcore.enums.AccessStepEnum;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.Indicator;
import cn.caijiajia.channelcore.enums.SceneCodeEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.bo.access.AccessInBo;
import cn.caijiajia.channelcore.service.bo.bizflow.BizContext;
import cn.caijiajia.channelcore.service.common.bizflow.BizFlowExeService;
import cn.caijiajia.channelcore.service.common.feature.FeatureService;
import cn.caijiajia.channelcore.service.consts.AccessInputItem;
import cn.caijiajia.channelcore.service.consts.BizFact;
import cn.caijiajia.channelcore.service.consts.BizFlowKey;
import cn.caijiajia.channelcore.service.consts.CommonConsts;
import cn.caijiajia.channelcore.service.defaults.IAccessHandlerService;
import cn.caijiajia.channelcore.service.util.FactsUtils;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import cn.caijiajia.channelcore.service.util.UuidUtil;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * <pre>
 * 通用撞库服务
 * bizflow新流程
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/11/5
 */
@Service
@Slf4j
public class AccessHandlerServiceImpl implements IAccessHandlerService {

    @Resource
    private FeatureService featureService;
    @Autowired
    private BizFlowExeService bizFlowExeService;

    @Override
    public DefaultResponseBody handle(AccessExtendRequest accessExtendRequest) {
        PreconditionUtil.checkArgument(accessExtendRequest != null, () -> new ServiceException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode()));
        String channel = accessExtendRequest.getChannel();
        // 埋点 traceUser
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUEST_TRACE_USER, ObjectUtils.defaultIfNull(accessExtendRequest.getMd5(), ""));
        // 构建扩展参数
        String bizSerial = UuidUtil.randomUUID();
        JSONObject extInfo = buildJsonObject(accessExtendRequest, channel, bizSerial);
        // 构建撞库对象
        AccessInBo accessInBo = AccessInBo.builder().channel(channel).accessStep(AccessStepEnum.ACCESS)
                .idNo(accessExtendRequest.getIdNo()).idNoMd5(accessExtendRequest.getIdNoMd5()).md5(accessExtendRequest.getMd5())
                .md5Type(accessExtendRequest.getMd5Type()).mobile(accessExtendRequest.getMobile()).mobileMd5(accessExtendRequest.getMobileMd5())
                .name(accessExtendRequest.getName()).userId(accessExtendRequest.getUserId()).productId(accessExtendRequest.getProductId())
                .extInfo(extInfo).accessWay(accessExtendRequest.getAccessWay())
                .build();
        log.info("撞库bizflow bizSerial = {}", bizSerial);
        // 执行撞库业务流
        BizflowResp<BizContext> bizFlowResp = bizFlowExeService.runBizFlow(BizFlowKey.ACCESS_MAIN_PROCESS.getBizKey(), bizSerial, BizContext.builder().accessInBo(accessInBo).build(), Maps.newHashMap());
        if (bizFlowResp == null) {
            return DefaultResponseBody.failure(ChannelBusinessErrorEnum.SERVICE_ERROR);
        }
        Map<String, Object> facts = bizFlowResp.getFacts();
        String hasAccess = FactsUtils.getFactsString(facts, BizFact.ACCESS_RESULT.getCode(), Indicator.N.name());
        String refusedCode = FactsUtils.getFactsString(facts, BizFact.ACCESS_REFUSE_CODE.getCode());
        CommonExtendInfo commonExtendInfo = this.convertCommonExtendInfo();
        // 返回撞库结果
        if (Indicator.Y.name().equals(hasAccess)) {
            final DefaultResponseBody success = DefaultResponseBody.success();
            success.setExtendInfo(commonExtendInfo);
            return success;
        }
        String refusedMsg = Optional.ofNullable(HttpReqContextLocal.getArgs().get(CommonConsts.ACCESS_REFUSED_MSG)).map(Objects::toString).orElse(null);
        String errorCode;
        if (StringUtils.isBlank(refusedCode)) {
            errorCode = ChannelBusinessErrorEnum.ACCESS_FAILED.getCode();
        } else {
            errorCode = ChannelBusinessErrorEnum.ACCESS_ERROR.getCode();
        }
        final DefaultResponseBody failure = DefaultResponseBody.failure(errorCode, StringUtils.defaultIfBlank(refusedMsg, "撞库失败"));
        failure.setExtendInfo(commonExtendInfo);
        return failure;
    }

    /**
     * 转换扩展参数
     *
     * @return CommonExtendInfo
     */
    private CommonExtendInfo convertCommonExtendInfo() {
        CommonExtendInfo commonExtendInfo = new CommonExtendInfo();
        // 快手用户等级
        final String ksZkUserLevel = Optional.ofNullable(HttpReqContextLocal.getArgs())
                .map(args -> args.get(CommonConsts.ACCESS_OUTPUT_DATA))
                .map(Object::toString)
                .map(JSONObject::parseObject)
                .map(out -> out.getString(CommonConsts.KS_ZK_USER_LEVEL))
                .orElse(null);
        commonExtendInfo.setKsZkUserLevel(ksZkUserLevel);
        // 是否支持简易实名（二要素授信）
        final String ksZkSupportSimpleIdentity = Optional.ofNullable(HttpReqContextLocal.getArgs())
                .map(args -> args.get(CommonConsts.ACCESS_OUTPUT_DATA))
                .map(Object::toString)
                .map(JSONObject::parseObject)
                .map(out -> out.getString(CommonConsts.KS_TWO_FACTOR_CREDIT_TAG))
                .orElse(null);
        commonExtendInfo.setKsZkSupportSimpleIdentity(Constants.SUPPORT.equals(ksZkSupportSimpleIdentity));
        return commonExtendInfo;
    }

    /**
     * 1. 渠道方特殊字段
     * 2. 熔断参数标签
     *
     * @param accessExtendRequest
     * @param channel
     * @param bizSerial
     * @return
     */
    private JSONObject buildJsonObject(AccessExtendRequest accessExtendRequest, String channel, String bizSerial) {
        JSONObject extInfo = Optional.ofNullable(accessExtendRequest.getExtJsonObject()).orElse(new JSONObject());
        extInfo.put(CommonConsts.BIZ_SERIAL, bizSerial);
        extInfo.put(AccessInputItem.API_APPEND_AUDIT_BRYC_PID, accessExtendRequest.getExtJsonObject().get(AccessInputItem.API_APPEND_AUDIT_BRYC_PID));
        extInfo.put(AccessInputItem.API_APPEN_AUDIT_WYD_STOCK, accessExtendRequest.getExtJsonObject().get(AccessInputItem.API_APPEN_AUDIT_WYD_STOCK));
        extInfo.putAll((JSONObject) featureService.getFeature(null, channel, SceneCodeEnum.FUSE_STEP.name(), null));
        extInfo.put(AccessInputItem.OUTER_IDNO_MD5, accessExtendRequest.getIdNoMd5());
        extInfo.put(AccessInputItem.OUTER_MOBILE_MD5, accessExtendRequest.getMobileMd5());
        return extInfo;
    }
}
