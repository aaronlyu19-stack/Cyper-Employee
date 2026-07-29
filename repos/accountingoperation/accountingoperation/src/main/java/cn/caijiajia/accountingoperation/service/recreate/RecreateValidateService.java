package cn.caijiajia.accountingoperation.service.recreate;

import cn.caijiajia.accountingoperation.bo.recreate.RecreateUploadBo;
import cn.caijiajia.accountingoperation.bo.recreate.RecreateUploadOrderBo;
import cn.caijiajia.accountingoperation.common.constants.RecreateOrderStatus;
import cn.caijiajia.accountingoperation.common.constants.RecreateRecordStatus;
import cn.caijiajia.accountingoperation.common.req.recreate.RecreateSubmitReq;
import cn.caijiajia.accountingoperation.configuration.Configs;
import cn.caijiajia.accountingoperation.domain.RecreateOrder;
import cn.caijiajia.accountingoperation.domain.RecreateUploadRecord;
import cn.caijiajia.accountingoperation.util.AccountingOperationUtil;
import cn.caijiajia.accountingoperation.util.Checker;
import cn.caijiajia.bankgateway.common.constant.StageOrderStatus;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.loan.common.req.loan.CustomerResp;
import cn.caijiajia.loan.common.resp.order.StageOrdersResp;
import cn.caijiajia.loanutil.bo.BankStageOrderBo;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @author yuyizhao
 */
@Service
@Slf4j
public class RecreateValidateService {
    @Autowired
    private Configs configs;
    @Autowired
    private RecreateIntegrationService recreateIntegrationService;
    @Autowired
    private RecreateMapperProxy queryService;
    @Autowired
    private RecreateMapperProxy mapperProxy;

    public void validateAndSave(RecreateUploadBo uploadBo) {
        validate(uploadBo);
        mapperProxy.saveRecord(uploadBo);
    }

    public void validateDuplicate(List<RecreateUploadBo> uploadBos) {
        Set<RecreateUploadBo> existed = Sets.newHashSet();
        uploadBos.forEach(it -> {
            if (StringUtils.isNotBlank(it.getDockingOrderNo())) {
                if (existed.contains(it)) {
                    setMessage(it, DUPLICATE_ORDER);
                } else {
                    existed.add(it);
                }
            }
        });

    }

    public List<RecreateUploadRecord> validateSubmit(RecreateSubmitReq submitReq, List<RecreateUploadRecord> records) {
        records.forEach(it -> {
            Checker.checkArgument(StringUtils.equals(submitReq.getAssetId(), it.getDockingAssetId()), ASSET_ERROR);
        });
        List<RecreateUploadRecord> successData = records.stream()
                .filter(it -> it.getStatus().equals(RecreateRecordStatus.SUCCESS.name())).collect(Collectors.toList());
        Set<String> successOrders = successData.stream().map(it -> it.getDockingOrderNo())
                .collect(Collectors.toSet());
        Checker.checkArgument(successOrders.size() == submitReq.getOrderNos().size()
                && successOrders.containsAll(submitReq.getOrderNos()), SUBMIT_NOT_MATCH);
        return successData;
    }


    private void validate(RecreateUploadBo uploadBo) {
        try {
            if (StringUtils.isNotBlank(uploadBo.getErrorMsg())) {
                return;
            }
//            if (CollectionUtils.isNotEmpty(configs.getRecreateConfigBo().getOpenBanks()) && !configs.getRecreateConfigBo().getOpenBanks().contains(uploadBo.getDockingBank())) {
//                setMessage(uploadBo, BANK_NOT_SUPPORT);
//                return;
//            }
            RecreateOrder recreateOrder = queryService.findRecreateOrder(uploadBo.getDockingOrderNo(), uploadBo.getDockingBank(), uploadBo.getDockingAssetId());
            if (recreateOrder != null && !RecreateOrderStatus.FAILURE.name().equalsIgnoreCase(recreateOrder.getStatus())) {
                setMessage(uploadBo, EXIST_ORDER);
                return;
            }
            BankStageOrderBo stageOrder = recreateIntegrationService.getStageOrder(uploadBo.getDockingOrderNo(), uploadBo.getDockingBank(),
                    uploadBo.getDockingAssetId());
            if (stageOrder == null) {
                setMessage(uploadBo, DOCKING_NOT_EXIST);
                return;
            }
            if (!StringUtils.equalsIgnoreCase(stageOrder.getHbStatus(), StageOrderStatus.FAILED.name())) {
                setMessage(uploadBo, DOCKING_NOT_FAIL);
                return;
            }
            StageOrdersResp ordersInfo = recreateIntegrationService.getOrdersInfo(Lists.newArrayList(uploadBo.getDockingOrderNo()), false);
            if (ordersInfo == null || CollectionUtils.isEmpty(ordersInfo.getOrdersInfoList())) {
                setMessage(uploadBo, LOAN_NOT_EXIST);
                return;
            }
            OrdersInfo info = ordersInfo.getOrdersInfoList().get(0);
            if (configs.getRecreateConfigBo().getRejectBizTypes().contains(info.getBusinessType())) {
                setMessage(uploadBo, REJECT_BIZ);
                return;
            }
            CustomerResp customer = recreateIntegrationService.getCustomer(info.getUid());
            if (customer == null) {
                setMessage(uploadBo, USER_NOT_EXIST);
                return;
            }
            RecreateUploadOrderBo orderBo = uploadOrderBo(stageOrder, ordersInfo.getOrdersInfoList().get(0), customer, uploadBo.getLendDate());
            uploadBo.setUploadOrderBo(orderBo);
        } catch (Exception ex) {
            log.warn("Validate recreate order eroor {} {}", uploadBo.getDockingOrderNo(), ex);
            setMessage(uploadBo, StringUtils.left(ex.getMessage(), 200));
        }

    }

    private RecreateUploadOrderBo uploadOrderBo(BankStageOrderBo stageOrder, OrdersInfo ordersInfo, CustomerResp customer, Date lendDate) {
        RecreateUploadOrderBo orderBo = new RecreateUploadOrderBo();
        if (ordersInfo != null) {
            orderBo.setBank(ordersInfo.getBank());
            orderBo.setOrderStatus(ordersInfo.getLendStatus());
            orderBo.setUid(ordersInfo.getUid());
            orderBo.setName(customer.getName());
            orderBo.setBusinessType(ordersInfo.getBusinessType());
            orderBo.setAccountNo(ordersInfo.getAccountNo());
            orderBo.setIrr(ordersInfo.getCapitalIRR());
            orderBo.setFeeRate(ordersInfo.getFeeRate());
            orderBo.setLendStatus(ordersInfo.getLendStatus());
            // 优先以外部传入放款时间创建订单，外部不传入时，取原订单借款申请时间
            orderBo.setLoanOrderCreatedAt(ObjectUtils.defaultIfNull(lendDate, ordersInfo.getCreatedAt()));
            orderBo.setProduct(ordersInfo.getProduct());
            orderBo.setChannel(ordersInfo.getChannel());
            orderBo.setCoupon(ordersInfo.getCoupon());
            orderBo.setLendCardId(ordersInfo.getLendCardId());
            orderBo.setDockingTotalPrinciple(ordersInfo.getPrincipal());
            orderBo.setDockingTotalStage(ordersInfo.getStage());
        }
        if (stageOrder != null) {
            orderBo.setDockingOrderStatus(stageOrder.getHbStatus());
        }
        return orderBo;
    }


    public void setMessage(RecreateUploadBo uploadBo, String message) {
        uploadBo.setErrorMsg(AccountingOperationUtil.concatError(uploadBo.getErrorMsg(), message));
    }


    private static final String BANK_NOT_SUPPORT = "资方不支持";
    private static final String EXIST_ORDER = "订单已被处理或处理中";
    private static final String DOCKING_NOT_EXIST = "订单不存在";
    private static final String DOCKING_NOT_FAIL = "订单不是失败状态";
    private static final String LOAN_NOT_EXIST = "订单不存在";
    private static final String USER_NOT_EXIST = "订单用户不存在";
    private static final String ASSET_ERROR = "选择的资金包与处理的订单对应的资金包不一致,请确保资金包一致!";
    public static final String DUPLICATE_ORDER = "重复的订单";
    private static final String SUBMIT_NOT_MATCH = "提交的订单和上传记录不符合";
    private static final String REJECT_BIZ = "大额贷不支持此工单流程";
}
