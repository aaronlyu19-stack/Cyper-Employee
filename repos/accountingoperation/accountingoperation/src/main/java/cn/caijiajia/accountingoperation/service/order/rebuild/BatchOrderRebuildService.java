package cn.caijiajia.accountingoperation.service.order.rebuild;

import cn.caijiajia.accountingoperation.acl.loan.*;
import cn.caijiajia.accountingoperation.acl.sequence.SequenceTranslator;
import cn.caijiajia.accountingoperation.common.msg.AccountingAdjustMsg;
import cn.caijiajia.accountingoperation.common.msg.RebuildFailOrderMsg;
import cn.caijiajia.accountingoperation.configuration.Configs;
import cn.caijiajia.accountingoperation.constant.order.rebuild.BatchRebuildProgressEnum;
import cn.caijiajia.accountingoperation.delegator.LoanFeignDelegator;
import cn.caijiajia.accountingoperation.domain.order.rebuild.BatchRebuildOrder;
import cn.caijiajia.accountingoperation.producer.AccountingOperationProducer;
import cn.caijiajia.accountingoperation.repository.order.rebuild.RebuildOrderRepository;
import cn.caijiajia.feignclient.LoanCustomerFeignClient;
import cn.caijiajia.loan.common.req.customer.UpdateCustomerLimitReq;
import cn.caijiajia.loan.common.req.loan.CustomerResp;
import cn.caijiajia.loan.common.req.order.OrderInfo;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Preconditions;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

/**
 * @author wuyichao
 */
@Slf4j
@Service
public class BatchOrderRebuildService {

    public static final String UPDATE_LIMIT = "UPDATE_LIMIT";

    @Autowired
    private SequenceTranslator sequenceTranslator;

    @Autowired
    private StageOrderTranslator stageOrderTranslator;

    @Autowired
    private AccountingOperationProducer operationProducer;

    @Autowired
    private RebuildOrderRepository rebuildOrderRepository;

    @Autowired
    private LoanAccountTranslator accountTranslator;

    @Autowired
    private LoanCustomerTranslator customerTranslator;
    @Autowired
    private Configs configs;

    @Autowired
    private LoanCustomerFeignClient loanCustomerFeignClient;

    public void batchRebuildOrders(String externalData) {
        if(StringUtils.isNotBlank(externalData)){
            String[] orderNos = externalData.split(",");
            //现将这些订单的状态置为TODO
            rebuildOrderRepository.updateByOriginalOrderNoList(Arrays.asList(orderNos), BatchRebuildProgressEnum.FAILED.name(), BatchRebuildProgressEnum.TODO.name());
        }
        List<BatchRebuildOrder> batchRebuildOrders = rebuildOrderRepository.selectTodoBatchRebuildOrder();
        batchRebuildOrders.forEach(rebuildOrder -> {
            Preconditions.checkArgument(Objects.equals(BatchRebuildProgressEnum.TODO.toString(), rebuildOrder.getRebuildProgress()));

            StageOrder stageOrder = stageOrderTranslator.getStageOrder(rebuildOrder.getUid(), rebuildOrder.getOriginalOrderNo(), false);
            if (configs.getCreateFailOrder() == 1) {
                createStageOrder(rebuildOrder, stageOrder);
                log.info("补建失败订单job完成，原始订单号：{}", rebuildOrder.getOriginalOrderNo());
            } else {
                if (Objects.equals(stageOrder.getStatus(), StageOrder.LendStatus.LENDING) ||
                        Objects.equals(stageOrder.getStatus(), StageOrder.LendStatus.PAY_OFF)) {
                    createStageOrder(rebuildOrder, stageOrder);
                } else if (Objects.equals(stageOrder.getStatus(), StageOrder.LendStatus.LEND_FAIL)) {
                    recoverFailedOrder(rebuildOrder, stageOrder);
                    try {
                        TimeUnit.SECONDS.sleep(2);
                    } catch (InterruptedException e) {
                        log.error("error on rebuild order, {}", rebuildOrder.getOriginalOrderNo());
                    }
                } else {
                    log.trace("branch ignored");
                }
            }

        });
    }

    private void recoverFailedOrder(BatchRebuildOrder rebuildOrder, StageOrder stageOrder) {
        String idempotentKey = sequenceTranslator.generateSequence("REBUILD_FAILED");

        operationProducer.sendAdjustMsg(AccountingAdjustMsg.builder()
                .adjustEvent(AccountingAdjustMsg.AccountingAdjustEventEnum.REBUILD_FAIL_ORDER_EVENT)
                .idempotentKey(idempotentKey)
                .adjustMsg(
                        RebuildFailOrderMsg.builder()
                                .firstInterestDate(rebuildOrder.getFirstInterestDate())
                                .stageOrderNo(rebuildOrder.getOriginalOrderNo())
                                .bank(rebuildOrder.getRebuildOrderBank())
                                .build())
                .build());

        rebuildOrderRepository.updateRebuildDone(rebuildOrder, stageOrder);
    }

    private void createStageOrder(BatchRebuildOrder rebuildOrder, StageOrder stageOrder) {
        try {
            String creationSerial = sequenceTranslator.generateSequence("REBUILD_ORDER");

            rebuildOrderRepository.updateCreationSerialOf(rebuildOrder, creationSerial);

            Account account = accountTranslator.getAccount(rebuildOrder.getUid(), stageOrder.getBusinessType());

            CustomerResp customerResp = customerTranslator.getCustomerByUid(rebuildOrder.getUid());

            if (availableLimitSmallerThanPrincipal(account.getAvailableLimit(), stageOrder)) {
                addTempLimit(rebuildOrder, stageOrder, customerResp, account);
            }
            OrderInfo bankOrderInfo = getOrderInfoList(stageOrder, rebuildOrder);

            CreateOrderContext createOrderContext = CreateOrderContext.builder()
                    .stageOrder(stageOrder)
                    .assetId(rebuildOrder.getAssetId())
                    .bank(rebuildOrder.getRebuildOrderBank())
                    .firstInterestDate(rebuildOrder.getFirstInterestDate())
                    .creationSerial(creationSerial)
                    .cardId(rebuildOrder.getCardId())
                    .orderInfo(bankOrderInfo)
                    .rebuildOrderId(rebuildOrder.getId())
                    .build();

            Optional<StageOrder> stageOrderOptional = stageOrderTranslator.createOrderFrom(createOrderContext);

            if (stageOrderOptional.isPresent()) {
                rebuildOrderRepository.updateRebuildDone(rebuildOrder, stageOrderOptional.get());
            } else {
                rebuildOrderRepository.updateRebuildFailed(rebuildOrder);
            }
        } finally {
            BatchRebuildOrder batchRebuildOrder = rebuildOrderRepository.selectBatchRebuildOrderBy(rebuildOrder.getId());
            if (StringUtils.isNotEmpty(batchRebuildOrder.getAddLimitSerial())) {
                downTempLimit(batchRebuildOrder);
            }

        }
    }

    private static void checkArgument(StageOrder stageOrder, OrderInfo orderInfo) {
        if (orderInfo != null) {
            Preconditions.checkArgument(!CollectionUtils.isEmpty(orderInfo.getPlanInfoList()), "分期列表不能为空");
            Preconditions.checkArgument(orderInfo.getPlanInfoList().size() == stageOrder.getStage(), "分期明细数据异常");
        }
    }

    private void downTempLimit(BatchRebuildOrder batchRebuildOrder) {
        String downLimitSerial = sequenceTranslator.generateSequence(UPDATE_LIMIT);
        rebuildOrderRepository.updateDownAccountLimit(batchRebuildOrder.getId(), downLimitSerial);

        Integer originalLimit = batchRebuildOrder.getOriginalLimit();
        accountTranslator.updateAccountLimit(downLimitSerial, batchRebuildOrder.getAccountNo(), originalLimit);
        if (isAdjustCustomerLimit()) {
            String downCustomerLimitSerial = sequenceTranslator.generateSequence("CUSTOMER_LIMIT");
            // 调减客户层额度
            CustomerResp customerResp = customerTranslator.getCustomerByUid(batchRebuildOrder.getUid());
//
//            JSONObject jsonObject = new JSONObject();
//            jsonObject.put("idempotentKey", downCustomerLimitSerial);
//            jsonObject.put("creditLimit", batchRebuildOrder.getOriginalCustomerLimit());
//            loanFeignDelegator.updateCustomerCreditLimit(customerResp.getCustomerNo(), jsonObject);
//
            UpdateCustomerLimitReq req = new UpdateCustomerLimitReq();
            req.setCreditLimit(batchRebuildOrder.getOriginalCustomerLimit());
            req.setIdempotentKey(downCustomerLimitSerial);

            loanCustomerFeignClient.updateCustomerCreditLimit(customerResp.getCustomerNo(), req);
        }
    }

    private boolean availableLimitSmallerThanPrincipal(Integer availableLimit, StageOrder stageOrder) {
        return availableLimit < stageOrder.getPrincipal();
    }

    private void addTempLimit(BatchRebuildOrder rebuildOrder, StageOrder stageOrder, CustomerResp customerResp, Account account) {
        int tempAddLimit = stageOrder.getPrincipal() - account.getAvailableLimit();
        int tempLimit = tempAddLimit + account.getLimit();
        String addLimitSerial = sequenceTranslator.generateSequence(UPDATE_LIMIT);


        if (isAdjustCustomerLimit()) {
            String addCustomerLimitSerial = sequenceTranslator.generateSequence("CUSTOMER_LIMIT");
            // 调增客户层额度
            int tempCustomerLimit = stageOrder.getPrincipal() + customerResp.getCreditLimit();

//            JSONObject jsonObject = new JSONObject();
//            jsonObject.put("idempotentKey", addCustomerLimitSerial);
//            jsonObject.put("creditLimit", tempCustomerLimit);
//            loanFeignDelegator.updateCustomerCreditLimit(customerResp.getCustomerNo(), jsonObject);

            UpdateCustomerLimitReq req = new UpdateCustomerLimitReq();
            req.setCreditLimit(tempCustomerLimit);
            req.setIdempotentKey(addCustomerLimitSerial);
            loanCustomerFeignClient.updateCustomerCreditLimit(customerResp.getCustomerNo(), req);

            rebuildOrderRepository.updateAddCustomerLimit(rebuildOrder, addCustomerLimitSerial, tempCustomerLimit, customerResp);
        }

        accountTranslator.updateAccountLimit(addLimitSerial, stageOrder.getAccountNo(), tempLimit);
        rebuildOrderRepository.updateAddAccountLimit(rebuildOrder, addLimitSerial, tempLimit, account);
    }

    private boolean isAdjustCustomerLimit() {
        return BooleanUtils.toBoolean(configs.getRebuildOrderAdjustCustomerLimit());
    }

    public static OrderInfo getOrderInfoList(StageOrder stageOrder, BatchRebuildOrder batchRebuildOrder) {
        String planListJSON = batchRebuildOrder.getPlanInfoList();
        if (StringUtils.isNotBlank(planListJSON)) {
            OrderInfo orderInfo = JSONObject.parseObject(planListJSON, OrderInfo.class);
            checkArgument(stageOrder, orderInfo);
            return orderInfo;
        } else {
            return null;
        }
    }
}
