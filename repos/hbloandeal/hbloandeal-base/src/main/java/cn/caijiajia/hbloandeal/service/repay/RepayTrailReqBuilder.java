package cn.caijiajia.hbloandeal.service.repay;

import cn.caijiajia.hbloandeal.delegator.TradeOrderDelegator;
import cn.caijiajia.hbloandeal.lend.req.RepaymentTrialReq;
import cn.caijiajia.hbloandeal.util.DateUtil;
import cn.caijiajia.loan.common.bo.BillDetailBo;
import cn.caijiajia.loan.common.req.bill.BillQueryReq;
import cn.caijiajia.loan.common.resp.bill.BillQueryResp;
import cn.caijiajia.loan.proxy.LoanBillFeignClientProxy;
import cn.caijiajia.repayengine.common.enums.RepayCategory;
import cn.caijiajia.repayengine.common.req.RepayTrialReq;
import cn.caijiajia.tradeorder.common.req.stageorder.DcpStageOrderPlanQueryReq;
import cn.caijiajia.tradeorder.common.resp.view.DcpPendingPlanQueryByOrderResp;
import cn.caijiajia.tradeorder.common.resp.view.dom.PendingBillDom;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.joda.time.DateTime;
import org.joda.time.Days;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @Author: zhaoyakun
 * @CreateTime: 2019-09-09 14:07
 * @Description: 中台还款试算入参构建
 */
@Service
public class RepayTrailReqBuilder {

    @Autowired
    private LoanBillFeignClientProxy loanFeignClient;

    @Autowired
    private TradeOrderDelegator tradeOrderDelegator;

    /**
     * @param repaymentTrialReq 客户端传入的还款试算请求参数
     * @return 构建中台还款试算请求参数
     */
    public RepayTrialReq buildRepayTrialReq(RepaymentTrialReq repaymentTrialReq) {
        String uid = repaymentTrialReq.getUid();
        List<String> billCycleList = repaymentTrialReq.getBillCycleList();
        Integer repayAmount = repaymentTrialReq.getRepayAmount();

        RepayCategory repayCategory = this.getRepayCategory(billCycleList);

        List<RepayTrialReq.BillRepayTrial> billRepayTrials = Optional.ofNullable(billCycleList).orElseGet(Lists::newArrayList)
                .stream().map(billCycle -> buildBillRepayTrial(uid, billCycle)).collect(Collectors.toList());

        List<RepayTrialReq.StageRepayTrial> stageRepayTrialList = buildStageRepayTrial(uid, repaymentTrialReq.getDcpRepayOrderList());
        RepayTrialReq repayTrialReq = RepayTrialReq.builder()
                .uid(uid)
                .bizSerial(UUID.randomUUID().toString())
                .repayCategory(repayCategory)
                .build();
        if (CollectionUtils.isNotEmpty(stageRepayTrialList)) {
            repayTrialReq.setStageRepayTrialList(stageRepayTrialList);
        } else {
            repayTrialReq.setBillRepayTrialList(billRepayTrials);
            repayTrialReq.setRepayAmount(repayAmount);
        }
        return repayTrialReq;
    }

    /**
     * dcp分期还款试算参数 逾期与非逾期的不能一起还
     *
     * @param uid               用户id
     * @param dcpRepayOrderList dcp还款订单列表
     * @return
     */
    private List<RepayTrialReq.StageRepayTrial> buildStageRepayTrial(String uid, List<String> dcpRepayOrderList) {
        if (CollectionUtils.isEmpty(dcpRepayOrderList)) {
            return null;
        }
        List<RepayTrialReq.StageRepayTrial> stageRepayTrials = Lists.newArrayList();
        dcpRepayOrderList.forEach(orderNo -> {
            // by订单号查询用户所有待还分期信息
            DcpPendingPlanQueryByOrderResp dcpPendingPlanQueryByOrderResp = tradeOrderDelegator.queryDcpPendingBillByOrder(DcpStageOrderPlanQueryReq.builder().uid(uid).orderNo(orderNo).build());
            if (Objects.nonNull(dcpPendingPlanQueryByOrderResp)) {
                // 逾期账单列表
                List<PendingBillDom> exceedBillCycleList = dcpPendingPlanQueryByOrderResp.getPendingBillDomList().stream().filter(pendingBillDom -> Days.daysBetween(new DateTime(pendingBillDom.getPmtDueDate()), DateUtil.getStartDateTimeOfDay(new Date())).getDays() > 0).sorted(Comparator.comparing(PendingBillDom::getTermNo)).collect(Collectors.toList());
                if (CollectionUtils.isNotEmpty(exceedBillCycleList)) {
                    exceedBillCycleList.forEach(pendingBillDom -> stageRepayTrials.add(RepayTrialReq.StageRepayTrial.builder()
                            .stageNo(Integer.parseInt(pendingBillDom.getTermNo()))
                            .stagePlanNo(pendingBillDom.getTermId())
                            .stageOrderNo(orderNo)
                            .build()));
                } else {
                    dcpPendingPlanQueryByOrderResp.getPendingBillDomList().forEach(pendingBillDom -> stageRepayTrials.add(RepayTrialReq.StageRepayTrial.builder()
                            .stageNo(Integer.parseInt(pendingBillDom.getTermNo()))
                            .stagePlanNo(pendingBillDom.getTermId())
                            .stageOrderNo(orderNo)
                            .build()));
                }
            }
        });
        return stageRepayTrials;
    }

    /**
     * @param billCycleList 账期列表
     * @return 获取还款类型
     */
    private RepayCategory getRepayCategory(List<String> billCycleList) {
        RepayCategory repayCategory = RepayCategory.STAGE;
        if (CollectionUtils.isNotEmpty(billCycleList)) {
            repayCategory = RepayCategory.BILL;
        }
        return repayCategory;
    }

    /**
     * @param uid       用户id
     * @param billCycle 账期
     * @return 构建账期制还款试算入参
     */
    public RepayTrialReq.BillRepayTrial buildBillRepayTrial(String uid, String billCycle) {
        BillQueryReq billQueryReq = new BillQueryReq();
        billQueryReq.setUid(uid);
        billQueryReq.setExcludePayOff(true);
        billQueryReq.setQueryBillCycleRage(new BillQueryReq.QueryBillCycleRage(billCycle, billCycle));
        BillQueryResp billQueryResp = loanFeignClient.billQuery(billQueryReq);

        RepayTrialReq.BillRepayTrial billRepayTrial = RepayTrialReq.BillRepayTrial.builder()
                .billNo(billCycle)
                .billAmount(0)
                .build();

        if (billQueryResp != null && CollectionUtils.isNotEmpty(billQueryResp.getBills())) {
            billRepayTrial.setBillAmount(billQueryResp.getBills().stream().mapToInt(BillDetailBo::getLeftAmount).sum());
        }

        return billRepayTrial;
    }

}
