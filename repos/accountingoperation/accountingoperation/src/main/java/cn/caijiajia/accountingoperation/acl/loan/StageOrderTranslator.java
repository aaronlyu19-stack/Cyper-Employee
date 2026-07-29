package cn.caijiajia.accountingoperation.acl.loan;

import cn.caijiajia.accountbalance.common.constant.LimitDeductTypeEnum;
import cn.caijiajia.accountingoperation.bo.recreate.RecreateOrderNoBo;
import cn.caijiajia.accountingoperation.bo.recreate.RecreateRemoteBo;
import cn.caijiajia.accountingoperation.repository.order.rebuild.RebuildOrderRepository;
import cn.caijiajia.accountingoperation.service.ADFunctions;
import cn.caijiajia.accountingoperation.service.DelegatorBuildService;
import cn.caijiajia.accountingoperation.service.recreate.RecreateIntegrationService;
import cn.caijiajia.accountingoperation.util.BeanCopyUtil;
import cn.caijiajia.accountingoperation.util.BeanValidationUtil;
import cn.caijiajia.accountingoperation.util.Checker;
import cn.caijiajia.feignclient.LoanFeignClient;
import cn.caijiajia.loan.common.constants.OrderTypeEnum;
import cn.caijiajia.loan.common.req.order.*;
import cn.caijiajia.loan.proxy.LoanFeignClientProxy;
import cn.caijiajia.loanutil.bo.BankStageOrderBo;
import cn.caijiajia.loanutil.bo.BankStagePlanBo;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.riskaccountengine.common.constant.AccountOperationTypeEnum;
import cn.caijiajia.riskaccountengine.common.req.UpdateAvailableLimitReq;
import cn.caijiajia.riskaccountengine.common.resp.BalanceResp;
import cn.caijiajia.riskaccountengine.feignclient.CreditAccountFeignClient;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * @author wuyichao
 */
@Slf4j
@Service
public class StageOrderTranslator {

    @Autowired
    private BeanValidationUtil beanValidationUtil;

    @Autowired
    private CreditAccountFeignClient creditAccountFeignClient;

    @Autowired
    private RebuildOrderRepository rebuildOrderRepository;

    @Autowired
    private DelegatorBuildService delegatorBuildService;

    @Autowired
    private LoanFeignClientProxy loanFeignClientProxy;

    @Autowired
    private ADFunctions adFunctions;

    @Autowired
    private RecreateIntegrationService integrationService;

    public StageOrder getStageOrder(String uid, String orderNo, Boolean includePlan) {
        GetStageOrdersReq getStageOrdersReq = GetStageOrdersReq.builder()
                .uid(uid)
                .orderNo(orderNo)
                .includePlan(includePlan)
                .build();

        GetStageOrdersResp orders = delegatorBuildService.getOrders(getStageOrdersReq);
        OrderInfo orderInfo = orders.getOrderInfoList().get(0);
        return OrderInfoAdapter.toStageOrder(orderInfo);
    }

    /**
     * 暂时的实现补订单的方法，强制创建出订单，假如客户额度不足的话，会先进行
     * 调增额度，然后调减额度完成创建订单
     * 1. 调用创建订单过程当中的错误重试
     *
     * @param context 创建订单的上下文参数，需要通过校验
     * @return 新建的订单信息
     */
    public Optional<StageOrder> createOrderFrom(CreateOrderContext context) {
        CreateOrderReq createOrderReq = null;
        UpdateAvailableLimitReq updateAvailableLimitReq = null;
        try {
            beanValidationUtil.validate(context);

            StageOrder stageOrder = context.getStageOrder();

            createOrderReq = buildTryCreateReq(context, stageOrder);

            String newOrderNo = loanFeignClientProxy.tryCreateOrder(createOrderReq).getOrderNo();

            //创建额度扣减对象
            updateAvailableLimitReq = buildTryDeductLimitReq(context, stageOrder);
            //try额度扣减
            BalanceResp balanceResp =creditAccountFeignClient.tryDeductAvailableLimit(updateAvailableLimitReq);
            if (balanceResp == null) {
                throw new CjjServerException(500, "try扣减额度返回异常");
            }

            // try之后先保存订单号
            rebuildOrderRepository.updateRebuildOrderNo(context.getRebuildOrderId(), newOrderNo);

            BankStageOrderBo bankStageOrderBo = toExchangeBankStageOrderBo(context.getOrderInfo(), newOrderNo);

            ConfirmCreateOrderReq confirmCreateOrderReq = ConfirmCreateOrderReq.builder()
                    .orderNo(newOrderNo)
                    .isLoanPay(false)
                    .bankStageOrderBo(bankStageOrderBo)
                    .assetId(context.getAssetId())
                    .lendDate(context.getFirstInterestDate())
                    .creationSerial(context.getCreationSerial())
                    .build();

            TransResultStatus transResultStatus = loanFeignClientProxy.confirmCreateOrder(newOrderNo, confirmCreateOrderReq);

            if (transResultStatus.equals(TransResultStatus.SUCCESS)) {
                //confirm额度扣减
                creditAccountFeignClient.confirmDeductAvailableLimit(context.getCreationSerial());

                StageOrder newStageOrder = getStageOrder(stageOrder.getUid(), newOrderNo, true);

                RecreateRemoteBo remoteBo = integrationService.leRebuild(stageOrder.getUid(),
                        stageOrder.getOrderNo(), newStageOrder.getOrderNo(), createOrderReq.getCusOrderNo());
                Checker.checkArgument(remoteBo != null && remoteBo.isSuccess(), remoteBo.getMessage());
                return Optional.of(newStageOrder);
            } else {
                return Optional.empty();
            }
        } catch (Exception e) {
            if (createOrderReq != null) {
                CancelOrderReq cancelOrderReq = CancelOrderReq.builder()
                        .isLoanPay(false)
                        .creationSerial(createOrderReq.getCreationSerial())
                        .build();
                delegatorBuildService.cancelCreateOrder(cancelOrderReq);
            }

            //cancle额度扣减
            creditAccountFeignClient.cancelDeductAvailableLimit(context.getCreationSerial());

            log.error(String.format("recreateOrderFailed, %s", JSON.toJSONString(context)), e);
            return Optional.empty();
        }
    }

    /**
     * 凭借部分资方confirm时所需的分期明细(目前只有haier)
     *
     * @param orderInfo
     * @param newOrderNo
     * @return
     */
    private static BankStageOrderBo toExchangeBankStageOrderBo(OrderInfo orderInfo, String newOrderNo) {
        if (orderInfo == null) {
            return null;
        }
        List<BankStagePlanBo> stagePlans = orderInfo.getPlanInfoList().stream().map(planInfo -> {
            BankStagePlanBo bankStagePlanBo = new BankStagePlanBo();
            bankStagePlanBo.setStagePlanNo(planInfo.getStagePlanNo());
            bankStagePlanBo.setStageNo(planInfo.getStageNo());
            bankStagePlanBo.setPrincipal(planInfo.getPrincipal());
            bankStagePlanBo.setStageOrderNo(orderInfo.getOrderNo());
            bankStagePlanBo.setInterest(planInfo.getFee());
            bankStagePlanBo.setTotalAmount(planInfo.getAmount());
            bankStagePlanBo.setRepayDate(planInfo.getRepaymentDate());
            return bankStagePlanBo;
        }).collect(Collectors.toList());

        return BankStageOrderBo.builder()
                .principal(orderInfo.getPrincipal())
                .uid(orderInfo.getUid())
                .bank(orderInfo.getBank())
                .accountNo(orderInfo.getAccountNo())
                .orderNo(newOrderNo)
                .totalStage(orderInfo.getStage())
                .businessType(orderInfo.getBusinessType())
                .stagePlans(stagePlans)
                .build();
    }

    /**
     * 创建try扣减额度req
     * @param context
     * @param stageOrder
     * @return
     */
    private UpdateAvailableLimitReq buildTryDeductLimitReq(CreateOrderContext context, StageOrder stageOrder) {
        return UpdateAvailableLimitReq.builder()
                .uid(stageOrder.getUid())
                .businessType(stageOrder.getBusinessType())
                .amount(stageOrder.getPrincipal())
                .transSerial(context.getCreationSerial())
                .event(AccountOperationTypeEnum.LEND)
                .limitDeductType(LimitDeductTypeEnum.NORMAL)
                .build();
    }

    private CreateOrderReq buildTryCreateReq(CreateOrderContext context, StageOrder stageOrder) {

        //获取重建订单的订单号和客户订单号
        RecreateOrderNoBo recreateOrderNoBo = adFunctions.getRecreateOrderNo(stageOrder.getBusinessType(),stageOrder.getUid());

        CreateOrderReq createOrderReq = new CreateOrderReq();
        BeanCopyUtil.copy(stageOrder, createOrderReq);
        BeanCopyUtil.copy(context, createOrderReq);
        String cardId = StringUtils.isNotBlank(context.getCardId()) ? context.getCardId() : stageOrder.getLendCardId();
        createOrderReq.setLendCard(CreateOrderReq.LendCard.builder().id(cardId).build());
        createOrderReq.setRepayDateRule(
                CreateOrderReq.RepayDateRule.builder().interval(1).unit("MONTH").build());
        JSONObject ext = new JSONObject();
        ext.put("isLoanPay", false);
        createOrderReq.setExt(ext);
        createOrderReq.setOrderType(OrderTypeEnum.OVER_REBUILD);
        createOrderReq.setOriginalOrderNo(recreateOrderNoBo.getOrderNo());
        createOrderReq.setCusOrderNo(recreateOrderNoBo.getCusOrderNo());
        createOrderReq.setIgnoreLimit(true);
        return createOrderReq;
    }

}
