package cn.caijiajia.fundcore.service.pipeline.asyn;

import cn.caijiajia.bankgateway.common.constant.StageOrderStatus;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.process.domain.BfFlowInfo;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.common.BfFlowService;
import cn.caijiajia.fundcore.service.fundcore.common.StageService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 国投放款异步流程
 */
@Slf4j
@Component
public class SdictktrustAsynProcess extends AutoNameProcess<LendTransBo> {

    @Autowired
    private BizFlowFactory bizFlowFactory;

    @Autowired
    private BfFlowService bfFlowService;

    @Autowired
    private StageService stageService;

    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        String bizSerial = lendTransBo.getLendForm().getStageOrderNo() + "_sdictktrust_lend_success";
        BfFlowInfo bfFlowInfo = bfFlowService.queryBfFlow(bizSerial, null);
        if(bfFlowInfo == null) {
            //上传影响件及授权书
            lendTransBo.setBizSupport(BizSupportEnum.CREDIT);
            bizFlowFactory.createBizFlow("fundcore_sdictktrust_lend_success", bizSerial, Maps.newHashMap(), lendTransBo);
        }else{
            //上传贷款合同、保证合同
            lendTransBo.setBizSupport(BizSupportEnum.LEND);
            StageOrder stageOrder = stageService.queryStageOrderByStageOrderNo(lendTransBo.getLendForm().getStageOrderNo());
            processContext.addFact(DecisionInputConstant.FACT_LEND_STATUS,
                    StageOrderStatus.LENDING.name().equals(stageOrder.getFundStatus()) ? StatusEnum.SUCCESS : StatusEnum.FAIL);
        }

        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
