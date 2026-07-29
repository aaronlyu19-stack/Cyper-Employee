package cn.caijiajia.fundcore.service.standard;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.bizflow.process.api.BaseBizFlowProcess;
import cn.caijiajia.fundcore.bo.FundTransFlowContext;
import cn.caijiajia.fundcore.enums.fundtransflow.FundTransFLowStatusEnum;
import cn.caijiajia.fundcore.enums.fundtransflow.FundTransBizTypeEnum;
import cn.caijiajia.fundcore.service.fundtransflow.FundTransFlowHandler;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.hutool.core.codec.Base64;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * @desc ：资方 特定交易节点 业务流流程控制类
 * @auth ：majc
 * @date ：2024/2/28
 **/
@Slf4j
@Component
public abstract class AbstractStandardFundFlowControlProcess<T> extends BaseBizFlowProcess<T> {

    @Autowired
    private FundTransFlowHandler fundTransFlowHandler;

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
     *
     * @param processContext
     * @param context
     * @return
     */
    @Override
    protected ProcessResult doProcess(ProcessContext<T> processContext, T context) {
        try {

            recordProcessTime(processContext);

            boolean switchOn = fundTransFlowHandler.switchOn(processContext);
            if (!switchOn) {
                return doProcessAction(processContext, context);
            }
            log.info("资金交易记录--->业务流上下文:{},{}", processContext.getBizSerial(), Base64.encode(JSONObject.toJSONString(context)));
            FundTransFlowContext fundTransFlowContext = processBefore(processContext, context);
            Optional<ProcessResult> processResultOptional = fundTransFlowHandler.actionBefore(fundTransFlowContext);
            if (processResultOptional.isPresent()) {
                log.warn("资金交易记录--->控制退出:{}",processContext.getBizSerial());
                return processResultOptional.get();
            }
            // 执行业务流程
            ProcessResult processResult = doProcessAction(processContext, context);
            processAfter(processContext, context, fundTransFlowContext, processResult);
            return processResult;
        } catch (Exception e) {
            log.warn("bizFlow执行发生业务异常,节点为{}", getName(), e);
            throw e;
        }
    }

    private FundTransFlowContext processBefore(ProcessContext<T> processContext, T context) {
        try {
            Pair<FundTransBizTypeEnum, FundTransFLowStatusEnum> flowPhase = flowPhase();
            if (flowPhase == null) {
                return null;
            }
            FundTransFlowContext fundTransFlowContext = buildBeforeContext(processContext, context);
            fundTransFlowContext.setBizKey(processContext.getBizKey());
            fundTransFlowContext.setBizType(flowPhase.getLeft());
            fundTransFlowContext.setFlowStatus(flowPhase.getRight());
            return fundTransFlowContext;
        } catch (Exception e) {
            log.warn("资金交易记录--->processBefore:{}", processContext.getBizSerial(), e);
            return null;
        }
    }

    private void processAfter(ProcessContext<T> processContext, T context, FundTransFlowContext fundTransFlowContext, ProcessResult processResult) {
        try {
            if (BizFlowStatus.SUCCESS == processResult.getProcessExecStatus() && fundTransFlowContext != null) {
                log.info("资金交易记录--->业务流上下文:{},{}", processContext.getBizSerial(), Base64.encode(JSONObject.toJSONString(context)));
                // 后置处理时需要重置上下文
                Optional.ofNullable(buildAfterContext(processContext, context)).ifPresent(v -> {
                    Pair<FundTransBizTypeEnum, FundTransFLowStatusEnum> flowPhase = flowPhase();
                    BeanUtils.copyProperties(v, fundTransFlowContext);
                    fundTransFlowContext.setBizKey(processContext.getBizKey());
                    fundTransFlowContext.setBizType(flowPhase.getLeft());
                    fundTransFlowContext.setFlowStatus(flowPhase.getRight());
                });
                // 设置业务参数到上下文
                Optional.ofNullable(afterRecord(processContext, context)).ifPresent(v -> fundTransFlowContext.setBizParam(v));
                fundTransFlowHandler.actionAfter(fundTransFlowContext);
            }
        } catch (Exception e) {
            log.warn("资金交易记录--->processAfter处理异常:{}", processContext.getBizSerial(), e);
        }
    }

    private void recordProcessTime(ProcessContext<T> processContext) {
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
    }

    /**
     * 标记 当前流程所处阶段
     *
     * @return
     */
    protected abstract Pair<FundTransBizTypeEnum, FundTransFLowStatusEnum> flowPhase();

    protected FundTransFlowContext buildBeforeContext(ProcessContext<T> processContext, T context) {
        return FundTransFlowContext.builder().bizSerial(processContext.getBizSerial()).build();
    }

    protected Object afterRecord(ProcessContext<T> processContext, T context) {
        return null;
    }

    protected FundTransFlowContext buildAfterContext(ProcessContext<T> processContext, T context) {
        return null;
    }


}
