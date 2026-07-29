package cn.caijiajia.lendengine.lendapply.bizflow.definition;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.process.api.BaseBizFlowProcess;
import cn.caijiajia.flowtrace.aspect.FlowTraceContextThreadLocal;
import cn.caijiajia.flowtrace.aspect.FlowTraceProxyUtil;
import cn.caijiajia.framework.exceptions.CjjException;
import cn.caijiajia.lendengine.configuration.LESwitchConfig;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyContext;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyCommitInput;
import cn.caijiajia.lendengine.lendapply.bizflow.util.BizFlowResponseUtils;
import cn.caijiajia.lendengine.lendapply.service.middleware.logmonitor.LeLogMonitor;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import com.google.common.base.Preconditions;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.support.DefaultListableBeanFactory;
import org.springframework.context.ApplicationContext;
import org.springframework.core.annotation.AnnotationUtils;

import javax.annotation.PostConstruct;
import java.time.Instant;
import java.util.Date;

/**
 * @author liMingLiang
 */
@Slf4j
public abstract class AbstractLendApplyCommonBizFlowService<T extends LendApplyContext> extends BaseBizFlowProcess<T> {

    private IBizFlowDeclaration bizFlowDeclaration;

    @Autowired
    private ApplicationContext applicationContext;

    @Autowired
    private DefaultListableBeanFactory beanFactory;

    @Autowired
    private FlowTraceProxyUtil flowTraceProxyUtil;

    @Autowired
    private LESwitchConfig leSwitchConfig;

    /**
     * bizFlow节点实际需实现的业务处理
     *
     * @param processContext bizFlow 组件上下文
     * @param context        bizFlow 业务上下文
     * @return 节点处理结果
     */
    public abstract ProcessResult process(ProcessContext<T> processContext, T context);

    @Override
    protected final ProcessResult doProcess(ProcessContext<T> processContext, T context) {
        dealTimeoutMonitor(processContext, context);
        try {
            if (context instanceof LendApplyCommitContext) {
                if (1 == leSwitchConfig.getLeManualAddFlowNo()) {
                    LendApplyCommitInput lendApplyCommitInput = ((LendApplyCommitContext) context).getInput();
                    if (null != lendApplyCommitInput) {
                        FlowTraceContextThreadLocal.addUid(lendApplyCommitInput.getUid());
                        FlowTraceContextThreadLocal.addNo(lendApplyCommitInput.getBizSerial());
                    }
                }
            }
            return flowTraceProxyUtil.getBean(this.getClass()).process(processContext, context);

        } catch (CjjException e) {
            LELog.warn(log, e, () -> "bizFlow执行发生业务异常 「" + getName() + "」 「[" + e.getCode() + "]" + e.getMessage() + "」");
            LeLogMonitor.bizFlowModuleException(fetchDeclaration(), processContext, e);
            BizFlowResponseUtils.assembleSceneForBlock(context, e);
            throw e;
        } catch (Exception e) {
            LELog.warn(log, e, () -> "bizFlow执行发生未知异常 「" + getName() + "」 「" + e.getMessage() + "」");
            LeLogMonitor.bizFlowModuleException(fetchDeclaration(), processContext, e);
            BizFlowResponseUtils.assembleSceneForBlock(context, e);
            throw e;
        }
    }

    private void dealTimeoutMonitor(ProcessContext<?> processContext, LendApplyContext context) {
        if (context.getBfLaunchTime() == null) {
            context.setBfLaunchTime(Date.from(Instant.now()));
        }
        LeLogMonitor.bizFlowTimeout(fetchDeclaration(), processContext, context.getBfLaunchTime());
    }

    protected ProcessResult createErrorProcessResultWithMonitor(ProcessContext<?> processContext, String errorMessage) {
        LeLogMonitor.bizFlowModuleException(bizFlowDeclaration, processContext, errorMessage);
        return createErrorProcessResult(errorMessage);
    }

    @Override
    public String getName() {
        return fetchDeclaration().getModuleName() + "-" + fetchDeclaration().getModuleDescription();
    }

    @PostConstruct
    public void registerBizFlowModule() {
        IBizFlowDeclaration declaration = fetchDeclaration();
        String bizFlowModuleName = declaration.getModuleName();
        Class<?> clz = getClass();
        registerAlias(bizFlowModuleName, clz);
    }

    private void registerAlias(String bizFlowModuleName, Class<?> clz) {
        String[] beanNames = applicationContext.getBeanNamesForType(clz);
        beanFactory.registerAlias(beanNames[0], bizFlowModuleName);
        applicationContext.getBean(bizFlowModuleName, clz);
    }

    protected IBizFlowDeclaration fetchDeclaration() {
        if (bizFlowDeclaration == null) {
            BizFlowModule bizFlowModule = AnnotationUtils.findAnnotation(getClass(), BizFlowModule.class);
            Preconditions.checkNotNull(bizFlowModule, "BizFlow节点必须标注注解：BizFlowModule, " + getClass());
            bizFlowDeclaration = Preconditions.checkNotNull(bizFlowModule.name(), "BizFlow节点配置有误，请检查, " + getClass());
        }
        return bizFlowDeclaration;
    }
}
