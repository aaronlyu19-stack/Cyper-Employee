package cn.caijiajia.channelcoreapi.processor.access;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.channelcoreapi.config.AccessConfig;
import cn.caijiajia.channelcoreapi.constants.Indicator;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.access.AccessStatus;
import cn.caijiajia.channelcoreapi.domain.access.AccessBO;
import cn.caijiajia.channelcoreapi.domain.access.LightAccessBO;
import cn.caijiajia.channelcoreapi.domain.riskbizcore.RiskAccessBO;
import cn.caijiajia.channelcoreapi.service.access.AccessRecordPushService;
import cn.caijiajia.channelcoreapi.util.DateUtil;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * 聚合撞库结果
 *
 * @author 黄士民
 * @date 2024/12/25 11:04
 */
@Service
public class AccessResult extends BaseAccessProcess {
    @Autowired
    private AccessRecordPushService accessRecordPushService;

    /**
     * 以下都是从资产车间获取
     * 1.撞库时效配置
     * 2.聚合撞库结果
     * 3.撞库失败下次可重试时间
     * 4.撞库成功下次可重试时间
     * 5.保存撞库流水
     *
     * @param processContext 业务流上下文
     * @param accessContext  撞库上下文
     * @return ProcessResult
     */
    @Override
    public ProcessResult process(ProcessContext<AccessContext> processContext, AccessContext accessContext) {
        final AccessBO accessBo = accessContext.getAccessBO();
        final AccessConfig accessConfig = accessContext.getAccessConfig();
        // 转换撞库结果
        this.convertLightHeavyAccessResult(accessBo, accessConfig);
        // 更新撞库记录
        accessService.updateAccessRecord(accessBo);
        // 推送撞库结果
        accessRecordPushService.pushAccessRecord(accessBo);
        return handleAccessResult(processContext, accessContext);
    }

    /**
     * 获取轻重资产撞库结果
     *
     * @param accessBo     撞库对象
     * @param accessConfig 撞库配置
     */
    private void convertLightHeavyAccessResult(AccessBO accessBo, AccessConfig accessConfig) {
        // 撞库状态
        AccessStatus accessStatus = AccessStatus.REJECT;
        if (accessBo.getRiskAccessBO() != null && AccessStatus.ACCEPTED == accessBo.getRiskAccessBO().getAccessStatus()) {
            accessStatus = AccessStatus.ACCEPTED;
        }
        if (CollectionUtils.isNotEmpty(accessBo.getLightAccessBOS())
                && accessBo.getLightAccessBOS().stream().anyMatch(it -> it.getBankAccessBO().getAccessStatus() == AccessStatus.ACCEPTED)) {
            accessStatus = AccessStatus.ACCEPTED;
        }
        accessBo.setAccessStatus(accessStatus);
        final ResponseEnum response = AccessStatus.ACCEPTED.equals(accessStatus) ? ResponseEnum.ACCESS_SUCCESS : ResponseEnum.ACCESS_RISK_CHECK_REJECT;
        accessBo.setCode(response);
        accessBo.setMsg(accessStatus.getDesc());
        // 重资产撞库状态
        final RiskAccessBO riskAccessBO = accessBo.getRiskAccessBO();
        if (riskAccessBO != null) {
            Indicator riskAccessResult = AccessStatus.ACCEPTED.equals(riskAccessBO.getAccessStatus()) ? Indicator.Y : Indicator.N;
            accessBo.setRiskAccessResult(riskAccessResult);
            accessBo.setRiskAddCode(riskAccessBO.getCode());
        }
        // 轻资产撞库状态
        final List<LightAccessBO> lightAccessBOList = accessBo.getLightAccessBOS();
        if (org.apache.commons.collections.CollectionUtils.isNotEmpty(lightAccessBOList)) {
            Indicator lightAccessResult = lightAccessBOList.stream().anyMatch(it -> it.getBankAccessBO().getAccessStatus() == AccessStatus.ACCEPTED) ? Indicator.Y : Indicator.N;
            accessBo.setLightAccessResult(lightAccessResult);
        }
        // 下次撞库时间
        final Integer nextAccessDays = AccessStatus.ACCEPTED.equals(accessStatus) ? accessConfig.getNextAccessTimeAfterPass() : accessConfig.getNextAccessTimeAfterReject();
        if (nextAccessDays != null) {
            accessBo.setNextAccessTime(DateUtil.plus(nextAccessDays, ChronoUnit.DAYS, "yyyy-MM-dd HH:mm:ss"));
        }
    }


    @Override
    public String getName() {
        return "保存/更新撞库记录";
    }
}
