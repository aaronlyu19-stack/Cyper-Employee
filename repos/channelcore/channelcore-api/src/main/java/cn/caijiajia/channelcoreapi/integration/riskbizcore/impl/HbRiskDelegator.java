package cn.caijiajia.channelcoreapi.integration.riskbizcore.impl;

import cn.caijiajia.channelcoreapi.constants.CallError;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.access.AccessScene;
import cn.caijiajia.channelcoreapi.constants.access.AccessStatus;
import cn.caijiajia.channelcoreapi.convertor.RiskbizcoreMapping;
import cn.caijiajia.channelcoreapi.domain.access.AccessBO;
import cn.caijiajia.channelcoreapi.domain.riskaccount.AccountAdjustBO;
import cn.caijiajia.channelcoreapi.domain.riskbizcore.RiskAccessBO;
import cn.caijiajia.channelcoreapi.domain.riskbizcore.RiskAccountAdjustBO;
import cn.caijiajia.channelcoreapi.domain.riskbizcore.RiskRealNameBO;
import cn.caijiajia.channelcoreapi.domain.riskbizcore.RiskRealNameResultBO;
import cn.caijiajia.channelcoreapi.exception.ApiBizException;
import cn.caijiajia.channelcoreapi.integration.BaseHbDelegator;
import cn.caijiajia.channelcoreapi.integration.riskbizcore.IRiskDelegator;
import cn.caijiajia.channelcoreapi.integration.riskbizcore.feignclient.*;
import cn.caijiajia.channelcoreapi.util.RandomUtil;
import cn.caijiajia.riskbizcore.common.bo.AuditActionBo;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 风险相关接口委托
 *
 * @author wangtaotao
 */
@Slf4j
@Component
public class HbRiskDelegator extends BaseHbDelegator implements IRiskDelegator {

    /**
     * API风险准入场景
     */
    private static final String API_ADMIT_APPLY_AUDIT = "API_ADMIT_APPLY_AUDIT";
    /**
     * API风险期数场景
     */
    private static final String API_RISK_PERIOD = "API_RISK_PERIOD";
    /**
     * 可用期数
     */
    private static final String AVAILABLE_PERIOD = "availablePeriod";
    /**
     * 撞库准入
     */
    private static final String ACCESS_ACCEPTED = "1";

    @Autowired
    private RiskBizCoreFeignClient riskbizcoreFeignClient;

    @Override
    public RiskAccessBO auditApiAccess(AccessBO accessBO) {
        return super.apply(() -> {
            AuditApiReq auditApiReq = new AuditApiReq();
            auditApiReq.setUid(accessBO.getUid());
            auditApiReq.setBizSerial(accessBO.getBizSerialNo());
            auditApiReq.setScene(Optional.ofNullable(accessBO.getAccessScene()).map(AccessScene::getInputStep).orElse(null));
            auditApiReq.setChannel(accessBO.getChannel());
            auditApiReq.setMobile(accessBO.getMobile());
            auditApiReq.setIdentificationNo(accessBO.getIdNo());
            auditApiReq.setFacts(JSON.parseObject(JSONObject.toJSONString(accessBO.getAccessExtendFacts())));
            auditApiReq.setBizType(API_ADMIT_APPLY_AUDIT);
            auditApiReq.setAuditTime(System.currentTimeMillis());
            AuditApiResp auditApiResp = riskbizcoreFeignClient.auditApiAccess(auditApiReq);
            final RiskAccessBO riskAccessBO = new RiskAccessBO();
            if (auditApiResp == null || auditApiResp.getOuts() == null) {
                throw new ApiBizException(ResponseEnum.CALL_EXTERNAL_ERROR, "风险准入接口异常");
            }
            riskAccessBO.setMessage(auditApiResp.getDesc());
            final AuditApiOut outs = auditApiResp.getOuts();
            if (ACCESS_ACCEPTED.equals(outs.getIfEntFlg())) {
                riskAccessBO.setAccessStatus(AccessStatus.ACCEPTED);
            } else {
                riskAccessBO.setAccessStatus(AccessStatus.REJECT);
            }
            riskAccessBO.setCode(outs.getAddCode());
            riskAccessBO.setOuts(outs);
            return riskAccessBO;
        });
    }

    @Override
    public List<Integer> riskAvailablePeriod(String uid, String channel) {
        return super.apply(() -> {
            AuditActionBo actionBo = new AuditActionBo();
            actionBo.setUid(uid);
            actionBo.setBizSerialNo(RandomUtil.uuid());
            actionBo.setChannel(channel);
            actionBo.setScene(API_RISK_PERIOD);
            actionBo.setExtInfo(Maps.newHashMap());
            try {
                RiskAuditResp riskAuditResult = riskbizcoreFeignClient.auditAction(actionBo);
                if (riskAuditResult != null && MapUtils.isNotEmpty(riskAuditResult.getOuts())) {
                    final Map<String, Object> outs = riskAuditResult.getOuts();
                    if (outs.containsKey(AVAILABLE_PERIOD)) {
                        final Object availablePeriod = outs.get(AVAILABLE_PERIOD);
                        if (availablePeriod != null) {
                            return Arrays.stream(availablePeriod.toString().split(",")).map(Integer::valueOf).collect(Collectors.toList());
                        }
                    }
                }
            } catch (Exception e) {
                log.error("query API_RISK_PERIOD error", e);
            }
            return Lists.newArrayList();
        });
    }

    @Override
    public RiskAccountAdjustBO accountAdjust(AccountAdjustBO accountAdjustBO) {
        return null;
    }

    @Override
    public RiskRealNameResultBO realName(RiskRealNameBO realNameBO) {
        return super.apply(() -> {
            AuditRealNameAuthentiReq auditRealNameAuthentiReq = RiskbizcoreMapping.INSTANCE.convertRiskRealNameBO(realNameBO);
            AuditRealNameAuthentiResp auditRealNameAuthentiResp = riskbizcoreFeignClient.realName(auditRealNameAuthentiReq);
            return RiskbizcoreMapping.INSTANCE.convertToRiskRealNameResultBO(auditRealNameAuthentiResp);
        });
    }

    @Override
    protected String callError() {
        return CallError.CALL_RISK_ERROR.getMsg();
    }
}