package cn.caijiajia.accountingoperation.delegator;

import cn.caijiajia.accountingoperation.acl.loan.Customer;
import cn.caijiajia.accountingoperation.common.dto.QueryPlanListDto;
import cn.caijiajia.accountingoperation.common.dto.StagePlanDto;
import cn.caijiajia.accountingoperation.common.req.manualdeduction.LoanRepaymentTrialReq;
import cn.caijiajia.loan.common.req.AccountReq;
import cn.caijiajia.loan.common.req.UpdateAccountLimitReq;
import cn.caijiajia.loan.common.req.bill.BillQueryReq;
import cn.caijiajia.loan.common.req.loan.CustomerResp;
import cn.caijiajia.loan.common.req.operation.AdjustRepaymentDateReq;
import cn.caijiajia.loan.common.req.order.AccountAdjustOrderReq;
import cn.caijiajia.loan.common.req.order.ConfirmCreateOrderReq;
import cn.caijiajia.loan.common.req.order.CreateOrderReq;
import cn.caijiajia.loan.common.req.repay.GetRepayAccountTradeReq;
import cn.caijiajia.loan.common.req.repay.IncomeReq;
import cn.caijiajia.loan.common.req.repay.LockPlanReq;
import cn.caijiajia.loan.common.req.repayreverse.GetAccountTradeReq;
import cn.caijiajia.loan.common.req.repayreverse.MetaGetsAccountTradeReq;
import cn.caijiajia.loan.common.req.repayreverse.ReverseRepayReq;
import cn.caijiajia.loan.common.req.writeoff.WriteOffBaseReq;
import cn.caijiajia.loan.common.req.writeoff.WriteOffReq;
import cn.caijiajia.loan.common.resp.AccountLimitResp;
import cn.caijiajia.loan.common.resp.StagePlanResp;
import cn.caijiajia.loan.common.resp.account.AccountResp;
import cn.caijiajia.loan.common.resp.bill.BillQueryResp;
import cn.caijiajia.loan.common.resp.order.AccountAdjustOrderResp;
import cn.caijiajia.loan.common.resp.order.CreateOrderResp;
import cn.caijiajia.loan.common.resp.order.StageOrderResp;
import cn.caijiajia.loan.common.resp.order.StageOrdersResp;
import cn.caijiajia.loan.common.resp.repay.ConfirmRepayPlanResp;
import cn.caijiajia.loan.common.resp.repay.LockPlanResp;
import cn.caijiajia.loan.common.resp.repay.RepayTrialResp;
import cn.caijiajia.loan.common.resp.repayreverse.AccountTradeResp;
import cn.caijiajia.loan.common.resp.repayreverse.ReverseRepayResp;
import cn.caijiajia.loan.common.resp.writeoff.WriteOffResp;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSONObject;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;
import java.util.Map;

/**
 * date 2019/6/24
 * time 下午2:39
 *
 * @author lilongsheng
 */
@FeignClient(value = "loan", path="/loan")
public interface LoanFeignDelegator {
    @PutMapping(value = "/customers/{customerNo}/creditLimit")
    Customer updateCustomerCreditLimit(@PathVariable("customerNo") String customerNo, JSONObject jsonObject);

    @PostMapping(value = "/repayInfoTrial")
    RepayTrialResp repaymentTrial(@RequestBody LoanRepaymentTrialReq loanRepaymentTrialReq);

    @PostMapping(value = "/user/accounts")
    Object getAccounts(@RequestBody AccountReq accountReq);

    @PostMapping(value = "/plan/getPlanInfo")
    List<StagePlanDto> getPlanInfo(@Valid @RequestBody QueryPlanListDto queryPlanListDto);

    @GetMapping(value = "/repayInfo/stagePlan/{stagePlanNo}")
    StagePlanResp getRepayInfoStagePlan(@PathVariable("stagePlanNo") String stagePlanNo);

    @GetMapping(value = "/getStagePlans/{orderNo}")
    List<StagePlanResp> getStagePlans(@PathVariable("orderNo") String orderNo);

    @GetMapping(value = "/customers/{uid}")
    CustomerResp getCustomerByUid(@PathVariable("uid") String uid);

    @PostMapping(value = "/customers/{customerNo}")
    CustomerResp getCustomerByCustomerNo(@PathVariable("customerNo") String customerNo);

    @GetMapping(value = "/stageOrder/orderNo/{orderNo}")
    StageOrderResp getStageOrder(@PathVariable("orderNo") String orderNo);

    @GetMapping(value = "/orders")
    Map<String, Object> getStageOrders(@RequestParam("map") Map<String, String> map);

    @GetMapping(value = "/ordersInfo")
    StageOrdersResp getOrdersInfo(@RequestParam("map") Map<String, String> map);

    /**
     * 还款try
     */
    @PostMapping(value = "/repay/tryRepayPlans")
    List<LockPlanResp> lockPlans(@Valid @RequestBody LockPlanReq lockPlanReq);

    /**
     * 还款confirm
     */
    @PostMapping(value = "/repay/confirmRepayPlans")
    ConfirmRepayPlanResp income(@Valid @RequestBody IncomeReq incomeReq);

    /**
     * 还款cancel
     */
    @PostMapping(value = "/repay/cancelRepayPlans/{lockSerial}")
    void unlockPlans(@PathVariable("lockSerial") String lockSerial);

    /**
     * 尝试创建订单
     */
    @PostMapping(value = "/orders")
    CreateOrderResp tryCreateOrder(@Valid @RequestBody CreateOrderReq orderReq);

    /**
     * 确认创建订单
     */
    @PutMapping(value = "/orders/{orderNo}/pay")
    TransResultStatus confirmCreateOrder(
            @PathVariable("orderNo") String orderNoOrCreationSerial,
            @RequestBody ConfirmCreateOrderReq confirmCreateOrderReq);

    /**
     * 撤销创建订单
     */
    @DeleteMapping(value = "orders/{creationSerial}")
    TransResultStatus cancelCreateOrder(@PathVariable("creationSerial") String creationSerial, Map<String, String> map);

    @GetMapping(value = "/accounts")
    String getAccounts(@RequestParam("map") Map<String, String> map);

    @PutMapping(value = "/accounts/{accountNo}/limit")
    AccountResp updateAccountLimit(@PathVariable("accountNo") String accountNo, @RequestBody UpdateAccountLimitReq form);

    @PostMapping(value = "/adjustRepaymentDate")
    void adjustRepaymentDate(@Valid @RequestBody AdjustRepaymentDateReq req);

    @GetMapping(value = "/accounts/limit")
    List<AccountLimitResp> getAccountLimit(@RequestParam("map") Map<String, String> map);

    @PostMapping(value = "/bill/billQuery")
    BillQueryResp billQuery(@Valid @RequestBody BillQueryReq billQueryReq);

    @PostMapping(value = "/accountTrade")
    List<AccountTradeResp> accountTradeFrom(@Valid @RequestBody MetaGetsAccountTradeReq getAccountTradeReq);

    @PostMapping(value = "/accountTradePage")
    List<AccountTradeResp> accountTradePageFrom(@Valid @RequestBody GetAccountTradeReq getAccountTradeReq);

    @PostMapping(value = "/undoWriteOff")
    WriteOffResp undoWriteOff(@Valid @RequestBody WriteOffBaseReq req);

    @PostMapping(value = "/writeOff")
    WriteOffResp writeOff(@Valid @RequestBody WriteOffReq req);

    /**
     * 调账工单
     *
     * @param accountAdjustOrderReq
     * @return
     */
    @PostMapping(value = "/account/adjustOrder")
    AccountAdjustOrderResp accountAdjust(@RequestBody AccountAdjustOrderReq accountAdjustOrderReq);

    /**
     * 获取还款冲销交易信息
     *
     * @param getRepayAccountTradeReq
     * @return
     */
    @PostMapping(value = "/repay/accountTrade")
    List<AccountTradeResp> selectRepayAccountTrade(@RequestBody GetRepayAccountTradeReq getRepayAccountTradeReq);

    /**
     * 冲销工单
     *
     * @param reverseRepayReq
     * @return
     */
    @PostMapping(value = "/reverseRepay")
    ReverseRepayResp reverseRepay(@RequestBody ReverseRepayReq reverseRepayReq);
}
