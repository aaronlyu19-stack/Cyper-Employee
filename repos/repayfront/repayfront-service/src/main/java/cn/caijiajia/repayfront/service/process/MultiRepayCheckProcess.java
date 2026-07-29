package cn.caijiajia.repayfront.service.process;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.process.api.BaseBizFlowProcess;
import cn.caijiajia.repayfront.common.constant.BizFlowFactKeys;
import cn.caijiajia.repayfront.domain.bo.RefusedRepayPlanBo;
import cn.caijiajia.repayfront.domain.bo.RepayOrderBo;
import cn.caijiajia.repayfront.exception.RepayFrontBizException;
import cn.caijiajia.repayfront.service.impl.RepayCommonService;
import cn.caijiajia.repayfront.service.predicates.MultiRepayValidate;
import cn.caijiajia.repayfront.util.Logger;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Created by zengxiaojie on 2019/07/03.
 * 一笔订单多个分期还款场景还款检查
 */
@Slf4j
@Service
public class MultiRepayCheckProcess extends BaseBizFlowProcess<RepayOrderBo> {

    @Autowired
    private RepayCommonService repayCommonService;

    @Autowired
    private MultiRepayValidate multiRepayValidate;

    private static final Logger logger = Logger.of(log);

    @Override
    protected ProcessResult doProcess(ProcessContext<RepayOrderBo> processContext, RepayOrderBo repayOrderBo) {
        logger.info(String.format("multiRepayCheck process for orderNo %s .", repayOrderBo.getOrderNo()));
        if (repayOrderBo.getRepayRule() != null) {
            List<RefusedRepayPlanBo> refusedRepayPlanBos = Lists.newArrayList();

            repayOrderBo.getRepayPlanBoList().forEach(stagePlanBo -> {
                stagePlanBo.setRepayRule(repayOrderBo.getRepayRule());
                stagePlanBo.setExceedCnt(repayOrderBo.getExceedCnt());
                stagePlanBo.setInputFirstStagePlanNo(repayOrderBo.getFirstStagePlanNo());
                stagePlanBo.setInputStagePlanTotal(repayOrderBo.getRepayPlanBoList().size());
                try {
                    multiRepayValidate.validate(stagePlanBo);
                } catch (RepayFrontBizException e) {

                    Optional.ofNullable(repayCommonService.buildStackTraceBo(e)).ifPresent(stackTraceBo -> {
                        logger.info(String.format("orderNo: %s  planNo: %s hits this rule %s.", repayOrderBo.getOrderNo(), stagePlanBo.getStagePlanNo(), stackTraceBo));
                    });

                    RefusedRepayPlanBo refusedRepayPlanBo = RefusedRepayPlanBo.builder()
                            .planNo(stagePlanBo.getStagePlanNo())
                            .code(e.getCode())
                            .msg(e.getMsg())
                            .build();

                    refusedRepayPlanBos.add(refusedRepayPlanBo);
                }

            });

            repayOrderBo.setRefusedRepayPlanList(refusedRepayPlanBos);
        }
        if(CollectionUtils.isNotEmpty(repayOrderBo.getRefusedRepayPlanList())){
            // 流程可以结束
            Map<String, Object> facts = processContext.getFacts();
            facts.put(BizFlowFactKeys.END_FLAG, BizFlowFactKeys.END_RESULT);
        }

        return super.createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
