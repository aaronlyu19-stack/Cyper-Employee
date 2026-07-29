package cn.caijiajia.fundcore.service.standard;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.process.api.BaseBizFlowProcess;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.standard.bo.SparklingStrategyOutBo;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import lombok.extern.slf4j.Slf4j;
import org.assertj.core.util.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;

import static cn.caijiajia.fundcore.service.standard.BizFlowFactsConstants.BIZ_FLOW_EXIT_STATUS;

/**
 * @author zengxiaojie
 */
@Slf4j
@Component
public abstract class AbstractStandardBizFlowProcess<T> extends BaseBizFlowProcess<T> {

    protected static final String RETRY_LIMIT = "%s:%s:%s:retry:limit";

    @Autowired
    private Configs configs;

    /**
     * 业务终态状态
     */
    protected static final List<StatusEnum> BIZ_FINALLY_STATUS = Lists.newArrayList(StatusEnum.SUCCESS, StatusEnum.FAIL);

    /**
     * 业务流实现方法，子类统一实现该方法
     *
     * @param processContext
     * @param context
     * @return
     */
    protected abstract ProcessResult doProcessAction(ProcessContext<T> processContext, T context);

    /**
     * 执行流程
     * @param processContext
     * @param context
     * @return
     */
    @Override
    protected ProcessResult doProcess(ProcessContext<T> processContext, T context) {
        try {

            try {
                Object processObj = processContext.getFacts().getOrDefault("processNameList", new ArrayList<>());
                if (processObj instanceof List) {
                    List<Map<String, String>> processNameList = (List<Map<String, String>>) processObj;
                    if (processNameList.stream().noneMatch(i -> i.containsKey(getName()))) {
                        Map<String, String> map = new HashMap<>();
                        map.putIfAbsent(getName(), DateUtils.dateToString(new Date(), DateStyle.YYYY_MM_DD_HH_MM_SS));
                        processNameList.add(map);
                        processContext.getFacts().putIfAbsent("processNameList", processNameList);
                    }
                }
            } catch (Exception e) {
                log.warn("process执行流程节点put异常", e);
            }

            // 每个process的创建时间
            processContext.getFacts().putIfAbsent(getName(), DateUtils.dateToString(new Date(), DateStyle.YYYY_MM_DD_HH_MM_SS));

            // 执行业务流程
            return doProcessAction(processContext, context);
        } catch (Exception e) {
            log.warn("bizFlow执行发生业务异常,节点为{}", getName(), e);
            throw e;
        }
    }

    /**
     *
     * @param lendTransBo
     * @param status
     * @param handledTimes
     * @return
     */
    protected boolean isExitWhenUploadFailed(LendTransBo lendTransBo, String status, Integer handledTimes) {
        // 未配置，默认一直重试，-1表示一直重试
        Integer retryTimes = Optional.ofNullable(lendTransBo.getSparklingStrategyOutBo())
                .map(SparklingStrategyOutBo::getFundConfiguration)
                .map(SparklingStrategyOutBo.FundConfiguration::getUploadFileFailedRetryTimes)
                .orElse(-1);

        String flowStrategy = Optional.ofNullable(lendTransBo.getSparklingStrategyOutBo())
                .map(SparklingStrategyOutBo::getFundConfiguration)
                .map(SparklingStrategyOutBo.FundConfiguration::getUploadFailedAfterStrategy)
                .orElse(null);

        // 如果文件传输失败，则设置输入项为失败，在流程中终止流程
        if (StatusEnum.FAIL.name().equals(status) && retryTimes > 0
                && handledTimes >= retryTimes
                && BIZ_FLOW_EXIT_STATUS.equals(flowStrategy)) {

            return true;
        }
        return false;
    }

    /**
     * 节点重试次数判断，超过配置次数可按照终态直接处理，防止业务流卡单
     *
     * @param processContext 节点上下文
     * @param bizSupport 业务类型
     * @param bank  银行
     * @return true表示超过限制次数
     */
    protected boolean retryLimit(ProcessContext<T> processContext, String bizSupport, String bank) {
        String retryLimitKey = String.format(RETRY_LIMIT, processContext.getBizSerial(), bizSupport, getName());
        Integer retryLimit = (Integer) processContext.getFacts().getOrDefault(retryLimitKey, 1);
        if (!configs.getBizFlowRetryLimitConf().containsKey(bizSupport)) {
            return false;
        }
        Map<String, Integer> retryLimitMap = configs.getBizFlowRetryLimitConf().get(bizSupport);
        Integer bizSerialLimit = retryLimitMap.get(processContext.getBizSerial());
        bizSerialLimit = bizSerialLimit == null ? retryLimitMap.getOrDefault(bank, retryLimitMap.get("DEFAULT")) : bizSerialLimit;
        if (retryLimit > bizSerialLimit) {
            return true;
        }

        processContext.getFacts().put(retryLimitKey, retryLimit + 1);
        return false;
    }

}
