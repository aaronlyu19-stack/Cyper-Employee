package cn.caijiajia.repayengine.service.bill;

import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.repayengine.common.enums.rebatebill.RebateStatus;
import cn.caijiajia.repayengine.common.req.QueryRebateBillReq;
import cn.caijiajia.repayengine.common.vo.RebateBillVo;
import cn.caijiajia.repayengine.domain.bill.rebate.RebateBill;
import cn.caijiajia.repayengine.service.event.Event;
import cn.caijiajia.tradecommon.tradebase.entity.paging.PagingResult;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public interface IRebateBillService {

    /**
     * 批量插入rebateBill
     *
     * @param rebateBills
     */
    int batchInsertRebateBills(List<RebateBill> rebateBills);

    /**
     * 落 优惠券返现event
     */
    void initRebateBillEvent(String uid, String payNo, String payType);

    /**
     * 根据分期号更新 rebate_bill 状态为退款处理中 及 入账流水号
     *
     * @param stagePlanNoList
     * @param rebateStatus
     * @param rebateBill
     * @return
     */
    int updateStatusBizInfoByStagePlanNo(List<String> stagePlanNoList, RebateStatus rebateStatus, RebateBill rebateBill);

    /**
     * rebate_bill by 分期锁单
     *
     * @param initStagePlanList
     * @throws CjjServerException
     */
    void updateRebateStatusInit2PreRebate(List<String> initStagePlanList) throws CjjServerException;

    /**
     * 锁返现 event
     *
     * @param initRebateEvent
     * @throws CjjServerException
     */
    void updateRebateEventStatusInit2PreRebate(Event initRebateEvent) throws CjjServerException;

    /**
     * 更新eventData中value
     *
     * @return
     * @throws CjjServerException
     */
    void updateRebateEventDataByEventNoType(String eventNo, String eventType, Map<String, String> eventData) throws CjjServerException;

    /**
     * 根据分期号获取rebateBill，一个分期号对应一条rebateBill
     *
     * @param stagePlanNo
     * @return
     */
    RebateBill getByStagePlan(String stagePlanNo);

    // todo-gzz: error payNo + rebateStatus + rebateSubmitTrigger 联合索引

    /**
     * 获取收款账号出款范围内交易记录
     *
     * @param payNo
     * @param minRebateBillEventTriggerTime
     * @param maxRebateBillEventTriggerTime
     * @return
     */
    List<RebateBill> listRebateBill(String payNo, RebateStatus rebateStatus, LocalDateTime minRebateBillEventTriggerTime, LocalDateTime maxRebateBillEventTriggerTime);

    /**
     * 根据rebateBillNo获取返现单
     *
     * @param rebateBillNo
     * @return
     */
    RebateBill getByRebateBillNo(String rebateBillNo);

    /**
     * 根据rebateBillNo 和状态获取返现单
     * @param rebateBillNo 流水号
     * @param rebateStatus 状态
     * @return 返现单
     */
    RebateBill getByRebateBillNoAndStatus(String rebateBillNo, RebateStatus rebateStatus);

    /**
     * 分页查询优惠返现列表
     * @param req
     * @return
     */
    PagingResult<RebateBillVo> getByDef(QueryRebateBillReq req);

    /**
     * 根据返现单创建事件
     * @param uid 用户标识
     * @param initRebateBills 返现单
     */
    void createRebateBillEvent(String uid, List<RebateBill> initRebateBills);
}
