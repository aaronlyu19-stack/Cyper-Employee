package cn.caijiajia.channelcore.integration.http.feign.loan;

import cn.caijiajia.bankgateway.common.req.GetStageOrderReq;
import cn.caijiajia.bankgateway.rpc.bankproxy.BankGatewayProxyService;
import cn.caijiajia.channelcore.enums.ApiBusinessTypeEnum;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import cn.caijiajia.loan.common.req.account.AccountQueryReq;
import cn.caijiajia.loan.common.req.repay.RepaymentMsgReq;
import cn.caijiajia.loan.common.resp.account.AccountQueryResp;
import cn.caijiajia.loan.common.resp.order.StageOrdersResp;
import cn.caijiajia.loan.feignclient.converter.EnumConverter;
import cn.caijiajia.loan.proxy.LoanAccountFeignClientProxy;
import cn.caijiajia.loan.proxy.LoanFeignClientProxy;
import cn.caijiajia.loanutil.bo.BankStageOrderBo;
import cn.caijiajia.loanutil.bo.BankStagePlanBo;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.RequestParam;

import javax.annotation.Resource;
import java.time.LocalDate;
import java.time.Period;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;


//@FeignClient(value = "loan", path = "/loan")
@Component
@Slf4j
public class LoanDelegator {

    @Resource
    private LoanFeignClientProxy loanFeignClientProxy;
    @Resource
    private LoanAccountFeignClientProxy loanAccountFeignClientProxy;
    @Autowired
    private BankGatewayProxyService bankGatewayProxyService;

    //    @PostMapping("/sendRepaymentResultNotice")
    public void sendRepaymentResultNotice(RepaymentMsgReq repaymentMsgReq) {
        loanFeignClientProxy.sendRepaymentResultNotice(repaymentMsgReq);
    }

    //    @PostMapping("/accounts/query")
    public List<AccountQueryResp> queryAccounts(AccountQueryReq form) {
        List<AccountQueryResp> accountQueryResps = loanAccountFeignClientProxy.queryAccounts(form);
        log.debug("账务系统返回账户信息内容为：{}", JSON.toJSONString(accountQueryResps));
        return accountQueryResps;
    }

    //    @GetMapping(value = "/ordersInfo")
    public StageOrdersResp getOrdersInfo(@RequestParam("uid") String uid
            , @RequestParam("businessTypes") List<String> businessTypes
            , @RequestParam("orderNo") List<String> orderNo
            , @RequestParam("includePlan") Boolean includePlan) {
        StageOrdersResp ordersResp = loanFeignClientProxy.getOrdersInfo(uid, businessTypes, orderNo, null, includePlan, null);
        log.debug("账务系统返回订单信息内容为：{}", JSON.toJSONString(ordersResp));
        //针对轻资产单独调用bankgateway获取详细信息
        if (CollectionUtils.isNotEmpty(ordersResp.getOrdersInfoList())) {
            ordersResp.getOrdersInfoList().stream().forEach(ordersInfo -> {
                if (ApiBusinessTypeEnum.API_LIGHT.name().equals(ordersInfo.getBusinessType())) {
                    convertLightOrdersInfo(ordersInfo);
                    log.info("轻资产转换bankgateway结果：{}", JSON.toJSONString(ordersInfo));
                }
            });
        }
        return ordersResp;
    }

    //轻资产订单转换逻辑
    private void convertLightOrdersInfo(OrdersInfo ordersInfo) {
        GetStageOrderReq req = GetStageOrderReq.builder()
                .bank(ordersInfo.getBank())
                .orderNo(ordersInfo.getOrderNo())
                .uid(ordersInfo.getUid())
                .assetId(ordersInfo.getAssetId())
                .queryBank(true)
                .build();
        BankStageOrderBo bankStageOrderBo = bankGatewayProxyService.getStageOrder(req);
        log.info("bankgateway返回订单信息内容为：{}", JSON.toJSONString(bankStageOrderBo));
        //订单信息替换
        ordersInfo.setAccountNo(bankStageOrderBo.getAccountNo());
        ordersInfo.setLendStatus(DockingOrderStatusTOLoanStatus(bankStageOrderBo.getHbStatus()));
        ordersInfo.setStage(bankStageOrderBo.getTotalStage());
        ordersInfo.setCreatedAt(bankStageOrderBo.getCreatedAt());
        ordersInfo.setAnnualFeeRate(bankStageOrderBo.getFundInterestRate());
        if (CollectionUtils.isNotEmpty(bankStageOrderBo.getStagePlans())) {
            List<OrdersInfo.PlanInfo> planInfoList = new ArrayList<>();
            ordersInfo.setPlanInfoList(planInfoList);
            for (BankStagePlanBo bo : bankStageOrderBo.getStagePlans()) {
                //分期信息
                planInfoList.add(convertTOPlanInfo(ordersInfo,bo));
            }
        }

    }

    private String DockingOrderStatusTOLoanStatus(String hbStatus) {
        if (StringUtils.isEmpty(hbStatus)) {
            return StageOrderStatus.THIRD_PAYING.name();
        }
        switch (hbStatus) {
            case "UNKNOWN":
                return StageOrderStatus.THIRD_PAYING.name();
            case "EXCEED":
                return StageOrderStatus.EXCEED.name();
            case "PAY_OFF":
                return StageOrderStatus.PAY_OFF.name();
            case "LENDING":
                return StageOrderStatus.LENDING.name();
            case "FAILED":
                return StageOrderStatus.LEND_FAIL.name();
            default:
                return StageOrderStatus.THIRD_PAYING.name();
        }
    }

    private OrdersInfo.PlanInfo convertTOPlanInfo(OrdersInfo ordersInfo,BankStagePlanBo bo) {
        OrdersInfo.PlanInfo planInfo = new OrdersInfo.PlanInfo();
        planInfo.setStagePlanNo(bo.getStagePlanNo());
        planInfo.setStageNo(bo.getStageNo());
        planInfo.setRepaymentDate(bo.getRepayDate());
        planInfo.setLendStatus(EnumConverter.lightAssetPlanStatus2PlanStatus(bo.getHbStatus()));
        planInfo.setRepaidAt(bo.getRealRepayDate());
        //结清状态实际还款日期大于应还日期
        if ("PAY_OFF".equals(planInfo.getLendStatus())) {
            int days = calculateExceedDays(planInfo.getRepaymentDate(), planInfo.getRepaidAt());
            planInfo.setExceedStatus(days > 0 ? "M1" : "M0");
        } else {
            //存在未结清还款计划且逾期，订单就是逾期
            int days = calculateExceedDays(planInfo.getRepaymentDate(), new Date());
            if (days > 0) {
                planInfo.setExceedStatus("M1");
                ordersInfo.setExceedStatus("M1");
                ordersInfo.setExceedDay(days);
            } else {
                planInfo.setExceedStatus("M0");
            }
        }
        //应还部分
        List<BankStagePlanBo.BalanceItem> components = bo.getComponents();
        for (BankStagePlanBo.BalanceItem item : components) {
            if ("AMOUNT".equals(item.getType())) {
                planInfo.setAmount(item.getAmount());
            }
            if ("PRINCIPAL".equals(item.getType())) {
                planInfo.setPrincipal(item.getAmount());
            }
            if ("FEE".equals(item.getType())) {
                planInfo.setFee(item.getAmount());
            }
            if ("LATE_FEE".equals(item.getType())) {
                planInfo.setLateFee(item.getAmount());
            }
            if ("WARRANTY_FEE".equals(item.getType())) {
                planInfo.setWarrantyFee(item.getAmount());
            }

        }
        //未还部分
        List<BankStagePlanBo.BalanceItem> oweComponents = bo.getOweComponents();
        for (BankStagePlanBo.BalanceItem item : oweComponents) {
            if ("AMOUNT".equals(item.getType())) {
                planInfo.setLeftAmount(item.getAmount());
            }
            if ("PRINCIPAL".equals(item.getType())) {
                planInfo.setLeftPrincipal(item.getAmount());
            }
            if ("FEE".equals(item.getType())) {
                planInfo.setLeftFee(item.getAmount());
            }
            if ("LATE_FEE".equals(item.getType())) {
                planInfo.setLeftLateFee(item.getAmount());
            }
            if ("WARRANTY_FEE".equals(item.getType())) {
                planInfo.setLeftWarrantyFee(item.getAmount());
            }
        }
        //根据轻资产报文网关转换逻辑单独提取赋值
        if (bo.getTotalAmount() != null)
            planInfo.setAmount(bo.getTotalAmount());
        if (bo.getPrincipal() != null)
            planInfo.setPrincipal(bo.getPrincipal());
        if (bo.getInterest() != null)
            planInfo.setFee(bo.getInterest());
        if (bo.getDamageFee() != null)
            planInfo.setInterest(bo.getDamageFee());
        //针对已还，外层单独设置剩余应还
        if("PAY_OFF".equals(bo.getHbStatus())){
            planInfo.setLeftAmount(0);
            planInfo.setLeftPrincipal(0);
            planInfo.setLeftFee(0);
            planInfo.setLeftInterest(0);
        }else{
            planInfo.setLeftAmount(bo.getTotalAmount());
            planInfo.setLeftPrincipal(bo.getPrincipal());
            planInfo.setLeftFee(bo.getInterest());
            planInfo.setLeftInterest(bo.getDamageFee());
        }

        return planInfo;
    }

    //计算逾期天数
    private int calculateExceedDays(Date repayDate, Date realRepayDate){
        LocalDate repayLocalDate = repayDate.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        LocalDate realRepayLocalDate = realRepayDate.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        //例如: 应付款日 2018-11-02 距离 实际付款日 2018-12-01 的 months = 0 ; days = 29
        Period period = Period.between(repayLocalDate,realRepayLocalDate);
        int days = period.getDays();
        return days;
    }

}