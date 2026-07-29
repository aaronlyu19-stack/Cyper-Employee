package cn.caijiajia.repayfront.service.process;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.process.api.BaseBizFlowProcess;
import cn.caijiajia.repayfront.domain.bo.RepayOrderBo;
import cn.caijiajia.repayfront.common.constant.BizFlowFactKeys;
import cn.caijiajia.repayfront.common.constant.Constants;
import cn.caijiajia.repayfront.service.IClearRepayService;
import cn.caijiajia.repayfront.util.Logger;
import com.google.common.base.Strings;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * 结清场景还款检查流程
 * <p>
 * 该类负责处理结清还款场景下的各项校验，包括：
 * <ul>
 *   <li>根据还款类型（批量还款/单笔还款）选择对应的结清还款服务</li>
 *   <li>执行具体的结清还款校验逻辑</li>
 *   <li>当存在拒绝的还款计划时，设置流程结束标识</li>
 * </ul>
 * </p>
 *
 * @author zengxiaojie
 * @date 2019/07/03
 */
@Slf4j
@Component
public class ClearRepayCheckProcess extends BaseBizFlowProcess<RepayOrderBo> {

    @Autowired
    private Map<String, IClearRepayService> clearRepayServiceMap;

    private static final Logger logger = Logger.of(log);

    /**
     * 执行结清还款检查流程
     * <p>
     * 处理逻辑如下：
     * <ol>
     *   <li>根据还款订单的还款类型（批量还款/单笔还款）选择对应的结清还款服务</li>
     *   <li>调用结清还款服务执行具体的校验逻辑</li>
     *   <li>如果校验后存在被拒绝的还款计划，设置流程结束标识以便终止后续流程</li>
     * </ol>
     * </p>
     *
     * @param processContext 流程上下文
     * @param repayOrderBo   还款订单业务对象
     * @return 流程执行结果，成功返回成功结果
     * @throws IllegalArgumentException 当无法确定使用哪个结清还款服务时抛出
     */
    @Override
    protected ProcessResult doProcess(ProcessContext<RepayOrderBo> processContext, RepayOrderBo repayOrderBo) {
        logger.debug(String.format("clearRepayCheck process for orderNo %s .", repayOrderBo.getOrderNo()));
        if (repayOrderBo.getRepayRule() != null) {
            String beanName = null;
            if (repayOrderBo.isMultiRepay()) {
                beanName = Constants.STRING_MULTI_CLEAR_REPAY_BEAN_NAME;
            } else if (repayOrderBo.isSingleRepay()) {
                beanName = Constants.STRING_SINGLE_CLEAR_REPAY_BEAN_NAME;
            }

            if (Strings.isNullOrEmpty(beanName)) {
                throw new IllegalArgumentException("The clearRepayService is invalid");
            }

            IClearRepayService clearRepayHandlerService = clearRepayServiceMap.get(beanName);
            clearRepayHandlerService.handler(repayOrderBo);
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
     * @return 流程节点名称，返回当前类的简单类名
     */
    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
