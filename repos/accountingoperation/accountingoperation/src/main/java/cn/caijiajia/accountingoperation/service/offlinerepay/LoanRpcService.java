package cn.caijiajia.accountingoperation.service.offlinerepay;

import cn.caijiajia.accountingoperation.bo.offlinerepay.ConfirmRepayPlanBo;
import cn.caijiajia.accountingoperation.bo.offlinerepay.TryRepayPlansBo;
import cn.caijiajia.accountingoperation.common.resp.offlinerepay.OfflineStagePlanResp;
import cn.caijiajia.accountingoperation.configuration.Configs;
import cn.caijiajia.accountingoperation.service.DelegatorBuildService;
import cn.caijiajia.accountingoperation.util.Checker;
import cn.caijiajia.feignclient.LoanCustomerFeignClient;
import cn.caijiajia.feignclient.LoanFeignClient;
import cn.caijiajia.feignclient.LoanOrderFeignClient;
import cn.caijiajia.loan.common.req.loan.CustomerResp;
import cn.caijiajia.loan.common.req.order.GetStageOrdersReq;
import cn.caijiajia.loan.common.req.order.GetStageOrdersResp;
import cn.caijiajia.loan.common.req.order.StageOrdersReq;
import cn.caijiajia.loan.common.req.repay.IncomeReq;
import cn.caijiajia.loan.common.resp.StagePlanResp;
import cn.caijiajia.loan.common.resp.order.StageOrderResp;
import cn.caijiajia.loan.common.resp.order.StageOrdersResp;
import cn.caijiajia.loan.common.resp.repay.ConfirmRepayPlanResp;
import cn.caijiajia.loan.common.resp.repay.LockPlanResp;
import cn.caijiajia.loan.proxy.LoanCustomerFeignClientProxy;
import cn.caijiajia.loan.proxy.LoanOrderFeignClientProxy;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.sunline.feignclient.TnqBillClient;
import cn.sunline.feignclient.TnqBillClientV2;
import cn.sunline.feignclient.model.tnq.TNQBillReqFeign;
import cn.sunline.feignclient.model.tnq.TNQBillRespFeign;
import cn.sunline.feignclient.model.tnq.bill.LoanInfoNewItemFeignV2;
import cn.sunline.feignclient.model.tnq.bill.TnqBillRespFeignV2;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Date:2019/1/17
 * Time:下午5:07
 *
 * @author:lilongsheng
 */
@Service
@Slf4j
public class LoanRpcService {

    @Autowired
    TransferService transferService;

    @Autowired
    private DelegatorBuildService delegatorBuildService;

    @Autowired
    private LoanOrderFeignClient loanOrderFeignClient;
    @Autowired
    private LoanOrderFeignClientProxy loanOrderFeignClientProxy;

    @Autowired
    private LoanCustomerFeignClient loanCustomerFeignClient;
    @Autowired
    private LoanCustomerFeignClientProxy loanCustomerFeignClientProxy;

    @Autowired
    private LoanFeignClient loanFeignClient;
    @Autowired
    private Configs configs;

    @Autowired
    private TnqBillClient tnqBillClient;

    @Autowired
    private TnqBillClientV2 tnqBillClientV2;

    /**
     * customerRpc
     *
     * @param uid
     * @return
     */
    public CustomerResp getCustomerByUid(String uid) {
//        CustomerResp customerByUid = loanFeignDelegator.getCustomerByUid(uid);
        CustomerResp customerByUid = loanCustomerFeignClientProxy.getCustomerByUid(uid);
        if (customerByUid == null) {
            log.error("根据用户uid不能获取客户信息，uid:{}", uid);
            throw new CjjClientException(100019, "根据用户uid不曾获取客户信息");
        }
        return customerByUid;
    }

    /**
     * customerRpc
     *
     * @param customerNo
     * @return
     */
    public CustomerResp getCustomerByCustomerNo(String customerNo) {
        CustomerResp customerResp = delegatorBuildService.getCustomerByCustomerNo(customerNo);
        if (customerResp == null) {
            log.error("根据用户customerNo不能获取客户信息，customerNo:{}", customerNo);
        }
        return customerResp;
    }

    /**
     * stageOrderRpc
     *
     * @param stageOrderNo
     * @return
     */
    @Deprecated
    public StageOrderResp getStageOrder(String stageOrderNo) {
//        return loanFeignDelegator.getStageOrder(stageOrderNo);
        Object object = loanOrderFeignClientProxy.getStageOrder(stageOrderNo);
        return JSON.parseObject(object.toString(), StageOrderResp.class);

    }

    public GetStageOrdersResp getOrders(GetStageOrdersReq getStageOrdersReq) {
        return delegatorBuildService.getOrders(getStageOrdersReq);
    }

    public StageOrdersResp getOrdersInfo(StageOrdersReq stageOrdersReq) {
        return delegatorBuildService.getOrdersInfo(stageOrdersReq);
    }

    /**
     * 获取分期并初始化accountingoperation的返回值
     *
     * @param isUpdateBankName
     * @param stagePlanNos
     * @return
     */
    public List<OfflineStagePlanResp> getStagePlan(String[] stagePlanNos, Boolean isUpdateBankName) {
        return Arrays.stream(stagePlanNos).map(stagePlanNo -> getStagePlanResps(stagePlanNo, isUpdateBankName)).collect(Collectors.toList());
    }

    private OfflineStagePlanResp getStagePlanResps(String stagePlanNo, Boolean isUpdateBankName) {
        OfflineStagePlanResp offlineStagePlanResp = new OfflineStagePlanResp();
//        StagePlanResp stagePlanForRepayInfo = loanFeignDelegator.getRepayInfoStagePlan(stagePlanNo);
        StagePlanResp stagePlanForRepayInfo = loanOrderFeignClientProxy.getRepayInfoStagePlan(stagePlanNo);
        BeanUtils.copyProperties(stagePlanForRepayInfo, offlineStagePlanResp);
        if (isUpdateBankName) {
            offlineStagePlanResp.setBankName(BankEnum.valueOf(offlineStagePlanResp.getBank()).getBankName());
        }
        return offlineStagePlanResp;
    }

    /**
     * loanRepayRpc.tryRepayPlans
     *
     * @param tryRepayPlansBo
     * @return
     */
    public List<LockPlanResp> tryRepayPlans(TryRepayPlansBo tryRepayPlansBo) {
//        return loanFeignDelegator.lockPlans(transferService.toLockPlanReq(tryRepayPlansBo));
        return loanFeignClient.lockPlans(transferService.toLockPlanReq(tryRepayPlansBo));
    }

    /**
     * loanRepayRpc.cancelRepayPlans
     *
     * @param lockSerial
     */
    public void cancelRepayPlans(String lockSerial) {
//        loanFeignDelegator.unlockPlans(lockSerial);
        loanFeignClient.unlockPlans(lockSerial);
    }

    /**
     * loanRepayRpc.confirmRepayPlans
     *
     * @param confirmRepayPlanBo
     * @return
     */
    public ConfirmRepayPlanResp confirmRepayPlans(ConfirmRepayPlanBo confirmRepayPlanBo,Boolean ignoreLimit) {
//        return loanFeignDelegator.income(transferService.toIncomeReq(confirmRepayPlanBo));
        IncomeReq incomeReq = transferService.toIncomeReq(confirmRepayPlanBo);
        //true 代表用ao的额度归还 false 代表用loan的额度归还
        incomeReq.setIgnoreLimit(ignoreLimit);
        return loanFeignClient.income(incomeReq);
    }

    @Deprecated
    public List<StagePlanResp> getStagePlansByOrderNo(String orderNo) {
//        return loanFeignDelegator.getStagePlans(orderNo);
        return loanOrderFeignClientProxy.getStagePlans(orderNo);
    }

    /**
     * 根据手机号获取用户信息（所有状态）
     *
     * @param mobile
     * @return
     */
    public String getCustomerByMobile(String mobile) {
        return delegatorBuildService.getUserInfoByMobileWithAllStatus(mobile);
    }

    /**
     * 根据客户号获取客户信息
     * 目前只需要uid
     *
     * @param customerNo
     * @return
     */
    public CustomerResp getByCustomerNo(String customerNo) {
        return delegatorBuildService.getCustomerByCustomerNo(customerNo);
    }

    public TNQBillRespFeign getLoanCoreOrderInfos(List<String> orderNos, String type) {
        TNQBillReqFeign tnqBillReqFeign = new TNQBillReqFeign();
        tnqBillReqFeign.setBillNos(orderNos);
        tnqBillReqFeign.setRange(type);
        TNQBillRespFeign tnqBillRespFeign = tnqBillClient.tnqBill(tnqBillReqFeign);
        if (Objects.isNull(tnqBillRespFeign) || CollectionUtils.isEmpty(tnqBillRespFeign.getLoanList())) {
            log.warn("根据订单拿不到对应订单信息，订单号:{}", Arrays.toString(orderNos.toArray()));
            Checker.throwClientException("根据订单拿不到对应订单信息，请核对");
        }
        return tnqBillRespFeign;
    }

    /**
     * 订单查询v2
     *
     * @param orderNos 订单号列表
     * @param uid      用户uid
     * @return 订单查询结果
     */
    public TnqBillRespFeignV2 getLoanCoreOrderInfosV2(List<String> orderNos, String uid) {
        TNQBillReqFeign tnqBillReqFeign = new TNQBillReqFeign();
        tnqBillReqFeign.setBillNos(orderNos);
        tnqBillReqFeign.setUid(uid);
        tnqBillReqFeign.setRange("T");
        TnqBillRespFeignV2 tnqBillRespFeign;
        try {
            tnqBillRespFeign = tnqBillClientV2.tnqBillV2(tnqBillReqFeign);
        } catch (Exception e) {
            log.error("调用tnqBillV2异常, orderNos={}, uid={}", orderNos, uid, e);
            Checker.throwClientException("查询核心订单信息异常: " + e.getMessage());
            return null;
        }
        if (Objects.isNull(tnqBillRespFeign) || CollectionUtils.isEmpty(tnqBillRespFeign.getLoanList())) {
            log.warn("根据订单拿不到对应订单信息，订单号:{}", Arrays.toString(orderNos.toArray()));
            Checker.throwClientException("根据订单拿不到对应订单信息，请核对");
        }
        if (tnqBillRespFeign.getLoanList().size() != orderNos.size()) {
            List<String> returnedOrderNos = tnqBillRespFeign.getLoanList().stream()
                    .map(LoanInfoNewItemFeignV2::getBillNo)
                    .collect(Collectors.toList());
            List<String> missingOrderNos = orderNos.stream()
                    .filter(o -> !returnedOrderNos.contains(o))
                    .collect(Collectors.toList());
            log.error("查询订单数量不一致, 请求={}, 返回={}, 缺失订单={}", orderNos.size(), returnedOrderNos.size(), missingOrderNos);
            Checker.throwClientException("查询订单数量不一致，缺失订单: " + String.join(",", missingOrderNos));
        }
        return tnqBillRespFeign;
    }

    /**
     * 查询订单信息v2并转换为 orderNo -> loanInfo 的Map
     *
     * @param orderNos 订单号列表
     * @param uid      用户uid
     * @return 订单号 -> 订单信息映射
     */
    public Map<String, LoanInfoNewItemFeignV2> getLoanInfoMapV2(List<String> orderNos, String uid) {
        TnqBillRespFeignV2 tnqBillResp = getLoanCoreOrderInfosV2(orderNos, uid);
        if (tnqBillResp != null && CollectionUtils.isNotEmpty(tnqBillResp.getLoanList())) {
            return tnqBillResp.getLoanList().stream()
                    .collect(Collectors.toMap(LoanInfoNewItemFeignV2::getBillNo, v -> v, (v1, v2) -> v1));
        }
        return new HashMap<>();
    }

}
