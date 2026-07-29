package cn.caijiajia.fundcore.service.standard.lend;

import cn.caijiajia.bankgateway.common.constant.StageOrderLifeCycleStatusEnum;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.fundcore.annotation.SupportBizFlowStatus;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.service.fundcore.common.RedisSerivce;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.factory.OperatorDataBaseFactory;
import cn.caijiajia.fundcore.service.fundcore.order.impl.CommonOrderQueryService;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import cn.caijiajia.fundcore.service.standard.BizFlowFactsConstants;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

import static cn.caijiajia.fundcore.service.standard.constant.StandardProcessConstant.LEND_REDIS_SUFFIX;

@Slf4j
@Service
@SupportBizFlowStatus(value = StageOrderLifeCycleStatusEnum.LEND_COMPLETE)
public class FundStandardLendFinishProcess extends AbstractStandardBizFlowProcess<LendTransBo> {

    @Autowired
    private OperatorDataBaseFactory operatorDataBaseFactory;
    @Autowired
    private CommonOrderQueryService commonOrderQueryService;
    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private RedisSerivce redisService;


    @Override
    protected ProcessResult doProcessAction(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        try {
            //  放款查询接口中保存lpr及资金成本费率（年）
            operatorDataBaseFactory.findConcreteService(lendTransBo.getBank()).doAfterLendFinish(processContext);
            //设置阶段为放款后
            Map<String, Object> facts = processContext.getFacts();
            facts.put(BizFlowFactsConstants.TIME_PHASE_KEY, BizFlowFactsConstants.AFTER);
            if (lendTransBo.isUltraOrderFixProcess() && lendTransBo.isLightOrderFixProcess()) {
                StageOrder order = stageOrderService.getStageOrderByStageOrderNo(lendTransBo.getStageOrderNo());
                commonOrderQueryService.syncBankStageOrderBo(order);
            }
            String redisKey = String.join("_", lendTransBo.getBizSerial(), LEND_REDIS_SUFFIX);
            redisService.delete(new String[]{redisKey});

            return createSuccessProcessResult();
        }catch (Exception e){
            return ProcessResult.builder().processExecStatus(BizFlowStatus.PAUSED).build();
        }
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
