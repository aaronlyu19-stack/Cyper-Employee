package cn.caijiajia.fundcore.service.fundcore.settle;

import cn.caijiajia.bankgateway.common.bo.FundCanSettleReq;
import cn.caijiajia.bankgateway.common.bo.FundCanSettleResp;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @author 胡彪
 * @date 2020-07-20
 */
@Service
@SupportBank(value = BankEnum.YILLION,supportBanks = {BankEnum.QINNOBANK, BankEnum.XIANBANK, BankEnum.XMGJBANK,BankEnum.HRBBCF,BankEnum.YGXJCFC,BankEnum.YLYXBANK})
public class XishbankSettleAmountService implements SettleAmountService {

    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private StageOrderService stageOrderService;

    @Override
    public FundCanSettleResp getFundCanSettleAmount(FundCanSettleReq fundCanSettleReq) {

        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNoThrowError(fundCanSettleReq.getOrderNo());
        List<StagePlan> stagePlans = stagePlanService.getStagePlans(fundCanSettleReq.getOrderNo(), fundCanSettleReq.getStageNos());


        boolean canSettle = stagePlans.stream().allMatch(stagePlan -> StagePlanStatusEnum.PAY_OFF.name().equals(stagePlan.getFundStatus()) && stagePlan.getActualAmount() != null);
        List<FundCanSettleResp.StageAccountDetail> detail = stagePlans.stream()
                .map(stagePlan -> {
                            boolean isMargin = stagePlan.getIsMargin() != null && stagePlan.getIsMargin();
                            //代偿标，厦门国际上游系统需要
                            JSONObject jsonObject = new JSONObject();
                            jsonObject.put("claims",isMargin);
                            return FundCanSettleResp.StageAccountDetail.builder()
                                    .stageNo(stagePlan.getStageNo())
                                    .planStatus(canSettle ? stagePlan.getFundStatus() : StagePlanStatusEnum.LENDING.name())
                                    .totalAmount(stagePlan.getTotalAmount())
                                    .actualAmounts(isMargin ? new Integer(0) : stagePlan.getActualAmount())
                                    .fundFee(stagePlan.getPrincipal())
                                    .fundInterest(stagePlan.getInterest())
                                    .ext(JSONObject.toJSONString(jsonObject))
                                    .build();
                        }
                ).collect(Collectors.toList());

        return FundCanSettleResp.builder()
                .orderNo(stageOrder.getStageOrderNo())
                .orderStatus(stageOrder.getFundStatus())
                .todaySynced(canSettle)
                .stageAccountDetails(detail)
                .build();
    }
}
