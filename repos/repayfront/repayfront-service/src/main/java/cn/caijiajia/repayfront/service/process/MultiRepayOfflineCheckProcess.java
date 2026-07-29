package cn.caijiajia.repayfront.service.process;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.process.api.BaseBizFlowProcess;
import cn.caijiajia.repayfront.domain.bo.RefusedRepayPlanBo;
import cn.caijiajia.repayfront.domain.bo.RepayOrderBo;
import cn.caijiajia.repayfront.common.constant.BizFlowFactKeys;
import cn.caijiajia.repayfront.exception.RepayFrontBizException;
import cn.caijiajia.repayfront.service.impl.RepayCommonService;
import cn.caijiajia.repayfront.service.predicates.MultiRepayValidate;
import cn.caijiajia.repayfront.util.Logger;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 多分期订单线下还款检查流程
 * <p>
 * 该类负责处理多分期订单的线下还款校验，主要功能包括：
 * <ul>
 *   <li>遍历还款订单中的所有分期计划</li>
 *   <li>对每个分期计划执行多分期还款校验逻辑</li>
 *   <li>收集校验失败的分期计划及原因</li>
 *   <li>设置流程结束标识，终止后续流程</li>
 * </ul>
 * </p>
 *
 * @author baizhaojun
 * @date 2020-12-10
 */
@Slf4j
@Service("multiOfflineCheck")
public class MultiRepayOfflineCheckProcess extends BaseBizFlowProcess<RepayOrderBo> {

    @Autowired
    private RepayCommonService repayCommonService;

    @Autowired
    private MultiRepayValidate multiRepayValidate;

    private static final Logger logger = Logger.of(log);

    /**
     * 执行多分期订单线下还款检查流程
     * <p>
     * 处理逻辑如下：
     * <ol>
     *   <li>遍历还款订单中的所有分期计划</li>
     *   <li>为每个分期计划设置还款规则、逾期次数等上下文信息</li>
     *   <li>调用多分期还款校验器对每个分期进行校验</li>
     *   <li>捕获校验异常，将校验失败的分期计划及原因收集到拒绝列表中</li>
     *   <li>设置流程结束标识，使业务流程在此节点结束</li>
     * </ol>
     * </p>
     *
     * @param processContext 流程上下文
     * @param repayOrderBo   还款订单业务对象
     * @return 流程执行结果，成功返回成功结果
     */
    @Override
    protected ProcessResult doProcess(ProcessContext<RepayOrderBo> processContext, RepayOrderBo repayOrderBo) {
        logger.debug(String.format("multiRepayCheck process for orderNo %s .", repayOrderBo.getOrderNo()));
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

        // 流程可以结束
        Map<String, Object> facts = processContext.getFacts();
        facts.put(BizFlowFactKeys.END_FLAG, BizFlowFactKeys.END_RESULT);

        return BaseBizFlowProcess.createSuccessProcessResult();
    }

    /**
     * 获取流程节点名称
     *
     * @return 流程节点名称，返回当前类的简单类名
     */
    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
