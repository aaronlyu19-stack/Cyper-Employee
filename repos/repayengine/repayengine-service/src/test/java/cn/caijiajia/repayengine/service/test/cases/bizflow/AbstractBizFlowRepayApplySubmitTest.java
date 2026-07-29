//package cn.caijiajia.repayengine.service.test.cases.bizflow;
//
//import cn.caijiajia.repayengine.common.req.RepayApplySubmitReq;
//import cn.caijiajia.repayengine.common.req.RepayTrialReq;
//import cn.caijiajia.repayengine.common.resp.RepayTrialResp;
//import cn.caijiajia.repayengine.service.util.RepayCategoryConverter;
//import cn.caijiajia.repayengine.service.test.cases.AbstractRepayApplySubmitTest;
//import com.google.common.collect.Lists;
//import org.apache.commons.lang3.ObjectUtils;
//
//import java.util.List;
//import java.util.Map;
//import java.util.UUID;
//import java.util.stream.Collectors;
//
///**
// * @author liMingLiang
// * @date 2020/9/1
// */
//public abstract class AbstractBizFlowRepayApplySubmitTest extends AbstractRepayApplySubmitTest {
//
//
//    /**
//     * 还款试算，根据还款试算结果刷新还款请求的还款金额
//     */
//    protected void applyRepayTrial4Stage(RepayApplySubmitReq req) {
//        RepayTrialResp trialResp = repayApplyBizFlowService.repayTrial(buildRepayTrialReq(req));
//        req.setRepayAmount(trialResp.getRepayAmount());
//        for (RepayApplySubmitReq.StagePlanItem stagePlanItem : req.getStagePlanItemList()) {
//            stagePlanItem.setAmount(trialResp.getRepayAmount());
//        }
//        for (RepayApplySubmitReq.PayItem payItem : req.getPayItemList()) {
//            payItem.setPayAmount(trialResp.getRepayAmount());
//        }
//    }
//
//
//    /**
//     * 还款试算，根据还款试算结果刷新还款请求的还款金额
//     */
//    protected void applyRepayTrial4Bill(RepayApplySubmitReq req) {
//        RepayTrialResp repayTrialResp = repayApplyBizFlowService.repayTrial(buildRepayTrialReq(req));
//        Map<String, RepayTrialResp.StageRepayTrial> stringStageRepayTrialMap = repayTrialResp.getPlanRepayTrialList().stream().collect(Collectors.toMap(RepayTrialResp.StageRepayTrial::getStagePlanNo, stageRepayTrial -> stageRepayTrial));
//        for (RepayApplySubmitReq.StagePlanItem stagePlanItem : req.getStagePlanItemList()) {
//            stagePlanItem.setAmount(stringStageRepayTrialMap.get(stagePlanItem.getStagePlanNo()).getPlanRepayAmount());
//        }
//
//        List<RepayApplySubmitReq.PayItem> payItemList = Lists.newArrayList();
//        //选择支付方式最复杂的那种支付组合
//        int maxPaymentTypeListSize = 0;
//        int maxPaymentTypeListIndex = 0;
//        for (int i = 0; i < repayTrialResp.getPaymentTypeList().size(); ++i) {
//            if (repayTrialResp.getPaymentTypeList().get(i).size() > maxPaymentTypeListSize) {
//                maxPaymentTypeListSize = repayTrialResp.getPaymentTypeList().get(i).size();
//                maxPaymentTypeListIndex = i;
//            }
//        }
//        repayTrialResp.getPaymentTypeList().get(maxPaymentTypeListIndex).forEach(
//                paymentToolItem -> {
//                    RepayApplySubmitReq.PayItem payItem = RepayApplySubmitReq.PayItem.builder()
//                            .payType(paymentToolItem.getPayType())
//                            .payAmount(paymentToolItem.getPaymentAmount())
//                            .payInstrumentNo(ObjectUtils.defaultIfNull(paymentToolItem.getPaymentId(), UUID.randomUUID().toString())).build();
//                    payItemList.add(payItem);
//                }
//        );
//        req.setPayItemList(payItemList.stream().filter(payItem -> payItem.getPayType() != null).collect(Collectors.toList()));
//        req.setRepayAmount(payItemList.stream().mapToInt(RepayApplySubmitReq.PayItem::getPayAmount).sum());
//    }
//
//    /**
//     * 构建还款试算的请求报文
//     */
//    private RepayTrialReq buildRepayTrialReq(RepayApplySubmitReq repayApplyReq) {
//        return RepayTrialReq.builder()
//                .uid(repayApplyReq.getUid())
//                .bizSerial(repayApplyReq.getBizSerial())
//                .repayCategory(RepayCategoryConverter.repayCategory(repayApplyReq.getRepayType()))
//                .repayAmount(repayApplyReq.getRepayAmount())
//                .stageRepayTrialList(getStageRepayTrialList(repayApplyReq))
//                .build();
//    }
//
//    /**
//     * 构建还款试算的请求报文-分期信息
//     */
//    private List<RepayTrialReq.StageRepayTrial> getStageRepayTrialList(RepayApplySubmitReq repayApplyReq) {
//        List<RepayTrialReq.StageRepayTrial> stageRepayTrialList = Lists.newArrayList();
//
//        repayApplyReq.getStagePlanItemList().forEach(item -> {
//            RepayTrialReq.StageRepayTrial stageRepayTrial = RepayTrialReq.StageRepayTrial.builder()
//                    .stageOrderNo(item.getOrderNo())
//                    .stageNo(item.getStageNo())
//                    .stagePlanNo(item.getStagePlanNo())
//                    .build();
//            stageRepayTrialList.add(stageRepayTrial);
//        });
//        return stageRepayTrialList;
//    }
//}
