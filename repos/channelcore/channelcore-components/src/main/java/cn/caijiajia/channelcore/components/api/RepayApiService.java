package cn.caijiajia.channelcore.components.api;


import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.channelcore.components.common.BizFlowCommonExeService;
import cn.caijiajia.channelcore.components.common.LockUtil;
import cn.caijiajia.channelcore.components.domain.common.RepayOrderInfoBo;
import cn.caijiajia.channelcore.components.domain.common.RepayStagePlanInfoBo;
import cn.caijiajia.channelcore.components.domain.repay.RepayApplyBo;
import cn.caijiajia.channelcore.components.domain.repay.RepayApplyContext;
import cn.caijiajia.channelcore.components.domain.repay.RepayResultBo;
import cn.caijiajia.channelcore.components.domain.repay.RepayTrialBo;
import cn.caijiajia.channelcore.components.integration.loancore.LoanCoreProxy;
import cn.caijiajia.channelcore.components.integration.repayengine.RepayEngineProxy;
import cn.caijiajia.channelcore.components.service.repay.RepayCheckService;
import cn.caijiajia.channelcore.components.service.repay.RepayDbService;
import cn.caijiajia.channelcore.components.service.repay.RepayService;
import cn.caijiajia.channelcore.constants.GlobalConstants;
import cn.caijiajia.channelcore.constants.enums.BizSceneEnum;
import cn.caijiajia.channelcore.constants.enums.Indicator;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.RepayOrderStatusEnum;
import cn.caijiajia.channelcore.repository.entity.RepayOrder;
import cn.caijiajia.channelcore.resp.RepayIncomeOrderVo;
import cn.caijiajia.channelcore.utils.Checker;
import cn.caijiajia.channelcore.vo.DeductBillVo;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.EnumUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * <pre>
 * 还款动作相关服务
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/12/22
 */
@Slf4j
@Service
public class RepayApiService {

    @Autowired
    private RepayCheckService repayCheckService;

    @Autowired
    private BizFlowCommonExeService bizFlowCommonExeService;

    @Autowired
    private RepayDbService repayDbService;

    @Autowired
    private RepayService repayService;

    @Autowired
    private RepayEngineProxy repayEngineProxy;

    @Autowired
    private LoanCoreProxy loanCoreProxy;

    /**
     * 还款试算
     *
     * @param repayTrialBo repayTrialBo
     * @return RepayTrialBo
     */
    public RepayTrialBo repayTrial(RepayTrialBo repayTrialBo) {
        return repayService.repayTrial(repayTrialBo);
    }

    /**
     * 还款提交
     *
     * @param repayApplyBo repayApplyBo
     * @return RepayApplyBo
     */
    public RepayApplyBo repaySubmit(RepayApplyBo repayApplyBo) {
        return LockUtil.lock(buildLockKey(repayApplyBo), () -> handleRepaySubmit(repayApplyBo));
    }

    /**
     * 还款同步
     *
     * @param repayApplyBo repayApplyBo
     * @return RepayApplyBo
     */
    public RepayApplyBo repaySync(RepayApplyBo repayApplyBo) {
        return LockUtil.lock(buildLockKey(repayApplyBo), () -> handleRepaySync(repayApplyBo));
    }

    /**
     * 还款结果查询
     *
     * @param repayResultBo repayResultBo
     * @return RepayResultBo
     */
    public RepayResultBo repayResult(RepayResultBo repayResultBo) {

        List<RepayOrder> repayOrderList = repayDbService.listByChannelSerial(repayResultBo.getChannel(), repayResultBo.getBizSerial());

        RepayOrderStatusEnum repayOrderStatus = getRepayOrderStatus(repayOrderList);
        String message = RepayOrderStatusEnum.NOT_FOUND != repayOrderStatus ? repayOrderList.get(0).getMessage() : "交易不存在";
        Integer repaySuccessAmount = getRepaySuccessAmount(repayOrderStatus, repayOrderList);
        repayResultBo.refreshRepayResult(repayOrderStatus, repaySuccessAmount, null, message);
        DeductBillVo deductBillVo = repayEngineProxy.getDeductBillNo(repayResultBo.getBizSerial());
        repayResultBo.setDeductBillInfo(deductBillVo);
        return repayResultBo;
    }

    /**
     * 还款入账明细查询
     *
     * @param repayResultBo repayResultBo
     * @return RepayResultBo
     */
    public RepayResultBo repayIncome(RepayResultBo repayResultBo) {

        List<RepayOrder> repayOrderList = repayDbService.listByChannelSerial(repayResultBo.getChannel(), repayResultBo.getBizSerial());
        RepayOrderStatusEnum repayOrderStatus = getRepayOrderStatus(repayOrderList);
        Checker.checkFalseThrowSeverException(repayOrderStatus == RepayOrderStatusEnum.NOT_FOUND, ChannelBusinessErrorEnum.REPAY_ORDER_NOT_EXIST);
        String uid = repayOrderList.get(0).getUid();
        // 查询入账明细
        List<RepayIncomeOrderVo> repayIncomeOrderList = repayService.getRepayIncomeInfo(repayResultBo.getBizSerial(),uid);
        repayResultBo.setRepayIncomeOrderList(repayIncomeOrderList);
        return repayResultBo;
    }

    /**
     * 获取还款结果
     * <p>
     * 获取订单还款结果
     * </p>
     *
     * @param repayOrderList list
     * @return 订单还款结果
     */
    private Integer getRepaySuccessAmount(RepayOrderStatusEnum repayOrderStatus, List<RepayOrder> repayOrderList) {
        if (!RepayOrderStatusEnum.REPAY_SUCCESS.equals(repayOrderStatus) || CollectionUtils.isEmpty(repayOrderList)) {
            return null;
        }

        return repayOrderList.stream()
                .map(repayOrder -> {
                    String resultInfo = repayOrder.getResultInfo();
                    if (StringUtils.isNotBlank(resultInfo)) {
                        RepayResultBo repayResultBo = JSONObject.parseObject(resultInfo, RepayResultBo.class);
                        return repayResultBo.getRepaySuccessAmount();
                    }
                    return 0;
                })
                .mapToInt(Integer::intValue)
                .sum();
    }

    /**
     * 获取还款结果
     * 理论上所有订单还款状态相同，如果存在多种还款状态则应该当作处理中
     *
     * @param repayOrderList list
     * @return 订单还款状态
     */
    public RepayOrderStatusEnum getRepayOrderStatus(List<RepayOrder> repayOrderList) {
        if (CollectionUtils.isEmpty(repayOrderList)) {
            // 交易不存在
            return RepayOrderStatusEnum.NOT_FOUND;
        }

        // 订单还款状态，理论上所有订单还款状态相同
        Set<RepayOrderStatusEnum> repayOrderStatusEnumSet = repayOrderList.stream().map(repayOrder -> EnumUtils.getEnum(RepayOrderStatusEnum.class, repayOrder.getStatus())).filter(Objects::nonNull).collect(Collectors.toSet());
        return !CollectionUtils.isEmpty(repayOrderStatusEnumSet) && repayOrderStatusEnumSet.size() == 1 ? repayOrderStatusEnumSet.stream().findAny().get() : RepayOrderStatusEnum.PROCESSING;
    }

    /**
     * 构建分布式锁 key
     * 规则：channel + "_" + 还款申请流水号
     *
     * @param repayApplyBo repayApplyBo
     * @return 分布式锁key
     */
    private String buildLockKey(RepayApplyBo repayApplyBo) {
        String bizSerial = repayApplyBo.getBizSerial();
        String channel = repayApplyBo.getChannel();
        String channelPaymentId = StringUtils.join(channel, GlobalConstants.HYPHEN, bizSerial);
        return LockUtil.getLockKey(BizSceneEnum.REPAY, channelPaymentId);
    }

    /**
     * 执行还款申请
     *
     * @param repayApplyBo repayApplyBo
     * @return RepayApplyBo
     */
    private RepayApplyBo handleRepaySubmit(RepayApplyBo repayApplyBo) {
        // 参数校验-扣款单
        Checker.checkTrueThrowSeverException(repayApplyBo.getDeductBillInfoBo() != null,
                ChannelBusinessErrorEnum.PARAM_ERROR, "参数异常: 扣款单信息不能为空");

        // 幂等
        repayCheckService.repaySubmitIdempotent(repayApplyBo);

        // 执行业务流程处理，申请处理
        BizflowResp<RepayApplyContext> bizflowResp = runBizFlow(repayApplyBo);

        // 结果处理（对象的转换、异常的转换、统一的code）
        return handleBizFlowRes(bizflowResp);
    }

    /**
     * 执行同步申请
     *
     * @param repayApplyBo repayApplyBo
     * @return RepayApplyBo
     */
    private RepayApplyBo handleRepaySync(RepayApplyBo repayApplyBo) {
        // 基础非空校验
        Checker.checkTrueThrowSeverException(!CollectionUtils.isEmpty(repayApplyBo.getDeductBillBOList()),
                ChannelBusinessErrorEnum.PARAM_ERROR, "参数异常: 扣款单信息列表不能为空");
        Checker.checkTrueThrowSeverException(repayApplyBo.getRepayTotalAmount() != null,
                ChannelBusinessErrorEnum.PARAM_ERROR, "参数异常: 还款总金额不能为空");

        // 金额一致性校验 - 扣款单总金额必须等于还款总金额
        int deductTotalAmount = repayApplyBo.getDeductBillBOList().stream()
                .filter(Objects::nonNull)
                .mapToInt(deductBill -> deductBill.getDeductAmount() != null ? deductBill.getDeductAmount() : 0)
                .sum();
        Checker.checkTrueThrowSeverException(deductTotalAmount == repayApplyBo.getRepayTotalAmount(),
                ChannelBusinessErrorEnum.PARAM_ERROR,
                String.format("参数异常: 扣款单总金额(%d)与还款总金额(%d)不一致", deductTotalAmount, repayApplyBo.getRepayTotalAmount()));

        // 填充订单分期信息
        loanCoreProxy.fillOrdersInfo(repayApplyBo.getUid(), repayApplyBo.getRepayOrderInfoBoList());

        // 金额一致性校验 - 订单分期金额总和校验（如果有提供分期金额）
        validateOrderAmounts(repayApplyBo);

        // 幂等
        final RepayResultBo repayResultBo = repayCheckService.repaySyncIdempotent(repayApplyBo);
        if (repayResultBo != null) {
            repayApplyBo.setRepayResultBo(repayResultBo);
            return repayApplyBo;
        }

        // 执行业务流程处理，申请处理
        BizflowResp<RepayApplyContext> bizflowResp = runBizFlow(repayApplyBo);

        // 结果处理（对象的转换、异常的转换、统一的code）
        return handleBizFlowRes(bizflowResp);
    }

    /**
     * 处理业务流程结果
     *
     * @param bizflowResp 业务流程结果
     * @return RepayApplyBo
     */
    private RepayApplyBo handleBizFlowRes(BizflowResp<RepayApplyContext> bizflowResp) {
        Checker.checkTrueThrowSeverException(BizFlowStatus.SUCCESS.equals(bizflowResp.getResult()) || BizFlowStatus.PAUSED.equals(bizflowResp.getResult()),
                ChannelBusinessErrorEnum.SERVICE_ERROR, "bizflow提交失败：" + bizflowResp.getMessage());

        RepayApplyContext requestParam = bizflowResp.getRequestParam();
        return requestParam.getRepayApplyBo();
    }

    /**
     * 执行业务流程
     *
     * @param repayApplyBo repayApplyBo
     * @return BizflowResp
     */
    private BizflowResp<RepayApplyContext> runBizFlow(RepayApplyBo repayApplyBo) {
        RepayApplyContext repayApplyContext = new RepayApplyContext();
        repayApplyContext.init(repayApplyBo);
        return bizFlowCommonExeService.runBizFlowV5(BizSceneEnum.REPAY, repayApplyBo.getBizSerial(), repayApplyContext, null);
    }

    /**
     * 校验订单分期金额一致性
     * <p>如果订单分期中有提供金额，则校验分期金额总和是否等于还款总金额</p>
     *
     * @param repayApplyBo repayApplyBo
     */
    private void validateOrderAmounts(RepayApplyBo repayApplyBo) {
        if (CollectionUtils.isEmpty(repayApplyBo.getRepayOrderInfoBoList())) {
            return;
        }

        // 计算订单分期金额总和
        int orderTotalAmount = repayApplyBo.getRepayOrderInfoBoList().stream()
                .filter(Objects::nonNull)
                .flatMap(order -> {
                    if (CollectionUtils.isEmpty(order.getRepayStagePlanInfoBoList())) {
                        return java.util.stream.Stream.empty();
                    }
                    return order.getRepayStagePlanInfoBoList().stream();
                })
                .filter(Objects::nonNull)
                .filter(stage -> stage.getAmount() != null)
                .mapToInt(RepayStagePlanInfoBo::getAmount)
                .sum();

        // 如果订单分期中有提供金额，则校验金额一致性
        if (orderTotalAmount > 0) {
            Checker.checkTrueThrowSeverException(orderTotalAmount == repayApplyBo.getRepayTotalAmount(),
                    ChannelBusinessErrorEnum.PARAM_ERROR,
                    String.format("参数异常: 订单分期金额总和(%d)与还款总金额(%d)不一致", orderTotalAmount, repayApplyBo.getRepayTotalAmount()));
        }
    }
}
