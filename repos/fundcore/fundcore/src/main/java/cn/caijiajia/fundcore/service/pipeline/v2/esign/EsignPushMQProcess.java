package cn.caijiajia.fundcore.service.pipeline.v2.esign;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.config.EsignConfig;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.ESignConfigs;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.domain.ContractLog;
import cn.caijiajia.fundcore.enums.ESignStateEnum;
import cn.caijiajia.fundcore.enums.YesNoEnum;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.ContractLogService;
import cn.caijiajia.fundcore.service.fundcore.esign.push.ESignMsgSendCompositeService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * esign消息推送
 *
 * @Author wangjingyuan
 * @Date 2019-06-19 16:10
 * @Version 1.0
 **/
@Slf4j
@Service
public class EsignPushMQProcess extends AutoNameProcess<LendTransBo> {

    @Autowired
    private ContractLogService contractLogService;
    @Autowired
    private ESignMsgSendCompositeService eSignMsgSendService;
    @Autowired
    private ESignConfigs eSignConfigs;

    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> context, LendTransBo lendTransBo) {
        List<String> eSignInfos = lendTransBo.getESignInterfaceIds();
        try {
            log.info("esign消息推送Process处理中：{}", JSONObject.toJSONString(lendTransBo));
            if (eSignInfos == null || eSignInfos.size() == 0) {
                log.info("无待处理的ESign信息");
                context.addFact(DecisionInputConstant.FACT_ESIGN_TO_PUSH, YesNoEnum.NO);
                return createSuccessProcessResult();
            }
            String orderNo = lendTransBo.getLendForm().getStageOrderNo();

            List<ContractLog> contractLogs = contractLogService.queryContractLogByOrderNo(orderNo);

            List<String> willCrteSignInfos = eSignInfos;
            // 基于资方的灰度配置
            if (!CollectionUtils.isEmpty(contractLogs)) {
                // 解决同一个业务流中，前一个阶段生成过协议，后续阶段无法生成新协议 的问题，目前使用场景，授信前需要生成协议，放款成功后需要生成协议

                // 获取需要创建的esign
                willCrteSignInfos = filterWillCrtEsign(contractLogs, lendTransBo.getESignInterfaceIds());

                if (!CollectionUtils.isEmpty(willCrteSignInfos)) {
                    contractLogs = null;
                }
            }

            // 如果合同为空
            if (contractLogs == null || contractLogs.size() == 0) {
                eSignMsgSendService.pushESignMsg(willCrteSignInfos, lendTransBo);
                context.addFact(DecisionInputConstant.FACT_ESIGN_TO_PUSH, YesNoEnum.YES);
                return createPausedProcessResult("等待ESign推送结果确认");
            }
            // 如果合同未成功
            else if (contractLogs.stream()
                    .anyMatch(contractLog -> !ESignStateEnum.SUCCESS.name().equals(contractLog.getState()))) {
                // 未完成合同的更新时间超过了半小时
                List<ContractLog> unCreateGencontractLogs = contractLogs.stream()
                        .filter(contractLog -> !ESignStateEnum.SUCCESS.name().equals(contractLog.getState()))
                        .filter(contractLog -> this.isMoreThanHalfHour(contractLog.getUpdatedAt())).collect(Collectors.toList());
                if (CollectionUtils.isNotEmpty(unCreateGencontractLogs)) {
                    eSignMsgSendService.pushESignMsgWithoutDb(eSignInfos, lendTransBo, unCreateGencontractLogs);
                    contractLogService.updateContractLog(unCreateGencontractLogs);
                }
                context.addFact(DecisionInputConstant.FACT_ESIGN_TO_PUSH, YesNoEnum.YES);
                return createPausedProcessResult("等待ESign推送结果确认");
            }
            // 继续执行
            else {
                context.addFact(DecisionInputConstant.FACT_ESIGN_TO_PUSH, YesNoEnum.NO);
                return createSuccessProcessResult();
            }
        } catch (Exception e) {
            log.warn(String.format("资方%s的ESign消息推送失败", DbKeyThreadlocalStore.getBankThreadLocal()), e);
            return createPausedProcessResult("ESign消息推送失败");
        }
    }

    /**
     * 过滤出未创建过的esign消息
     *
     * @param contractLogs      库中存在的已创建过的协议
     * @param eSignInterfaceIds 请求中要创建的协议
     * @return
     */
    private List<String> filterWillCrtEsign(List<ContractLog> contractLogs, List<String> eSignInterfaceIds) {
        // 已生成过的模版code
        List<String> alCrtTemplateCode = contractLogs.stream()
                .map(ContractLog::getContractName)
                .collect(Collectors.toList());

        Map<String, EsignConfig.BankEsignInfo> allESignInfos = eSignConfigs.getESignInfos();
        // 从待生成的模版中过滤出未生成的模版
        return eSignInterfaceIds.stream()
                .filter(interfaceId -> {
                    EsignConfig.BankEsignInfo bankEsignInfo = allESignInfos.get(interfaceId);
                    String templateCode = bankEsignInfo.getTemplateCode();
                    return !alCrtTemplateCode.contains(templateCode);
                })
                .collect(Collectors.toList());
    }

    private static final int HALF_HOUR = 30;

    private boolean isMoreThanHalfHour(Date updatedAt) {
        if (updatedAt == null) {
            return true;
        }
        DateTime curDateTime = DateTime.now();
        DateTime updatedAtDateTime = new DateTime(updatedAt);
        return curDateTime.compareTo(updatedAtDateTime.plusMinutes(HALF_HOUR)) >= 0;
    }
}
