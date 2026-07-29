package cn.caijiajia.repayengine.service.rebate;

import cn.caijiajia.loan.common.req.RefundIncomeReq;
import cn.caijiajia.repayengine.common.enums.rebatebill.RebateStatus;
import cn.caijiajia.repayengine.domain.bill.rebate.RebateBill;
import cn.caijiajia.repayengine.domain.bo.rebate.req.MergeRebateBillReq;
import cn.caijiajia.repayengine.domain.bo.rebate.req.QueryRebateBillResultReq;
import cn.caijiajia.repayengine.domain.bo.rebate.resp.RebateInvokerResponse;
import cn.caijiajia.repayengine.domain.bo.wrapper.StageOrderWrapper;
import cn.caijiajia.repayengine.service.constants.rebatebill.RebateBillStepEnum;
import cn.caijiajia.repayengine.service.event.Event;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

public interface IRebateService {

    List<RebateBill> getByRepayApplyNo(String repayApplyNo);

    /**
     * 优惠券返现发出
     */
    RebateInvokerResponse repayRebate(MergeRebateBillReq mergeRebateBillReq);

    /**
     * 优惠券返现状态查询
     */
    RebateInvokerResponse queryRebateStatus(QueryRebateBillResultReq queryRebateBillResultReq);

    /**
     * 返现通知核心
     *
     * @param rebateBills
     * @param requestType
     */
    void notifyRebateInfo2Loan(List<RebateBill> rebateBills, RefundIncomeReq.RequestEnum requestType);

    /**
     * 以所有订单为处理入口构建优惠返现单
     *
     * @param uid
     * @param repayApplyNo
     * @param stageOrderWrapperList
     */
    List<RebateBill> buildRebateBillList4StageOrders(String uid, String repayApplyNo, List<StageOrderWrapper> stageOrderWrapperList,String repayCardNo);


    /**
     * 以单个分期为处理入口构建优惠返现单
     *
     * @param uid
     * @param repayApplyNo
     * @param stageOrderWrapper
     * @param stagePlan
     */
    RebateBill buildRebateBill4StagePlan(String uid, String repayApplyNo, StageOrderWrapper stageOrderWrapper, StageOrderWrapper.StagePlan stagePlan);

    /**
     * 落rebate_bill 及 返现event
     *
     * @param uid
     * @param uid
     * @param rebateBillList
     * @return
     */
    List<RebateBill> doInitRebateEvent(String uid, List<RebateBill> rebateBillList);

    /**
     * rebate_bill 规则校验
     *
     * @param rebateBill
     * @param orderWrapper
     * @param stagePlan
     * @param rebateBillStepEnum
     */
    void checkRebateBillRules(RebateBill rebateBill, StageOrderWrapper orderWrapper, StageOrderWrapper.StagePlan stagePlan, RebateBillStepEnum rebateBillStepEnum);

    /**
     * 根据 uid 和本次还款的分期获取分期所属订单完整的分期信息,以及本次还款的分期的完整信息
     *
     * @param uid
     * @param stageOrderNoList
     * @param stagePlanNoList
     * @return
     */
    List<StageOrderWrapper> refreshStageOrderWrapperIfPayOff(String uid, List<String> stageOrderNoList, List<String> stagePlanNoList);

    /**
     * 返现单锁定，防止重复返现
     * 1.锁rebate_bill 更新为锁定状态
     * 2.锁event 更新为锁定状态
     *
     * @param stagePlanNoList
     * @param initRebateEvent
     * @return
     */
    boolean updateRebateInit2PreRebateByStagePlanNo(List<String> stagePlanNoList, Event initRebateEvent);

    void updateRebateBillByInvokerResponse(List<String> stagePlanList, RebateInvokerResponse rebateInvokerResponse, Event event);

    void updateRebateBillStatusWithDesc(List<String> stagePlanList, Event event, RebateStatus rebateStatus, String desc);

    /**
     * 更新返现表状态
     *
     * @param stagePlanNoList
     * @param rebateStatus
     * @param event
     */
    void updateStatus2Rebating(List<String> stagePlanNoList, RebateStatus rebateStatus, Event event);
}
