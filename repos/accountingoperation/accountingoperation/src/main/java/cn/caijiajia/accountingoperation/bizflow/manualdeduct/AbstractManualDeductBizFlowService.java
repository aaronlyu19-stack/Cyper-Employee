package cn.caijiajia.accountingoperation.bizflow.manualdeduct;

import cn.caijiajia.accountingoperation.common.bo.manualdeduction.TrailOrderInfo;
import cn.caijiajia.accountingoperation.constant.manualdeduct.BizFlowNodeEnum;
import cn.caijiajia.accountingoperation.service.CacheService;
import cn.caijiajia.accountingoperation.util.BizFlowRetryException;
import cn.caijiajia.bankgateway.common.constant.StageOrderStatus;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.process.api.BaseBizFlowProcess;
import cn.caijiajia.feecalculator.common.constant.ErrorCode;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 手动扣款业务流程抽象基类
 * <p>
 * 提供手动扣款业务流程的通用处理逻辑，包括异常处理、日志监控等
 *
 * @param <T> 业务数据类型
 * @author moruihai
 * @since 2021-08-02
 */
@Slf4j
public abstract class AbstractManualDeductBizFlowService<T>  extends BaseBizFlowProcess<T> {

    @Autowired
    private CacheService cacheService;

    /**
     * 执行业务流程处理
     * <p>
     * 包含异常处理和日志监控逻辑
     *
     * @param processContext 流程上下文
     * @param t 业务数据
     * @return 处理结果
     */
    @Override
    protected ProcessResult doProcess(ProcessContext<T> processContext, T t) {
        try {
            return process(processContext,t);
        } catch (BizFlowRetryException ex) {
            log.warn(String.format("BizFlow occur error by bizSerial %s", processContext.getBizSerial()), ex);
            return createPausedProcessResult(errorMsg(ex));
        } catch(Exception ex) {
            log.warn(String.format("BizFlow occur error by bizSerial %s", processContext.getBizSerial()), ex);
            handExceptionBizStatus(t, ex);
            return createErrorProcessResult(errorMsg(ex));
        }


    }

    /**
     * 处理异常业务状态
     * <p>
     * 子类可重写此方法以实现特定的异常处理逻辑
     *
     * @param bizData 业务数据
     * @param exception 异常信息
     */
    protected void handExceptionBizStatus(T bizData, Exception exception) {

    }

    /**
     * 业务流程处理方法
     * <p>
     * 子类需实现此方法以完成具体的业务处理逻辑
     *
     * @param processContext 流程上下文
     * @param t 业务数据
     * @return 处理结果
     */
    public ProcessResult process(ProcessContext<T> processContext, T t) {
        return null;
    }

    /**
     * 获取业务流程节点名称
     *
     * @return 节点名称，格式为"节点名-节点描述"
     */
    @Override
    public String getName() {
        BizFlowNodeEnum currentBizFlowNode = this.getCurrentBizFlowNode();
        return currentBizFlowNode.name() + "-" + currentBizFlowNode.getDesc();
    }

    /**
     * 获取当前业务流程节点
     * <p>
     * 子类必须实现此方法以返回当前节点
     *
     * @return 当前业务流程节点枚举
     * @throws CjjClientException 如果子类未实现此方法
     */
    protected BizFlowNodeEnum getCurrentBizFlowNode(){
        throw new CjjClientException(ErrorCode.ERR_RETURN_BIZ_FLOW_NODE.getCode(),ErrorCode.ERR_RETURN_BIZ_FLOW_NODE.getValue());
    }

    protected ProcessResult createSuccessProcessFlag(ProcessContext<T> processContext, String key,String value) {
        processContext.getFacts().put(key, value);
        return createSuccessProcessResult();
    }

    protected List<TrailOrderInfo> filterPayOffOrderInfo(ManualDeductContext manualDeductContext, List<TrailOrderInfo> trailOrderInfos){
        Map<String, OrdersInfo.PlanInfo> planInfoMap = manualDeductContext.getPlanInfoMap();
        List<TrailOrderInfo> trailOrderInfosNew= trailOrderInfos.stream()
                .filter(item -> StageOrderStatus.LENDING.name().equals(planInfoMap.get(item.getStagePlanNo()).getLendStatus())).collect(Collectors.toList());
        if(CollectionUtils.isEmpty(trailOrderInfosNew)){
            throw new CjjClientException(12001, "无待还分期，请核对");
        }
        return trailOrderInfosNew;

    }

    protected Long getDeductCardNum(String key){
        String numStr = cacheService.get(key);
        return StringUtils.isBlank(numStr) ?0L :Long.valueOf(numStr);
    }

    private String errorMsg(Exception ex){
        if(StringUtils.isBlank(ex.getMessage())){
            return "SystemError";
        }
        return StringUtils.left(ex.getMessage(),300);
    }
}
