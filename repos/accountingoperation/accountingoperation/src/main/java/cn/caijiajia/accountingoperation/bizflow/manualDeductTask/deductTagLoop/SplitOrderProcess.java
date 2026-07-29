package cn.caijiajia.accountingoperation.bizflow.manualDeductTask.deductTagLoop;

import cn.caijiajia.accountingoperation.bizflow.manualDeductTask.ManualDeductTaskContext;
import cn.caijiajia.accountingoperation.bizflow.manualdeduct.AbstractManualDeductBizFlowService;
import cn.caijiajia.accountingoperation.bo.manualdeduct.DeductDetailBo;
import cn.caijiajia.accountingoperation.common.bo.manualdeduction.SplitFactBo;
import cn.caijiajia.accountingoperation.constant.manualdeduct.BizFlowNodeEnum;
import cn.caijiajia.accountingoperation.repository.ManualDeductTaskRepository;
import cn.caijiajia.accountingoperation.service.manualdeduct.ManualDeductTaskService;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * @Author: Xia Yu
 * @Description: 拆单
 * @Date:Create: in 2024/4/7 14:58
 */
@Service("splitOrderProcess")
@Slf4j
public class SplitOrderProcess extends AbstractManualDeductBizFlowService<ManualDeductTaskContext> {

    @Autowired
    private ManualDeductTaskService manualDeductTaskService;

    @Autowired
    private ManualDeductTaskRepository manualDeductTaskRepository;

    @Override
    public ProcessResult process(ProcessContext<ManualDeductTaskContext> processContext, ManualDeductTaskContext manualDeductTaskContext) {
        log.info("requestSerial[{}]deductNo[{}], 开始执行拆单", manualDeductTaskContext.getRequestSerial(), manualDeductTaskContext.getDeductNo());
        List<DeductDetailBo> splitDeductDetails= manualDeductTaskService.splitDeductDetail(manualDeductTaskContext);
        manualDeductTaskContext.setSplitDeductDetails(splitDeductDetails);
        // 获取需要拆单的订单，为提交re做准备
        Map<String,SplitFactBo> splitFactBoMap = manualDeductTaskService.getSplitFactBosMap(splitDeductDetails);
        manualDeductTaskContext.setSplitFactBoMap(splitFactBoMap);
        // 更新数据库
        manualDeductTaskRepository.updateManualDeductTask(manualDeductTaskContext.getManualDeductTaskBo(), splitDeductDetails);
        return createSuccessProcessResult();
    }

    @Override
    protected BizFlowNodeEnum getCurrentBizFlowNode() {
        return BizFlowNodeEnum.splitOrderProcess;
    }
}
