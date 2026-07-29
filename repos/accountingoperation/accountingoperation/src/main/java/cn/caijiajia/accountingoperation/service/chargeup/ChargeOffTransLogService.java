package cn.caijiajia.accountingoperation.service.chargeup;

import cn.caijiajia.accountingoperation.common.bo.ChargeOffDetailBo;
import cn.caijiajia.accountingoperation.common.bo.ChargeOffTransLogBo;
import cn.caijiajia.accountingoperation.common.req.ConfirmChargeOffReq;
import cn.caijiajia.accountingoperation.common.req.GetChargeOffLogsReq;
import cn.caijiajia.accountingoperation.common.req.GetChargeSummaryReq;
import cn.caijiajia.accountingoperation.common.resp.GetChargeOffLogsResp;
import cn.caijiajia.accountingoperation.common.resp.GetChargeSummaryResp;
import cn.caijiajia.accountingoperation.constant.ChargeOffStatusEnum;
import cn.caijiajia.accountingoperation.constant.ChargeOffTypeEnum;
import cn.caijiajia.accountingoperation.constant.ChargeUpConstants;
import cn.caijiajia.accountingoperation.domain.*;
import cn.caijiajia.accountingoperation.mapper.ChargeOffTransLogMapper;
import cn.caijiajia.accountingoperation.service.RefundService;
import cn.caijiajia.accountingoperation.service.offlinerepay.ChannelService;
import cn.caijiajia.accountingoperation.service.repayreserve.OfflineRepayReserveInfoService;
import cn.caijiajia.accountingoperation.util.DateTransUtil;
import cn.caijiajia.accountingoperation.util.DateUtil;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Date:2018/11/24
 * Time:下午3:45
 *
 * @author:lilongsheng
 */
@Service
public class ChargeOffTransLogService {

    @Autowired
    private ChargeOffTransLogMapper chargeOffTransLogMapper;

    @Autowired
    private ChannelService channelService;

    @Autowired
    private OverFlowPaymentService overFlowPaymentService;

    @Autowired
    private WorkOrderService workOrderService;

    @Autowired
    private ChargeOffDetailService chargeOffDetailService;

    @Autowired
    private OfflineRepayReserveInfoService offlineRepayReserveInfoService;

    @Autowired
    private RefundService refundService;

    private static final String CHARGE_OFF_SUCCESS = "CHARGE_OFF_SUCCESS";

    private static final Set<String> OFFLINE_REPAY_SET = Sets.newHashSet(ChargeOffTypeEnum.OFFLINE_PAY.name(), ChargeOffTypeEnum.SYSTEM_OFFLINE_PAY.name());
    private static final Set<String> REFUND_SET = Sets.newHashSet(ChargeOffTypeEnum.REFUND.name(), ChargeOffTypeEnum.SYSTEM_REFUND.name());

    private void setOffLinePayChargeOffTransLog(ChargeOffTransLog chargeOffTransLog, ConfirmChargeOffReq req) {
        chargeOffTransLog.setWorkNo(req.getWorkNo());
        chargeOffTransLog.setChargeOffType(req.getChargeOffType());
        setPublicChargeOffTransLog(chargeOffTransLog, req);
    }

    public void saveRefundChargeOff(ConfirmChargeOffReq req, ChargeOffWorkOrder chargeOffWorkOrder) {
        checkTransSerial(req);
        ChargeOffTransLog chargeOffTransLog = new ChargeOffTransLog();
        setRefundChargeOffTransLog(req, chargeOffTransLog);
        chargeOffTransLog.setCreatedAt(chargeOffWorkOrder.getCreatedAt());
        chargeOffTransLog.setChargeOffDate(new Date());
        chargeOffTransLogMapper.insertSelective(chargeOffTransLog);
    }

    private void setRefundChargeOffTransLog(ConfirmChargeOffReq req, ChargeOffTransLog chargeOffTransLog) {
        chargeOffTransLog.setChargeOffType(req.getChargeOffType());
        chargeOffTransLog.setWorkNo(req.getWorkNo());
        setPublicChargeOffTransLog(chargeOffTransLog, req);
    }

    private void setPublicChargeOffTransLog(ChargeOffTransLog chargeOffTransLog, ConfirmChargeOffReq req) {
        if (StringUtils.isNotEmpty(req.getChargeOffId())) {
            chargeOffTransLog.setChargeOffId(req.getChargeOffId());
        } else {
            chargeOffTransLog.setChargeOffId(ParameterThreadLocal.getName());
        }
        LocalDate localDate = DateTransUtil.stringToLocalDate(req.getChargeOffDate(), ChargeUpConstants.FORMAT_DATE);
        chargeOffTransLog.setChargeOffDate(DateTransUtil.localDateToDate(localDate));
        chargeOffTransLog.setBankSerial(req.getBankSerial());
        chargeOffTransLog.setTransSerial(req.getTransSerial());
        chargeOffTransLog.setAmount(req.getChargeOffAmount());
        chargeOffTransLog.setStatus(ChargeOffStatusEnum.CHARGE_OFF_SUCCESS.name());

    }

    public void checkTransSerial(ConfirmChargeOffReq req) {
        ChargeOffTransLogExample example = new ChargeOffTransLogExample();
        example.createCriteria().andTransSerialEqualTo(req.getTransSerial());
        List<ChargeOffTransLog> chargeOffTransLogs = chargeOffTransLogMapper.selectByExample(example);
        if (CollectionUtils.isNotEmpty(chargeOffTransLogs)) {
            throw new CjjClientException(ChargeUpConstants.CHARGE_OFF_DOING_CODE, ChargeUpConstants.CHARGE_OFF_DOING_MESSAGE);
        }
    }

    public void updateStatus(String transSerial, String status) {
        ChargeOffTransLogExample example = new ChargeOffTransLogExample();
        example.createCriteria().andTransSerialEqualTo(transSerial);
        ChargeOffTransLog chargeOffTransLog = new ChargeOffTransLog();
        chargeOffTransLog.setStatus(status);
        chargeOffTransLogMapper.updateByExampleSelective(chargeOffTransLog, example);
    }

    public List<GetChargeOffLogsResp> getChargeOffLogs(GetChargeOffLogsReq getChargeOffLogsReq) {
        List<GetChargeOffLogsResp> resps = Lists.newArrayList();
        ChargeOffTransLogExample example = new ChargeOffTransLogExample();
        example.createCriteria().andBankSerialEqualTo(getChargeOffLogsReq.getBankSerial())
                .andStatusEqualTo(ChargeOffStatusEnum.CHARGE_OFF_SUCCESS.name());
        example.setOrderByClause(" charge_off_date");
        List<ChargeOffTransLog> chargeOffTransLogs = chargeOffTransLogMapper.selectByExample(example);
        if (CollectionUtils.isNotEmpty(chargeOffTransLogs)) {
            setChargeOffLogsResp(chargeOffTransLogs, resps, getChargeOffLogsReq.getBankSerial());
        }
        return resps;
    }

    private void setChargeOffLogsResp(List<ChargeOffTransLog> logs, List<GetChargeOffLogsResp> resps,
            String bankSerail) {
        List<TChargeOffDetail> chargeOffDetailList = chargeOffDetailService.getChargeOffListByBankSerial(bankSerail);
        Map<String, String> remarkMap = chargeOffDetailList.stream()
                .collect(Collectors.toMap(TChargeOffDetail::getTransSerial, TChargeOffDetail::getRemark));

        for (ChargeOffTransLog log : logs) {
            GetChargeOffLogsResp resp = new GetChargeOffLogsResp();
            resp.setAmount(log.getAmount());
            LocalDateTime localDateTime = DateTransUtil.dateToLocalDateTime(log.getChargeOffDate());
            resp.setChargeOffTime(DateTransUtil.localDateTimeToString(localDateTime, ChargeUpConstants.FORMAT2_DATE_TIME));
            // 获取部门信息
            resp.setDeptInfo("");
            resp.setChargeOffType(log.getChargeOffType());
            resp.setWorkNo(log.getWorkNo());
            resp.setChargeOffId(getChargeOffId(log));
            resp.setRemark(remarkMap.get(log.getTransSerial()));
            resp.setTaskStatus(workOrderService.getTaskStatus(log.getWorkNo(), log.getChargeOffType()));
            resp.setWorkOrderSubmitTime(DateUtil.convert2Str(log.getCreatedAt(), DateUtil.ALL));
            resps.add(resp);
        }
    }

    /**
     * 获取发单人，可能是预约单，或者退款单
     *
     * @param log 销账日志
     * @return 发单人
     */
    private String getChargeOffId(ChargeOffTransLog log) {
        // 无工单号
        if (StringUtils.isBlank(log.getWorkNo())) {
            return log.getChargeOffId();
        }

        // 根据工单号查询预约流程
        OfflineRepayReserveProcess reserveProcess = offlineRepayReserveInfoService.finReserveInfoByWorkOrderNo(log.getWorkNo());
        if (reserveProcess != null && StringUtils.isNotBlank(reserveProcess.getReserveNo())) {
            // 根据预约单号查询预约信息
            OfflineRepayReserveInfo reserveInfo = offlineRepayReserveInfoService.offlineWorkOrderNoExists(reserveProcess.getReserveNo());
            if (reserveInfo != null) {
                return reserveInfo.getOperator();
            }
        }

        // 根据工单号查询退款订单
        Refund refund = refundService.getRefund(log.getWorkNo());
        if (refund != null) {
            return refund.getSubmitBy();
        }

        return log.getChargeOffId();
    }


    public void getSummaryInfo(GetChargeSummaryReq req, GetChargeSummaryResp getChargeSummaryResp) {
        if (StringUtils.isNotEmpty(req.getDateStart()) && StringUtils.isNotEmpty(req.getDateEnd())) {
            LocalDate localDateStart = DateTransUtil.stringToLocalDate(req.getDateStart(), ChargeUpConstants.FORMAT_DATE);
            Date dateStart = DateTransUtil.localDateToDate(localDateStart);
            LocalDate localDateEnd = DateTransUtil.stringToLocalDate(req.getDateEnd(), ChargeUpConstants.FORMAT_DATE);
            Date dateEnd = DateTransUtil.localDateToDate(localDateEnd.plusDays(1));
            dateEnd.setTime(dateEnd.getTime() - 1000);

            setChargeOffEnter(dateStart, dateEnd, getChargeSummaryResp, req.getChannel());
            setChargeOffRefund(dateStart, dateEnd, getChargeSummaryResp, req.getChannel());
        } else {
            setChargeOffEnter(null, null, getChargeSummaryResp, req.getChannel());
            setChargeOffRefund(null, null, getChargeSummaryResp, req.getChannel());
        }

    }

    private void setChargeOffRefund(Date dateStart, Date dateEnd, GetChargeSummaryResp getChargeSummaryResp, String channel) {
        List<ChargeOffTransLog> collect1 = getChargeOffTransLogs(dateStart, dateEnd, REFUND_SET, channel);

        if (CollectionUtils.isEmpty(collect1)) {
            getChargeSummaryResp.setRefundAccountNumTotal(0);
            getChargeSummaryResp.setRefundAccountAmountTotal((long) 0);
        } else {
            long sumRefundAmount = collect1.stream().mapToLong(ChargeOffTransLog::getAmount).sum();
            getChargeSummaryResp.setRefundAccountNumTotal(collect1.size());
            getChargeSummaryResp.setRefundAccountAmountTotal(sumRefundAmount);
        }

    }

    private ChargeOffTransLogExample getChargeOffTransLogExample(Date dateStart, Date dateEnd, Set<String> stringSet) {
        ChargeOffTransLogExample example = new ChargeOffTransLogExample();
        ChargeOffTransLogExample.Criteria criteria = example.createCriteria();
        if (dateStart != null && dateEnd != null) {
            criteria.andChargeOffDateBetween(dateStart, dateEnd);
        }
        criteria.andChargeOffTypeIn(Lists.newArrayList(stringSet));
        return example;
    }

    private void setChargeOffEnter(Date dateStart, Date dateEnd, GetChargeSummaryResp getChargeSummaryResp, String channel) {
        List<ChargeOffTransLog> collect1 = getChargeOffTransLogs(dateStart, dateEnd, OFFLINE_REPAY_SET, channel);
        if (CollectionUtils.isEmpty(collect1)) {
            getChargeSummaryResp.setEnterAccountNumTotal(0);
            getChargeSummaryResp.setEnterAccountAmountTotal((long) 0);
        } else {
            long sumEnterAmount = collect1.stream().mapToLong(ChargeOffTransLog::getAmount).sum();
            getChargeSummaryResp.setEnterAccountNumTotal(collect1.size());
            getChargeSummaryResp.setEnterAccountAmountTotal(sumEnterAmount);
        }

    }

    private List<ChargeOffTransLog> getChargeOffTransLogs(Date dateStart, Date dateEnd, Set<String> chargeOffType, String channel) {
        ChargeOffTransLogExample example = getChargeOffTransLogExample(dateStart, dateEnd, chargeOffType);
        List<ChargeOffTransLog> chargeOffTransLogs = chargeOffTransLogMapper.selectByExample(example);
        Set<String> bankSerials = Sets.newHashSet();
        chargeOffTransLogs.forEach(v -> bankSerials.add(v.getBankSerial()));
        List<String> bankSerialList = Lists.newArrayList();
        bankSerialList.addAll(bankSerials);
        if (CollectionUtils.isEmpty(bankSerialList)) {
            return null;
        }
        List<OverFlowPayment> overFlowPayments = overFlowPaymentService.queryOverFlowPaymentBybankSerials(bankSerialList);
        if (StringUtils.isNotBlank(channel)) {
            overFlowPayments.removeIf(v -> !v.getChannel().equals(channel));
        }
        if (CollectionUtils.isEmpty(overFlowPayments)) {
            return null;
        }
        List<String> channelBizName = channelService.getChannelBizName();
        List<OverFlowPayment> overFlowPaymentList = overFlowPayments.stream().filter(v -> channelBizName.contains(v.getChannel())).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(overFlowPaymentList)) {
            return null;
        }
        List<String> collect = overFlowPaymentList.stream().map(OverFlowPayment::getBankSerial).collect(Collectors.toList());
        // 过滤出该登录用户的销账记录
        return chargeOffTransLogs.stream().filter(v -> collect.contains(v.getBankSerial())).collect(Collectors.toList());
    }

    private String getUuid() {
        String uuid = UUID.randomUUID().toString();
        //去掉“-”符号
        return uuid.replaceAll("-", "");
    }

    public List<ChargeOffTransLog> getChargeOffLogsByOfflineRepayWorkOrderNo(List<String> workOrderNos) {
        ChargeOffTransLogExample example = new ChargeOffTransLogExample();
        example.createCriteria().andWorkNoIn(workOrderNos);
        return chargeOffTransLogMapper.selectByExample(example);
    }

    public void insertRecordWithRepayReverseByOfflineRepay(Integer enterAmount, String bankSerial, WorkOrderRepayReverseWithBLOBs repayReverseWorkOrder, String operator) {
        ChargeOffTransLog newRecord = new ChargeOffTransLog();
        newRecord.setAmount(-enterAmount);
        newRecord.setChargeOffDate(new Date());
        newRecord.setChargeOffType(ChargeOffTypeEnum.REPAY_REVERSE.name());
        newRecord.setBankSerial(bankSerial);
        newRecord.setTransSerial(getUuid());
        newRecord.setWorkNo(repayReverseWorkOrder.getWorkOrderNo());
        newRecord.setStatus(CHARGE_OFF_SUCCESS);
        newRecord.setChargeOffId(operator);
        newRecord.setCreatedAt(repayReverseWorkOrder.getCreatedAt());
        chargeOffTransLogMapper.insertSelective(newRecord);
    }

    public void insertRecordWithRepayReverseByShuhe(WorkOrderRepayReverseWithBLOBs workOrderRepayReverseWithBLOBs) {
        String bankSerial = workOrderRepayReverseWithBLOBs.getWorkOrderNo() + workOrderRepayReverseWithBLOBs.getIncomeSerial();
        ChargeOffTransLog newRecord = new ChargeOffTransLog();
        newRecord.setAmount(-workOrderRepayReverseWithBLOBs.getAmount());
        newRecord.setChargeOffDate(new Date());
        newRecord.setChargeOffType(ChargeOffTypeEnum.REPAY_REVERSE.name());
        // 数禾扣的冲销后挂账流水号用冲销工单号
        newRecord.setBankSerial(bankSerial);
        newRecord.setTransSerial(getUuid());
        newRecord.setWorkNo(workOrderRepayReverseWithBLOBs.getWorkOrderNo());
        newRecord.setStatus(CHARGE_OFF_SUCCESS);
        newRecord.setChargeOffId(workOrderRepayReverseWithBLOBs.getOperator());
        newRecord.setCreatedAt(workOrderRepayReverseWithBLOBs.getCreatedAt());
        chargeOffTransLogMapper.insertSelective(newRecord);

    }

    public List<ChargeOffTransLog> getChargeOffLogsWithBankSerial(String workOrderNo, String bankSerial) {
        ChargeOffTransLogExample example = new ChargeOffTransLogExample();
        example.createCriteria().andBankSerialEqualTo(bankSerial).andWorkNoEqualTo(workOrderNo);
        return chargeOffTransLogMapper.selectByExample(example);
    }

    public void updateRecord(ChargeOffDetailBo v) {
        ChargeOffTransLog chargeOffTransLog = new ChargeOffTransLog();
        BeanUtils.copyProperties(v, chargeOffTransLog);
        chargeOffTransLogMapper.insertSelective(chargeOffTransLog);
    }

    public void insertRecord(ChargeOffTransLogBo v) {
        ChargeOffTransLog record = new ChargeOffTransLog();
        BeanUtils.copyProperties(v, record);
        chargeOffTransLogMapper.insertSelective(record);
    }

    public List<ChargeOffTransLog> selectWithBankSerials(List<String> bankSerials) {
        ChargeOffTransLogExample example = new ChargeOffTransLogExample();
        example.createCriteria().andBankSerialIn(bankSerials);
        example.setOrderByClause("updated_at asc");
        return chargeOffTransLogMapper.selectByExample(example);
    }

    public void deleteWithWorkNo(List<String> workNos) {
        ChargeOffTransLogExample example = new ChargeOffTransLogExample();
        example.createCriteria().andWorkNoIn(workNos);
        chargeOffTransLogMapper.deleteByExample(example);

    }
}
