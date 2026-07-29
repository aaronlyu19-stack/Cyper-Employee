package cn.caijiajia.accountingoperation.service.repayreserve;

import cn.caijiajia.accountingoperation.bizflow.OfflineRepayReserveContext;
import cn.caijiajia.accountingoperation.bo.offlinerepay.OfflineRepayOrderInfoBo;
import cn.caijiajia.accountingoperation.common.bo.repayreserve.OfflineRepayReserveInfoItem;
import cn.caijiajia.accountingoperation.common.constants.ReserveStatusEnum;
import cn.caijiajia.accountingoperation.common.msg.OfflineRepayReserveSmsMsg;
import cn.caijiajia.accountingoperation.configuration.Configs;
import cn.caijiajia.accountingoperation.constant.BusinessTypeEnum;
import cn.caijiajia.accountingoperation.constant.Constants;
import cn.caijiajia.accountingoperation.constant.FunSwitchWithUidGrayConfigEnum;
import cn.caijiajia.accountingoperation.constant.manualdeduct.enjoy.TradeTypeEnum;
import cn.caijiajia.accountingoperation.domain.OfflineRepayReserveProcess;
import cn.caijiajia.accountingoperation.domain.OfflineRepayReserveProcessExample;
import cn.caijiajia.accountingoperation.integration.OfflineReserveRepayClientProxy;
import cn.caijiajia.accountingoperation.integration.RangeType;
import cn.caijiajia.accountingoperation.integration.RepayFeignClientProxy;
import cn.caijiajia.accountingoperation.integration.TnqBillClientProxy;
import cn.caijiajia.accountingoperation.mapper.OfflineRepayReserveProcessMapper;
import cn.caijiajia.accountingoperation.producer.AccountingOperationProducer;
import cn.caijiajia.accountingoperation.service.manualdeduct.ManualDeductCommonService;
import cn.caijiajia.accountingoperation.service.offlinerepay.OfflineRepayOrderInfoService;
import cn.caijiajia.accountingoperation.service.offlinerepay.OfflineRepayWorkOrderService;
import cn.caijiajia.accountingoperation.util.Checker;
import cn.caijiajia.accountingoperation.util.DateUtil;
import cn.caijiajia.bizevent.service.EventProducer;
import cn.caijiajia.dict.starter.DictClient;
import cn.caijiajia.dict.starter.entity.DictItem;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.common.resp.QueryRefundBillResp;
import cn.caijiajia.repayengine.common.resp.RepayApplyResultResp;
import cn.caijiajia.repayengine.common.vo.RefundBillVo;
import cn.caijiajia.tradecommon.tradebase.bo.FunSwitchSmartGrayConfig;
import cn.sunline.feignclient.model.tnq.bill.LoanInfoNewItemFeignV2;
import cn.sunline.feignclient.model.tnq.bill.TnqBillRespFeignV2;
import com.alibaba.fastjson.JSON;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * @description: 线下还款-发送短信
 * @author: xiajiyun
 * @createDate: 2021-07-19 3:31 下午
 */
@Service
@Slf4j
public class SendRepaySmsMsgService {

    @Autowired
    private AccountingOperationProducer accountingOperationProducer;

    @Autowired
    private OfflineRepayReserveProcessMapper offlineRepayReserveProcessMapper;

    @Autowired
    private RepayFeignClientProxy repayFeignClientProxy;

    @Autowired
    private OfflineRepayWorkOrderService offlineRepayWorkOrderService;

    @Autowired
    private DictClient dictClient;

    @Autowired
    private OfflineRepayOrderInfoService offlineRepayOrderInfoService;

    @Autowired
    @Setter
    private TnqBillClientProxy tnqBillClientProxy;

    @Autowired
    private OfflineReserveRepayClientProxy offlineReserveRepayClientProxy;

    @Autowired
    private ManualDeductCommonService manualDeductCommonService;

    @Autowired
    private Configs configs;

    @Autowired
    private EventProducer eventProducer;

    private static final String SUCCESS = "还款成功";
    private static final String FAILURE = "还款失败";
    private static final String UNKOWN = "unkown";

    /**
     * 字典配置
     */
    private static final String AO_FAIL_CAUSE_FOR_CUSTOMER = "REPAY_ERROR_MSG";


    @Transactional(rollbackFor = Exception.class, transactionManager = "transactionManager0")
    public void process(OfflineRepayReserveContext context) {
        OfflineRepayReserveProcess reserveProcess = context.getRepayReserveProcess();
        // 查询核心预约信息
        OfflineRepayReserveInfoItem offlineRepayReserveInfoItem = offlineReserveRepayClientProxy.queryOfflineRepayReserveInfo(reserveProcess.getReserveNo())
                .getOfflineRepayReserveInfoItem();
        sendSms(reserveProcess, offlineRepayReserveInfoItem);
    }

    @Transactional(rollbackFor = Exception.class, transactionManager = "transactionManager0")
    public void sendSms(OfflineRepayReserveProcess repayReserveProcess,
                        OfflineRepayReserveInfoItem offlineRepayReserveInfoItem) {
        if (repayReserveProcess == null || offlineRepayReserveInfoItem == null) {
            log.info("repayReserveProcess = {}, offlineRepayReserveInfoItem = {}", JSON.toJSONString(repayReserveProcess), JSON.toJSONString(offlineRepayReserveInfoItem));
            return;
        }
        ReserveStatusEnum reserveStatus = ReserveStatusEnum.valueOf(repayReserveProcess.getReserveStatus());
        Checker.checkArgument(reserveStatus.isFinalStatus(), "非终态");
        // 更新发送短信的状态
        updateStatus(repayReserveProcess.getId());

        String offlineRepayWorkNo = repayReserveProcess.getOfflineRepayWorkNo();
        String reserveNo = repayReserveProcess.getReserveNo();
        String uid = repayReserveProcess.getUid();
        String reserveName = reserveStatus.name();
        String businessType = "";
        Integer num = 0;
        boolean success = ReserveStatusEnum.SUCCESS.name().equals(reserveName);
        boolean invalid = ReserveStatusEnum.INVALID.name().equals(reserveName);
        // 预约金额
        Integer repayAmount1 = offlineRepayReserveInfoItem.getRepayAmount();
        // 交易类型
        String tradeType = offlineRepayReserveInfoItem.getTradeType();
        // 是否账单制
        boolean isStmt = false;
        if(StringUtils.isNotBlank(tradeType)){
            TradeTypeEnum tradeTypeEnum = TradeTypeEnum.valueOf(tradeType);
            isStmt = TradeTypeEnum.STMT.name().equals(tradeTypeEnum.name());
        }

        OfflineRepayReserveSmsMsg offlineRepayReserveSmsMsg = new OfflineRepayReserveSmsMsg();
        offlineRepayReserveSmsMsg.setReduceAmount(num);
        offlineRepayReserveSmsMsg.setRebackAmount(num);
        offlineRepayReserveSmsMsg.setRepayFailureAmount(num);

        //还款状态及金额赋值
        if (success) {
            offlineRepayReserveSmsMsg.setRepayStatus(SUCCESS);
            offlineRepayReserveSmsMsg.setRepaySuccessAmount(covertIsNull(repayAmount1));
        } else {
            offlineRepayReserveSmsMsg.setRepayStatus(FAILURE);
            offlineRepayReserveSmsMsg.setRepaySuccessAmount(num);
            offlineRepayReserveSmsMsg.setRepayFailureAmount(covertIsNull(repayAmount1));
        }

        //指定对客失败话术
        if (invalid) {
            offlineRepayReserveSmsMsg.setFailCauseForCustomer(getDictByCode(ReserveStatusEnum.INVALID.getMsgCode()));
        } else if(ReserveStatusEnum.OTHER_REPAY_FAIL.name().equals(reserveName)) {
            offlineRepayReserveSmsMsg.setFailCauseForCustomer(getDictByCode(ReserveStatusEnum.OTHER_REPAY_FAIL.getMsgCode()));
        }

        offlineRepayReserveSmsMsg.setUid(uid);
        offlineRepayReserveSmsMsg.setSceneCode(Constants.OFF_AUT_REP);

        if (StringUtils.isNotBlank(offlineRepayWorkNo)) {
            // 查询RE
            RepayApplyResultResp repayApplyResultResp = Optional.ofNullable(repayFeignClientProxy.queryApplyResult(offlineRepayWorkNo)).orElse(new RepayApplyResultResp());
            log.info("查询RE-queryApplyResult,结果 = {}", JSON.toJSONString(repayApplyResultResp));
            if (ReserveStatusEnum.FAIL.name().equals(reserveName)) {
                offlineRepayReserveSmsMsg.setFailCauseForCustomer(manualDeductCommonService.getSafetyMsg(repayApplyResultResp.getStandardCodeList()));
            }

            List<OfflineRepayOrderInfoBo> list = offlineRepayOrderInfoService.selectByWorkOrderNo(offlineRepayWorkNo);
            if(CollectionUtils.isNotEmpty(list)){
                List<String> billNos = list.stream().map(OfflineRepayOrderInfoBo::getOrderNo).distinct().collect(Collectors.toList());
                TnqBillRespFeignV2 byBill = tnqBillClientProxy.findByBillsV2(billNos, RangeType.T);
                List<LoanInfoNewItemFeignV2> loanList = byBill.getLoanList();
                if(CollectionUtils.isNotEmpty(loanList)){
                    businessType = byBill.getLoanList().get(0).getBusinessType();
                    List<LoanInfoNewItemFeignV2> collect1 = new ArrayList<>();
                    // 为空UNKOWN代替
                    for (LoanInfoNewItemFeignV2 loanInfoNewItemFeign : loanList) {
                        if (StringUtils.isBlank(loanInfoNewItemFeign.getChannel())) {
                            loanInfoNewItemFeign.setChannel(UNKOWN);
                        }
                        collect1.add(loanInfoNewItemFeign);
                    }
                    // 去重逗号分割
                    String collect2 = collect1.stream().map(LoanInfoNewItemFeignV2::getChannel).distinct().collect(Collectors.joining(","));
                    offlineRepayReserveSmsMsg.setChannel(collect2);

                    String productSet = collect1.stream().map(LoanInfoNewItemFeignV2::getProductCd).distinct().collect(Collectors.joining(","));
                    offlineRepayReserveSmsMsg.setProductCds(String.join(",", productSet));
                }
            }

            offlineRepayReserveSmsMsg.setReduceAmount(covertIsNull(repayApplyResultResp.getReduceAmount()));
            offlineRepayReserveSmsMsg.setRebackAmount(covertIsNull(repayApplyResultResp.getRebackAmount()));
            offlineRepayReserveSmsMsg.setRebackChannel(manualDeductCommonService.getRebackChannel(repayApplyResultResp.getRebackChannel(), repayApplyResultResp.getRebackCardNo()));
        }

        //对客失败话术兜底, 状态 = 失败，且失败原因为空，用兜底字典code
        if(FAILURE.equals(offlineRepayReserveSmsMsg.getRepayStatus())
                && StringUtils.isBlank(offlineRepayReserveSmsMsg.getFailCauseForCustomer())){
            offlineRepayReserveSmsMsg.setFailCauseForCustomer(getDictByCode(ReserveStatusEnum.FAIL.getMsgCode()));
        }

        offlineRepayReserveSmsMsg.setRepayWay(conversionRepayWay());
        offlineRepayReserveSmsMsg.setBusinessType(isStmt ? BusinessTypeEnum.ENJOY_PAY.name() : businessType);
        if(configs.getEventSendConfig().isOfflineSendOpen() ||
                FunSwitchSmartGrayConfig.isSwitchOn(FunSwitchWithUidGrayConfigEnum.OFFLINE_EVENT_SEND_SWITCH,
                        configs.getEventSendConfig().getOfflineGrayConfig(), uid)){
            eventProducer.send(Constants.USR_RPY_MAN_OFL_DDT, repayReserveProcess.getCreatedAt().getTime(), uid, offlineRepayReserveSmsMsg);
        }else {
            accountingOperationProducer.sendOfflineRepayReserveSmsMsg(offlineRepayReserveSmsMsg);
        }
        log.info("预约单号 = {}, 发送还款短信成功 = {}", reserveNo, JSON.toJSONString(offlineRepayReserveSmsMsg));
    }



    /**
     * 金额判断且转换
     * @param amount
     * @return
     */
    private Integer covertIsNull(Integer amount) {
        if (amount != null) {
            return amount;
        }
        return 0;
    }

    /**
     * 更新发送短信的状态
     *
     * @param id
     */
    private void updateStatus(Long id) {
        OfflineRepayReserveProcess record = new OfflineRepayReserveProcess();
        record.setSmsStatus(Constants.SUCCESS);
        OfflineRepayReserveProcessExample example = new OfflineRepayReserveProcessExample();
        example.createCriteria().andIdEqualTo(id);
        offlineRepayReserveProcessMapper.updateByExampleSelective(record, example);
    }


    /**
     * 获取字典-失败原因
     *
     * @return
     */
    public String getDictByCode(String code) {
        if (StringUtils.isBlank(code)) {
            log.info("失败信息为空，不查询字典");
            return null;
        }
        DictItem dictItem = dictClient.getDictItem(AO_FAIL_CAUSE_FOR_CUSTOMER, code);
        log.info("获取字典信息 = {}", JSON.toJSONString(dictItem));
        if(dictItem == null){
            log.info("获取字典信息结果为空");
            return null;
        }
        return dictItem.getDictItemName();
    }

    /**
     * 还款方式
     * @return
     */
    private static String conversionRepayWay(){
        String date = DateUtil.conver2Str(new Date());
        return StringUtils.right(date, 4);
    }


    /**
     * 本次还款返现渠道
     * @param uid
     * @param orderNo
     * @return
     */
    private String rebackChannel(String uid, String orderNo){
        // 本次还款返现渠道
        QueryRefundBillResp queryRefundBillResp = repayFeignClientProxy.queryRefundBillForDataManage(uid, orderNo);
        if(queryRefundBillResp == null || CollectionUtils.isEmpty(queryRefundBillResp.getRefundBillVoList())){
            return null;
        }
        RefundBillVo refundBillVo = queryRefundBillResp.getRefundBillVoList().get(0);
        PayType payType = refundBillVo.getPayType();
        // 是否银行卡退款渠道
        if(payType != null && PayType.DEBIT_CARD.name().equals(payType.name())){
            return "储蓄卡尾号" + StringUtils.left(refundBillVo.getCardNo(), 4);
        }
        return "还享花溢缴款账户";
    }

}
