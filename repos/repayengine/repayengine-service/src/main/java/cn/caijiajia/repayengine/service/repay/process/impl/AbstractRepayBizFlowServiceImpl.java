package cn.caijiajia.repayengine.service.repay.process.impl;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.process.api.BaseBizFlowProcess;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.domain.bizflow.ProcessNode;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.domain.context.RepayContext;
import cn.caijiajia.repayengine.domain.context.RepayTrialContext;
import cn.caijiajia.repayengine.service.configuration.Configs;
import cn.caijiajia.repayengine.service.configuration.FundConfig;
import cn.caijiajia.repayengine.service.repay.process.IBizFlowService;
import com.google.common.collect.Sets;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @desc：TODO
 * @date：2019-08-02 15:01
 * @author：lujie
 */
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
@EqualsAndHashCode(callSuper = false)
public abstract class AbstractRepayBizFlowServiceImpl extends BaseBizFlowProcess<RepayContext> implements IBizFlowService {

    @Autowired
    protected Configs configs;

    @Autowired
    protected FundConfig fundConfig;

    public String currentPid;

    protected static ThreadLocal<ConcurrentHashMap<String, String>> bizFlowTaskUserDefinedParams = new ThreadLocal();

    protected static ThreadLocal<ConcurrentHashMap<String, String>> lightAssetBizFlowTaskUserDefinedParams = new ThreadLocal();

    public abstract void init();

    public abstract void destroy();


    @Override
    public String getName() {
        return new StringBuilder(this.currentPid).toString();
    }


    /**
     * 业务处理逻辑
     *
     * @param processContext 上下文
     * @param repayContext   业务流程请求参数
     * @return
     */

    @Override
    protected ProcessResult doProcess(ProcessContext<RepayContext> processContext, RepayContext repayContext) {
        //初始化非业务变量
        initFacts(processContext);
        //初始化业务变量
        initRepayContext(repayContext);
        //统一预监控，可重写
        preMonitor(repayContext);
        //预处理
        preProcess(repayContext);
        //业务处理节点
        ProcessResult result = process(repayContext);
        //统一更新异常处理结果信息
        refreshProcessResult(result);
        //后处理
        postProcess(repayContext);
        //统一后监控，可重写
        postMonitor(repayContext);
        //统一销毁业务变量
        refreshRepayContext(repayContext);
        //统一销毁非业务变量
        refreshFacts(processContext);
        //统一销毁Bizflow控制对象
        refreshProcessContext(processContext);

        return result;

    }


    @Override
    public void initFacts(ProcessContext<RepayContext> processContext) {

    }

    @Override
    public void initRepayContext(RepayContext repayContext) {
        repayContext.setNode(ProcessNode.builder()
                .pId(this.currentPid)
                .pDesc(this.currentPid)
                .build());
    }

    @Override
    public void preMonitor(RepayContext repayContext) {

    }

    @Override
    public void preProcess(RepayContext repayContext) {
        repayContext.getNode().setStartDateTime(LocalDateTime.now());
    }

    /**
     * 还款业务通用入口
     */
    @Override
    public ProcessResult process(RepayContext repayContext) {
        if (repayContext instanceof RepayApplyContext) {
            return process((RepayApplyContext) repayContext);
        }
        if (repayContext instanceof RepayTrialContext) {
            return process((RepayTrialContext) repayContext);
        }
        return createErrorProcessResult(ErrorCode.COMMON_BIZFLOW_NOT_FOUND.getMsg());
    }

    /**
     * 还款申请业务处理逻辑实现通用入口
     */
    public ProcessResult process(RepayApplyContext repayContext) {
        return null;
    }

    /**
     * 还款试算业务处理逻辑实现通用入口
     */
    public ProcessResult process(RepayTrialContext repayContext) {
        return null;
    }


    /**
     * 统一处理节点执行异常终态的收尾
     */
    @Override
    public void refreshProcessResult(ProcessResult result) {

    }


    @Override
    public void postProcess(RepayContext repayContext) {
        repayContext.getNode().setEndDateTime(LocalDateTime.now());
    }

    @Override
    public void postMonitor(RepayContext repayContext) {
        if (repayContext instanceof RepayApplyContext) {
            postMonitor((RepayApplyContext) repayContext);
        }
    }

    /**
     * 还款申请业务处理逻辑实现通用入口
     */
    public void postMonitor(RepayApplyContext repayApplyContext) {
        // 方法类分别实现
    }

    @Override
    public void refreshRepayContext(RepayContext repayContext) {

    }

    @Override
    public void refreshFacts(ProcessContext<RepayContext> processContext) {
        Set<String> emptyKeySet = Sets.newConcurrentHashSet();
        processContext.getFacts().forEach((k, v) -> {
            if (ObjectUtils.isEmpty(v)) {
                emptyKeySet.add(k);
            }
        });
        emptyKeySet.forEach(k -> processContext.getFacts().remove(k));
    }

    @Override
    public void refreshProcessContext(ProcessContext<RepayContext> processContext) {

    }

}
