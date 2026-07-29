package cn.caijiajia.accountingoperation.bizflow.manualDeductTask.cardLoop.loop;

import cn.caijiajia.accountingoperation.bizflow.manualDeductTask.ManualDeductTaskContext;
import cn.caijiajia.accountingoperation.bizflow.manualdeduct.AbstractManualDeductBizFlowService;
import cn.caijiajia.accountingoperation.bizflow.manualdeduct.ManualDeductDataRecordManage;
import cn.caijiajia.accountingoperation.bo.manualdeduct.ManualDeductTaskDetailBo;
import cn.caijiajia.accountingoperation.common.LogMonitorKeyEnum;
import cn.caijiajia.accountingoperation.common.constants.manualdeduct.ManualDeductRequestTypeEnum;
import cn.caijiajia.accountingoperation.common.constants.manualdeduct.ManualDeductTaskStatus;
import cn.caijiajia.accountingoperation.common.resp.manualdeduction.ManualDeductionSubmitResp;
import cn.caijiajia.accountingoperation.constant.manualdeduct.BizFlowNodeEnum;
import cn.caijiajia.accountingoperation.constant.manualdeduct.ManualDeductResultEnum;
import cn.caijiajia.accountingoperation.domain.ManualDeductDataRecord;
import cn.caijiajia.accountingoperation.log.LogMonitorUtils;
import cn.caijiajia.accountingoperation.service.manualdeduct.ManualDeductTaskService;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.hutool.core.util.EnumUtil;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 查询扣款结果处理器
 * <p>
 * 用于查询人工扣款任务的扣款结果，并根据结果状态决定后续流程：
 * 1. 扣款成功：直接返回成功
 * 2. 扣款处理中：暂停流程，等待下次轮询
 * 3. 扣款失败：根据请求类型和是否已返回决定是否提前返回
 * </p>
 * <p>
 * 该处理器支持循环查询机制，对于非终态结果会暂停流程等待下次查询。
 * 对于首次失败的情况，会提前返回给前端，避免用户长时间等待。
 * </p>
 *
 * @author Xia Yu
 * @date 2024/4/10
 */
@Service("queryDeductResultProcess")
@Slf4j
public class QueryDeductResultProcess extends AbstractManualDeductBizFlowService<ManualDeductTaskContext> {

    @Autowired
    private ManualDeductTaskService manualDeductTaskService;

    @Autowired
    private ManualDeductDataRecordManage manualDeductDataRecordManage;

    /**
     * 执行查询扣款结果流程
     * <p>
     * 主要处理逻辑：
     * 1. 如果扣款提交成功，查询扣款数据记录，获取扣款结果
     *    - 如果结果为处理中(PROCESSING)，暂停流程等待下次轮询
     *    - 如果结果为终态(成功/失败)，继续执行
     * 2. 如果扣款提交失败，标记为失败状态
     *    - 对于人工扣款请求类型，首次失败时提前返回给前端
     * 3. 更新任务详情状态，记录日志和监控信息
     * </p>
     *
     * @param processContext 流程上下文
     * @param manualDeductTaskContext 人工扣款任务上下文，包含扣款请求信息、任务详情等
     * @return 处理结果：成功继续、暂停等待或失败
     */
    @Override
    public ProcessResult process(ProcessContext<ManualDeductTaskContext> processContext, ManualDeductTaskContext manualDeductTaskContext) {
        ManualDeductTaskDetailBo currentManualDeductTaskDetailBo = manualDeductTaskContext.getCurrentManualDeductTaskDetailBo();
        log.debug("requestSerial[{}]deductNo[{}]orderNo[{}], currentSubmitDeductNo{},获取扣款结果", manualDeductTaskContext.getRequestSerial(), manualDeductTaskContext.getDeductNo(), manualDeductTaskContext.getCurrentManualDeductTaskDetailBo().getOrderNo(), manualDeductTaskContext.getCurrentSubmitDeductNo());
        ManualDeductionSubmitResp manualDeductionSubmitResp = manualDeductTaskContext.getManualDeductionSubmitResp();
        ManualDeductTaskStatus currentTaskDetailStatus = null;
        if (Boolean.TRUE.equals(manualDeductionSubmitResp.getSuccess())) {
            // 查询扣款结果
            List<ManualDeductDataRecord> manualDeductDataRecords = manualDeductTaskService.queryManualDeductDataRecord(manualDeductTaskContext.getDeductNo(), manualDeductTaskContext.getCurrentSubmitDeductNo());
            ManualDeductResultEnum manualDeductResultEnum = getManualDeductResultEnum(manualDeductDataRecords);
            currentTaskDetailStatus = ManualDeductTaskStatus.convertDeductResult(manualDeductResultEnum);
            currentManualDeductTaskDetailBo.setStatus(currentTaskDetailStatus);
            manualDeductTaskContext.setCurrentTaskDetailStatus(currentTaskDetailStatus);
            if (currentTaskDetailStatus == ManualDeductTaskStatus.PROCESSING) {
                // 接口状态非终态继续等待循环
                log.debug("requestSerial[{}]deductNo[{}]orderNo[{}], 需要重试等待结果", manualDeductTaskContext.getRequestSerial(), manualDeductTaskContext.getDeductNo(), manualDeductTaskContext.getCurrentManualDeductTaskDetailBo().getOrderNo());
                if (Boolean.FALSE.equals(manualDeductTaskContext.getHasReturned())) {
                    LogMonitorUtils.bizflowLogMonitor(LogMonitorKeyEnum.ARES_MANUAL_DEDUCT_SUBMIT_TIME_CONSUME, manualDeductTaskContext.getStartTime());
                    manualDeductTaskContext.setHasReturned(true);
                }
                return createPausedProcessResult("需要重试查询扣款结果");
            }
        } else {
            currentTaskDetailStatus = ManualDeductTaskStatus.FAILURE;
            currentManualDeductTaskDetailBo.setStatus(currentTaskDetailStatus);
            manualDeductTaskContext.setCurrentTaskDetailStatus(currentTaskDetailStatus);
            // 返回条件：扣款失败  && 没返回过
            if (ManualDeductRequestTypeEnum.MANUAL_DEDUCT == manualDeductTaskContext.getRequestType() && Boolean.FALSE.equals(manualDeductTaskContext.getHasReturned())) {
                // 查看manual_deduct_record 是否有记录
                ManualDeductDataRecord existRecord = manualDeductDataRecordManage.queryManualDeductDataRecord(manualDeductTaskContext.getDeductNo(), null, null);
                log.debug("existRecord:{}", JSON.toJSONString(existRecord));
                LogMonitorUtils.bizflowLogMonitor(LogMonitorKeyEnum.ARES_MANUAL_DEDUCT_SUBMIT_TIME_CONSUME, manualDeductTaskContext.getStartTime());
                manualDeductTaskContext.setHasReturned(true);
                return createPausedProcessResult("查到第一次失败就提前返回给前端");
            }
        }
        log.debug("requestSerial[{}]deductNo[{}]orderNo[{}], currentSubmitDeductNo{},扣款结果{}", manualDeductTaskContext.getRequestSerial(), manualDeductTaskContext.getDeductNo(), manualDeductTaskContext.getCurrentManualDeductTaskDetailBo().getOrderNo(), manualDeductTaskContext.getCurrentSubmitDeductNo(), currentTaskDetailStatus);
        return createSuccessProcessResult();
    }

    /**
     * 获取扣款结果枚举
     * <p>
     * 从扣款数据记录中提取扣款结果状态并转换为枚举类型
     * </p>
     *
     * @param manualDeductDataRecords 扣款数据记录列表
     * @return 扣款结果枚举
     */
    private ManualDeductResultEnum getManualDeductResultEnum(List<ManualDeductDataRecord> manualDeductDataRecords) {
        ManualDeductDataRecord manualDeductDataRecord = manualDeductDataRecords.get(0);
        return EnumUtil.fromString(ManualDeductResultEnum.class, manualDeductDataRecord.getHandleStatus());
    }

    /**
     * 获取当前业务流程节点
     *
     * @return 当前业务流程节点枚举
     */
    @Override
    protected BizFlowNodeEnum getCurrentBizFlowNode() {
        return BizFlowNodeEnum.queryDeductResultProcess;
    }
}
