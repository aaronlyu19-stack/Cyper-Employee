package cn.caijiajia.fundcore.service.fundcore.repay.check.channel;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.feign.loan.LoanClient;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.pipeline.seed.CommonRecordService;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.loan.common.resp.order.StageOrdersResp;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.text.ParseException;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 亿联银行提前结清还款试算
 *
 * @author wangjingyuan
 * @date 2020-05-27 16:53
 */
@Slf4j
@Component
@SupportBank(value = BankEnum.XIANBANK, supportBanks = {BankEnum.HRBBCF, BankEnum.YGXJCFC,
        BankEnum.HAIERCASH, BankEnum.DXALBANK, BankEnum.SNCFC, BankEnum.XWBANK,BankEnum.PACFC})
public class YillionRepayTrialService extends CommonRepayTrialService {

    @Resource
    private CommonRecordService commonRecordService;
    @Autowired
    private StagePlanService stagePlanService;
    @Lazy
    @Autowired
    private LoanClient loanOrdersInfoClient;
    @Autowired
    private Configs configs;

    private static final int DAY_28 = 28;
    private static final int DAY_30 = 30;
    private static final int DAY_31 = 31;
    private static final String IMTATE_DATE = "imtateCurDate";

    @Override
    public Integer getRepayTrial(String stageOrderNo) {
        //查询订单号
        StageOrder stageOrder = commonRecordService.getStageOrder(stageOrderNo);
        if (BankEnum.YGXJCFC == BankEnum.valueOf(stageOrder.getFund())) {
            //查询本地资方还款计划
            List<StagePlan> stagePlans = stagePlanService.getStagePlanByStageOrderNo(stageOrder.getStageOrderNo());
            //判断逻辑
            //过滤出未清算分期计划
            List<StagePlan> planList = stagePlans.stream().filter(
                            stagePlan -> stagePlan.getFundStatus().equals(StagePlanStatusEnum.LENDING.toString()))
                    .collect(Collectors.toList());
            //1.是最后一期提前结清
            if (planList.size() == 1 && planList.get(0).getStageNo() == stagePlans.size()) {
                StagePlan plan = planList.get(0);
                int day = DateUtils.getDay(plan.getRepayDate());
                Date curDate = new Date();
                //测试配置模拟系统当前日期，生产上不会有次配置
                Map<String, Object> properties = configs.getBankProperties().get(stageOrder.getFund());
                if (properties != null && properties.get(IMTATE_DATE) != null) {
                    try {
                        curDate = DateUtils.parseDate((String) properties.get(IMTATE_DATE));
                    } catch (ParseException e) {
                        log.warn("日期转换出错", e);
                        throw new CjjClientException(ErrorResponse.UNKNOWN_ERROR_CODE, "日期转换出错");
                    }
                }
                //2.如果对资还款日期为当月的28号
                if (DateUtils.compareDateByMonth(curDate, plan.getRepayDate()) && day == DAY_28) {
                    //调用loan查询对客应还款日期
                    Map<String, String> map = new HashMap<>(16);
                    map.put("uid", stageOrder.getUid());
                    map.put("orderNo", stageOrderNo);
                    map.put("includePlan", "true");
                    StageOrdersResp loanOrdersInfo = loanOrdersInfoClient.getLoanOrdersInfo(map);
                    if (loanOrdersInfo != null && CollectionUtils.isNotEmpty(loanOrdersInfo.getOrdersInfoList())
                            && CollectionUtils.isNotEmpty(loanOrdersInfo.getOrdersInfoList().get(0).getPlanInfoList())) {
                        log.info("查询loan对客还款日期返回:{}", JSON.toJSONString(loanOrdersInfo));
                        List<OrdersInfo.PlanInfo> custPlans = loanOrdersInfo.getOrdersInfoList().get(0).getPlanInfoList();
                        Optional<OrdersInfo.PlanInfo> custPlan = custPlans.stream()
                                .filter(p -> p.getStageNo().intValue() == plan.getStageNo().intValue())
                                .findFirst();
                        if (custPlan.isPresent()) {
                            Date custDate = custPlan.get().getRepaymentDate();
                            int custDay = DateUtils.getDay(custDate);
                            //3.如果对客还款日期为当月的30号或者31号
                            if (DateUtils.compareDateByMonth(curDate, custDate) && (custDay == DAY_30 || custDay == DAY_31)) {
                                //4.28号<系统当前日期<对客还款日期
                                if (DateUtils.getDay(curDate) >= DAY_28 && DateUtils.getDay(curDate) < custDay) {
                                    return plan.getTotalAmount();
                                }
                            }
                        } else {
                            throw new CjjClientException(ErrorResponse.UNKNOWN_ERROR_CODE, "查询loan对客还款日期失败");
                        }
                    } else {
                        throw new CjjClientException(ErrorResponse.UNKNOWN_ERROR_CODE, "查询loan对客还款日期失败");
                    }
                }
            }
        }
        return getTrialAmount(stageOrder);
    }

    @Override
    public BankEnum getBank() {
        return BankEnum.YGXJCFC;
    }
}
