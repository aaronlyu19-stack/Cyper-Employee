package cn.caijiajia.payment.service.common.decision.impl;

import cn.caijiajia.bizflow.client.api.BizFlowStatelessClient;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.bizflow.common.req.BizFlowReq;
import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.bizplanexec.bo.BizSystemBo;
import cn.caijiajia.bizplanexec.bo.SystemPlanExecBo;
import cn.caijiajia.bizplanexec.service.BizSystemTriggerService;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.payment.domain.bo.common.decision.DecisionContext;
import cn.caijiajia.payment.service.common.bizflow.impl.BizFlowService;
import cn.caijiajia.payment.service.common.decision.DecisionService;
import cn.caijiajia.payment.service.common.sequence.PaymentSequenceService;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cglib.beans.BeanMap;
import org.springframework.core.ResolvableType;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * BizflowDecisionService
 *
 * @author kancy
 * @date 2020/11/12 10:34
 */
@Slf4j
public abstract class BizFlowDecisionService<Input,Output> implements DecisionService<Input,Output> {

    private static final ThreadLocal<DecisionContext.BizFlowDecisionContext> contextThreadLocal
            = ThreadLocal.withInitial(() -> new DecisionContext.BizFlowDecisionContext());

    @Autowired
    private PaymentSequenceService paymentSequenceService;

    @Autowired
    private BizFlowStatelessClient bizFlowStatelessClient;

    @Autowired
    private BizFlowService bizFlowService;

    @Autowired
    private BizSystemTriggerService bizSystemTriggerService;

    /**
     * 获取当前上下文对象
     *
     * @return
     */
    @Override
    public DecisionContext.BizFlowDecisionContext getCurrentContext() {
        return contextThreadLocal.get();
    }

    /**
     * 执行
     *
     * @param input
     * @return
     */
    @Override
    public Output execute(Input input) {
        // 设置决策上下文参数
        DecisionContext.BizFlowDecisionContext currentContext = getCurrentContext();
        currentContext.setStartExecuteTime(System.currentTimeMillis());
        currentContext.setInput(input);

        Output output = null;
        try {
            // 组装请求
            BizFlowReq<?> req = BizFlowReq.builder()
                    .bizKey(getBizFlowKey())
                    .requestParam(getBizFlowRequestParam())
                    .facts(packBizFlowFacts(input))
                    .bizSerial(getBizFlowSerial())
                    .versionNo(getBizFlowVersionNo())
                    .isValidate(isBizFlowValidate())
                    .build();
            currentContext.setBizFlowReq(req);

            // todo-gzz: bizflow1.5 done
            String bizFlow15Key = bizFlowService.getBizFlow15Key(req.getBizKey(), req.getBizSerial());
            BizflowResp<?> resp = null;
            if (!StringUtils.isBlank(bizFlow15Key)) {
                // bizflow 1.5
                req.setBizKey(bizFlow15Key);
                String bizSerial = req.getBizSerial();
                SystemPlanExecBo systemPlanExecBo = SystemPlanExecBo.builder()
                        .bizSerial(bizSerial)
                        .bizKey(req.getBizKey())
                        .facts(req.getFacts())
                        .build();

                invokeTacticsEvent(input, bizSerial);

                BizSystemBo bizSystemBo = bizSystemTriggerService.dealSystemPlanV2(systemPlanExecBo, () -> currentContext);
                if (!Objects.isNull(bizSystemBo)) {
                    resp = bizSystemBo.getBizflowResp();
                }
            } else {
                // 调用
                resp = bizFlowStatelessClient.runBizFlow(req);
            }
            currentContext.setBizflowResp(resp);
            currentContext.setEndExecuteTime(System.currentTimeMillis());

            // 解析并处理结果
            output = extractBizFlowResult(resp);
            handleOutput(output);
        } catch (Exception e) {
            currentContext.setThrowable(e);
            currentContext.setEndExecuteTime(System.currentTimeMillis());
            handleException(e);
        }finally {
            contextThreadLocal.remove();
        }
        return output;
    }

    /**
     * 输出处理
     * @param output
     */
    protected void handleOutput(Output output) {

    }

    /**
     * 提取BizFlow调用结果
     * @param resp
     * @return
     */
    protected Output extractBizFlowResult(BizflowResp resp) {
        // 提取业务数据
        Output output = null;
        if (Objects.equals(resp.getResult(), BizFlowStatus.SUCCESS)){
            Class<?> outputClass = ResolvableType.forClass(getClass()).getSuperType().getGeneric(1).resolve();
            output = (Output) JSON.parseObject(JSON.toJSONString(resp.getFacts()), outputClass);
            getCurrentContext().setOutput(output);
        }
        return output;
    }

    /**
     * 处理异常
     * @param e
     */
    protected void handleException(Exception e) {
        DecisionContext currentContext = getCurrentContext();
        log.error(String.format("调用BizFlow [%s] ，用时：%sms, 异常：%s",  getBizFlowKey(),
                currentContext.getExecuteTime() , JSON.toJSONString(currentContext.getInput())), e);
        throw new CjjServerException(e);
    }

    /**
     * 提供BizFlow 的bizKey
     * @return
     */
    protected abstract String getBizFlowKey();

    /**
     * 组装BizFlow的 数据输入项
     * @param input
     * @return
     */
    protected Map<String, Object> packBizFlowFacts(Input input) {
        if (Objects.isNull(input)){
            return new HashMap<>();
        }
        return new HashMap<>(BeanMap.create(input));
    }

    /**
     * 提供BizFlow 交易流水号
     * @return
     */
    protected String getBizFlowSerial() {
        return paymentSequenceService.getPaymentTransSerialNo();
    }
    /**
     * 提供BizFlow isValidate
     * @return
     */
    protected Boolean isBizFlowValidate() {
        return null;
    }
    /**
     * 提供BizFlow 版本号
     * @return
     */
    protected String getBizFlowVersionNo(){
        return null;
    }
    /**
     * 提供BizFlow 业务请求参数
     * @return
     */
    protected Object getBizFlowRequestParam(){
        return null;
    }

    /**
     * 调用策略事件
     *
     * @param input
     * @param bizKeyBizSerial
     */
    protected void invokeTacticsEvent(Input input, String bizKeyBizSerial) {
        return;
    }
}
