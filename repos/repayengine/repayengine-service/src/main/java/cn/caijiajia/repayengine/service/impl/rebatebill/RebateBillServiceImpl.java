package cn.caijiajia.repayengine.service.impl.rebatebill;

import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.enums.HandleStatus;
import cn.caijiajia.repayengine.common.enums.rebatebill.RebateStatus;
import cn.caijiajia.repayengine.common.req.QueryRebateBillReq;
import cn.caijiajia.repayengine.common.req.base.BasePagingReq;
import cn.caijiajia.repayengine.common.vo.RebateBillVo;
import cn.caijiajia.repayengine.common.vo.RefundBillVo;
import cn.caijiajia.repayengine.domain.bill.rebate.RebateBill;
import cn.caijiajia.repayengine.repository.dto.TRebateBill;
import cn.caijiajia.repayengine.repository.dto.TRebateBillExample;
import cn.caijiajia.repayengine.repository.dto.TRefundBill;
import cn.caijiajia.repayengine.repository.dto.TRefundBillExample;
import cn.caijiajia.repayengine.repository.mapper.TRebateBillMapper;
import cn.caijiajia.repayengine.repository.slaveMapper.TRebateBillSlaveMapper;
import cn.caijiajia.repayengine.repository.slaveMapper.TRefundBillSlaveMapper;
import cn.caijiajia.repayengine.service.bill.IRebateBillService;
import cn.caijiajia.repayengine.service.configuration.Configs;
import cn.caijiajia.repayengine.service.configuration.bo.RebateBillConfig;
import cn.caijiajia.repayengine.service.event.Event;
import cn.caijiajia.repayengine.service.event.EventType;
import cn.caijiajia.repayengine.service.event.IEventService;
import cn.caijiajia.repayengine.service.impl.event.handler.RepayRebateHandler;
import cn.caijiajia.repayengine.util.*;
import cn.caijiajia.tradecommon.tradebase.entity.paging.PagingResult;
import cn.caijiajia.tradecommon.tradeutil.PagingUtils;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

import static cn.caijiajia.repayengine.service.impl.event.handler.RepayRebateHandler.REBATE_EVENT_DATA_KEY_MAX_TRIGGER_TIME;
import static cn.caijiajia.repayengine.service.impl.event.handler.RepayRebateHandler.REBATE_EVENT_DATA_KEY_MIN_TRIGGER_TIME;
import static cn.caijiajia.repayengine.service.impl.event.handler.RepayRebateHandler.REBATE_EVENT_DATA_KEY_REBATE_STATUS;

/**
 * 优惠还款返现单服务实现，提供返现记录查询、状态流转和事件处理能力。
 *
 * @author GengZhuozhuo
 * @date 2021-06-04
 */
@Slf4j
@Service
public class RebateBillServiceImpl implements IRebateBillService {

    @Autowired(required = false)
    private TRebateBillMapper tRebateBillMapper;


    @Autowired
    private TRebateBillSlaveMapper tRebateBillSlaveMapper;

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private IEventService eventService;

    @Autowired
    private Configs configs;

    @Override
    public int batchInsertRebateBills(List<RebateBill> rebateBillList) {
        Args.notEmpty(rebateBillList, "rebateBillList");
        List<TRebateBill> tRebateBillList = rebateBillList.stream()
                .map(rebateBill -> {
                    TRebateBill record = new TRebateBill();
                    modelMapper.map(rebateBill, record);
                    return record;
                })
                .collect(Collectors.toList());
        return tRebateBillMapper.batchInsert(tRebateBillList);
    }

    @Override
    public void initRebateBillEvent(String uid, String payNo, String payType) {
        Args.notBlack(uid, "uid");
        Args.notBlack(payNo, "payNo");
        Args.notBlack(payType, "payType");

        String relationBizNo = buildRebateBillEventNo(payNo);

        List<Event> rebateEventList = eventService.getEventByRelationBizNoEventType(relationBizNo, EventType.EVENTTYPE_REPAY_REBATE);

        if (needCreateRebateEvent(rebateEventList, payType)) {
            // 根据窗口时间计算最大时间范围
            Event event = Event.builder()
                    .bizSerial(UUID.randomUUID().toString())
                    .eventNo(relationBizNo)
                    .eventType(EventType.EVENTTYPE_REPAY_REBATE)
                    .handleStatus(HandleStatus.INIT)
                    .nextHandleTime(DateUtil.toDate(fetchRebateBillEventNextHandleTime()))
                    .systemNo(CommonConst.REPAY_ENGINE)
                    .relationBizNo(relationBizNo)
                    .eventData(RepayRebateHandler.buildInitEventData(uid, payNo, payType, fetchMinRebateBillTrigger(), fetchMaxRebateBillTrigger()))
                    .build();
            eventService.saveEvent(event);
        }
    }


    /**
     * 获取触发优惠券返现时间,精确到秒
     *
     * @return
     */
    private LocalDateTime fetchRebateBillEventNextHandleTime() {
        RebateBillConfig rebateBillConfig = configs.getRebateBillConfig();
        Long rebateBillEventDelayDuration = rebateBillConfig.getRebateDelayHourDuration();
        return LocalDateTime.now().plusHours(2 * rebateBillEventDelayDuration);
    }

    /**
     * 获取触发优惠券返现时间,精确到秒
     *
     * @return
     */
    private LocalDateTime fetchMaxRebateBillTrigger() {
        RebateBillConfig rebateBillConfig = configs.getRebateBillConfig();
        Long rebateBillEventDelayDuration = rebateBillConfig.getRebateDelayHourDuration();
        return LocalDateTime.now().plusHours(rebateBillEventDelayDuration);
    }
    /**
     * 获取触发优惠券返现时间,精确到秒
     *
     * @return
     */
    private LocalDateTime fetchMinRebateBillTrigger() {
        RebateBillConfig rebateBillConfig = configs.getRebateBillConfig();
        Long rebateEventBeforeDurationTime = rebateBillConfig.getRebateEventBeforeDurationTime();
        return LocalDateTime.now().plusSeconds(-rebateEventBeforeDurationTime);
    }

    @Override
    public int updateStatusBizInfoByStagePlanNo(List<String> stagePlanNoList, RebateStatus rebateStatus, RebateBill rebateBill) {
        TRebateBill tRebateBill = new TRebateBill();
        if (rebateBill != null) {
            modelMapper.map(rebateBill, tRebateBill);
        }
        tRebateBill.setRebateStatus(rebateStatus.name());

        TRebateBillExample example = new TRebateBillExample();
        example.createCriteria()
                .andStagePlanNoIn(stagePlanNoList);

        return tRebateBillMapper.updateByExampleSelective(tRebateBill, example);
    }

    @Override
    public void updateRebateStatusInit2PreRebate(List<String> initStagePlanList) throws CjjServerException {

        TRebateBillExample example = new TRebateBillExample();
        example.createCriteria()
                .andStagePlanNoIn(initStagePlanList)
                .andRebateStatusEqualTo(RebateStatus.INIT.name());

        TRebateBill record = new TRebateBill();
        record.setRebateStatus(RebateStatus.PRE_REBATE.name());
        record.setRebateDesc(StringUtils.left(RebateStatus.PRE_REBATE.getCaption(), 128));

        int count = tRebateBillMapper.updateByExampleSelective(record, example);

        checkUpdateResult(count, initStagePlanList.get(0));
    }

    @Override
    public void updateRebateEventStatusInit2PreRebate(Event initRebateEvent) throws CjjServerException {
        initRebateEvent.getEventData().put(REBATE_EVENT_DATA_KEY_REBATE_STATUS, RebateStatus.PRE_REBATE.name());

        int count = eventService.updateEventData(initRebateEvent.getEventNo(), EventType.EVENTTYPE_REPAY_REBATE, initRebateEvent.getEventData(), null);

        checkUpdateResult(count, initRebateEvent.getEventNo());
    }

    @Override
    public void updateRebateEventDataByEventNoType(String eventNo, String eventType, Map<String, String> eventData) throws CjjServerException {
        Args.notBlack(eventNo, "eventNo");
        Args.notBlack(eventType, "eventType");
        Args.notEmpty(eventData, "eventData");

        int count = eventService.updateEventData(eventNo, eventType, eventData, null);

        checkUpdateResult(count, eventNo);
    }

    @Override
    public RebateBill getByStagePlan(String stagePlanNo) {
        Args.notBlack(stagePlanNo, "stagePlanNo");

        TRebateBillExample example = new TRebateBillExample();
        example.createCriteria()
                .andStagePlanNoEqualTo(stagePlanNo);
        List<TRebateBill> tRebateBills = tRebateBillMapper.selectByExample(example);
        if (CollectionUtils.isEmpty(tRebateBills)) {
            return null;
        }

        List<RebateBill> rebateBills = ConvertUtils.convert(tRebateBills, source -> modelMapper.map(source, RebateBill.class));
        return rebateBills.get(0);
    }

    @Override
    public List<RebateBill> listRebateBill(String payNo, RebateStatus rebateStatus, LocalDateTime minRebateBillEventTriggerTime, LocalDateTime maxRebateBillEventTriggerTime) {
        Args.notBlack(payNo, "payNo");
        Args.notNull(minRebateBillEventTriggerTime, "minRebateBillEventTriggerTime");
        Args.notNull(maxRebateBillEventTriggerTime, "maxRebateBillEventTriggerTime");
        Args.notNull(rebateStatus, "rebateStatus");

        TRebateBillExample example = new TRebateBillExample();
        Date minTriggerTime = DateUtil.toDate(minRebateBillEventTriggerTime);
        Date maxTriggerTime = DateUtil.toDate(maxRebateBillEventTriggerTime);
        example.createCriteria()
                .andPayNoEqualTo(payNo)
                .andRebateStatusEqualTo(rebateStatus.name())
                .andCreatedAtGreaterThanOrEqualTo(minTriggerTime)
                .andCreatedAtLessThanOrEqualTo(maxTriggerTime);
        List<TRebateBill> tRebateBills = tRebateBillMapper.selectByExample(example);
        return ConvertUtils.convert(tRebateBills, source -> modelMapper.map(source, RebateBill.class));
    }

    @Override
    public RebateBill getByRebateBillNo(String rebateBillNo) {
        Args.notBlack(rebateBillNo, "rebateBillNo");

        TRebateBillExample example = new TRebateBillExample();
        example.createCriteria()
                .andRebateBillNoEqualTo(rebateBillNo);
        List<TRebateBill> tRebateBills = tRebateBillMapper.selectByExample(example);
        if (CollectionUtils.isEmpty(tRebateBills)) {
            return null;
        }

        List<RebateBill> rebateBills = ConvertUtils.convert(tRebateBills, source -> modelMapper.map(source, RebateBill.class));
        return rebateBills.get(0);
    }


    /**
     * 根据rebateBillNo 和状态获取返现单
     * @param rebateBillNo 流水号
     * @param rebateStatus 状态
     * @return 返现单
     */
    @Override
    public RebateBill getByRebateBillNoAndStatus(String rebateBillNo, RebateStatus rebateStatus){
        Args.notBlack(rebateBillNo, "rebateBillNo");
        Args.notNull(rebateStatus, "rebateStatus");

        TRebateBillExample example = new TRebateBillExample();
        example.createCriteria()
                .andRebateBillNoEqualTo(rebateBillNo).andRebateStatusEqualTo(rebateStatus.name());
        List<TRebateBill> tRebateBills = tRebateBillMapper.selectByExample(example);
        if (CollectionUtils.isEmpty(tRebateBills)) {
            return null;
        }

        List<RebateBill> rebateBills = ConvertUtils.convert(tRebateBills, source -> modelMapper.map(source, RebateBill.class));
        return rebateBills.get(0);
    }


    @Override
    public PagingResult<RebateBillVo> getByDef(QueryRebateBillReq req) {
        TRebateBillExample example = new TRebateBillExample();
        example.setOrderByClause("created_at DESC");
        TRebateBillExample.Criteria criteria = example.createCriteria()
                .andUidEqualTo(req.getUid());

        if (StringUtils.isNotEmpty(req.getStageOrderNo())) {
            criteria.andStageOrderNoEqualTo(req.getStageOrderNo());
        }
        if (StringUtils.isNotEmpty(req.getRepayApplyNo())) {
            criteria.andRepayApplyNoEqualTo(req.getRepayApplyNo());
        } else if(CollectionUtils.isNotEmpty(req.getRepayApplyNoList())){
            criteria.andRepayApplyNoIn(req.getRepayApplyNoList());
        }
        if (StringUtils.isNotEmpty(req.getRebateBillNo())) {
            criteria.andRebateBillNoEqualTo(req.getRebateBillNo());
        }
        if (req.getRebateStatus() != null) {
            criteria.andRebateStatusEqualTo(req.getRebateStatus().name());
        }
        if (req.getTimeStart() != null) {
            criteria.andRebateSubmitDatetimeGreaterThanOrEqualTo(req.getTimeStart());
        }
        if (req.getTimeEnd() != null) {
            criteria.andRebateSubmitDatetimeLessThanOrEqualTo(req.getTimeEnd());
        }

        PageInfo<TRebateBill> pageInfo = configs.getQueryFromSlaveSwitch() ?
                PageHelper.startPage(req.getPageNum(), req.getPageSize())
                        .doSelectPageInfo(() -> tRebateBillSlaveMapper.selectByExample(example)) :
                PageHelper.startPage(req.getPageNum(), req.getPageSize())
                        .doSelectPageInfo(() -> tRebateBillMapper.selectByExample(example));
        PagingResult<TRebateBill> rawResult = RepayPagingUtils.convertToPagingResult(pageInfo);

        return PagingUtils.typedQueryResult(rawResult, tRebateBill -> {
            RebateBillVo rebateBillVo = modelMapper.map(tRebateBill, RebateBillVo.class);
            return rebateBillVo;
        });

    }

    /**
     * 根据返现单创建事件
     * @param uid 用户标识
     * @param initRebateBills 返现单
     */
    @Override
    public void createRebateBillEvent(String uid, List<RebateBill> initRebateBills) {
        initRebateBills.forEach(rebateBill -> {
                    // 每个返现单对应一个事件单
                    Event event = Event.builder()
                            .bizSerial(UUID.randomUUID().toString())
                            .eventNo(rebateBill.getRebateBillNo())
                            .eventType(EventType.EVENTTYPE_REPAY_REBATE)
                            .handleStatus(HandleStatus.INIT)
                            .nextHandleTime(DateUtil.toDate(fetchRebateBillEventNextHandleTime()))
                            .systemNo(CommonConst.REPAY_ENGINE)
                            .relationBizNo(rebateBill.getRebateBillNo())
                            .eventData(RepayRebateHandler.buildInitEventData(uid, rebateBill.getRebateBillNo(), rebateBill.getPayType()))
                            .build();
                    eventService.saveEvent(event);
        });

    }

    /**
     * 生成 Event 事件的流水号（evnetNo,relationBizNo）
     * 此处隐含认为银行卡号（银行卡 ID）和溢缴款账号不为空
     *
     * @return
     */
    private String buildRebateBillEventNo(String payNo) {
        RebateBillConfig rebateBillConfig = configs.getRebateBillConfig();
        Long rebateBillEventDelayDuration = rebateBillConfig.getRebateDelayHourDuration();
        LocalDateTime rebateBillEventTriggerTime = LocalDateTime.now().plusHours(rebateBillEventDelayDuration);
        LocalTime localTime = LocalTime.of(rebateBillEventTriggerTime.getHour(), 0, 0);
        LocalDateTime localDateTime = LocalDateTime.of(rebateBillEventTriggerTime.toLocalDate(), localTime);
        String formatDateString = DateUtil.toFormatDateString(DateUtil.toDate(localDateTime), DateUtil.DATE_YYMMDDHH_FORMAT);
        return new StringBuilder(Md5Util.md5Encode(payNo, "")).append(CommonConst.CHAR_SEPARATOR_UNDER_BAR).append(formatDateString).append(configs.getSystemFlag()).toString();
    }

    /**
     * 需要创建新的event
     * 1.payNo+yyyyMMdd关联的event不存在
     * 2.当前 rebateEventTriggerTime 所属（minRebateBillEventTriggerTime <= rebateEventTriggerTime <= maxRebateBillEventTriggerTime）的event已是返现中，则新增一个event
     * 2.当前分期返现不在待执行的返现分期合并范围内 （rebateEventTriggerTime < minRebateBillEventTriggerTime || rebateEventTriggerTime > maxRebateBillEventTriggerTime）
     *
     * @param eventList
     * @return
     */
    private boolean needCreateRebateEvent(List<Event> eventList, String payType) {
        if (CollectionUtils.isEmpty(eventList)) {
            return true;
        }

        Optional<Event> eventOpt = eventList.stream().filter(eventItem -> payType.equals(getValueFromEventData(eventItem, "payType"))).findFirst();
        if (!eventOpt.isPresent()) {
            return true;
        }

        Event event = eventOpt.get();
        String eventRebateStatus = getValueFromEventData(event, REBATE_EVENT_DATA_KEY_REBATE_STATUS);
        if (!RebateStatus.INIT.name().equals(eventRebateStatus)) {
            // 当前 rebateEventTriggerTime 所属（minRebateBillEventTriggerTime <= rebateEventTriggerTime <= maxRebateBillEventTriggerTime）的event已是返现中，则新增一个event
            return true;
        }

        String minTriggerTimeStr = getValueFromEventData(event, REBATE_EVENT_DATA_KEY_MIN_TRIGGER_TIME);
        String maxTriggerTimeStr = getValueFromEventData(event, REBATE_EVENT_DATA_KEY_MAX_TRIGGER_TIME);
        LocalDateTime minTriggerTime = DateUtil.parseDateString(minTriggerTimeStr);
        LocalDateTime maxTriggerTime = DateUtil.parseDateString(maxTriggerTimeStr);
        //如果当前事件（即当时返现优惠单生成的时间）在已知的某个Event时间的范围处理范围内，则此范围内的优惠返现都应该是在同一个 Event 事件中触发的
        if (LocalDateTime.now().isAfter(minTriggerTime) && LocalDateTime.now().isBefore(maxTriggerTime)) {
            return false;
        }
        return true;
    }

    private String getValueFromEventData(Event rbEvent, String eventDataKey) {
        Map<String, String> eventData = rbEvent.getEventData();
        return eventData.get(eventDataKey);
    }

    private void checkUpdateResult(int count, String keyNo) {
        if (count < 1) {
            throw REExceptionUtils.newServerException(ErrorCode.REPAY_DATA_TABLE_UPDATE_ERROR, keyNo);
        }
    }
}
