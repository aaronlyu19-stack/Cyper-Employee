package cn.caijiajia.accountingoperation.service.repayreserve;

import cn.caijiajia.accountingoperation.bo.offlinerepay.OfflineProcessExt;
import cn.caijiajia.accountingoperation.bo.reserverepay.OfflineReserveRepayQueryBo;
import cn.caijiajia.accountingoperation.bo.trail.EnjoyTrailBO;
import cn.caijiajia.accountingoperation.common.bo.repayreserve.OfflineRepayReserveDetailItem;
import cn.caijiajia.accountingoperation.common.bo.repayreserve.OfflineRepayReserveInfoItem;
import cn.caijiajia.accountingoperation.common.constants.ReservePlatformEnum;
import cn.caijiajia.accountingoperation.common.constants.ReserveStatusEnum;
import cn.caijiajia.accountingoperation.common.msg.OfflineRepayReserveMsg;
import cn.caijiajia.accountingoperation.common.req.reserve.OfflineReserveRepayReq;
import cn.caijiajia.accountingoperation.common.resp.OfflineRepayReserveTrialResp;
import cn.caijiajia.accountingoperation.common.resp.reserve.OfflineReserveRepayQueryResp;
import cn.caijiajia.accountingoperation.common.resp.reserve.OfflineReserveRepayResp;
import cn.caijiajia.accountingoperation.constant.Constants;
import cn.caijiajia.accountingoperation.constant.manualdeduct.OverDueStatusEnum;
import cn.caijiajia.accountingoperation.constant.manualdeduct.enjoy.TradeTypeEnum;
import cn.caijiajia.accountingoperation.domain.OfflineRepayReserveProcess;
import cn.caijiajia.accountingoperation.domain.OfflineRepayReserveProcessExample;
import cn.caijiajia.accountingoperation.integration.InnerssoVoFeignClientProxy;
import cn.caijiajia.accountingoperation.integration.OfflineReserveRepayClientProxy;
import cn.caijiajia.accountingoperation.integration.RangeType;
import cn.caijiajia.accountingoperation.integration.TnqBillClientProxy;
import cn.caijiajia.accountingoperation.mapper.OfflineRepayReserveProcessMapper;
import cn.caijiajia.accountingoperation.service.manualdeduct.enjoy.EnjoyTrialService;
import cn.caijiajia.accountingoperation.service.remittance.OrderInfoService;
import cn.caijiajia.accountingoperation.util.DateUtil;
import cn.caijiajia.bizevent.service.EventProducer;
import cn.caijiajia.innersso.vo.Org;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.riskaccountengine.common.req.RiskAccountReq;
import cn.caijiajia.riskaccountengine.common.resp.RiskAccountResp;
import cn.caijiajia.riskaccountengine.feignclient.CreditAccountFeignClient;
import cn.sunline.cls.param.enums.ReserveStatus;
import cn.sunline.cls.param.enums.TermStatus;
import cn.sunline.feignclient.model.tnq.TNQBillRespFeign;
import cn.sunline.feignclient.model.tnq.bill.LoanInfoNewItemFeignV2;
import cn.sunline.feignclient.model.tnq.bill.LoanTermNewItemFeignV2;
import cn.sunline.yer.dictionary.enums.RespCode;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * <pre>
 * 预约线下还款处理服务
 * </pre>
 *
 * @author wangtaotao
 * @date 2021/6/29
 */
@Service
@Slf4j
public class OfflineReserveRepayHandleService {

    @Autowired
    private OfflineReserveRepayClientProxy offlineReserveRepayClientProxy;
    @Autowired
    private OfflineRepayReserveProcessMapper offlineRepayReserveProcessMapper;
    @Autowired
    private HandleOfflineReserveRepayProcessService handleOfflineReserveRepayProcessService;
    @Autowired
    private ReserveCommonService reserveCommonService;
    @Autowired
    private TnqBillClientProxy tnqBillClientProxy;
    @Autowired
    private EnjoyTrialService enjoyTrialService;
    @Autowired
    private InnerssoVoFeignClientProxy innerssoVoFeignClientProxy;
    @Autowired
    private OfflineRepayReserveService offlineRepayReserveService;
    @Autowired
    private OfflineReserveQueryService offlineReserveQueryService;
    @Autowired
    private OrderInfoService orderInfoService;
    @Autowired
    private EventProducer eventProducer;
    @Autowired
    private CreditAccountFeignClient creditAccountFeignClient;

    //预约成功
    public static final String MSG_SUCCESS = "msg_suc";
    //预约失效
    public static final String MSG_LOSE = "msg_lose";

    /**
     * 1. 同步信息到表offline_repay_reserve_process
     * 2. 调loancore更新预约状态为SYNC
     *
     * @param reserveRepayDetail
     */
    @Transactional(transactionManager = "transactionManager0", rollbackFor = Exception.class)
    public void syncOfflineReserveRepayInfo(OfflineReserveRepayQueryResp.ReserveRepayDetail reserveRepayDetail, String invokeFlag) {
        log.info("OfflineReserveRepayHandleService start reserveNo = {}", reserveRepayDetail.getReserveNo());
        OfflineRepayReserveInfoItem offlineRepayReserveInfo = reserveRepayDetail.getOfflineRepayReserveInfoItem();
        String uid = offlineRepayReserveInfo.getUid();
        String reserveNo = reserveRepayDetail.getReserveNo();

        // 重新试算，并更新核心金额
        updateReserveDetailRepayAmount(reserveRepayDetail, Constants.INNER_INVOKE);

        // 更新核心状态 = SYNC，并保存数据到本地
        OfflineReserveRepayReq offlineReserveRepayReq = new OfflineReserveRepayReq();
        offlineReserveRepayReq.setUid(uid);
        offlineReserveRepayReq.setReserveNo(reserveNo);
        offlineReserveRepayReq.setReserveStatus(ReserveStatus.SYNC.name());
        offlineReserveRepayReq.setCurrentReserveStatus(offlineRepayReserveInfo.getReserveStatus());
        OfflineReserveRepayResp offlineReserveRepayResp = offlineReserveRepayClientProxy.saveOfflineRepayReserveInfo(offlineReserveRepayReq, invokeFlag);
        if (RespCode.isSuccess(offlineReserveRepayResp.getRespCode())) {
            Org department = innerssoVoFeignClientProxy.getUserOrg(offlineRepayReserveInfo.getCreatorId());
            OfflineRepayReserveProcess record = buildOfflineRepayReserveProcess(offlineRepayReserveInfo, department, getReserveCustStatus(uid));
            offlineRepayReserveProcessMapper.insert(record);

            //预约成功通知
            sendReserveSucMsg(uid, reserveNo, department, offlineRepayReserveInfo.getReserveChannel(), offlineRepayReserveInfo.getSubmitAmount());
        }
    }

    /**
     * 发送预约成功短信
     * @param uid
     * @param reserveNo
     * @param department
     * @param platformEnum
     * @param reserveAmount
     */
    public void sendReserveSucMsg(String uid, String reserveNo, Org department, String platformEnum, Integer reserveAmount) {
        //预约成功通知
        OfflineRepayReserveMsg offlineRepayReserveMsg = bulidReserveMsg(uid, reserveNo, department, platformEnum, reserveAmount, MSG_SUCCESS);
        if(offlineRepayReserveMsg != null) {
            log.info("【线下还款预约成功通知】发送消息，消息：{}", JSON.toJSONString(offlineRepayReserveMsg));
            eventProducer.send(Constants.USR_COMP_OFL_DDT_RESV, System.currentTimeMillis(), uid, offlineRepayReserveMsg);
        }

    }

    /**
     * 获取预约时客户逾期状态
     * @param uid
     * @return
     */
    public OfflineProcessExt getReserveCustStatus(String uid) {
        OfflineProcessExt ext = new OfflineProcessExt();
        ext.setCustSatus(OverDueStatusEnum.U.name());
        List<RiskAccountResp> riskAccountList = creditAccountFeignClient.riskAccountList(RiskAccountReq.builder().uid(uid).build());
        if(CollectionUtils.isNotEmpty(riskAccountList)) {
            boolean isAllMatch = riskAccountList.stream().allMatch(risk -> risk.getExceedStatus().equals(Constants.EXCEED_STATUS_M0));
            if(!isAllMatch) {
                ext.setCustSatus(OverDueStatusEnum.O.name());
            }
        }
        return ext;
    }

    /**
     * 构建预约成功消息体
     * @param uid
     * @param reserveNo
     * @param department
     * @param platformEnum
     * @param reserveAmount
     * @return
     */
    private OfflineRepayReserveMsg bulidReserveMsg(String uid, String reserveNo, Org department, String platformEnum, Integer reserveAmount, String msgType) {
        //app透传,OP区分 客服/贷后
        String sceneCode = "APP端";
        if(ReservePlatformEnum.OP.name().equals(platformEnum)) {
            sceneCode = offlineRepayReserveService.convertOperatorGroup(department.getPathLabel());
        }
        if(StringUtils.isNotEmpty(sceneCode)) {
            BigDecimal amount = new BigDecimal(reserveAmount).divide(new BigDecimal(100));
            String reserveSplit = reserveNo.substring(reserveNo.length()-4);
            return OfflineRepayReserveMsg.builder().bizSerial(reserveNo).msgType(msgType).uid(uid).reserveNo(reserveSplit).sceneCode(sceneCode).repayAmount(amount).build();
        }
        return null;
    }

    /**
     * 构建已预约流程信息
     *
     * @param offlineRepayReserveInfo
     * @param department              部门信息
     * @param extend
     * @return
     */
    public OfflineRepayReserveProcess buildOfflineRepayReserveProcess(OfflineRepayReserveInfoItem offlineRepayReserveInfo,
                                                                       Org department, OfflineProcessExt extend) {
        OfflineRepayReserveProcess record = new OfflineRepayReserveProcess();
        record.setUid(offlineRepayReserveInfo.getUid());
        record.setReserveNo(offlineRepayReserveInfo.getReserveNo());
        record.setReserveStatus(ReserveStatusEnum.SYNC.name());
        record.setRemark(offlineRepayReserveInfo.getRemark());
        record.setParRepaymentFlag(offlineRepayReserveInfo.getParRepaymentFlag());
        record.setSuperiorReserveNo(offlineRepayReserveInfo.getSuperiorReserveNo());
        record.setCreatedId(offlineRepayReserveInfo.getCreatorId());
        record.setCreatedBy("SYSTEM");
        record.setCreatedAt(new Date());
        record.setUpdatedAt(new Date());
        record.setUpdatedBy("SYSTEM");
        record.setPathLabel(department != null ? department.getPathLabel() : null);
        record.setExtend(JSONObject.toJSONString(extend));
        return record;
    }

    /**
     * 重新试算，并更新核心金额
     */
    private void updateReserveDetailRepayAmount(OfflineReserveRepayQueryResp.ReserveRepayDetail reserveRepayDetail, String invokeFlag) {
        OfflineRepayReserveInfoItem offlineRepayReserveInfo = reserveRepayDetail.getOfflineRepayReserveInfoItem();
        String uid = offlineRepayReserveInfo.getUid();
        String reserveNo = reserveRepayDetail.getReserveNo();
        OfflineRepayReserveInfoItem offlineRepayReserveInfoItem = reserveRepayDetail.getOfflineRepayReserveInfoItem();
        String reserveChannel = offlineRepayReserveInfoItem.getReserveChannel();
        // 如果是APP渠道，重新试算，并将试算后的明细金额推送核心更新
        if (Constants.APP_CHANNEL.equals(reserveChannel)) {
            log.info("app渠道单子");
            // 处理APP渠道的单子
            handleAppChannel(reserveRepayDetail, uid, reserveNo, invokeFlag);
            return;
        }
    }


    /**
     * 处理APP渠道的单子
     *
     * @param reserveRepayDetail
     * @param uid
     * @param reserveNo
     */
    private void handleAppChannel(OfflineReserveRepayQueryResp.ReserveRepayDetail reserveRepayDetail, String uid, String reserveNo, String invokeFlag) {
        try {
            // 处理APP渠道by账单
            if (TradeTypeEnum.STMT.name().equals(reserveRepayDetail.getOfflineRepayReserveInfoItem().getTradeType())) {
                handleAppChannelByStmt(reserveRepayDetail, uid, reserveNo);
                return;
            }
            // 处理APP渠道by订单
            handleAppChannelByOrder(reserveRepayDetail, uid, reserveNo);
        } catch (Exception e) {
            log.warn("处理APP渠道的单子 = {}, ", reserveNo, e);
            String errorMsg = "";
            if (e instanceof CjjClientException) {
                errorMsg = "所提交分期的状态发生变化";
                OfflineReserveRepayReq offlineReserveRepayReq = new OfflineReserveRepayReq();
                offlineReserveRepayReq.setUid(uid);
                offlineReserveRepayReq.setReserveNo(reserveNo);
                offlineReserveRepayReq.setReserveStatus(ReserveStatus.FAIL.name());
                offlineReserveRepayReq.setErrorMsg(errorMsg);
                offlineReserveRepayReq.setCurrentReserveStatus(reserveRepayDetail.getOfflineRepayReserveInfoItem().getReserveStatus());
                offlineReserveRepayClientProxy.saveOfflineRepayReserveInfo(offlineReserveRepayReq, invokeFlag);
            }
        }
    }


    /**
     * 处理APP渠道by订单
     *
     * @param reserveRepayDetail
     * @param uid
     * @param reserveNo
     */
    private void handleAppChannelByOrder(OfflineReserveRepayQueryResp.ReserveRepayDetail reserveRepayDetail, String uid, String reserveNo) {
        log.info("处理APP渠道by订单");
        List<OfflineRepayReserveDetailItem> offlineRepayReserveDetailItems = reserveRepayDetail.getOfflineRepayReserveDetailItems();
        List<String> orderNoList = offlineRepayReserveDetailItems.stream().map(OfflineRepayReserveDetailItem::getOrderNo).distinct().collect(Collectors.toList());

        List<String> planNoCollect = offlineRepayReserveDetailItems.stream().map(OfflineRepayReserveDetailItem::getStagePlanNo).distinct().collect(Collectors.toList());
        TNQBillRespFeign respFeign = tnqBillClientProxy.findByUidOrOrder(null, orderNoList, RangeType.T);

//         校验app渠道单子：需要资方试算的订单只允许还逾期或者提前结清
        reserveCommonService.checkBankTrial(respFeign, planNoCollect);

        // 重新试算还款金额
        List<OfflineRepayReserveTrialResp.TrialResultPlanInfo> trialResult =
                handleOfflineReserveRepayProcessService.getTrialResult(uid, reserveRepayDetail, null);
        // 更新核心分期明细金额-订单制
        handleOfflineReserveRepayProcessService.updateReserveDetailRepayAmount(reserveNo, reserveRepayDetail, trialResult);
    }

    /**
     * 处理APP渠道by账单
     *
     * @param reserveRepayDetail
     * @param uid
     * @param reserveNo
     */
    private void handleAppChannelByStmt(OfflineReserveRepayQueryResp.ReserveRepayDetail reserveRepayDetail, String uid, String reserveNo) {
        log.info("处理APP渠道by账单");
        // 获取账单号
        List<String> stmtNoCollect = reserveRepayDetail.getOfflineRepayReserveDetailItems().stream()
                .map(OfflineRepayReserveDetailItem::getStmtNo)
                .distinct()
                .collect(Collectors.toList());
        // 根据账单号重新试算
        List<EnjoyTrailBO> enjoyTrailBOS = enjoyTrialService.handleBillRepayTrial(uid, stmtNoCollect, null, null);

        // 更新核心分期明细金额-账单制
        handleOfflineReserveRepayProcessService.updateReserveDetailRepayAmountByEnjoy(reserveNo, reserveRepayDetail, enjoyTrailBOS);
    }


    /**
     * 线下还款预约失败通知
     * @param startDate
     * @param endDate
     */
    public void offlineReserveRepayNotify(Date startDate, Date endDate) {
        OfflineRepayReserveProcessExample queryBo = new OfflineRepayReserveProcessExample();
        OfflineRepayReserveProcessExample.Criteria criteria = queryBo.createCriteria();
        criteria.andReserveStatusIn(Lists.newArrayList(ReserveStatus.INIT.name(),ReserveStatus.SYNC.name()));
        if(startDate != null) {
            criteria.andCreatedAtBetween(startDate, endDate);
        } else {
            criteria.andCreatedAtBetween(DateUtil.getYesterdayZero(), DateUtil.getEndOfToday());
        }
        List<OfflineRepayReserveProcess> unDealReserveInfos = offlineReserveQueryService.queryOfflineRepayReserveProcess(queryBo);
        if(CollectionUtils.isNotEmpty(unDealReserveInfos)) {
            Date nowDate = new Date();
            List<String> reserveNos = unDealReserveInfos.stream().map(OfflineRepayReserveProcess::getReserveNo).collect(Collectors.toList());
            List<OfflineReserveRepayQueryResp.ReserveRepayDetail> dealList = queryLoancoreReserveInfos(startDate, endDate, reserveNos);
            for (OfflineReserveRepayQueryResp.ReserveRepayDetail repayDetail : dealList) {
                OfflineRepayReserveInfoItem reserveInfo = repayDetail.getOfflineRepayReserveInfoItem();
                long hours = DateUtil.getHoursDiff(reserveInfo.getReserveDate(), nowDate);
                //预约后超过两小时未还款,发失效提醒短信
                if(hours >= 2) {
                    List<OfflineRepayReserveDetailItem> reserveDetailItems = repayDetail.getOfflineRepayReserveDetailItems();
                    //获取逾期或到期未还的分期
                    List<LoanTermNewItemFeignV2> itemList = filterUnpaidPlan(reserveDetailItems);
                    if(CollectionUtils.isNotEmpty(itemList)) {
                        //预约失效提醒通知
                        Org department = innerssoVoFeignClientProxy.getUserOrg(reserveInfo.getCreatorId());
                        OfflineRepayReserveMsg offlineRepayReserveMsg = bulidReserveMsg(reserveInfo.getUid(), reserveInfo.getReserveNo(), department, reserveInfo.getReserveChannel(), reserveInfo.getSubmitAmount(), MSG_LOSE);
                        if(offlineRepayReserveMsg != null) {
                            log.info("【线下还款预约失效提醒通知】发送消息，消息：{}", JSON.toJSONString(offlineRepayReserveMsg));
                            eventProducer.send(Constants.USR_COMP_OFL_DDT_RESV, System.currentTimeMillis(), reserveInfo.getUid(), offlineRepayReserveMsg);
                        }
                    }
                }
            }
        }
    }

    /**
     * 获取loancore预约信息
     * @return
     */
    private List<OfflineReserveRepayQueryResp.ReserveRepayDetail> queryLoancoreReserveInfos(Date startDate, Date endDate, List<String> reserveNos) {
        OfflineReserveRepayQueryBo offlineReserveRepayQueryBo = OfflineReserveRepayQueryBo.builder()
                .reserveStatus(Lists.newArrayList(ReserveStatus.INIT.name(),ReserveStatus.SYNC.name(),ReserveStatus.MATCH.name()))
                .reserveStartDate(DateUtil.getYesterdayZero())
                .reserveEndDate(DateUtil.getEndOfToday())
                .build();
        if(startDate != null) {
            offlineReserveRepayQueryBo.setReserveStartDate(startDate);
            offlineReserveRepayQueryBo.setReserveEndDate(endDate);
        }
        List<OfflineReserveRepayQueryResp.ReserveRepayDetail> reserveRepayDetails = offlineReserveQueryService.queryReserveRepay(offlineReserveRepayQueryBo);
        return reserveRepayDetails.stream().filter(f->reserveNos.contains(f.getReserveNo())).collect(Collectors.toList());
    }

    /**
     * 预约逾期或到期 未还
     * @param reserveDetailItems
     * @return
     */
    private List<LoanTermNewItemFeignV2> filterUnpaidPlan(List<OfflineRepayReserveDetailItem> reserveDetailItems) {
        List<String> orderNos = reserveDetailItems.stream().map(OfflineRepayReserveDetailItem::getOrderNo).collect(Collectors.toList());
        List<String> planNos = reserveDetailItems.stream().map(OfflineRepayReserveDetailItem::getStagePlanNo).collect(Collectors.toList());
        List<LoanInfoNewItemFeignV2> loanList = orderInfoService.tnqBillByBillNos(orderNos, "T");
        return loanList.stream().map(LoanInfoNewItemFeignV2::getTermList).flatMap(Collection::stream).filter(plan->{
            if(planNos.contains(plan.getTermId())) {
                if(TermStatus.O.equals(plan.getTermStatus())) {
                    return true;
                } else if(TermStatus.U.equals(plan.getTermStatus())) {
                    int days = DateUtil.getDiffDays(DateUtil.getStartOfToday(), plan.getPmtDueDate());
                    if(days == 0) {
                        return true;
                    }
                }
            }
            return false;
        }).collect(Collectors.toList());
    }

}
