package cn.caijiajia.accountingoperation.bizflow.manualDeductTask.cardLoop.loop;

import cn.caijiajia.accountingoperation.bizflow.manualDeductTask.ManualDeductTaskContext;
import cn.caijiajia.accountingoperation.bizflow.manualdeduct.AbstractManualDeductBizFlowService;
import cn.caijiajia.accountingoperation.bo.manualdeduct.ManualDeductTaskDetailBo;
import cn.caijiajia.accountingoperation.common.constants.SparklingFact;
import cn.caijiajia.accountingoperation.common.constants.manualdeduct.ManualDeductTaskStatus;
import cn.caijiajia.accountingoperation.constant.manualdeduct.BizFlowNodeEnum;
import cn.caijiajia.accountingoperation.constant.manualdeduct.Indicator;
import cn.caijiajia.accountingoperation.domain.ManualDeductTaskDetailWithBLOBs;
import cn.caijiajia.accountingoperation.repository.ManualDeductTaskRepository;
import cn.caijiajia.accountingoperation.service.manualdeduct.ManualDeductTaskService;
import cn.caijiajia.accountingoperation.util.Checker;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 获取本轮扣款明细处理器
 *
 * 在卡循环扣款流程中，负责获取当前扣款组的待扣款明细：
 * 1. 查询初始化状态的扣款任务明细
 * 2. 根据当前扣款组筛选出需要扣款的明细
 * 3. 如果存在待扣明细，将第一条明细转换为业务对象并更新状态
 * 4. 设置流程上下文标志位，指示是否有待扣订单
 *
 * 该处理器是卡循环扣款流程的关键节点，决定了本轮是否有需要扣款的订单。
 *
 *
 * @author Xia Yu
 * @date 2024/4/10
 */
@Service("getCurrentDeductDetailProcess")
@Slf4j
public class GetCurrentDeductDetailProcess extends AbstractManualDeductBizFlowService<ManualDeductTaskContext> {

    @Autowired
    private ManualDeductTaskService manualDeductTaskService;

    @Autowired
    private ManualDeductTaskRepository manualDeductTaskRepository;

    /**
     * 执行获取本轮扣款明细流程
     *
     * 主要处理逻辑：
     * 1. 查询初始化状态的扣款任务明细列表
     * 2. 根据当前扣款组筛选出本轮需要扣款的明细
     * 3. 如果存在待扣明细：
     *    - 取第一条明细作为当前扣款明细
     *    - 转换为业务对象并设置���上下文
     *    - 更新明细状态为处理中
     *    - 设置HAS_ORDER标志为Y
     * 4. 如果不存在待扣明细：
     *    - 设置HAS_ORDER标志为N
     *    - 流程会根据此标志决定是否切换下一个扣款组
     *
     *
     * @param processContext          流程上下文
     * @param manualDeductTaskContext 人工扣款任务上下文，包含当前扣款组信息
     * @return 处理成功结果
     * @throws cn.caijiajia.mvc.exceptions.CjjClientException 如果没有任何待扣款明细
     */
    @Override
    public ProcessResult process(ProcessContext<ManualDeductTaskContext> processContext, ManualDeductTaskContext manualDeductTaskContext) {
        log.debug("requestSerial[{}]deductNo[{}], 开始获取本轮扣款明细", manualDeductTaskContext.getRequestSerial(), manualDeductTaskContext.getDeductNo());
        // 获取初始化的的扣款明细
        List<ManualDeductTaskDetailWithBLOBs> manualDeductTaskDetailWithBLOBs = manualDeductTaskRepository.getManualDeductTaskDetailWithBLOBs(manualDeductTaskContext.getRequestSerial(), manualDeductTaskContext.getDeductNo(), ManualDeductTaskStatus.INIT, manualDeductTaskContext.getCurrentDeductTag());
        Checker.checkAndThrowException(CollectionUtils.isEmpty(manualDeductTaskDetailWithBLOBs), "无待扣款扣款明细");
        // 筛选当前扣款组的明细
        List<ManualDeductTaskDetailWithBLOBs> taskDetailsOfCurrentDeductGroup = manualDeductTaskService.getTaskDetailsOfCurrentDeductGroup(manualDeductTaskDetailWithBLOBs, manualDeductTaskContext.getCurrentDeductGroup());
        if (CollectionUtils.isEmpty(taskDetailsOfCurrentDeductGroup)) {
            // 当前扣款组没有待扣订单
            log.info("requestSerial[{}]deductNo[{}],currentDeductGroup:{}, 当前扣款组有待扣订单",  manualDeductTaskContext.getRequestSerial(), manualDeductTaskContext.getDeductNo(), JSON.toJSONString(manualDeductTaskContext.getCurrentDeductGroup()));
            processContext.addFact(SparklingFact.HAS_ORDER, Indicator.N.name());
        }else {
            processContext.addFact(SparklingFact.HAS_ORDER, Indicator.Y.name());
            ManualDeductTaskDetailWithBLOBs currentManualDeductTaskDetail = taskDetailsOfCurrentDeductGroup.get(0);
            // 转换当前扣款明细
            ManualDeductTaskDetailBo currentManualDeductTaskDetailBo = manualDeductTaskService.convertToManualDeductTaskDetailBo(currentManualDeductTaskDetail, manualDeductTaskContext.getCurrentDeductGroup());
            processContext.addFact(SparklingFact.TRAD_TYPE, currentManualDeductTaskDetailBo.getTradeType().name());
            manualDeductTaskContext.setCurrentTradeType(currentManualDeductTaskDetailBo.getTradeType());
            manualDeductTaskContext.setCurrentManualDeductTaskDetailBo(currentManualDeductTaskDetailBo);
            manualDeductTaskContext.setCurrentSubmitDeductNo(currentManualDeductTaskDetailBo.getCurrentSubmitDeductNo());
            // 更新待扣款明细状态(状态、卡策略)
            manualDeductTaskRepository.updateManualDeductTaskDetail(currentManualDeductTaskDetailBo, manualDeductTaskContext.getCurrentDeductTag());
            log.debug("获取本轮扣款明细，requestSerial[{}]deductNo[{}], manualDeductTaskDetailBo：{}", manualDeductTaskContext.getRequestSerial(), manualDeductTaskContext.getDeductNo(), JSON.toJSONString(currentManualDeductTaskDetailBo));
        }
        return createSuccessProcessResult();
    }

    /**
     * 获取当前业务流程节点
     *
     * @return 当前业务流程节点枚举
     */
    @Override
    protected BizFlowNodeEnum getCurrentBizFlowNode() {
        return BizFlowNodeEnum.getCurrentDeductDetailProcess;
    }
}