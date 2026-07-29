package cn.caijiajia.repayfront.service.process;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.process.api.BaseBizFlowProcess;
import cn.caijiajia.repayfront.common.vo.ErrorResponseConstants;
import cn.caijiajia.repayfront.domain.bo.RefuseRepayInfoBo;
import cn.caijiajia.repayfront.domain.bo.RepayOrderBo;
import cn.caijiajia.repayfront.common.constant.BizFlowFactKeys;
import cn.caijiajia.repayfront.exception.RepayFrontBizException;
import cn.caijiajia.repayfront.service.impl.RepayCommonService;
import cn.caijiajia.repayfront.service.predicates.OrderStatusValidate;
import cn.caijiajia.repayfront.util.Logger;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 订单状态还款检查流程
 * <p>
 * 该类负责处理还款前的订单状态校验，主要检查项包括：
 * <ul>
 *   <li>订单状态是否允许还款</li>
 *   <li>黑暗期限制校验</li>
 *   <li>首期日还款限制校验</li>
 *   <li>非最后还款日结清限制校验</li>
 * </ul>
 * 当校验失败时，将失败信息添加到拒绝列表并结束流程。
 * </p>
 *
 * @author zengxiaojie
 * @date 2019/07/03
 */
@Slf4j
@Component
public class OrderStatusCheckProcess extends BaseBizFlowProcess<RepayOrderBo> {

    @Autowired
    private OrderStatusValidate orderStatusValidate;

    @Autowired
    private RepayCommonService repayCommonService;

    private static final Logger logger = Logger.of(log);

    /**
     * 执行订单状态还款检查流程
     * <p>
     * 处理逻辑如下：
     * <ol>
     *   <li>调用订单状态校验器对还款订单进行校验</li>
     *   <li>如果校验通过，继续执行后续流程</li>
     *   <li>如果校验失败，捕获异常并处理：
     *     <ul>
     *       <li>记录命中的校验规则</li>
     *       <li>构建拒绝还款信息</li>
     *       <li>对于"非最后还款日结清"错误，仅将最后一期添加到拒绝列表</li>
     *       <li>对于其他错误，将所有分期添加到拒绝列表</li>
     *       <li>设置流程结束标识</li>
     *     </ul>
     *   </li>
     * </ol>
     * </p>
     *
     * @param processContext 流程上下文
     * @param repayOrderBo   还款订单业务对象
     * @return 流程执行结果，成功返回成功结果
     */
    @Override
    protected ProcessResult doProcess(ProcessContext<RepayOrderBo> processContext, RepayOrderBo repayOrderBo) {
        logger.debug(String.format("orderStatusCheck process for orderNo %s .", repayOrderBo.getOrderNo()));
        try {
            orderStatusValidate.validate(repayOrderBo);
        } catch (RepayFrontBizException e) {
            Optional.ofNullable(repayCommonService.buildStackTraceBo(e)).ifPresent(stackTraceBo -> {
                String formatLog = String.format("orderNo: %s hits this rule %s.", repayOrderBo.getOrderNo(), stackTraceBo);
                logger.info(formatLog);
            });

            RefuseRepayInfoBo refuseRepayInfoBo = RefuseRepayInfoBo.builder()
                    .code(e.getCode())
                    .msg(e.getMsg())
                    .build();
            if(ErrorResponseConstants.NOT_LAST_REPAYMENT_DATE_SETTLE_NOT_SUPPORT.getCode() == e.getCode()){
                RepayOrderBo reBuildRepayOrder = JSONObject.parseObject(JSON.toJSONString(repayOrderBo), RepayOrderBo.class);
                reBuildRepayOrder.setRepayPlanBoList(
                        reBuildRepayOrder.getRepayPlanBoList().stream().filter(item -> item.getStageTotal().equals(item.getStageNo())).collect(Collectors.toList()));
                repayCommonService.addStagePlanToRefuse(reBuildRepayOrder, refuseRepayInfoBo);
                repayOrderBo.setRefusedRepayPlanList(reBuildRepayOrder.getRefusedRepayPlanList());
            }else {
                repayCommonService.addStagePlanToRefuse(repayOrderBo, refuseRepayInfoBo);
            }
            // 流程可以结束
            Map<String, Object> facts = processContext.getFacts();
            facts.put(BizFlowFactKeys.END_FLAG, BizFlowFactKeys.END_RESULT);
        }

        return super.createSuccessProcessResult();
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
