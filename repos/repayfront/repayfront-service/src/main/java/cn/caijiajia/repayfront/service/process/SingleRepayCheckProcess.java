package cn.caijiajia.repayfront.service.process;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.process.api.BaseBizFlowProcess;
import cn.caijiajia.repayfront.common.constant.BizFlowFactKeys;
import cn.caijiajia.repayfront.domain.bo.RefusedRepayPlanBo;
import cn.caijiajia.repayfront.domain.bo.RepayOrderBo;
import cn.caijiajia.repayfront.exception.RepayFrontBizException;
import cn.caijiajia.repayfront.service.impl.RepayCommonService;
import cn.caijiajia.repayfront.service.predicates.SingleRepayValidate;
import cn.caijiajia.repayfront.util.DateUtil;
import cn.caijiajia.repayfront.util.Logger;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 单期场景还款检查流程
 * <p>
 * 该类负责处理单期还款场景下的分期计划校验，主要功能包括：
 * <ul>
 *   <li>遍历还款订单中的所有分期计划</li>
 *   <li>为每个分期计划设置还款规则、产品类型、对资结清状态等上下文信息</li>
 *   <li>计算分期计划应还款日与当前日期的天数差</li>
 *   <li>对每个分期计划执行单期还款校验逻辑</li>
 *   <li>收集校验失败的分期计划及原因</li>
 *   <li>当存在校验失败的分期时，设置流程结束标识</li>
 * </ul>
 * </p>
 *
 * @author zengxiaojie
 * @date 2019/07/03
 */
@Slf4j
@Component
public class SingleRepayCheckProcess extends BaseBizFlowProcess<RepayOrderBo> {

    @Autowired
    private RepayCommonService repayCommonService;

    @Autowired
    private SingleRepayValidate singleRepayValidate;

    private static final Logger logger = Logger.of(log);

    /**
     * 执行单期场景还款检查流程
     * <p>
     * 处理逻辑如下：
     * <ol>
     *   <li>检查还款订单的还款规则是否存在</li>
     *   <li>遍历还款订单中的所有分期计划：
     *     <ul>
     *       <li>为分期计划设置还款规则和产品类型</li>
     *       <li>设置当前分期的对资结清状态</li>
     *       <li>计算应还款日与当前日期的天数差</li>
     *       <li>调用单期还款校验器对分期进行校验</li>
     *       <li>捕获校验异常，记录命中的规则信息</li>
     *       <li>将校验失败的分期计划及原因收集到拒绝列表中</li>
     *     </ul>
     *   </li>
     *   <li>如果存在校验失败的分期，设置流程结束标识</li>
     * </ol>
     * </p>
     *
     * @param processContext 流程上下文
     * @param repayOrderBo   还款订单业务对象
     * @return 流程执行结果，成功返回成功结果
     */
    @Override
    protected ProcessResult doProcess(ProcessContext<RepayOrderBo> processContext, RepayOrderBo repayOrderBo) {
        logger.debug(String.format("singleRepayCheck process for orderNo %s .", repayOrderBo.getOrderNo()));
        if (repayOrderBo.getRepayRule() != null) {

            List<RefusedRepayPlanBo> refusedRepayPlanBos = Lists.newArrayList();
            repayOrderBo.getRepayPlanBoList().forEach(stagePlanBo -> {
                stagePlanBo.setRepayRule(repayOrderBo.getRepayRule());
                stagePlanBo.setProductType(repayOrderBo.getProductType());
                // 设置当前分期的对资结清状态
                stagePlanBo.setFundPayOff(BooleanUtils.isTrue(repayOrderBo.getExistFundPayOffStagePlan()));
                // 应还款日 与 当前日期相差天数
                int days = DateUtil.daysBetween(DateUtil.getStartDateTimeOfDay(new Date()), stagePlanBo.getRepaymentDate());
                stagePlanBo.setDays(days);

                try {
                    singleRepayValidate.validate(stagePlanBo);
                } catch (RepayFrontBizException e) {
                    Optional.ofNullable(repayCommonService.buildStackTraceBo(e)).ifPresent(stackTraceBo -> {
                        String formatLog = String.format("orderNo: %s  planNo: %s hits this rule %s.", repayOrderBo.getOrderNo(), stagePlanBo.getStagePlanNo(), stackTraceBo);
                        logger.info(formatLog);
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

    /**
     * 获取流程节点名称
     *
     * @return 流程节点名称，返回当前类的简单���名
     */
    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
