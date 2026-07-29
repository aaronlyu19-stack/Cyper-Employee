package cn.caijiajia.repayfront.service.process;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.process.api.BaseBizFlowProcess;
import cn.caijiajia.repayfront.domain.bo.RefuseRepayInfoBo;
import cn.caijiajia.repayfront.domain.bo.RepayOrderBo;
import cn.caijiajia.repayfront.common.constant.BizFlowFactKeys;
import cn.caijiajia.repayfront.exception.RepayFrontBizException;
import cn.caijiajia.repayfront.service.impl.RepayCommonService;
import cn.caijiajia.repayfront.service.predicates.OrderStatusOfflineValidate;
import cn.caijiajia.repayfront.util.Logger;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Optional;

/**
 * 线下订单状态还款检查流程
 * <p>
 * 该类负责处理线下还款场景下的订单状态校验，主要检查项包括：
 * <ul>
 *   <li>订单状态是否允许线下还款</li>
 *   <li>黑暗期限制校验</li>
 *   <li>首期日还款限制校验</li>
 *   <li>其他线下还款特定的限制</li>
 * </ul>
 * 当校验失败时，将拒绝还款信息设置到订单中并结束流程。
 * </p>
 *
 * @author baizhaojun
 * @date 2020-12-10
 */
@Slf4j
@Service("orderStatusOfflineCheck")
public class OrderStatusOfflineCheckProcess extends BaseBizFlowProcess<RepayOrderBo> {

    @Autowired
    private OrderStatusOfflineValidate orderStatusValidate;

    @Autowired
    private RepayCommonService repayCommonService;

    private static final Logger logger = Logger.of(log);

    /**
     * 执行线下订单状态还款检查流程
     * <p>
     * 处理逻辑如下：
     * <ol>
     *   <li>调用线下订单状态校验器对还款订单进行校验</li>
     *   <li>如果校验通过，继续执行后续流程</li>
     *   <li>如果校验失败，捕获异常并处理：
     *     <ul>
     *       <li>记录命中的校验规则</li>
     *       <li>构建拒绝还款信息并设置到订单中</li>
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
        logger.debug(String.format("orderOfflineCheck process for orderNo %s .", repayOrderBo.getOrderNo()));
        try {
            orderStatusValidate.validate(repayOrderBo);
        } catch (RepayFrontBizException e) {
            Optional.ofNullable(repayCommonService.buildStackTraceBo(e)).ifPresent(stackTraceBo -> {
                String formatLog = String.format("orderNo: %s hits this rule %s.", repayOrderBo.getOrderNo(), stackTraceBo);
                logger.info(formatLog);
            });
            repayOrderBo.setRefuseRepayInfo(RefuseRepayInfoBo.builder().code(e.getCode()).msg(e.getMsg()).build());
            // 流程可以结束
            Map<String, Object> facts = processContext.getFacts();
            facts.put(BizFlowFactKeys.END_FLAG, BizFlowFactKeys.END_RESULT);
        }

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
