package cn.caijiajia.accountingoperation.bizflow.manualdeduct.submit;

import cn.caijiajia.accountingoperation.bizflow.manualdeduct.AbstractManualDeductBizFlowService;
import cn.caijiajia.accountingoperation.bizflow.manualdeduct.ManualDeductContext;
import cn.caijiajia.accountingoperation.bizflow.manualdeduct.ManualDeductDataRecordManage;
import cn.caijiajia.accountingoperation.constant.manualdeduct.BizFlowNodeEnum;
import cn.caijiajia.accountingoperation.constant.manualdeduct.Indicator;
import cn.caijiajia.accountingoperation.constant.manualdeduct.ManualDeductResultEnum;
import cn.caijiajia.accountingoperation.domain.ManualDeductDataRecord;
import cn.caijiajia.accountingoperation.domain.ManualDeductionFlow;
import cn.caijiajia.accountingoperation.service.manualdeduct.ManualDeductCommonService;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
/**
 * @program: accountingoperation-parent
 * @description: 甜橙等待扣款结果
 * @author: moruihai
 * @create: 2021-08-29 17:53
 **/

@Service("manualDeductTCJRWaitResultProcess")
@Slf4j
public class ManualDeductTCJRWaitResultProcess extends AbstractManualDeductBizFlowService<ManualDeductContext> {

    @Autowired
    private ManualDeductCommonService manualDeductCommonService;

    @Autowired
    private ManualDeductDataRecordManage manualDeductDataRecordManage;
    @Override
    public ProcessResult process(ProcessContext<ManualDeductContext> processContext, ManualDeductContext manualDeductContext) {
        List <String> tcjrSubmitList = manualDeductContext.getTcjrSubmitList();
        if(CollectionUtils.isEmpty(tcjrSubmitList)){
            return createSuccessProcessResult();
        }
        //快速结束流程，以免页面卡住
        if(Indicator.Y.name().equals(manualDeductContext.getFirstVisit())){
            manualDeductContext.setFirstVisit(Indicator.N.name());
            return createPausedProcessResult("等待查询TCJR结果");
        }
        List<ManualDeductDataRecord> manualDeductDataRecords = manualDeductDataRecordManage.queryManualDeductDataRecordByDeductExecNoList(tcjrSubmitList);
        manualDeductDataRecords = manualDeductDataRecords.stream()
                .filter(it -> !(ManualDeductResultEnum.valueOf(it.getHandleStatus()).isEnd())).collect(Collectors.toList());

        if(CollectionUtils.isEmpty(manualDeductDataRecords)){
            return createSuccessProcessResult();
        }
        tcjrSubmitList = manualDeductDataRecords.stream().map(ManualDeductDataRecord::getDeductExecNo).collect(Collectors.toList());
        List<ManualDeductionFlow> manualDeductionFlows = manualDeductDataRecordManage.queryManualDeductDataFlowByDeductExecNoList(tcjrSubmitList);
        Map<String, List<ManualDeductDataRecord>> manualDeductDataRecordMap = manualDeductDataRecords.stream().collect(Collectors.groupingBy(ManualDeductDataRecord::getDeductExecNo));
        Map<String, List<ManualDeductionFlow>> manualDeductFlowMap = manualDeductionFlows.stream().collect(Collectors.groupingBy(ManualDeductionFlow::getDeductExecNo));

        tcjrSubmitList.forEach(it ->{
            manualDeductCommonService.queryWithHoldResult(manualDeductDataRecordMap.get(it).get(0), manualDeductFlowMap.get(it).get(0));
        });

        List<ManualDeductDataRecord> manualDeductDataRecordNew = manualDeductDataRecordManage.queryManualDeductDataRecordByDeductExecNoList(tcjrSubmitList);

        if(CollectionUtils.isNotEmpty(manualDeductDataRecordNew) &&
                manualDeductDataRecordNew.stream().anyMatch(item -> !ManualDeductResultEnum.valueOf(item.getHandleStatus()).isEnd())){
            return createPausedProcessResult("需要重试查询TCJR结果");
        }
        return createSuccessProcessResult();

    }
    @Override
    protected BizFlowNodeEnum getCurrentBizFlowNode() {
        return BizFlowNodeEnum.manualDeductTCJRWaitResultProcess;
    }

}
