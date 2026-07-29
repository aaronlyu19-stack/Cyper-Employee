package cn.caijiajia.channelcoreapi.integration.riskbizcore.impl;

import cn.caijiajia.channelcoreapi.config.ChannelApiConfigs;
import cn.caijiajia.channelcoreapi.config.ShuheVpcEgressConfig;
import cn.caijiajia.channelcoreapi.constants.CallError;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.access.AccessScene;
import cn.caijiajia.channelcoreapi.constants.access.AccessStatus;
import cn.caijiajia.channelcoreapi.constants.riskbizcore.RiskAuditStatus;
import cn.caijiajia.channelcoreapi.domain.access.AccessBO;
import cn.caijiajia.channelcoreapi.domain.credit.CreditLimitBO;
import cn.caijiajia.channelcoreapi.domain.riskaccount.AccountAdjustBO;
import cn.caijiajia.channelcoreapi.domain.riskbizcore.RiskAccessBO;
import cn.caijiajia.channelcoreapi.domain.riskbizcore.RiskAccountAdjustBO;
import cn.caijiajia.channelcoreapi.exception.ApiBizException;
import cn.caijiajia.channelcoreapi.integration.BaseZhxDelegator;
import cn.caijiajia.channelcoreapi.integration.egressgateway.EgressGwFeignClient;
import cn.caijiajia.channelcoreapi.integration.riskbizcore.IRiskDelegator;
import cn.caijiajia.channelcoreapi.integration.riskbizcore.feignclient.AuditApiOut;
import cn.caijiajia.channelcoreapi.util.DateUtil;
import cn.caijiajia.guaranteeriskbiz.common.constant.AccessSceneEnum;
import cn.caijiajia.guaranteeriskbiz.common.constant.AuditResultEnum;
import cn.caijiajia.guaranteeriskbiz.common.constant.GuaranteeStatusEnum;
import cn.caijiajia.guaranteeriskbiz.common.req.ZhxAccessReq;
import cn.caijiajia.guaranteeriskbiz.common.req.ZhxAdjustmentReq;
import cn.caijiajia.guaranteeriskbiz.common.resp.ZhxAccessResp;
import cn.caijiajia.guaranteeriskbiz.common.resp.ZhxAdjustmentResp;
import com.alibaba.fastjson.JSON;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
@RequiredArgsConstructor
public class ZhxRiskDelegator extends BaseZhxDelegator implements IRiskDelegator {

    @Autowired
    private ChannelApiConfigs channelApiConfigs;
    @Autowired
    private EgressGwFeignClient egressGwFeignClient;

    private static final String DEFAULT_UID = "00000000-0000-0000-0000-000000000000";

    @Override
    public RiskAccountAdjustBO accountAdjust(AccountAdjustBO accountAdjustBO) {
        return super.apply(() -> {
            if (accountAdjustBO == null) {
                throw new IllegalArgumentException("accountAdjustBO cannot be null");
            }
            // 必需字段校验
            if (StringUtils.isBlank(accountAdjustBO.getUid())) {
                throw new IllegalArgumentException("uid 不能为空");
            }
            if (StringUtils.isBlank(accountAdjustBO.getBizSerial())) {
                throw new IllegalArgumentException("bizSerial 不能为空");
            }
            // 风险申请请求映射
            ZhxAdjustmentReq zhxAdjustmentReq = new ZhxAdjustmentReq();
            zhxAdjustmentReq.setApplyScene(accountAdjustBO.getApplyScene());
            zhxAdjustmentReq.setExpectLimit(accountAdjustBO.getCreditLimit());
            zhxAdjustmentReq.setBizSerialNo(accountAdjustBO.getBizSerial());
            zhxAdjustmentReq.setUid(accountAdjustBO.getUid());
            zhxAdjustmentReq.setPartnerChannel(accountAdjustBO.getChannel());
            zhxAdjustmentReq.setFacts(accountAdjustBO.getAccountAdjustExtendFacts());
            final CreditLimitBO creditLimitBO = accountAdjustBO.getCreditLimitBO();
            if (creditLimitBO != null) {
                zhxAdjustmentReq.setBusinessType(creditLimitBO.getBusinessType());
                // 增加当前额度
                zhxAdjustmentReq.setCurrentLimit(Optional.ofNullable(creditLimitBO.getCreditLimit()).map(Object::toString).orElse(null));
            }

            // 风险审核
            final ShuheVpcEgressConfig shuheVpcEgressConfig = getShuheVpcEgressConfig();
            String resp = egressGwFeignClient.post(
                    shuheVpcEgressConfig.getEgressAlias(),
                    String.format("%s%s", shuheVpcEgressConfig.getRiskBiz().getPath(), shuheVpcEgressConfig.getRiskBiz().getAdjustAudit()),
                    new HashMap<>(),
                    zhxAdjustmentReq
            );
            if (StringUtils.isBlank(resp)) {
                throw new ApiBizException(ResponseEnum.CALL_EXTERNAL_ERROR, "调用风控接口异常");
            }
            final ZhxAdjustmentResp zhxAdjustmentResp = JSON.parseObject(resp, ZhxAdjustmentResp.class);

            // 风险审核结果映射
            final RiskAccountAdjustBO riskAccountAdjustBO = new RiskAccountAdjustBO();
            riskAccountAdjustBO.setResponseCode(zhxAdjustmentResp.getResponseCode());
            riskAccountAdjustBO.setResponseMsg(zhxAdjustmentResp.getResponseMsg());
            // 调整状态映射
            if (GuaranteeStatusEnum.SUCCESS.equals(zhxAdjustmentResp.getStatus())
                    && AuditResultEnum.PASS.equals(zhxAdjustmentResp.getResult())) {
                riskAccountAdjustBO.setStatus(RiskAuditStatus.SUCCESS);
            } else if (GuaranteeStatusEnum.FAILED.equals(zhxAdjustmentResp.getStatus())) {
                riskAccountAdjustBO.setStatus(RiskAuditStatus.FAILED);
            } else {
                riskAccountAdjustBO.setStatus(RiskAuditStatus.AUDIT);
            }
            riskAccountAdjustBO.setOuts(zhxAdjustmentResp.getOuts());
            return riskAccountAdjustBO;
        });
    }

    @Override
    public RiskAccessBO auditApiAccess(AccessBO accessBO) {
        return super.apply(() -> {
            ZhxAccessReq zhxAccessReq = new ZhxAccessReq();
            zhxAccessReq.setMobile(accessBO.getMobile());
            zhxAccessReq.setIdentificationNo(accessBO.getIdNo());
            zhxAccessReq.setName(accessBO.getName());
            zhxAccessReq.setScene(transAccessScene(accessBO.getAccessScene()));
            zhxAccessReq.setBusienssTime(DateUtil.toDate(accessBO.getChannelAccessTime()));
            zhxAccessReq.setBizSerialNo(accessBO.getBizSerialNo());
            zhxAccessReq.setUid(accessBO.getUid());
            zhxAccessReq.setPartnerChannel(accessBO.getChannel());
            zhxAccessReq.setPartnerCode(accessBO.getAssetId());
            zhxAccessReq.setProduct(accessBO.getProductCode());
            zhxAccessReq.setFacts(JSON.parseObject(JSON.toJSONString(accessBO.getAccessExtendFacts())));
            if (StringUtils.isBlank(zhxAccessReq.getUid())) {
                zhxAccessReq.setUid(DEFAULT_UID);
            }

            ZhxAccessResp zhxAccessResp = invokeRiskBizAccess(zhxAccessReq);
            if (zhxAccessResp == null || GuaranteeStatusEnum.FAILED.equals(zhxAccessResp.getStatus())) {
                throw new ApiBizException(ResponseEnum.CALL_EXTERNAL_ERROR, "风险准入接口异常");
            }
            final RiskAccessBO riskAccessBO = new RiskAccessBO();
            riskAccessBO.setCode(zhxAccessResp.getResponseCode());
            riskAccessBO.setMessage(zhxAccessResp.getResponseMsg());
            if (GuaranteeStatusEnum.SUCCESS.equals(zhxAccessResp.getStatus())
                    && AuditResultEnum.PASS.equals(zhxAccessResp.getResult())) {
                riskAccessBO.setAccessStatus(AccessStatus.ACCEPTED);
            } else {
                riskAccessBO.setAccessStatus(AccessStatus.REJECT);
            }
            Map<String, Object> outs = zhxAccessResp.getOuts();
            riskAccessBO.setOuts(MapUtils.isNotEmpty(outs) ? JSON.parseObject(JSON.toJSONString(outs), AuditApiOut.class) : new AuditApiOut());
            return riskAccessBO;
        });
    }

    private ZhxAccessResp invokeRiskBizAccess(ZhxAccessReq zhxAccessReq) {
        ShuheVpcEgressConfig shuheVpcEgressConfig = getShuheVpcEgressConfig();
        String resp = egressGwFeignClient.post(
                shuheVpcEgressConfig.getEgressAlias(),
                String.format("%s%s", shuheVpcEgressConfig.getRiskBiz().getPath(), shuheVpcEgressConfig.getRiskBiz().getAccess()),
                new HashMap<>(),
                zhxAccessReq
        );
        return JSON.parseObject(resp, ZhxAccessResp.class);
    }

    private ShuheVpcEgressConfig getShuheVpcEgressConfig() {
        ShuheVpcEgressConfig shuheVpcEgressConfig = channelApiConfigs.getShuheVpcEgressConfig();
        if (shuheVpcEgressConfig == null) {
            shuheVpcEgressConfig = ShuheVpcEgressConfig.builder().build();
        }
        return shuheVpcEgressConfig;
    }

    private AccessSceneEnum transAccessScene(AccessScene accessScene) {
        if (accessScene == null) {
            return null;
        }
        for (AccessSceneEnum accessSceneEnum : AccessSceneEnum.values()) {
            if (Objects.equals(accessScene.getInputStep(), accessSceneEnum.name())) {
                return accessSceneEnum;
            }
        }
        return null;
    }

    @Override
    public List<Integer> riskAvailablePeriod(String uid, String channel) {
        return null;
    }

    @Override
    protected String callError() {
        return CallError.CALL_RISK_ERROR.getMsg();
    }

}
