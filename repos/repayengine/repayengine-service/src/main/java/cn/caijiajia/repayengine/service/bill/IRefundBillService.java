package cn.caijiajia.repayengine.service.bill;

import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.repayengine.common.enums.RefundStatus;
import cn.caijiajia.repayengine.common.req.QueryRefundBillReq;
import cn.caijiajia.repayengine.common.vo.RefundBillVo;
import cn.caijiajia.repayengine.domain.bill.refund.RefundBill;
import cn.caijiajia.repayengine.domain.bo.wrapper.StageOrderWrapper;
import cn.caijiajia.repayengine.service.event.Event;
import cn.caijiajia.tradecommon.tradebase.entity.paging.PagingResult;

import java.util.Date;
import java.util.List;

public interface IRefundBillService {

    List<RefundBill> getByRepayApplyNo(String repayApplyNo);

    void updateStatusAndExtInfo(String refundBillNo, String incomeSerialNo, RefundStatus status, Date refundTime, String extInfo, String operator) throws CjjServerException;

    void lockRefund(String refundBillNo, RefundStatus status, String operator) throws CjjServerException;

    Long getTotalRefundAmount(Date date);

    /**
     * 判断订单是否已经发生过提前结清返现
     *
     * @param stageOrder
     * @return true 订单已经发生返现
     * false 订单未发生提前结清返现
     */
    boolean isStageOrderRefunded(StageOrderWrapper stageOrder);

    void initRefundBillEvent(RefundBill refundBill, Event event);

    void initRefundBillEvent(RefundBill refundBill);

    List<RefundBill> getByRefundBillNo(String refundBillNo);

    List<RefundBill> getByRepayApplyNoAndStageOrder(String repayApplyNo, String stageOrderNo);

    PagingResult<RefundBillVo> getByDef(QueryRefundBillReq def);

    void updateStatusAndDesc(String refundBillNo, RefundStatus status, String desc, String operator) throws CjjServerException;

    List<RefundBill> getByStageOrderNo(String uid, String stageOrderNo);

    /**
     * 批量查询指定用户下多个订单的退款记录
     * <p>
     * 用于批量退款幂等检查场景：一次SQL查出所有订单的退款记录，避免逐笔查询。
     * 调用方需在内存中按refundBillNo前缀过滤，判断是否属于同一批次。
     *
     * @param uid            用户ID
     * @param stageOrderNos  订单号列表，不能为空
     * @return 匹配的退款记录列表，空列表表示无记录
     */
    List<RefundBill> getByUidAndStageOrderNos(String uid, List<String> stageOrderNos);

    void updateCardNo(String refundBillNo, String cardNo);

    /**
     * 退款失败时，更新refundBill状态为失败，同时更新关联Event为失败
     */
    void failRefundBillAndEvent(String refundBillNo, String failDesc, String operator);
}
