package cn.caijiajia.fundcore.service.fundcore.file.analysis.repay.repayplan.citiccfc;

import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.constant.CommonConstant;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.feign.loan.LoanClient;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.file.analysis.repay.repayplan.AbstractRepayPlanAnalysisService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.MoneyUtil;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.loan.common.resp.order.StageOrdersResp;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static cn.caijiajia.fundcore.constant.AssetIdConstant.CITICCFC_APICHANNEL;

/**
 * 还款计划解析
 *
 * @Author wangjingyuan
 * @Date 2019-06-14 10:24
 * @Version 1.0
 **/
@Slf4j
@Service
@SupportBank(BankEnum.CITICCFC)
public class CiticcfcRepayPlanAnalysisService extends AbstractRepayPlanAnalysisService {

    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private ObtainUserInfoService obtainUserInfoService;
    @Autowired
    private LoanClient loanClient;

    /**
     * 根据订单生成还款计划文件
     *
     * @param bank    资方名称
     * @param orderNo
     * @return
     */
    @Override
    public String analysis(String bank, String orderNo) {
        StageOrder order = stageOrderService.getStageOrderByStageOrderNo(orderNo);
        List<StagePlan> plans = stagePlanService.getStagePlanByStageOrderNo(orderNo);
        if (plans == null) {
            throw new CjjClientException(ErrorResponse.REPAY_PLAN_NOT_FOUND_CODE, ErrorResponse.REPAY_PLAN_NOT_FOUND_MSG);
        }

        UserApplyInfoResp userInfo = obtainUserInfoService.getUserInfo(order.getUid());
        Map<String, String> map = new HashMap<>();
        map.put("uid", order.getUid());
        map.put("orderNo", order.getStageOrderNo());
        map.put("includePlan", "true");
        StageOrdersResp loanOrdersInfo = loanClient.getLoanOrdersInfo(map);
        OrdersInfo ordersInfo = loanOrdersInfo.getOrdersInfoList().get(0);
        // 中信消金对客计划上传
        return ordersInfo.getPlanInfoList().stream().map(plan -> {
            StringBuilder sb = new StringBuilder();
            // 借据号
            sb.append(order.getLoanReceiptNo()).append("|");
            // 姓名
            sb.append(userInfo.getName()).append("|");
            // 期号
            sb.append(plan.getStageNo()).append("|");
            // 到期日
            sb.append(DateUtils.dateToString(plan.getRepaymentDate(), DateStyle.YYYYMMDD)).append("|");
            // 本金
            sb.append(MoneyUtil.fen2Yuan(plan.getPrincipal())).append("|");
            // 正常利息
            sb.append(MoneyUtil.fen2Yuan(plan.getFee())).append("|").append("|").append("|");
            // 费用金额
            sb.append("|").append("|").append("|").append("|").append("|").append("|")
                    .append("|").append("|").append("|");
            // 逾期标志
            sb.append("N").append("|");
            // 利率
            sb.append(ordersInfo.getAnnualFeeRate()).append("|");
            sb.append("|").append("|").append("|").append("|").append("|").append("|")
                    .append("|").append("|").append("|").append("|").append("|")
                    .append("|").append("|").append("|").append("|").append(MoneyUtil.fen2Yuan(plan.getWarrantyFee()));
            // 新增贷款产品名称
            String productName = CITICCFC_APICHANNEL.equals(order.getAssetId()) ? "HBXA002" : "HBXA001";
            sb.append("|").append(productName);
            return sb.toString();
        }).collect(Collectors.joining(CommonConstant.LINE_SEPERATOR));
    }
}
