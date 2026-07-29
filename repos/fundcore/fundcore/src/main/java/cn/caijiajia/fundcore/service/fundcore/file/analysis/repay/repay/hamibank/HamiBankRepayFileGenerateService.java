package cn.caijiajia.fundcore.service.fundcore.file.analysis.repay.repay.hamibank;

import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.domain.TransLogExample;
import cn.caijiajia.fundcore.enums.BankPlanStatusEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.mapper.TransLogMapper;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.file.analysis.repay.repay.AbstractRepayAnalysisService;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.MoneyUtil;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * Created by huangshimin on 2020-02-17.
 */
@Slf4j
@Service
@SupportBank(BankEnum.HAMIBANK)
public class HamiBankRepayFileGenerateService extends AbstractRepayAnalysisService {

    private static final String SPLIT_SYMBOL = "#";
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private TransLogMapper transLogMapper;
    @Autowired
    private Configs configs;

    @Override
    public String analysis(String bank, String orderPlusStageNo) {
        String[] orderAndStage = orderPlusStageNo.split(SPLIT_SYMBOL);
        if (orderAndStage.length != 2) {
            throw new CjjServerException(ErrorResponse.SYSTEM_ERROR_CODE, "错误的格式");
        }
        // 订单号
        String stageOrderNo = orderAndStage[0];
        // 还款计划期号
        int stageNo = Integer.parseInt(orderAndStage[1]);
        // 还款计划
        StagePlan stagePlan = stagePlanService.getStagePlan(stageOrderNo, stageNo);
        if (stagePlan == null) {
            throw new CjjServerException(ErrorResponse.STAGE_PLAN_NOT_FOUND_CODE, "还款计划不存在:" + stageOrderNo);
        }

        // 订单
        StageOrder order = stageOrderService.getStageOrderByStageOrderNo(stageOrderNo);
        StringBuilder builder = new StringBuilder(stageOrderNo);
        builder.append("_earlySettle");
        TransLogExample transLogExample = new TransLogExample();
        transLogExample.createCriteria().andBizSerialEqualTo(builder.toString());
        List<TransLog> transLogs = transLogMapper.selectByExample(transLogExample);

        //把结清的订单去除，拿translog的开始和结束其次做判断
        if (CollectionUtils.isNotEmpty(transLogs)
                && transLogs.get(0).getBeginStage() <= stageNo
                && transLogs.get(0).getEndStage() >= stageNo) {
            return "";
        }

        //去除代偿，或者还款时间在最后宽限期之后
        Integer marginDay = configs.getFundcoreRepayGracePeriod().get(bank);
        DateTime lastRepayDay = new DateTime(stagePlan.getRepayDate()).plusDays(marginDay);
        boolean overOrderPlan = DateUtils.compareDate(stagePlan.getHbRepaidTime(), lastRepayDay.toDate()) > 0;
        if ((stagePlan.getIsMargin() != null && stagePlan.getIsMargin()) || overOrderPlan) {
            return "";
        }
        if(stagePlan.getFundStatus().equals(BankPlanStatusEnum.PAY_OFF.name())){
            return "";
        }

        JSONObject jsonObject = new JSONObject();

        jsonObject.put("loanNo",order.getLoanReceiptNo());
        jsonObject.put("repayStage",stageNo);
        jsonObject.put("repayDate", DateUtils.dateToString(stagePlan.getHbRepaidTime(),"yyyy-MM-dd"));
        jsonObject.put("chargeAmout", MoneyUtil.fen2Yuan(stagePlan.getTotalAmount()));
        jsonObject.put("chargePrincipal", MoneyUtil.fen2Yuan(stagePlan.getPrincipal()));
        jsonObject.put("chargeInterest", MoneyUtil.fen2Yuan(stagePlan.getInterest()));
        jsonObject.put("refundDate", DateUtils.dateToString(stagePlan.getRepayDate(),"yyyy-MM-dd"));
        jsonObject.put("repayStatus", "S");
        jsonObject.put("repayType", DateUtils.compareDate(stagePlan.getRepayDate(),stagePlan.getHbRepaidTime()) > 0 ? "1" : "0");

        updateStagePlan(stagePlan);

        return jsonObject.toJSONString();
    }


    private void updateStagePlan(StagePlan stagePlan) {
        StagePlan newPlan = new StagePlan();
        newPlan.setId(stagePlan.getId());
        newPlan.setFundRepaidTime(new Date());
        newPlan.setActualAmount(stagePlan.getTotalAmount());
        stagePlanService.updateStagePlanSelective(newPlan);
    }

}
