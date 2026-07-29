package cn.caijiajia.paymentengine.service.process.impl;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.process.api.BaseBizFlowProcess;
import cn.caijiajia.paymentengine.domain.bizflow.ProcessNode;
import cn.caijiajia.paymentengine.domain.context.*;
import cn.caijiajia.paymentengine.service.process.IBizFlowService;
import com.google.common.collect.Sets;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;

import java.time.LocalDateTime;
import java.util.Set;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2021/10/29 17:22
 */
@AllArgsConstructor
@Slf4j
@EqualsAndHashCode(callSuper = false)
public abstract class
AbstractBizFlowServiceImpl extends BaseBizFlowProcess<Context> implements IBizFlowService {


    /**
     * 业务处理逻辑
     *
     * @param processContext 上下文
     * @param context   业务流程请求参数
     * @return
     */

    @Override
    protected ProcessResult doProcess(ProcessContext<Context> processContext, Context context) {
        //初始化非业务变量
        initFacts(processContext);
        //初始化业务变量
        initcontext(context);
        //统一预监控，可重写
        preMonitor(context);
        //预处理
        preProcess(context);
        //业务处理节点
        ProcessResult result = process(context);
        //统一更新异常处理结果信息
        refreshProcessResult(result);
        //后处理
        postProcess(context);
        //统一后监控，可重写
        postMonitor(context);
        //统一销毁业务变量
        refreshcontext(context);
        //统一销毁非业务变量
        refreshFacts(processContext);
        //统一销毁Bizflow控制对象
        refreshProcessContext(processContext);

        return result;

    }


    @Override
    public void initFacts(ProcessContext<Context> processContext) {

    }

    @Override
    public void initcontext(Context context) {
        context.setNode(ProcessNode.builder()
                .build());
    }

    @Override
    public void preMonitor(Context context) {

    }

    @Override
    public void preProcess(Context context) {
        context.getNode().setStartDateTime(LocalDateTime.now());
    }

    /**
     * 业务通用入口
     */
    @Override
    public ProcessResult process(Context context) {
        if(context instanceof OneClickBindCardContext){
            return process((OneClickBindCardContext) context);
        }
        if(context instanceof BindCardApplyContext){
            return process((BindCardApplyContext) context);
        }
        if(context instanceof BindCardConfirmContext){
            return process((BindCardConfirmContext) context);
        }
        if(context instanceof BindDefaultCardContext){
            return process((BindDefaultCardContext) context);
        }
        if(context instanceof NoCodeBindCardContext){
            return process((NoCodeBindCardContext) context);
        }
        //解绑卡
        if(context instanceof UnBindCardContext){
            return process((UnBindCardContext) context);
        }
        //更新签约卡
        if(context instanceof RefreshSignCardContext){
            return process((RefreshSignCardContext) context);
        }
        return null;
    }


    public ProcessResult process(OneClickBindCardContext oneClickBindCardContext) {
        return null;
    }

    public ProcessResult process(BindCardApplyContext bindCardApplyContext) {
        return null;
    }

    public ProcessResult process(BindCardConfirmContext bindCardConfirmContext) {
        return null;
    }

    public ProcessResult process(BindDefaultCardContext bindDefaultCardContext) {
        return null;
    }

    /**
     * 解绑卡节点处理
     * @param unBindCardContext 上下文
     * @return 节点处理结果
     */
    public ProcessResult process(UnBindCardContext unBindCardContext) {
        return null;
    }

    /**
     * 静默绑卡实现
     * @param bindDefaultCardContext
     * @return
     */
    public ProcessResult process(NoCodeBindCardContext bindDefaultCardContext) {
        return null;
    }
    /**
     * 更新签约卡实现
     * @param refreshSignCardContext 上下文
     * @return 处理结果
     */
    public ProcessResult process(RefreshSignCardContext refreshSignCardContext) {
        return null;
    }

    /**
     * 统一处理节点执行异常终态的收尾
     */
    @Override
    public void refreshProcessResult(ProcessResult result) {

    }


    @Override
    public void postProcess(Context context) {
        context.getNode().setEndDateTime(LocalDateTime.now());
    }

    @Override
    public void postMonitor(Context context) {

    }

    @Override
    public void refreshcontext(Context context) {

    }

    @Override
    public void refreshFacts(ProcessContext<Context> processContext) {
        Set<String> emptyKeySet = Sets.newConcurrentHashSet();
        processContext.getFacts().forEach((k, v) -> {
            if (ObjectUtils.isEmpty(v)) {
                emptyKeySet.add(k);
            }
        });
        emptyKeySet.forEach(k -> processContext.getFacts().remove(k));
    }

    @Override
    public void refreshProcessContext(ProcessContext<Context> processContext) {

    }
}
