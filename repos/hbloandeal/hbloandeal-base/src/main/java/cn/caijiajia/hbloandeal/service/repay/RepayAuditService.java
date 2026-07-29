package cn.caijiajia.hbloandeal.service.repay;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.hbloandeal.bo.AppVersionEnum;
import cn.caijiajia.hbloandeal.bo.BizTypeCode;
import cn.caijiajia.hbloandeal.bo.repay.RepayAuditDetailBo;
import cn.caijiajia.hbloandeal.common.bo.repay.PopInfo;
import cn.caijiajia.hbloandeal.common.constant.ErrorResponseConstants;
import cn.caijiajia.hbloandeal.common.enums.PreAuditStatusEnum;
import cn.caijiajia.hbloandeal.common.enums.RepayAuditStatusEnum;
import cn.caijiajia.hbloandeal.configuration.AppVersionConfig;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.delegator.LoanDelegator;
import cn.caijiajia.hbloandeal.delegator.RepayAuditFeignClient;
import cn.caijiajia.hbloandeal.delegator.TradeOrderDelegator;
import cn.caijiajia.hbloandeal.util.DateUtil;
import cn.caijiajia.loan.common.bo.BillDetailBo;
import cn.caijiajia.loan.common.req.bill.BillQueryReq;
import cn.caijiajia.loan.common.resp.StagePlanResp;
import cn.caijiajia.loan.common.resp.bill.BillQueryResp;
import cn.caijiajia.loan.common.resp.order.StageOrderResp;
import cn.caijiajia.loan.proxy.LoanBillFeignClientProxy;
import cn.caijiajia.loanproduct.common.constant.PendingRepaymentTypeEnum;
import cn.caijiajia.repayengine.common.enums.RepayCategory;
import cn.caijiajia.repayfront.common.req.repayaudit.RepayAuditPreSubmitReq;
import cn.caijiajia.repayfront.common.req.repayaudit.RepayAuditSubmitReq;
import cn.caijiajia.repayfront.common.resp.repayaudit.RepayAuditPreSubmitResp;
import cn.caijiajia.repayfront.common.resp.repayaudit.RepayAuditSubmitResp;
import cn.caijiajia.tradecommon.tradeutil.TradeUtils;
import cn.caijiajia.tradeorder.common.req.stageorder.StagePlanQueryReq;
import cn.caijiajia.tradeorder.common.resp.stageorder.StagePlanDom;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.joda.time.Days;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * @author shehong
 * @date 2020-03-06
 */
@Slf4j
@Service
public class RepayAuditService {

    @Autowired
    private Configs configs;

    @Autowired
    private RepaymentCheckService repaymentCheckService;

    @Autowired
    private TradeOrderDelegator tradeOrderDelegator;

    @Autowired
    private RepayAuditFeignClient repayAuditFeignClient;

    @Autowired
    private LoanDelegator loanDelegator;

    @Autowired
    private LoanBillFeignClientProxy loanBillFeignClient;

    /**
     * 借还详情还款客服审核预提交
     * @param uid 用户ID
     * @param stagePlanList 分期列表
     * @return PopInfo 分期还款弹框
     */
    public PopInfo getPopInfoByStageRepay(String uid,List<StagePlanResp> stagePlanList){

        if(CollectionUtils.isEmpty(stagePlanList)){
            return null;
        }
        //判断是否是提前结清
        boolean earlySettle = stagePlanList.stream().anyMatch(stagePlanDto -> stagePlanDto.getStageNo().equals(stagePlanDto.getStageTotal())
                && Days.daysBetween(DateUtil.getStartDateTimeOfDay(new Date()), new DateTime(stagePlanDto.getRepaymentDate())).getDays() > 0);
        if(!earlySettle){
            return null;
        }

        //客服审核预提交
        String orderNo = stagePlanList.get(0).getOrderNo();
        List<RepayAuditPreSubmitResp.RepayElementPreSubmitResp> repayElementPreSubmitResps = repayAuditPreSubmit(uid, Lists.newArrayList(orderNo), null);

        //组装客户端弹框内容
        RepayAuditDetailBo repayAuditDetailBo = getCustomerServiceAuditPop(repayElementPreSubmitResps,uid);

        if (repayAuditDetailBo == null || repayAuditDetailBo.getPopInfo() == null) {
            return null;
        }
        //老客户端版本
        boolean isOldVersion = !AppVersionConfig.supported(AppVersionEnum.EARLY_SETTLE_CUSTOMER_AUDIT, configs);
        if (isOldVersion && StringUtils.isNotEmpty(repayAuditDetailBo.getPopInfo().getMessage())) {
            throw new CjjClientException(ErrorResponseConstants.CUSTOMER_AUDIT_TIP_CODE,repayAuditDetailBo.getPopInfo().getMessage());
        }
        return repayAuditDetailBo.getPopInfo();
    }



    /**
     * 三十日待还和总待还需要客服审核的订单和弹框信息
     * @param repaymentType 还款类型（30日待还或总待还）
     * @param repaymentList 分期号集合或订单号集合
     * @param uid 用户ID
     * @return RepayAuditDetailBo 客服审核弹框信息和
     */
    public RepayAuditDetailBo getRepayAuditDetailByPackRepay(String repaymentType, List<String> repaymentList, String uid) {

        //判断是否是提前结清
        List<String> earlySettleOrderNos;
        if (PendingRepaymentTypeEnum.TOTAL.name().equals(repaymentType)) {
            //获取订单所有分期
            List<StagePlanDom> stagePlanDomList = tradeOrderDelegator.queryStagePlan(StagePlanQueryReq.builder()
                    .uid(uid)
                    .orderNoList(repaymentList)
                    .fetchPendingPlan(true)
                    .build());
            earlySettleOrderNos = stagePlanDomList.stream().filter(stagePlanDom -> stagePlanDom.getCurrStage().equals(stagePlanDom.getTotalStage())
                    && Days.daysBetween(DateUtil.getStartDateTimeOfDay(new Date()), new DateTime(stagePlanDom.getRepayDate())).getDays() > 0).map(StagePlanDom::getOrderNo).collect(Collectors.toList());
        } else {
            List<StagePlanResp> stagePlanDtoList = repaymentCheckService.getStagePlanList(repaymentList, uid);
            earlySettleOrderNos = stagePlanDtoList.stream().filter(stagePlanDto -> stagePlanDto.getStageNo().equals(stagePlanDto.getStageTotal())
                    && Days.daysBetween(DateUtil.getStartDateTimeOfDay(new Date()), new DateTime(stagePlanDto.getRepaymentDate())).getDays() > 0).map(StagePlanResp::getOrderNo).collect(Collectors.toList());
        }
        if(CollectionUtils.isEmpty(earlySettleOrderNos)){
            return null;
        }

        //客服审核预提交
        List<RepayAuditPreSubmitResp.RepayElementPreSubmitResp> repayElementPreSubmitResps = repayAuditPreSubmit(uid, earlySettleOrderNos, null);

        //组装客户端弹框内容
        RepayAuditDetailBo repayAuditDetailBo = getCustomerServiceAuditPop(repayElementPreSubmitResps,uid);

        if (repayAuditDetailBo == null || repayAuditDetailBo.getPopInfo() == null) {
            return null;
        }
        //老客户端版本
        boolean isOldVersion = !AppVersionConfig.supported(AppVersionEnum.EARLY_SETTLE_CUSTOMER_AUDIT, configs);
        if (isOldVersion && StringUtils.isNotEmpty(repayAuditDetailBo.getPopInfo().getMessage())) {
            throw new CjjClientException(ErrorResponseConstants.CUSTOMER_AUDIT_TIP_CODE, repayAuditDetailBo.getPopInfo().getMessage());
        }
        return repayAuditDetailBo;
    }



    /**
     * 获取弹窗信息和需要审核的订单号集合
     * @param repayAuditPreSubmitResps 还款审核预提交结果
     * @return PopInfo 弹窗
     */
    private RepayAuditDetailBo getCustomerServiceAuditPop(List<RepayAuditPreSubmitResp.RepayElementPreSubmitResp> repayAuditPreSubmitResps,String uid) {
        if(CollectionUtils.isEmpty(repayAuditPreSubmitResps)){
            return null;
        }
        boolean allAuditPass = repayAuditPreSubmitResps.stream().allMatch(repayElementPreSubmitResp -> PreAuditStatusEnum.AUTO_PASS.name().equals(repayElementPreSubmitResp.getStatus()));
        if(allAuditPass){
            return null;
        }
        Map<String, PopInfo> repayAuditPopInfoMap = configs.getRepayAuditPopInfoMap();
        if(MapUtils.isEmpty(repayAuditPopInfoMap)){
            return null;
        }
        PopInfo popInfo;

        //有需要客服审核的订单
        List<String> manualAuditOrderNos = repayAuditPreSubmitResps.stream().filter(repayElementPreSubmitResp -> PreAuditStatusEnum.MANUAL_AUDIT.name().equals(repayElementPreSubmitResp.getStatus())).map(RepayAuditPreSubmitResp.RepayElementPreSubmitResp::getRepayElementNo).collect(Collectors.toList());
        List<String> auditingOrderNos = repayAuditPreSubmitResps.stream().filter(repayElementPreSubmitResp -> PreAuditStatusEnum.AUDITING.name().equals(repayElementPreSubmitResp.getStatus())).map(RepayAuditPreSubmitResp.RepayElementPreSubmitResp::getRepayElementNo).collect(Collectors.toList());
        List<String> exceedLimitOrderNos = repayAuditPreSubmitResps.stream().filter(repayElementPreSubmitResp -> PreAuditStatusEnum.EXCEED_LIMIT.name().equals(repayElementPreSubmitResp.getStatus())).map(RepayAuditPreSubmitResp.RepayElementPreSubmitResp::getRepayElementNo).collect(Collectors.toList());
        //判断客户端是否是老版本或者自动提交审核开关是否开启
        boolean autoAudit = !AppVersionConfig.supported(AppVersionEnum.EARLY_SETTLE_CUSTOMER_AUDIT, configs) || (configs.getEarlySettleAutoAuditSwitch() != null && configs.getEarlySettleAutoAuditSwitch() == 1);
        if (CollectionUtils.isNotEmpty(manualAuditOrderNos)) {
            if (autoAudit) {
                RepayAuditSubmitResp repayAuditSubmitResp = submitRepayAudit(uid, manualAuditOrderNos, null);
                popInfo = getManualAuditRepayTipPop(auditingOrderNos, exceedLimitOrderNos, repayAuditSubmitResp, repayAuditPopInfoMap,null);
                return RepayAuditDetailBo.builder().popInfo(popInfo).build();
            } else {
                popInfo = getRepayAuditTipPop(manualAuditOrderNos, PreAuditStatusEnum.MANUAL_AUDIT.name(), repayAuditPopInfoMap,null);
                return RepayAuditDetailBo.builder().popInfo(popInfo).manualAuditElementNos(manualAuditOrderNos).build();
            }
        }

        //有审核中的订单
        if (CollectionUtils.isNotEmpty(auditingOrderNos)) {
            popInfo = getRepayAuditTipPop(auditingOrderNos, RepayAuditStatusEnum.AUDITING.name(),repayAuditPopInfoMap,null);
            return RepayAuditDetailBo.builder().popInfo(popInfo).build();
        }

        //有审核超出申请次数限制的订单
        if (CollectionUtils.isNotEmpty(exceedLimitOrderNos)) {
            popInfo = getRepayAuditTipPop(exceedLimitOrderNos, PreAuditStatusEnum.EXCEED_LIMIT.name(),repayAuditPopInfoMap,null);
            return RepayAuditDetailBo.builder().popInfo(popInfo).build();
        }
        return null;
    }


    /**
     *
     * @param preAuditingElementNos 预提交审核中订单/帐期
     * @param exceedLimitElementNos 预提交审核次数限制订单/帐期
     * @param repayAuditSubmitResp  提交审核结果信息
     * @param repayAuditPopInfoMap  弹窗配置
     * @param productType  产品类型
     * @return PopInfo 弹窗信息
     */
    private PopInfo getManualAuditRepayTipPop(List<String> preAuditingElementNos,List<String> exceedLimitElementNos,RepayAuditSubmitResp repayAuditSubmitResp,Map<String, PopInfo> repayAuditPopInfoMap,String productType) {
        if (repayAuditSubmitResp == null || CollectionUtils.isEmpty(repayAuditSubmitResp.getRepayElementSubmitRespList())) {
            return null;
        }
        if(CollectionUtils.isEmpty(preAuditingElementNos)){
            preAuditingElementNos = Lists.newArrayList();
        }
        List<RepayAuditSubmitResp.RepayElementSubmitResp> repayElementSubmitRespList = repayAuditSubmitResp.getRepayElementSubmitRespList();
        List<String> rejectElementNos = repayElementSubmitRespList.stream().filter(repayElementSubmitResp -> RepayAuditStatusEnum.REJECTED.name().equals(repayElementSubmitResp.getStatus())).map(RepayAuditSubmitResp.RepayElementSubmitResp::getRepayElementNo).collect(Collectors.toList());
        List<String> auditingElementNos = repayElementSubmitRespList.stream().filter(repayElementSubmitResp -> RepayAuditStatusEnum.AUDITING.name().equals(repayElementSubmitResp.getStatus())).map(RepayAuditSubmitResp.RepayElementSubmitResp::getRepayElementNo).collect(Collectors.toList());

        //存在审核被拒的订单
        if(CollectionUtils.isNotEmpty(rejectElementNos)){
            return getRepayAuditTipPop(rejectElementNos, RepayAuditStatusEnum.REJECTED.name(),repayAuditPopInfoMap,productType);
        }

        //预审和提交审核存在审核中订单
        if(CollectionUtils.isNotEmpty(auditingElementNos)){
            preAuditingElementNos.addAll(auditingElementNos);
        }
        if(CollectionUtils.isNotEmpty(preAuditingElementNos)){
            return getRepayAuditTipPop(preAuditingElementNos, RepayAuditStatusEnum.AUDITING.name(),repayAuditPopInfoMap,productType);
        }

        //有审核超出申请次数限制的订单
        if (CollectionUtils.isNotEmpty(exceedLimitElementNos)) {
            return getRepayAuditTipPop(exceedLimitElementNos, PreAuditStatusEnum.EXCEED_LIMIT.name(),repayAuditPopInfoMap,productType);
        }
        return null;
    }



    /**
     * 获取弹窗信息
     * @param orderNos 订单号集合
     * @param auditStatus 客服审核状态
     * @param repayAuditPopInfoMap 还款审核弹框配置
     * @param productType 产品类型
     * @return PopInfo 弹窗
     */
    private PopInfo getRepayAuditTipPop(List<String> orderNos,String auditStatus,Map<String, PopInfo> repayAuditPopInfoMap,String productType) {
        if(CollectionUtils.isEmpty(orderNos)){
            return null;
        }
        if(PreAuditStatusEnum.AUTO_PASS.name().equals(auditStatus)){
            return null;
        }
        //有需要客服审核的订单
        PopInfo popInfo = repayAuditPopInfoMap.get(auditStatus);
        if(BizTypeCode.ENJOY_PAY.name().equals(productType)){
            return popInfo;
        }
        if (popInfo == null) {
            return null;
        }
        String orderDesc = getOrderDetailDesc(orderNos, auditStatus);
        popInfo.setOrderDesc(orderDesc);
        return popInfo;

    }

    /**
     *
     * @param orders 订单号集合
     * @param auditStatus 审核状态
     * @return 有订单信息的弹框信息
     */
    private String getOrderDetailDesc(List<String> orders, String auditStatus) {
        boolean showOrderDetail = PreAuditStatusEnum.MANUAL_AUDIT.name().equals(auditStatus) || RepayAuditStatusEnum.AUDITING.name().equals(auditStatus) || RepayAuditStatusEnum.REJECTED.name().equals(auditStatus);
        if (CollectionUtils.isEmpty(orders) || !showOrderDetail) {
            return null;
        }
        StringBuilder sb = new StringBuilder();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy年MM月dd日");
        for (String orderNo : orders) {
            StageOrderResp stageOrder = loanDelegator.getStageOrder(orderNo);
            if (stageOrder != null) {
                String date = sdf.format(stageOrder.getCreatedAt());
                String amount = TradeUtils.decimalFormatFromFen(stageOrder.getPrinciple());
                String tip = "涉及订单：" + date + "借款" + amount + "元<br>";
                sb.append(tip);
            }
        }
        return sb.substring(0, sb.length() - 4);
    }



    /**
     * 还款审核预提交
     * @param uid 用户ID
     * @param elementNos 订单号/帐期号集合
     * @param productType 产品类型（还享花ENJOY_PAY)
     * @return  List<RepayAuditPreSubmitResp.RepayElementPreSubmitResp>
     */
    private List<RepayAuditPreSubmitResp.RepayElementPreSubmitResp> repayAuditPreSubmit(String uid, List<String> elementNos, String productType) {
        RepayCategory repayCategory = RepayCategory.STAGE;
        if (BizTypeCode.ENJOY_PAY.name().equals(productType)) {
            repayCategory = RepayCategory.BILL;
        }
        RepayAuditPreSubmitReq repayAuditPreSubmitReq = new RepayAuditPreSubmitReq();
        List<RepayAuditPreSubmitReq.RepayElementPreSubmitReq> repayElementList = Lists.newArrayList();
        for (String elementNo : elementNos) {
            RepayAuditPreSubmitReq.RepayElementPreSubmitReq repayPreSubmitElement = new RepayAuditPreSubmitReq.RepayElementPreSubmitReq();
            repayPreSubmitElement.setRepayCategory(repayCategory);
            repayPreSubmitElement.setRepayElementNo(elementNo);
            repayElementList.add(repayPreSubmitElement);
        }
        repayAuditPreSubmitReq.setRepayElementPreSubmitReqList(repayElementList);
        repayAuditPreSubmitReq.setUid(uid);
        repayAuditPreSubmitReq.setBizSerial(UUID.randomUUID().toString());

        RepayAuditPreSubmitResp repayAuditPreSubmitResp = null;
        try {
            repayAuditPreSubmitResp = repayAuditFeignClient.repayAuditPreSubmit(repayAuditPreSubmitReq);
        } catch (Exception e) {
            log.warn("客服审核还款预提交出错, 请求参数:{}", JSON.toJSONString(repayAuditPreSubmitResp));
        }
        if (repayAuditPreSubmitResp == null) {
            return Lists.newArrayList();
        }
        return repayAuditPreSubmitResp.getRepayElementPreSubmitRespList();
    }


    /**
     * 还款审核提交
     * @param uid 用户ID
     * @param elementNos 需要客服审核的订单号/帐期号集合
     * @param productType 产品类型（还享花ENJOY_PAY)
     */
    public RepayAuditSubmitResp submitRepayAudit(String uid, List<String> elementNos, String productType) {
        if(CollectionUtils.isEmpty(elementNos)){
            return null;
        }
        RepayCategory repayCategory = RepayCategory.STAGE;
        if (BizTypeCode.ENJOY_PAY.name().equals(productType)) {
            repayCategory = RepayCategory.BILL;
        }
        RepayAuditSubmitReq repayAuditSubmitReq = new RepayAuditSubmitReq();
        List<RepayAuditSubmitReq.RepayElementSubmitReq> repayElementList = Lists.newArrayList();
        for (String elementNo : elementNos) {
            RepayAuditSubmitReq.RepayElementSubmitReq repaySubmitElement = new RepayAuditSubmitReq.RepayElementSubmitReq();
            repaySubmitElement.setRepayCategory(repayCategory);
            repaySubmitElement.setRepayElementNo(elementNo);
            repayElementList.add(repaySubmitElement);
        }
        repayAuditSubmitReq.setRepayElementSubmitReqList(repayElementList);
        repayAuditSubmitReq.setUid(uid);
        repayAuditSubmitReq.setBizSerial(UUID.randomUUID().toString());
        RepayAuditSubmitResp repayAuditSubmitResp = null;
        try {
            repayAuditSubmitResp = repayAuditFeignClient.repayAuditSubmit(repayAuditSubmitReq);
        } catch (Exception e) {
            log.warn("提前结清还款提交客服审核出错, 请求参数:{}", JSON.toJSONString(repayAuditSubmitReq));
        }
        return repayAuditSubmitResp;
    }


    /**
     * 还款审核提交
     * @param uid 用户ID
     * @param elementNos 需要客服审核的订单号/帐期号集合
     * @param productType 产品类型（还享花ENJOY_PAY)
     */
    public PopInfo getRepayAuditResult(String uid, List<String> elementNos, String productType) {
        //提交审核
        RepayAuditSubmitResp repayAuditSubmitResp = submitRepayAudit(uid, elementNos, productType);
        if (repayAuditSubmitResp == null || CollectionUtils.isEmpty(repayAuditSubmitResp.getRepayElementSubmitRespList())) {
            return null;
        }
        List<RepayAuditSubmitResp.RepayElementSubmitResp> elementSubmitRespList = repayAuditSubmitResp.getRepayElementSubmitRespList();

        Map<String, PopInfo> repayAuditPopInfoMap = configs.getRepayAuditPopInfoMap();
        if (MapUtils.isEmpty(repayAuditPopInfoMap)) {
            return null;
        }
        //所有订单/帐期审核通过
        boolean allAccepted = elementSubmitRespList.stream().allMatch(repayElementSubmitResp -> RepayAuditStatusEnum.ACCEPTED.name().equals(repayElementSubmitResp.getStatus()));
        if (allAccepted) {
            return repayAuditPopInfoMap.get(RepayAuditStatusEnum.ACCEPTED.name());
        }

        List<String> rejectedElementNos = elementSubmitRespList.stream().filter(repayElementSubmitResp -> RepayAuditStatusEnum.REJECTED.name().equals(repayElementSubmitResp.getStatus())).map(RepayAuditSubmitResp.RepayElementSubmitResp::getRepayElementNo).collect(Collectors.toList());
        //有订单/帐期审核被拒
        if (CollectionUtils.isNotEmpty(rejectedElementNos)) {
            return getRepayAuditTipPop(rejectedElementNos, RepayAuditStatusEnum.REJECTED.name(), repayAuditPopInfoMap, productType);
        }

        return getRepayAuditTipPop(elementNos, RepayAuditStatusEnum.AUDITING.name(), repayAuditPopInfoMap, productType);
    }



    /**
     *
     * @param uid 用户ID
     * @param billCycleList 帐期号集合
     * @return PopInfo 分期还款弹框
     */
    public RepayAuditDetailBo getEnjoyPayRepayAuditDetail(String uid, List<String> billCycleList){
        //打包还款老客户端版本没有billCycleList参数
        if(CollectionUtils.isEmpty(billCycleList)){
            return null;
        }

        //判断还享花帐期是否是提前结清
        List<String> earlySettleBillCycleList = Lists.newArrayList();
        for (String billCycle : billCycleList) {
            BillDetailBo billDetail = getBillDetail(uid, billCycle);
            if (billDetail != null && billDetail.getRepayDate() != null && Days.daysBetween(DateUtil.getStartDateTimeOfDay(new Date()), new DateTime(billDetail.getRepayDate())).getDays() > 0) {
                earlySettleBillCycleList.add(billCycle);
            }
        }
        if(CollectionUtils.isEmpty(earlySettleBillCycleList)){
            return null;
        }
        //客服审核预提交
        List<RepayAuditPreSubmitResp.RepayElementPreSubmitResp> repayElementPreSubmitResps = repayAuditPreSubmit(uid, earlySettleBillCycleList, BizTypeCode.ENJOY_PAY.name());

        return getEnjoyPayRepayAuditPop(repayElementPreSubmitResps, uid);
    }


    /**
     * 通过帐期号获取帐期明细
     * @param uid 用户ID
     * @param billCycle 帐期
     * @return BillDetailBo 帐期明细
     */
    private BillDetailBo getBillDetail(String uid, String billCycle){
        BillQueryReq billQueryReq = new BillQueryReq();
        billQueryReq.setUid(uid);
        billQueryReq.setExcludePayOff(true);
        BillQueryReq.QueryBillCycleRage billCycleRage = new BillQueryReq.QueryBillCycleRage();
        billCycleRage.setStartBillCycle(billCycle);
        billCycleRage.setEndingBillCycle(billCycle);
        billQueryReq.setQueryBillCycleRage(billCycleRage);
        BillQueryResp billQueryResp;
        try {
            billQueryResp = loanBillFeignClient.billQuery(billQueryReq);
        } catch (Exception e) {
            log.warn("获取账单信息失败，请求参数为{}", JSON.toJSONString(billQueryReq));
            throw new CjjClientException(ErrorResponseConstants.ENJOY_PAY_BILL_ERROR, ErrorResponseConstants.ENJOY_PAY_BILL_ERROR_MSG);
        }
        if (billQueryResp != null && CollectionUtils.isNotEmpty(billQueryResp.getBills())) {
            return billQueryResp.getBills().get(0);
        }
        return null;
    }



    /**
     * 获取还享花弹窗信息和需要审核的帐期号集合
     * @param repayAuditPreSubmitList 还款审核预提交结果
     * @param uid 用户ID
     * @return PopInfo 弹窗
     */
    private RepayAuditDetailBo getEnjoyPayRepayAuditPop(List<RepayAuditPreSubmitResp.RepayElementPreSubmitResp> repayAuditPreSubmitList,String uid) {
        if(CollectionUtils.isEmpty(repayAuditPreSubmitList)){
            return null;
        }
        boolean allAuditPass = repayAuditPreSubmitList.stream().allMatch(repayElementPreSubmitResp -> PreAuditStatusEnum.AUTO_PASS.name().equals(repayElementPreSubmitResp.getStatus()));
        if(allAuditPass){
            return null;
        }
        Map<String, PopInfo> enjoyPayRepayAuditPopInfoMap = configs.getRepayAuditPopInfoMap();
        if(MapUtils.isEmpty(enjoyPayRepayAuditPopInfoMap)){
            return null;
        }
        PopInfo enjoyPayPopInfo;

        List<String> manualAuditBillCycleNos = repayAuditPreSubmitList.stream().filter(repayElementPreSubmitResp -> PreAuditStatusEnum.MANUAL_AUDIT.name().equals(repayElementPreSubmitResp.getStatus())).map(RepayAuditPreSubmitResp.RepayElementPreSubmitResp::getRepayElementNo).collect(Collectors.toList());
        List<String> auditingBillCycleNos = repayAuditPreSubmitList.stream().filter(repayElementPreSubmitResp -> PreAuditStatusEnum.AUDITING.name().equals(repayElementPreSubmitResp.getStatus())).map(RepayAuditPreSubmitResp.RepayElementPreSubmitResp::getRepayElementNo).collect(Collectors.toList());
        List<String> exceedLimitBillCycleNos = repayAuditPreSubmitList.stream().filter(repayElementPreSubmitResp -> PreAuditStatusEnum.EXCEED_LIMIT.name().equals(repayElementPreSubmitResp.getStatus())).map(RepayAuditPreSubmitResp.RepayElementPreSubmitResp::getRepayElementNo).collect(Collectors.toList());

        //新客户端版本打包还款进行还享花还款且自动审核开关开启 或 老客户端版本从还享花主页进行还款
        boolean autoAudit = AppVersionConfig.supported(AppVersionEnum.EARLY_SETTLE_CUSTOMER_AUDIT, configs) && configs.getEarlySettleAutoAuditSwitch() != null && configs.getEarlySettleAutoAuditSwitch() == 1;
        //有需要客服审核的订单
        if (CollectionUtils.isNotEmpty(manualAuditBillCycleNos)) {
            if (autoAudit) {
                RepayAuditSubmitResp repayAuditSubmitResp = submitRepayAudit(uid, manualAuditBillCycleNos, BizTypeCode.ENJOY_PAY.name());
                enjoyPayPopInfo = getManualAuditRepayTipPop(auditingBillCycleNos, exceedLimitBillCycleNos, repayAuditSubmitResp, enjoyPayRepayAuditPopInfoMap,BizTypeCode.ENJOY_PAY.name());
                return RepayAuditDetailBo.builder().popInfo(enjoyPayPopInfo).build();
            }
            enjoyPayPopInfo = enjoyPayRepayAuditPopInfoMap.get(PreAuditStatusEnum.MANUAL_AUDIT.name());
            return RepayAuditDetailBo.builder().popInfo(enjoyPayPopInfo).manualAuditElementNos(manualAuditBillCycleNos).build();
        }

        //有审核中的订单
        if (CollectionUtils.isNotEmpty(auditingBillCycleNos)) {
            enjoyPayPopInfo = enjoyPayRepayAuditPopInfoMap.get(PreAuditStatusEnum.AUDITING.name());
            return RepayAuditDetailBo.builder().popInfo(enjoyPayPopInfo).build();
        }

        //审核次数超过限额
        if (CollectionUtils.isNotEmpty(exceedLimitBillCycleNos)) {
            enjoyPayPopInfo = enjoyPayRepayAuditPopInfoMap.get(PreAuditStatusEnum.EXCEED_LIMIT.name());
            return RepayAuditDetailBo.builder().popInfo(enjoyPayPopInfo).build();
        }
        return null;
    }
}
