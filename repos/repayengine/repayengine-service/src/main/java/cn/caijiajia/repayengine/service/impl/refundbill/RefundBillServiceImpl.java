package cn.caijiajia.repayengine.service.impl.refundbill;

import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.enums.HandleStatus;
import cn.caijiajia.repayengine.common.enums.RefundStatus;
import cn.caijiajia.repayengine.common.req.QueryRefundBillReq;
import cn.caijiajia.repayengine.common.req.base.BasePagingReq;
import cn.caijiajia.repayengine.common.vo.RefundBillVo;
import cn.caijiajia.repayengine.domain.bill.refund.RefundBill;
import cn.caijiajia.repayengine.domain.bo.wrapper.StageOrderWrapper;
import cn.caijiajia.repayengine.repository.dto.TEvent;
import cn.caijiajia.repayengine.repository.dto.TEventExample;
import cn.caijiajia.repayengine.repository.dto.TRefundBill;
import cn.caijiajia.repayengine.repository.dto.TRefundBillExample;
import cn.caijiajia.repayengine.repository.mapper.TEventMapper;
import cn.caijiajia.repayengine.repository.mapper.TRefundBillMapper;
import cn.caijiajia.repayengine.repository.slaveMapper.TRefundBillSlaveMapper;
import cn.caijiajia.repayengine.service.bill.IRefundBillService;
import cn.caijiajia.repayengine.service.configuration.Configs;
import cn.caijiajia.repayengine.service.event.Event;
import cn.caijiajia.repayengine.service.event.EventType;
import cn.caijiajia.repayengine.util.Args;
import cn.caijiajia.repayengine.util.DateUtil;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import cn.caijiajia.repayengine.util.RepayPagingUtils;
import cn.caijiajia.tradecommon.tradebase.entity.paging.PagingResult;
import cn.caijiajia.tradecommon.tradeutil.PagingUtils;
import com.alibaba.fastjson.JSON;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 提前结清还款返现单服务实现，提供返现记录查询、状态流转和事件处理能力。
 */
@Slf4j
@Service
public class RefundBillServiceImpl implements IRefundBillService {


    private static final String KEY_REPAY_APPLY_NO = "repayApplyNo";
    private static final String KEY_REPAY_REFUND = "refundBillNo";

    @Autowired
    private TRefundBillMapper refundBillMapper;
    @Autowired
    private TRefundBillSlaveMapper refundBillSlaveMapper;

    @Autowired
    private TEventMapper eventMapper;

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private Configs configs;


    @Override
    public List<RefundBill> getByRepayApplyNo(String repayApplyNo) {
        Args.notNull(repayApplyNo, "repayApplyNo");
        TRefundBillExample example = new TRefundBillExample();
        example.createCriteria().andRepayApplyNoEqualTo(repayApplyNo);
        List<TRefundBill> tRefundBills = refundBillMapper.selectByExample(example);
        return buildFromDb(tRefundBills);
    }

    @Override
    public void updateStatusAndExtInfo(String refundBillNo, String incomeSerialNo, RefundStatus status, Date refundTime, String extInfo, String operator) throws CjjServerException {
        Args.notNull(refundBillNo, "deductBillNo");
        Args.notNull(status, "status");
        TRefundBillExample example = new TRefundBillExample();
        example.createCriteria().andRefundBillNoEqualTo(refundBillNo);

        TRefundBill record = new TRefundBill();
        record.setRefundStatus(status.toString());
        record.setRefundDesc(StringUtils.left(status.getCaption(), 128));
        record.setUpdateAt(DateUtil.toDate(LocalDateTime.now()));
        record.setUpdateBy(operator);
        record.setExtInfo(extInfo);
        record.setIncomeSerialNo(incomeSerialNo);

        if (RefundStatus.REFUNDING == status && record.getRefundSubmitDatetime() == null) {
            // 第一次refunding 设置退款发起时间
            record.setRefundSubmitDatetime(DateUtil.toDate(LocalDateTime.now()));
        }
        if (status.isFinishedStatus()) {
            // 退款结束时间，不一定是成功
            record.setRefundResultDatetime(refundTime);
        }

        int count = refundBillMapper.updateByExampleSelective(record, example);
        checkUpdateResult(refundBillNo, count);
    }

    @Override
    @Transactional(rollbackFor = RuntimeException.class, transactionManager = "transactionManager0")
    public void lockRefund(String refundBillNo, RefundStatus status, String operator) throws CjjServerException {
        Args.notNull(refundBillNo, "deductBillNo");
        Args.notNull(status, "status");

        TRefundBillExample example = new TRefundBillExample();
        example.createCriteria().andRefundBillNoEqualTo(refundBillNo)
                .andRefundStatusIn(Lists.newArrayList(RefundStatus.INIT.toString()));
        TRefundBill record = new TRefundBill();
        record.setRefundStatus(status.toString());
        record.setRefundDesc(StringUtils.left(status.getCaption(), 128));
        record.setUpdateAt(DateUtil.toDate(LocalDateTime.now()));
        record.setUpdateBy(operator);

        int count = refundBillMapper.updateByExampleSelective(record, example);
        checkUpdateResult(refundBillNo, count);
    }

    @Override
    /**指定时间区间内需要退款的总金额*/
    @Deprecated
    public Long getTotalRefundAmount(Date currentDay) {
        TRefundBillExample example = new TRefundBillExample();
        TRefundBillExample.Criteria criteria = example.createCriteria();
        criteria.andCreateAtLessThan(currentDay);
        criteria.andRefundStatusNotIn(Arrays.asList(RefundStatus.REFUND_SUCCESS.toString(), RefundStatus.REFUNDING.toString(),
                RefundStatus.REFUND_FAILED.toString(), RefundStatus.ABORTED.toString()));

        Integer days = configs.getRefundIntervalDays();
        if (days != null) {
            criteria.andCreateAtGreaterThan(DateUtil.toDate(LocalDateTime.now().minusDays(1)));
        }
        return refundBillMapper.getTotalAmount(example);
    }

    @Override
    /**
     * 判断订单是否已经发生过提前结清返现
     *
     * @param stageOrder
     * @return true 订单已经发生返现
     * false 订单未发生提前结清返现
     */
    public boolean isStageOrderRefunded(StageOrderWrapper stageOrder) {
        List<RefundBill> refundBillList = getByStageOrderNo(stageOrder.getUid(), stageOrder.getStageOrderNo());
        return CollectionUtils.isNotEmpty(refundBillList);
    }

    @Override
    public void initRefundBillEvent(RefundBill refundBill, Event event) {

    }

    @Override
    @Transactional(rollbackFor = RuntimeException.class, transactionManager = "transactionManager0")
    public void initRefundBillEvent(RefundBill refundBill) {
        //构造退款事件
        Event event = Event.builder()
                .bizSerial(refundBill.getRefundBillNo())
                .eventNo(UUID.randomUUID().toString())
                .handleStatus(HandleStatus.INIT)
                .relationBizNo(refundBill.getRepayApplyNo())
                .eventData(buildReundEvent(refundBill.getRepayApplyNo(), refundBill.getRefundBillNo()).getEventData())
                .eventType(EventType.EVENTTYPE_REPAY_REFUND)
                .build();

        TRefundBill record = new TRefundBill();
        TEvent tEvent = new TEvent();
        BeanUtils.copyProperties(refundBill, record);
        BeanUtils.copyProperties(event, tEvent);
        record.setRefundStatus(refundBill.getRefundStatus().name());
        tEvent.setEventDataJsonStr(JSON.toJSONString(event.getEventData()));
        tEvent.setHandledTimes(0);
        tEvent.setNextHandleTime(DateUtil.toDate(LocalDateTime.now()));
        tEvent.setHandleStatus(event.getHandleStatus().name());
        tEvent.setRelationBizNo(event.getRelationBizNo());
        tEvent.setSystemNo(CommonConst.REPAY_ENGINE);
        tEvent.setCreateBy(CommonConst.REPAY_ENGINE);
        tEvent.setUpdateBy(CommonConst.REPAY_ENGINE);
        refundBillMapper.insertSelective(record);
        eventMapper.insertSelective(tEvent);
    }

    private Event buildReundEvent(String repayApplyNo, String refundBillNo) {
        Args.notNull(repayApplyNo, "repayApplyNo");
        Args.notNull(refundBillNo, "refundBillNo");
        return new Event(EventType.EVENTTYPE_REPAY_REFUND, buildEventData(repayApplyNo, refundBillNo), refundBillNo, repayApplyNo);
    }

    private static Map<String, String> buildEventData(String repayApplyNo, String refundBillNo) {
        HashMap<String, String> eventData = new HashMap<>();
        eventData.put(KEY_REPAY_APPLY_NO, repayApplyNo);
        eventData.put(KEY_REPAY_REFUND, refundBillNo);
        return eventData;
    }

    @Override
    public List<RefundBill> getByRefundBillNo(String refundBillNo) {
        Args.notNull(refundBillNo, "refundBillNo");
        TRefundBillExample example = new TRefundBillExample();
        example.createCriteria().andRefundBillNoEqualTo(refundBillNo);
        List<TRefundBill> tRefundBills = refundBillMapper.selectByExample(example);
        return buildFromDb(tRefundBills);
    }

    @Override
    public List<RefundBill> getByRepayApplyNoAndStageOrder(String repayApplyNo, String stageOrderNo) {
        Args.notNull(repayApplyNo, "repayApplyNo");
        Args.notNull(stageOrderNo, "stageOrderNo");
        TRefundBillExample example = new TRefundBillExample();
        example.createCriteria()
                .andRepayApplyNoEqualTo(repayApplyNo)
                .andStageOrderNoEqualTo(stageOrderNo);
        List<TRefundBill> tRefundBills = refundBillMapper.selectByExample(example);
        return buildFromDb(tRefundBills);
    }

    private void checkUpdateResult(String refundBillNo, int count) {
        if (count < 1) {
            throw REExceptionUtils.newServerException(ErrorCode.REPAY_DATA_TABLE_UPDATE_ERROR, "refundBillNo：" + refundBillNo);
        }
    }

    private List<RefundBill> buildFromDb(List<TRefundBill> tRefundBills) {
        return tRefundBills.stream().map(tRefundBill -> {
            RefundBill refundBill = new RefundBill();
            modelMapper.map(tRefundBill, refundBill);
            return refundBill;
        }).collect(Collectors.toList());
    }

    @Override
    public PagingResult<RefundBillVo> getByDef(QueryRefundBillReq req) {
        TRefundBillExample example = new TRefundBillExample();
        example.setOrderByClause("create_at DESC");
        TRefundBillExample.Criteria criteria = example.createCriteria()
                .andUidEqualTo(req.getUid());

        if (StringUtils.isNotEmpty(req.getStageOrderNo())) {
            criteria.andStageOrderNoEqualTo(req.getStageOrderNo());
        }
        if (StringUtils.isNotEmpty(req.getRepayApplyNo())) {
            criteria.andRepayApplyNoEqualTo(req.getRepayApplyNo());
        } else if(CollectionUtils.isNotEmpty(req.getRepayApplyNoList())){
            criteria.andRepayApplyNoIn(req.getRepayApplyNoList());
        }
        if (StringUtils.isNotEmpty(req.getRefundBillNo())) {
            criteria.andRefundBillNoEqualTo(req.getRefundBillNo());
        }
        if (req.getRefundType() != null) {
            criteria.andRefundTypeEqualTo(req.getRefundType().name());
        }
        if (req.getRefundStatus() != null) {
            criteria.andRefundStatusEqualTo(req.getRefundStatus().name());
        }
        if (req.getRefundSubmitDatetimeStart() != null && req.getRefundSubmitDatetimeEnd() != null) {
            criteria.andRefundSubmitDatetimeBetween(req.getRefundSubmitDatetimeStart(), req.getRefundSubmitDatetimeEnd());
        }

        PageInfo<TRefundBill> pageInfo = configs.getQueryFromSlaveSwitch() ?
                PageHelper.startPage(req.getPageNum(), req.getPageSize())
                        .doSelectPageInfo(() -> refundBillSlaveMapper.selectByExample(example)) :
                PageHelper.startPage(req.getPageNum(), req.getPageSize())
                        .doSelectPageInfo(() -> refundBillMapper.selectByExample(example));
        PagingResult<TRefundBill> rawResult = RepayPagingUtils.convertToPagingResult(pageInfo);

        return PagingUtils.typedQueryResult(rawResult, tRefundBill -> {
            RefundBillVo deductBillVo = modelMapper.map(tRefundBill, RefundBillVo.class);
            return deductBillVo;
        });
    }

    @Override
    public void updateStatusAndDesc(String refundBillNo, RefundStatus status, String desc, String operator) throws CjjServerException {
        Args.notNull(refundBillNo, "refundBillNo");
        Args.notNull(status, "status");
        Args.notNull(desc, "desc");
        TRefundBillExample example = new TRefundBillExample();
        example.createCriteria().andRefundBillNoEqualTo(refundBillNo);

        TRefundBill record = new TRefundBill();
        record.setRefundStatus(status.toString());
        record.setRefundDesc(StringUtils.left(desc, 128));
        record.setUpdateAt(DateUtil.toDate(LocalDateTime.now()));
        record.setUpdateBy(operator);

        int count = refundBillMapper.updateByExampleSelective(record, example);
        checkUpdateResult(refundBillNo, count);
    }

    @Override
    public List<RefundBill> getByStageOrderNo(String uid, String stageOrderNo) {
        Args.notNull(stageOrderNo, "stageOrderNo");
        TRefundBillExample example = new TRefundBillExample();
        example.createCriteria()
                .andUidEqualTo(uid)
                .andStageOrderNoEqualTo(stageOrderNo);
        List<TRefundBill> tRefundBills = refundBillMapper.selectByExample(example);
        return buildFromDb(tRefundBills);
    }

    @Override
    public List<RefundBill> getByUidAndStageOrderNos(String uid, List<String> stageOrderNos) {
        Args.notNull(uid, "uid");
        Args.notNull(stageOrderNos, "stageOrderNos");
        if (stageOrderNos.isEmpty()) {
            return new ArrayList<>();
        }
        TRefundBillExample example = new TRefundBillExample();
        example.createCriteria()
                .andUidEqualTo(uid)
                .andStageOrderNoIn(stageOrderNos);
        List<TRefundBill> tRefundBills = refundBillMapper.selectByExample(example);
        return buildFromDb(tRefundBills);
    }

    @Override
    public void updateCardNo(String refundBillNo, String cardNo) {
        Args.notNull(refundBillNo, "refundBillNo");
        Args.notNull(cardNo, "cardNo");
        TRefundBillExample example = new TRefundBillExample();
        example.createCriteria().andRefundBillNoEqualTo(refundBillNo);

        TRefundBill record = new TRefundBill();
        record.setCardNo(cardNo);
        record.setUpdateAt(DateUtil.toDate(LocalDateTime.now()));
        int count = refundBillMapper.updateByExampleSelective(record, example);
        checkUpdateResult(refundBillNo, count);
    }

    @Override
    @Transactional(rollbackFor = RuntimeException.class, transactionManager = "transactionManager0")
    public void failRefundBillAndEvent(String refundBillNo, String failDesc, String operator) {
        // 更新refundBill状态为失败
        updateStatusAndDesc(refundBillNo, RefundStatus.REFUND_FAILED, failDesc, operator);

        // 更新关联Event为失败
        TEvent updateEvent = new TEvent();
        updateEvent.setHandleStatus(HandleStatus.FAILED.name());
        updateEvent.setLastHandleMsg(StringUtils.left(failDesc, 200));
        updateEvent.setUpdateBy(operator);
        updateEvent.setUpdateAt(DateUtil.toDate(LocalDateTime.now()));

        TEventExample eventExample = new TEventExample();
        eventExample.createCriteria()
                .andBizSerialEqualTo(refundBillNo)
                .andEventTypeEqualTo(EventType.EVENTTYPE_REPAY_REFUND);
        eventMapper.updateByExampleSelective(updateEvent, eventExample);
    }

}
