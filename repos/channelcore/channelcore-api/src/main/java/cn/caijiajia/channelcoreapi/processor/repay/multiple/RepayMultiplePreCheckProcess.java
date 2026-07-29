package cn.caijiajia.channelcoreapi.processor.repay.multiple;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.aop.framework.AopContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.google.common.collect.Lists;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.channelcoreapi.config.RepayConfig;
import cn.caijiajia.channelcoreapi.constants.Indicator;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.domain.loan.StageOrderBO;
import cn.caijiajia.channelcoreapi.domain.repay.RepayCheckResultBO;
import cn.caijiajia.channelcoreapi.domain.repay.RepayMultipleSubmitBO;
import cn.caijiajia.channelcoreapi.domain.repay.RepayMultipleSubmitBO.RepayMultipleOrderBO;
import cn.caijiajia.channelcoreapi.domain.repay.RepayMultipleSubmitBO.RepayOrderStagePlanBO;
import cn.caijiajia.channelcoreapi.exception.ApiBizException;
import cn.caijiajia.channelcoreapi.service.repay.RepayCheckService;
import cn.caijiajia.channelcoreapi.util.ValidateUtil;

/**
 * 还款检查处理
 * 渠道维度、账务维度校验
 *
 * @author wuqingwu
 * @create 2025/02/13 19:20
 */
@Service
public class RepayMultiplePreCheckProcess extends BaseRepayMultipleSubmitProcess {

    @Autowired
    private RepayCheckService repayCheckService;

    @Override
    public ProcessResult process(ProcessContext<RepayMultipleSubmitContext> processContext, RepayMultipleSubmitContext bizData) {
        super.loadCheck(bizData);
        final RepayMultipleSubmitBO repayMultipleSubmitBO = bizData.getRepayMultipleSubmitBO();
        final List<RepayMultipleOrderBO> repayMultipleOrder = repayMultipleSubmitBO.getRepayMultipleOrder();
        final List<StageOrderBO> stageOrderBO = bizData.getStageOrderBO();
        final List<StageOrderBO> newStageOrder = new ArrayList<StageOrderBO>(15);
        ValidateUtil.checkArgument(CollectionUtils.isNotEmpty(repayMultipleOrder), ResponseEnum.REPAY_CHECK_NOT_PASS, "多笔还款请求参数不合法");
        if (Indicator.isTrue(repayMultipleSubmitBO.getQueryStageOrder())) {
            ValidateUtil.checkArgument(CollectionUtils.isNotEmpty(stageOrderBO), ResponseEnum.REPAY_CHECK_NOT_PASS,"还款请求关联不到分期计划");
        }
        repayMultipleOrder.forEach(order -> {
            StageOrderBO stageOrderO = Optional.ofNullable(stageOrderBO).map(list->{
                return list.stream().filter(stageOr -> stageOr.getOrderNo().equals(order.getOrderNo())).findFirst().orElse(null);
            }).orElse(null);
            if (Indicator.isTrue(repayMultipleSubmitBO.getQueryStageOrder())) {
                ValidateUtil.checkArgument(stageOrderO != null, ResponseEnum.REPAY_CHECK_NOT_PASS,"还款请求关联不到分期计划");
            }
            // 计算还款期数
            List<RepayOrderStagePlanBO> stages = Optional.ofNullable(order.getStages()).map(stageList -> {
                return stageList.stream().filter(plan -> plan.getStageNo() != null).collect(Collectors.toList());
            }).orElse(Lists.newArrayList());
            // 提前结清情况下把未还分期号找到
            if (Indicator.isTrue(repayMultipleSubmitBO.getEarlySettle()) && stageOrderO != null) {
                stages = stageOrderO.getStagePlanBos().stream().filter(stagePlanBO -> stagePlanBO.getUnpaidAmount() > 0)
                        .map(plan->{
                            return new RepayOrderStagePlanBO().setStageNo(plan.getStageNo());
                        }).collect(Collectors.toList());
            }
            order.setStages(stages);
            List<Integer> stagesFinalList = stages.stream().map(RepayOrderStagePlanBO::getStageNo).collect(Collectors.toList());
            //渠道维度检查
            RepayCheckResultBO repayChanelCheckResult = repaySubmitChanelCheck(repayMultipleSubmitBO, stageOrderO, stagesFinalList, bizData.getRepayConfig());
            resultCheck(repayChanelCheckResult);
            //账务维度检查
            RepayCheckResultBO repayLoanCheckResult = repaySubmitLoanCheck(repayMultipleSubmitBO, stageOrderO, stagesFinalList, bizData.getRepayConfig());
            resultCheck(repayLoanCheckResult);
            if (Indicator.isTrue(repayMultipleSubmitBO.getQueryStageOrder())) {
              // 最终过滤实际期数
               stageOrderO.setStagePlanBos(stageOrderO.getStagePlanBos().stream().filter(item -> stagesFinalList.contains(item.getStageNo())).collect(Collectors.toList()));
               newStageOrder.add(stageOrderO);
            }
        });
        bizData.setStageOrderBO(newStageOrder);
        return createSuccessProcessResult();
    }

    /**
     * 渠道维度还款检查-还款提交场景
     *
     * @param stageOrderBo  订单信息
     * @param repaySubmitBO 还款对象
     * @param repayConfig   还款配置
     * @return 检查结果
     */
    public RepayCheckResultBO repaySubmitChanelCheck(RepayMultipleSubmitBO repayMultipleSubmitBO, StageOrderBO stageOrderBo, List<Integer> stages, RepayConfig repayConfig) {
        return repayCheckService.repayChanelCheck(stageOrderBo, stages, repayConfig);
    }

    /**
     * 账务维度还款检查，调用repayfront进行检查-还款提交场景
     *
     * @param repaySubmitBO 还款对象
     * @param stageOrderBO  订单信息
     * @return 检查结果
     */
    public RepayCheckResultBO repaySubmitLoanCheck(RepayMultipleSubmitBO repayMultipleSubmitBO, StageOrderBO stageOrderBO, List<Integer> stages, RepayConfig repayConfig) {
        return repayCheckService.repayLoanCheck(repayMultipleSubmitBO.getRepaySerial(), stageOrderBO, repayConfig, stages);
    }

    /**
     * 检查结果处理
     *
     * @param repayChanelCheckResult 检查结果
     */
    private void resultCheck(RepayCheckResultBO repayChanelCheckResult) {
        if (BooleanUtils.isNotTrue(repayChanelCheckResult.getCheckResult())) {
            throw new ApiBizException(ResponseEnum.REPAY_CHECK_NOT_PASS.getCode(),
                    StringUtils.isNotBlank(repayChanelCheckResult.getMsg()) ? repayChanelCheckResult.getMsg() : ResponseEnum.REPAY_CHECK_NOT_PASS.getMsg());
        }
    }

    @Override
    public String getName() {
        return "还款检查处理";
    }
}
