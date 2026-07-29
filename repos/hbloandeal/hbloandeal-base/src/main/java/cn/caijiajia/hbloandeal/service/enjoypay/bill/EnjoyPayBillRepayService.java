package cn.caijiajia.hbloandeal.service.enjoypay.bill;

import cn.caijiajia.accountbalance.common.constant.AccountTypeEnum;
import cn.caijiajia.accountbalance.common.resp.GetBalanceResp;
import cn.caijiajia.accountbalance.feignclient.AccountBalanceFeignClient;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.bo.AppVersionEnum;
import cn.caijiajia.hbloandeal.bo.BizTypeCode;
import cn.caijiajia.hbloandeal.bo.RepayResultStatusEnum;
import cn.caijiajia.hbloandeal.bo.configs.ResultButtonInfoConfig;
import cn.caijiajia.hbloandeal.bo.constant.signcard.VCodeSceneCode;
import cn.caijiajia.hbloandeal.bo.vcode.VCodeVerifyInput;
import cn.caijiajia.hbloandeal.common.bo.EnjoyPaySubmitBo;
import cn.caijiajia.hbloandeal.common.bo.repay.RepayResultDetail;
import cn.caijiajia.hbloandeal.common.constant.HbloandealConstants;
import cn.caijiajia.hbloandeal.common.constant.RepaymentConstant;
import cn.caijiajia.hbloandeal.common.constants.RepayCouponTypeConstant;
import cn.caijiajia.hbloandeal.common.enums.RepayChannel;
import cn.caijiajia.hbloandeal.common.enums.RepayMethodEnum;
import cn.caijiajia.hbloandeal.common.req.enjoypay.RepayCheckReq;
import cn.caijiajia.hbloandeal.common.req.enjoypay.RepaySubmitReq;
import cn.caijiajia.hbloandeal.common.resp.enjoypay.*;
import cn.caijiajia.hbloandeal.configuration.AppVersionConfig;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.contants.RepaymentSceneCode;
import cn.caijiajia.hbloandeal.delegator.CardDelegator;
import cn.caijiajia.hbloandeal.delegator.RepayengineFeignClient;
import cn.caijiajia.hbloandeal.delegator.UserDelegator;
import cn.caijiajia.hbloandeal.domain.RepayLog;
import cn.caijiajia.hbloandeal.msg.HbloandealCollectionDataMsg;
import cn.caijiajia.hbloandeal.service.RepayLogService;
import cn.caijiajia.hbloandeal.service.TransLogService;
import cn.caijiajia.hbloandeal.service.card.signcard.ISignCardService;
import cn.caijiajia.hbloandeal.service.correlation.CorrelationService;
import cn.caijiajia.hbloandeal.service.enjoypay.EnjoyPayDefaultSetCardService;
import cn.caijiajia.hbloandeal.service.enjoypay.EnjoyPayRepayPrepareService;
import cn.caijiajia.hbloandeal.service.enjoypay.EnjoyPayThirdPayService;
import cn.caijiajia.hbloandeal.service.function.LPFunctions;
import cn.caijiajia.hbloandeal.service.lend.trialscheme.RepaymentService;
import cn.caijiajia.hbloandeal.service.loancore.LoanCoreUtil;
import cn.caijiajia.hbloandeal.service.repay.RepayConfirmService;
import cn.caijiajia.hbloandeal.service.repay.WeChatRepayService;
import cn.caijiajia.hbloandeal.util.LPUtils;
import cn.caijiajia.hbloandeal.util.LoandealUtils;
import cn.caijiajia.hbloandeal.util.MoneyUtil;
import cn.caijiajia.loan.common.bo.BillDetailBo;
import cn.caijiajia.loan.common.constants.bill.BillStatusEnum;
import cn.caijiajia.loan.common.req.bill.BillQueryReq;
import cn.caijiajia.loan.common.req.bill.BillSummaryReq;
import cn.caijiajia.loan.common.req.bill.CurrentBillReq;
import cn.caijiajia.loan.common.resp.bill.BillQueryResp;
import cn.caijiajia.loan.common.resp.bill.BillSummaryResp;
import cn.caijiajia.loan.common.resp.bill.CurrentBillResp;
import cn.caijiajia.loan.proxy.LoanBillFeignClientProxy;
import cn.caijiajia.loanproduct.common.constant.*;
import cn.caijiajia.loanproduct.domain.TransLog;
import cn.caijiajia.loanutil.bo.CardBo;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import cn.caijiajia.loanutil.enums.DeductTypeEnum;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.common.enums.RepayStatus;
import cn.caijiajia.repayengine.common.enums.RepayType;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import cn.caijiajia.repayengine.common.req.RepayApplySubmitReq;
import cn.caijiajia.repayengine.common.resp.RepayApplySubmitResp;
import cn.caijiajia.tradecommon.tradeutil.TradeUtils;
import cn.sunline.feignclient.model.tnt.stmt.StmtListFeign;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Joiner;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

import static cn.caijiajia.loanproduct.common.constant.ErrorResponseConstants.*;


/**
 * 还享花，还款
 *
 * @author wangtingting
 */

@Slf4j
@Service
public class EnjoyPayBillRepayService {

    @Autowired
    private LoanBillFeignClientProxy loanBillFeignClient;

    @Autowired
    private AccountBalanceFeignClient accountBalanceFeignClient;

    @Autowired
    private EnjoyPayBillService enjoyPayBillService;

    @Autowired
    private ISignCardService signCardService;

    @Autowired
    private CardDelegator cardDelegator;

    @Autowired
    private RepaymentService repaymentService;

    @Autowired
    private Configs configs;

    @Autowired
    private LPFunctions lpFunctions;

    @Autowired
    private TransLogService transLogService;

    @Autowired
    private UserDelegator userDelegator;

    @Autowired
    private EnjoyPayRepayPrepareService enjoyPayRepayPrepareService;

    @Autowired
    private RepayConfirmService repayConfirmService;

    @Autowired
    private LoanCoreUtil loanCoreUtil;

    @Autowired
    private RepayLogService repayLogService;

    @Autowired
    private CorrelationService correlationService;

    @Autowired
    private EnjoyPayThirdPayService enjoyPayThirdPayService;

    @Autowired
    private WeChatRepayService weChatRepayService;

    @Autowired
    private RepayengineFeignClient repayengineFeignClient;

    @Autowired
    private EnjoyPayDefaultSetCardService enjoyPayDefaultSetCardService;

    @Autowired
    private ModelMapper modelMapper;

    /**
     * 还款提交查询
     */
    public PreRepaySubmitResp enjoyPayPreRepay() {
        String uid = ParameterThreadLocal.getUid();
        PreRepaySubmitResp preRepaySubmitResp = null;
        BillAmountInfo billAmountInfo = enjoyPayBillService.getAmountInfo(uid);
        PreRepaySubmitResp.OverPayment overPayment = null;
        Integer overPaymentAmount = 0;
        GetBalanceResp getBalanceResp = getOverPayment(uid);
        if (getBalanceResp != null) {
            overPaymentAmount = getBalanceResp.getAvailableBalance();
        }
        PreRepaySubmitResp.WechatPayMethod wechatPayMethod = PreRepaySubmitResp.WechatPayMethod.builder()
                .bizCode("ENJOY_FOCUS_LOAN")
                .thirdPayType("WeChatPay")
                .subject(HbloandealConstants.SUBJECT)
                .clientIp(ParameterThreadLocal.getRemoteAddr())
                .body("还呗-还享花-还款")
                .build();
        if (overPaymentAmount > 0) {
            overPayment = PreRepaySubmitResp.OverPayment.builder()
                    .defaultSelected(true)
                    .overPaymentDesc(TradeUtils.fenInteger2YuanBigDecimal(overPaymentAmount).toString())
                    .overPaymentAmount(overPaymentAmount)
                    .build();
        }

        preRepaySubmitResp = buildPreRepaySubmitForLoanCore(billAmountInfo, uid);
        preRepaySubmitResp.setOverPayment(overPayment);
        if (enjoyPayThirdPayService.supportThirdPay(uid, preRepaySubmitResp.getBillCycleList())) {
            preRepaySubmitResp.setWechatPayMethod(wechatPayMethod);
        }
        return preRepaySubmitResp;
    }


    /**
     * 获取当前的帐期列表
     *
     * @param uid 用户ID
     * @return billCycleList 帐期列表
     */
    public List<String> getBillCycleList(String uid) {
        BillQueryReq billQueryReq = new BillQueryReq();
        billQueryReq.setUid(uid);
        billQueryReq.setExcludePayOff(true);
        BillQueryResp billQueryResp = null;
        try {
            billQueryResp = loanBillFeignClient.billQuery(billQueryReq);
        } catch (Exception e) {
            log.warn("获取账单信息失败");
            throw new CjjClientException(ENJOY_PAY_BILL_ERROR, ENJOY_PAY_BILL_ERROR_MSG);
        }
        Integer leftAmount = 0;
        List<String> billCycleList = Lists.newArrayList();
        if (billQueryResp != null && CollectionUtils.isNotEmpty(billQueryResp.getBills())) {
            for (BillDetailBo billDetailBo : billQueryResp.getBills()) {
                if (BillStatusEnum.EXCEED.equals(billDetailBo.getStatus())) {
                    leftAmount += billDetailBo.getLeftAmount();
                    billCycleList.add(billDetailBo.getBillCycle());
                }
            }
        }
        if (leftAmount > 0) {
            return billCycleList;
        }
        CurrentBillReq currentBillReq = new CurrentBillReq();
        currentBillReq.setUid(uid);
        CurrentBillResp currentBillResp = null;
        try {
            currentBillResp = loanBillFeignClient.currentBills(currentBillReq);
        } catch (Exception e) {
            log.warn("获取账单信息失败");
            throw new CjjClientException(ENJOY_PAY_BILL_ERROR, ENJOY_PAY_BILL_ERROR_MSG);
        }
        BillDetailBo repayBill = null;
        if (currentBillResp != null) {
            if (currentBillResp.getPrevious() != null && currentBillResp.getPrevious().getBillCycleStartDate() != null && LPUtils.nvl(currentBillResp.getPrevious().getLeftAmount(), 0) > 0) {
                repayBill = currentBillResp.getPrevious();
            } else {
                repayBill = currentBillResp.getCurrent();
            }
        }
        if (repayBill != null) {
            billCycleList.add(repayBill.getBillCycle());
        }
        return billCycleList;
    }

    private PreRepaySubmitResp buildPreRepaySubmit(BillAmountInfo billAmountInfo, String uid) {
        if (billAmountInfo.getLeftAmount() > 0) {
            return PreRepaySubmitResp.builder()
                    .repayAmountStr(TradeUtils.fenInteger2YuanBigDecimal(billAmountInfo.getLeftAmount()).toString())
                    .repayAmount(billAmountInfo.getLeftAmount())
                    .billAmountExtItemList(buildPrePayBillAmountExtItemList(billAmountInfo))
                    .billCycleList(billAmountInfo.getBillCycleList())
                    .build();
        } else {
            CurrentBillReq currentBillReq = new CurrentBillReq();
            currentBillReq.setUid(uid);
            CurrentBillResp currentBillResp = null;
            try {
                currentBillResp = loanBillFeignClient.currentBills(currentBillReq);
            } catch (Exception e) {
                log.warn("获取账单信息失败");
                throw new CjjClientException(ENJOY_PAY_BILL_ERROR, ENJOY_PAY_BILL_ERROR_MSG);
            }

            BillDetailBo repayBill = null;
            if (currentBillResp != null) {
                if (currentBillResp.getPrevious() != null && currentBillResp.getPrevious().getBillCycleStartDate() != null && LPUtils.nvl(currentBillResp.getPrevious().getLeftAmount(), 0) > 0) {
                    repayBill = currentBillResp.getPrevious();
                } else {
                    repayBill = currentBillResp.getCurrent();
                }
            }
            if (repayBill != null) {
                return PreRepaySubmitResp.builder()
                        .repayAmountStr(TradeUtils.fenInteger2YuanBigDecimal(repayBill.getLeftAmount()).toString())
                        .repayAmount(repayBill.getLeftAmount())
                        .billAmountExtItemList(buildBillAmountExtItemList(repayBill, billAmountInfo.getPayingAmount()))
                        .billCycleList(Lists.newArrayList(repayBill.getBillCycle()))
                        .build();
            } else {
                return PreRepaySubmitResp.builder()
                        .repayAmountStr(TradeUtils.fenInteger2YuanBigDecimal(0).toString())
                        .repayAmount(0)
                        .build();
            }

        }
    }

    private PreRepaySubmitResp buildPreRepaySubmitForLoanCore(BillAmountInfo billAmountInfo, String uid) {
        if (billAmountInfo.getLeftAmount() > 0) {
            return PreRepaySubmitResp.builder()
                    .repayAmountStr(TradeUtils.fenInteger2YuanBigDecimal(billAmountInfo.getLeftAmount()).toString())
                    .repayAmount(billAmountInfo.getLeftAmount())
                    .billAmountExtItemList(buildPrePayBillAmountExtItemList(billAmountInfo))
                    .billCycleList(billAmountInfo.getBillCycleList())
                    .build();
        } else {
            StmtListFeign stmtListFeign = loanCoreUtil.getFirstLeftAmount(uid);
            if (null != stmtListFeign) {
                return PreRepaySubmitResp.builder()
                        .repayAmountStr(MoneyUtil.fenInteger2YuanStr(stmtListFeign.getStmtLeftAmt()))
                        .repayAmount(stmtListFeign.getStmtLeftAmt())
                        .billAmountExtItemList(null)
                        .billCycleList(Lists.newArrayList(stmtListFeign.getStmtNo()))
                        .build();
            }
            return PreRepaySubmitResp.builder()
                    .repayAmountStr(TradeUtils.fenInteger2YuanBigDecimal(0).toString())
                    .repayAmount(0)
                    .build();

        }
    }

    /**
     * 账单条目信息组装
     */
    public List<BillAmountExtItem> buildPrePayBillAmountExtItemList(BillAmountInfo billAmountInfo) {
        List<BillAmountExtItem> billAmountExtItemList = Lists.newArrayList();
        //账单金额说明
        List<BillAmountExtItem.BillAmountDescribeItem> billAmountDescribeItemList = Lists.newArrayList();
        //本金
        BillAmountExtItem.BillAmountDescribeItem billAmountDescribeItemPrinciple = BillAmountExtItem.BillAmountDescribeItem.builder()
                .itemCaption("账单总交易本金")
                .itemContent("￥" + TradeUtils.fenInteger2YuanBigDecimal(billAmountInfo.getPrinciple()))
                .build();

        //利息
        BillAmountExtItem.BillAmountDescribeItem billAmountDescribeItemFee = BillAmountExtItem.BillAmountDescribeItem.builder()
                .itemCaption("账单总交易利息")
                .itemContent("￥" + TradeUtils.fenInteger2YuanBigDecimal(billAmountInfo.getFee()))
                .build();

        billAmountDescribeItemList.add(billAmountDescribeItemPrinciple);
        billAmountDescribeItemList.add(billAmountDescribeItemFee);

        //逾期时有滞纳金
        if (billAmountInfo.getLateFee() != null && billAmountInfo.getLateFee() != 0) {
            BillAmountExtItem.BillAmountDescribeItem billAmountDescribeItemLateFee = BillAmountExtItem.BillAmountDescribeItem.builder()
                    .itemCaption("逾期滞纳金")
                    .itemContent("￥" + TradeUtils.fenInteger2YuanBigDecimal(billAmountInfo.getLateFee()))
                    .build();
            billAmountDescribeItemList.add(billAmountDescribeItemLateFee);
        }

        //逾期罚息
        if (billAmountInfo.getInterest() != null && billAmountInfo.getInterest() != 0) {
            BillAmountExtItem.BillAmountDescribeItem billAmountDescribeItemInterest = BillAmountExtItem.BillAmountDescribeItem.builder()
                    .itemCaption("逾期罚息")
                    .itemContent("￥" + TradeUtils.fenInteger2YuanBigDecimal(billAmountInfo.getInterest()))
                    .build();
            billAmountDescribeItemList.add(billAmountDescribeItemInterest);
        }

        BillAmountExtItem.BillAmountDescribe billAmountDescribe = BillAmountExtItem.BillAmountDescribe.builder()
                .content("每期账单金额=每笔消费金额本金+利息的总和；按日计息，计息时间为交易日至还款日。")
                .billAmountDescribeItemList(billAmountDescribeItemList)
                .build();

        billAmountExtItemList.add(BillAmountExtItem.builder()
                .content("<font size='12' color='#9A9DA0'>账单总金额</font><font size='12' color='#333E45'> &nbsp;" + TradeUtils.fenInteger2YuanBigDecimal(billAmountInfo.getLeftAmount()) + "</font>")
                .billAmountDescribe(billAmountDescribe)
                .build());
        String otherItem = buildBuildAmountExtItemContent(billAmountInfo);
        if (!"".equals(otherItem)) {
            BillAmountExtItem billAmountExtItemOther = BillAmountExtItem.builder()
                    .content(otherItem)
                    .build();
            billAmountExtItemList.add(billAmountExtItemOther);
        }

        return billAmountExtItemList;
    }

    private String buildBuildAmountExtItemContent(BillAmountInfo billAmountInfo) {
        StringBuilder repayAmountInfo = new StringBuilder();
        if (billAmountInfo.getRefundAmount() != null && billAmountInfo.getRefundAmount() != 0) {
            String text = "<font size='12' color='#9A9DA0'>退款</font><font size='12' color='#333E45'> &nbsp;-" + TradeUtils.fenInteger2YuanBigDecimal(billAmountInfo.getRefundAmount()) + "</font>";
            repayAmountInfo.append(text);
        }
        if (billAmountInfo.getRepaidAmount() != null && billAmountInfo.getRepaidAmount() != 0) {
            if (repayAmountInfo.length() > 0) {
                String text = "<font size='12' color='#9A9DA0'>，已还</font><font size='12' color='#333E45'> &nbsp;-" + TradeUtils.fenInteger2YuanBigDecimal(billAmountInfo.getRepaidAmount()) + "</font>";
                repayAmountInfo.append(text);
            } else {
                String text = "<font size='12' color='#9A9DA0'>已还</font><font size='12' color='#333E45'> &nbsp;-" + TradeUtils.fenInteger2YuanBigDecimal(billAmountInfo.getRepaidAmount()) + "</font>";
                repayAmountInfo.append(text);
            }
        }
        if (billAmountInfo.getPayingAmount() > 0) {
            if (repayAmountInfo.length() > 0) {
                String text = "<font size='12' color='#9A9DA0'>，还款处理中</font><font size='12' color='#333E45'> &nbsp;-" + TradeUtils.fenInteger2YuanBigDecimal(billAmountInfo.getPayingAmount()) + "</font>";
                repayAmountInfo.append(text);
            } else {
                String text = "<font size='12' color='#9A9DA0'>还款处理中</font><font size='12' color='#333E45'> &nbsp;-" + TradeUtils.fenInteger2YuanBigDecimal(billAmountInfo.getPayingAmount()) + "</font>";
                repayAmountInfo.append(text);
            }
        }
        return repayAmountInfo.toString();
    }

    /**
     * 金额说明条目
     *
     * @param billDetailBo 账单信息
     * @param payingAmount 还款中金额
     */
    private List<BillAmountExtItem> buildBillAmountExtItemList(BillDetailBo billDetailBo, Integer payingAmount) {
        //待还金额下方说明条目
        List<BillAmountExtItem> billAmountExtItemList = Lists.newArrayList();
        billAmountExtItemList.add(enjoyPayBillService.buildBillAmountExtItem(billDetailBo));
        //其他还款信息
        StringBuilder repayAmountInfo = new StringBuilder();
        if (billDetailBo.getRefundAmount() != null && billDetailBo.getRefundAmount() != 0) {
            String text = "<font size='12' color='#9A9DA0'>退款</font><font size='12' color='#333E45'> &nbsp;-" + TradeUtils.fenInteger2YuanBigDecimal(billDetailBo.getRefundAmount()) + "</font>";
            repayAmountInfo.append(text);
        }
        if (billDetailBo.getRepaidAmount() != null && billDetailBo.getRepaidAmount() != 0) {
            if (repayAmountInfo.length() > 0) {
                String text = "<font size='12' color='#9A9DA0'>，已还</font><font size='12' color='#333E45'> &nbsp;-" + TradeUtils.fenInteger2YuanBigDecimal(billDetailBo.getRepaidAmount()) + "</font>";
                repayAmountInfo.append(text);
            } else {
                String text = "<font size='12' color='#9A9DA0'>已还</font><font size='12' color='#333E45'> &nbsp;-" + TradeUtils.fenInteger2YuanBigDecimal(billDetailBo.getRepaidAmount()) + "</font>";
                repayAmountInfo.append(text);
            }
        }
        if (!"".equals(repayAmountInfo.toString())) {
            BillAmountExtItem billAmountExtItemOther = BillAmountExtItem.builder()
                    .content(repayAmountInfo.toString())
                    .build();
            billAmountExtItemList.add(billAmountExtItemOther);
        }
        if (payingAmount > 0) {
            BillAmountExtItem billAmountExtItemPaying = BillAmountExtItem.builder()
                    .content("<font size='12' color='#9A9DA0'>还款处理中</font><font size='12' color='#333E45'> &nbsp;-" + TradeUtils.fenInteger2YuanBigDecimal(payingAmount) + "</font>")
                    .build();
            billAmountExtItemList.add(billAmountExtItemPaying);
        }
        return billAmountExtItemList;
    }

    /**
     * 获取溢缴款账户信息
     *
     * @param uid
     */
    public GetBalanceResp getOverPayment(String uid) {
        List<String> businessTypeList = Lists.newArrayList();
        businessTypeList.add(BusinessTypeEnum.ENJOY_PAY.toString());
        try {
            List<GetBalanceResp> balanceRespList = accountBalanceFeignClient.listBalances(uid, AccountTypeEnum.DEBIT, businessTypeList);

            if (org.apache.commons.collections4.CollectionUtils.isNotEmpty(balanceRespList) && balanceRespList.get(0).getAvailableBalance() != null && balanceRespList.get(0).getAvailableBalance() > 0) {
                return balanceRespList.get(0);
            }
        } catch (Exception e) {
            log.warn("调用accountbalance异常，未获取到溢缴款账户信息");
        }

        return null;
    }

    /**
     * 还款提交
     *
     * @param repaySubmitReq 还款提交请求
     */
    public RepaySubmitResp enjoyPaySubmit(RepaySubmitReq repaySubmitReq) {
        String uid = ParameterThreadLocal.getUid();

        BillAmountInfo billAmountInfo = enjoyPayBillService.getAmountInfo(uid);

        if (billAmountInfo.getPayingAmount() != null && billAmountInfo.getPayingAmount() > 0) {
            throw new CjjClientException(REPAY_STATUS_ERROR_CODE, REPAY_STATUS_ERROR_MSG);
        }

        // 发动码场景，去验证动码，
        if (VCodeSceneCode.SEND_VCODE.name().equals(repaySubmitReq.getScene())) {
            String mobile = repaySubmitReq.getMobile();
            if (StringUtils.isBlank(mobile)) {
                mobile = userDelegator.getUserInfo(uid).getMobile();
            }
            lpFunctions.verifyVcode(mobile, repaySubmitReq.getSeqNo(), repaySubmitReq.getVcode());
        } else {
            verifyVcode(repaySubmitReq.getSeqNo(), repaySubmitReq.getVcode());
        }

        EnjoyPaySubmitBo enjoyPaySubmitBo = buildDebitSubmitBo(uid, repaySubmitReq);
        enjoyPayRepayPrepareService.buildTrialSubmitBo(uid, enjoyPaySubmitBo);

        String bizSerial = UUID.randomUUID().toString();

        RepayApplySubmitReq repayApplySubmitReq = buildRepaySubmitBo(bizSerial, enjoyPaySubmitBo, uid);

        RepayResultDetail repayResultDetail = repayConfirmService.buildEnjoyPayEarlySettleDetail(enjoyPaySubmitBo);
        RepaySubmitResp repaySubmitResp = doRepayByRepayEngine(repayApplySubmitReq, enjoyPaySubmitBo, PayType.DEBIT_CARD, repaySubmitReq, null, repaySubmitReq.getBehaviorId(), null);
        if (repayResultDetail != null) {
            repaySubmitResp.setSuccessDeductInfo(repayResultDetail.getSuccessDeductInfo());
            repaySubmitResp.setProcessingDeductInfo(repayResultDetail.getProcessingDeductInfo());
            repaySubmitResp.setRepayResultInfo(repayResultDetail.getRepayResultInfo());
        }
        //结果按钮展示
        ResultButtonInfoConfig resultButtonInfoConfig = configs.getResultButtonInfoConfig();
        if (resultButtonInfoConfig != null) {
            repaySubmitResp.setButtonInfo(resultButtonInfoConfig.getButtonInfo());
        }

        HbloandealCollectionDataMsg hbloandealCollectionDataMsg = HbloandealCollectionDataMsg.builder()
                .behaviorId(repaySubmitReq.getBehaviorId())
                .correlationId(repaySubmitReq.getCorrelationId())
                .event(repaySubmitReq.getEvent())
                .traceId(repaySubmitReq.getTraceId()).build();

        if (1 == configs.getEnjoyPackSwitch()) {
            correlationService.sendTradeCorrelationData(uid, hbloandealCollectionDataMsg, null, repaySubmitReq.getBillCycleList().get(0), null, null);
        } else {
            correlationService.sendTradeCorrelationData(uid, hbloandealCollectionDataMsg, null, Joiner.on(",").join(repaySubmitReq.getBillCycleList()), null, null);
        }
        //异步设置还享花默认还款卡
        enjoyPayDefaultSetCardService.asynchronousSetDefaultRepayCard(repaySubmitReq.getCardId(), uid);
        return repaySubmitResp;
    }

    /**
     * 协议支付动码校验
     *
     * @param seqNo
     * @param vcode
     */
    private void verifyVcode(String seqNo, String vcode) {
        VCodeVerifyInput input = new VCodeVerifyInput();
        input.setSeqNo(seqNo);
        input.setVcode(vcode);
        signCardService.signCardVCodeVerify(input);
    }

    /**
     * 插入校验流水
     *
     * @param transLogId        校验流水
     * @param uid
     * @param repayAmount       还款金额
     * @param cardId            卡id
     * @param overpaymentAmount 溢缴款金额
     * @param payType           还款方式
     */
    private void insertTransLog(String transLogId, String uid, Integer repayAmount, String cardId, Integer overpaymentAmount, PayType payType, boolean overPaySelected) {
        TransLog transLog = new TransLog();
        transLog.setTransLogId(transLogId);
        transLog.setUid(uid);
        transLog.setTransType(TransType.USER_PAY.toString());
        transLog.setBusinessType(BusinessTypeEnum.ENJOY_PAY.toString());
        transLog.setTransTime(new Date());
        transLog.setDeductType(DeductTypeEnum.MANUAL_REPAY.toString());
        transLog.setStatus(TransStatusType.REPAYMENT_UNKNOWN.toString());
        transLog.setOrderDescrible("hbloandeal");
        transLog.setIsPack(true);
        transLog.setAmount(repayAmount);

        if (PayType.DEBIT_CARD.equals(payType) && cardId != null) {
            CardBo deductDebitCard = cardDelegator.getCardsByCardId(cardId);
            transLog.setCardNo(deductDebitCard.getCardNo());
            transLog.setCardBankName(deductDebitCard.getBankName());
            transLog.setRepayChannel(PackRepayMethodEnum.DEBIT.toString());
        } else if (PayType.WECHAT_PAY.equals(payType)) {
            transLog.setRepayChannel(RepayChannelEnum.WECHAT.toString());
        }
        if (overPaySelected && overpaymentAmount != null && overpaymentAmount >= repayAmount) {
            transLog.setRepayChannel(PackRepayMethodEnum.OVERPAYMENT.name());
        }
        transLogService.saveTransLog(transLog);

        //溢缴款存入扩展表
        Map<String, String> map = Maps.newHashMap();
        if (overpaymentAmount != null && overpaymentAmount > 0 && overPaySelected) {
            if (repayAmount <= overpaymentAmount) {
                map.put("overpaymentAmount", repayAmount.toString());
            } else {
                map.put("overpaymentAmount", overpaymentAmount.toString());
            }
        }
        map.put("repayAmount", repayAmount.toString());
        transLogService.insertTransLogExtend(JSONObject.toJSONString(Lists.newArrayList(map)));
    }

    /**
     * 还款校验
     *
     * @param repayCheckReq 还款校验请求
     */
    public RepayCheckResp checkEnjoyPaySubmit(RepayCheckReq repayCheckReq) {
        RepayCheckResp repayCheckResp = RepayCheckResp.builder().build();
        String uid = ParameterThreadLocal.getUid();
        if (repayCheckReq.getBehaviorId() == null) {
            repayCheckReq.setBehaviorId(UUID.randomUUID().toString());
        }
        repayCheckResp.setBehaviorId(repayCheckReq.getBehaviorId());

        if (repayCheckReq.getRepayAmount() < repayCheckReq.getOverPayment() && repayCheckReq.isDefaultSelected()) {
            repayCheckResp.setSendVcodeFlag(true);
        } else {
            if (PayType.WECHAT_PAY.name().equals(repayCheckReq.getPayType())) {
                wechatCheck(uid, repayCheckReq, repayCheckResp);
                String billCycle = (1 == configs.getEnjoyPackSwitch()) ? Joiner.on(",").join(repayCheckReq.getBillCycleList()) : repayCheckReq.getBillCycleList().get(0);
                HbloandealCollectionDataMsg hbloandealCollectionDataMsg = HbloandealCollectionDataMsg.builder()
                        .behaviorId(repayCheckReq.getBehaviorId())
                        .correlationId(repayCheckReq.getCorrelationId())
                        .event(repayCheckReq.getEvent())
                        .traceId(repayCheckReq.getTraceId()).build();
                correlationService.sendTradeCorrelationData(uid, hbloandealCollectionDataMsg, null, billCycle, null, null);
            } else {
                repayCheckResp.setSendVcodeFlag(true);
            }
        }
        return repayCheckResp;
    }

    public void repaymentIntercept(String uid) {
        BillSummaryReq billSummaryReq = new BillSummaryReq(uid);
        BillSummaryResp billSummaryResp = loanBillFeignClient.summary(billSummaryReq);
        if (billSummaryResp.getPayingAmount() > 0) {
            throw new CjjClientException(ErrorResponseConstants.ENJOY_PAY_REPAYMENT_INTERCEPT_ERROR_CODE, ErrorResponseConstants.ENJOY_PAY_REPAYMENT_INTERCEPT_ERROR_MSG);
        }
    }

    private EnjoyPaySubmitBo buildDebitSubmitBo(String uid, RepaySubmitReq repaySubmitReq) {
        EnjoyPaySubmitBo submitBo = EnjoyPaySubmitBo.builder()
                .repayMethod(RepayMethodEnum.DEBIT.name())
                .billCycleList(repaySubmitReq.getBillCycleList())
                .payInstrumentNo(repaySubmitReq.getCardId())
                .totalRepayAmount(repaySubmitReq.getRepayAmount())
                .actualRepayAmount(repaySubmitReq.getRepayAmount())
                .build();
        Integer otherRepayAmount = repaySubmitReq.getRepayAmount();
        List<RepayApplySubmitReq.PayItem> payItemList = Lists.newArrayList();
        //如果有可以使用的券，自动加上券的优惠计算要还的金额
        if (StringUtils.isNotEmpty(repaySubmitReq.getCouponId()) && !"0".equals(repaySubmitReq.getCouponId()) && repaySubmitReq.getCouponValue() != null && repaySubmitReq.getCouponValue() > 0) {
            PayType couponPayType = null;
            if (RepayCouponTypeConstant.REPAY_INTEREST.equals(repaySubmitReq.getCouponType())) {
                couponPayType = PayType.COUPON_PAY;
            } else if (RepayCouponTypeConstant.REPAY_INTEREST_DISCOUNT.equals(repaySubmitReq.getCouponType())) {
                couponPayType = PayType.DEDUCT_PAY;
            }
            payItemList.add(RepayApplySubmitReq.PayItem.builder()
                    .payType(couponPayType)
                    .payInstrumentNo(repaySubmitReq.getCouponId())
                    .payAmount(repaySubmitReq.getCouponValue())
                    .build());
            otherRepayAmount = otherRepayAmount - repaySubmitReq.getCouponValue();
        }

        //otherRepayAmount 去除优惠券之后的金额
        // 剩余应还>溢缴款: 选中溢缴款
        if (otherRepayAmount > 0) {
            if (!repaySubmitReq.isDefaultSelected() || otherRepayAmount > repaySubmitReq.getOverPayment()) {
                if (repaySubmitReq.isDefaultSelected()) {
                    otherRepayAmount -= LoandealUtils.nvl(repaySubmitReq.getOverPayment(), 0);
                }
                submitBo.setRepayMethod(RepayMethodEnum.DEBIT.name());
                payItemList.add(RepayApplySubmitReq.PayItem.builder()
                        .payType(PayType.DEBIT_CARD)
                        .payInstrumentNo(repaySubmitReq.getCardId())
                        .payAmount(otherRepayAmount)
                        .build());
            } else {
                submitBo.setRepayMethod(RepayChannel.OVERPAY.name());
            }

            if (repaySubmitReq.isDefaultSelected() && repaySubmitReq.getOverPayment() > 0) {
                GetBalanceResp getBalanceResp = getOverPayment(uid);
                payItemList.add(RepayApplySubmitReq.PayItem.builder()
                        .payInstrumentNo(getBalanceResp.getAccountNo())
                        .payAmount(otherRepayAmount > repaySubmitReq.getOverPayment() ? repaySubmitReq.getOverPayment() : otherRepayAmount)
                        .payType(PayType.OVER_PAY)
                        .build());
            }
            submitBo.setPayItemList(payItemList);
        }
        return submitBo;
    }

    private EnjoyPaySubmitBo buildWeChatSubmitBo(String uid, RepayCheckReq repayCheckReq) {
        EnjoyPaySubmitBo wechatSubmitBo = EnjoyPaySubmitBo.builder()
                .billCycleList(repayCheckReq.getBillCycleList())
                .payInstrumentNo(repayCheckReq.getCardId())
                .totalRepayAmount(repayCheckReq.getRepayAmount())
                .actualRepayAmount(repayCheckReq.getRepayAmount())
                .build();
        Integer otherRepayAmount = repayCheckReq.getRepayAmount();
        List<RepayApplySubmitReq.PayItem> payItemList = Lists.newArrayList();
        //有券，且券ID不是0，券有值
        if (StringUtils.isNotEmpty(repayCheckReq.getCouponId()) && !"0".equals(repayCheckReq.getCouponId()) && repayCheckReq.getCouponValue() != null && repayCheckReq.getCouponValue() > 0) {
            PayType couponPayType = null;
            if (RepayCouponTypeConstant.REPAY_INTEREST.equals(repayCheckReq.getCouponType())) {
                couponPayType = PayType.COUPON_PAY;
            } else if (RepayCouponTypeConstant.REPAY_INTEREST_DISCOUNT.equals(repayCheckReq.getCouponType())) {
                couponPayType = PayType.DEDUCT_PAY;
            }
            payItemList.add(RepayApplySubmitReq.PayItem.builder()
                    .payType(couponPayType)
                    .payInstrumentNo(repayCheckReq.getCouponId())
                    .payAmount(repayCheckReq.getCouponValue())
                    .build());
            otherRepayAmount = otherRepayAmount - repayCheckReq.getCouponValue();
        }

        //减免之后的值大于0：
        // 没用溢缴款 ｜｜ 剩下金额>溢缴款金额
        //1.用了溢缴款，剩下额度>溢缴款. 剩下金额用微信
        //2 用了溢缴款，剩下额度<溢缴款.  金额为溢缴款
        //  用溢缴款，溢缴>0
        //1. 剩下额度>溢缴款 : 溢缴款? 剩下额度 作为溢缴款
        if (otherRepayAmount > 0) {
            if (!repayCheckReq.isDefaultSelected() || otherRepayAmount > repayCheckReq.getOverPayment()) {
                if (repayCheckReq.isDefaultSelected()) {
                    otherRepayAmount -= LoandealUtils.nvl(repayCheckReq.getOverPayment(), 0);
                }
                wechatSubmitBo.setRepayMethod(RepayChannel.WECHAT.name());
                wechatSubmitBo.setProductType(BizTypeCode.ENJOY_PAY.name());
                payItemList.add(RepayApplySubmitReq.PayItem.builder()
                        .payAmount(otherRepayAmount)
                        .payType(PayType.WECHAT_PAY)
                        .build());
            } else {
                wechatSubmitBo.setRepayMethod(RepayChannel.OVERPAY.name());
            }

            if (repayCheckReq.isDefaultSelected() && repayCheckReq.getOverPayment() > 0) {
                GetBalanceResp getBalanceResp = getOverPayment(uid);
                payItemList.add(RepayApplySubmitReq.PayItem.builder()
                        .payInstrumentNo(getBalanceResp.getAccountNo())
                        .payAmount(otherRepayAmount > repayCheckReq.getOverPayment() ? repayCheckReq.getOverPayment() : otherRepayAmount)
                        .payType(PayType.OVER_PAY)
                        .build());
            }
            wechatSubmitBo.setPayItemList(payItemList);
        }
        return wechatSubmitBo;
    }

    //还享花还款检查的时候，客户端老版本未传billCycleList字段，现进行版本控制
    public void missingFieldIntercept() {
        boolean checkField = AppVersionConfig.supported(AppVersionEnum.ENJOY_PAY_BILL_CYCLE_CHECK, configs);
        if (!checkField) {
            throw new CjjClientException(cn.caijiajia.hbloandeal.common.constants.ErrorResponseConstants.ENJOY_PAY_BILL_CYCLE_CHECK_FAILED_CODE,
                    cn.caijiajia.hbloandeal.common.constants.ErrorResponseConstants.ENJOY_PAY_BILL_CYCLE_CHECK_FAILED_MSG);
        }
    }

    //——————————————————————————————————————————————————————————————————————————————————————————————————————————————————————

    /**
     * enjoyPay微信还款处理
     *
     * @param uid
     * @param repayCheckReq
     * @param repayCheckResp
     */
    private void wechatCheck(String uid, RepayCheckReq repayCheckReq, RepayCheckResp repayCheckResp) {
        EnjoyPaySubmitBo enjoyPaySubmitBo = buildWeChatSubmitBo(uid, repayCheckReq);
        enjoyPayRepayPrepareService.buildTrialSubmitBo(uid, enjoyPaySubmitBo);
        Map<String, String> bizSerailMap = Maps.newHashMap();
        RepayApplySubmitReq.PayItem wechatPayItem = enjoyPaySubmitBo.getPayItemList().stream()
                .filter(payItem -> PayType.WECHAT_PAY.equals(payItem.getPayType())).findFirst()
                .orElse(new RepayApplySubmitReq.PayItem());
        // 构建wechat 参数
        repaymentService.checkWeChatPayDarkPeriod();
        if (1 == configs.getEnjoyPackSwitch()) {
            HashMap<String, String> extInfoMap = new HashMap<>();
            extInfoMap.put("weChatParams", JSON.toJSONString(weChatRepayService.buildWechatParams(repayCheckReq.getWechatPayMethod(), null)));
            wechatPayItem.setExtInfoMap(extInfoMap);
        } else {
            wechatPayItem.setWeChatParams(modelMapper.map(weChatRepayService.buildWechatParams(repayCheckReq.getWechatPayMethod(), null), RepayApplySubmitReq.PayItem.WeChatPayParams.class));
        }

        String bizSerial = bizSerailMap.get("bizSerial");
        if (StringUtils.isBlank(bizSerial)) {
            bizSerial = UUID.randomUUID().toString();
        }
        wechatPayItem.setPayInstrumentNo(bizSerial);
        enjoyPaySubmitBo.setPayInstrumentNo(bizSerial);

        RepayApplySubmitReq repayApplySubmitReq = buildRepaySubmitBo(bizSerial, enjoyPaySubmitBo, uid);
        RepaySubmitResp repaySubmitResp;
        // 是微信还款改造的开关或者是还款提交接口切到re的开关
        repaySubmitResp = doRepayByRepayEngine(repayApplySubmitReq, enjoyPaySubmitBo, PayType.WECHAT_PAY, null, repayCheckReq, repayCheckReq.getBehaviorId(), repayCheckResp);

        repayCheckResp.setWechatRepayResult(RepayCheckResp.WechatRepayResult.builder()
                .describe(repaySubmitResp.getDescribe())
                .status(repaySubmitResp.getStatus())
                .title(repaySubmitResp.getTitle())
                .build());

        RepayResultDetail repayResultDetail = repayConfirmService.buildEnjoyPayEarlySettleDetail(enjoyPaySubmitBo);
        if (repayResultDetail != null) {
            repayCheckResp.setPrimaryTitleMarkDown(repayResultDetail.getPrimaryTitleMarkDown());
            repayCheckResp.setSecondaryTitleMarkDown(repayResultDetail.getSecondaryTitleMarkDown());
            repayCheckResp.setSuccessDeductInfo(repayResultDetail.getSuccessDeductInfo());
            repayCheckResp.setProcessingDeductInfo(repayResultDetail.getProcessingDeductInfo());
            repayCheckResp.setRepayResultInfo(repayResultDetail.getRepayResultInfo());
            repayCheckResp.setWeChatShowTip(repayResultDetail.isWeChatShowTip());
        }
        //结果按钮展示
        ResultButtonInfoConfig resultButtonInfoConfig = configs.getResultButtonInfoConfig();
        if (resultButtonInfoConfig != null) {
            repayCheckResp.setButtonInfo(resultButtonInfoConfig.getButtonInfo());
        }
    }

    /**
     * 还款调用repayEngine (灰度之后会删除原来的)
     *
     * @param repayApplySubmitReq
     * @param enjoyPaySubmitBo
     * @param payType
     * @param repaySubmitReq
     * @param repayCheckReq
     * @param behaviorId
     * @param repayCheckResp
     * @return
     */
    private RepaySubmitResp doRepayByRepayEngine(RepayApplySubmitReq repayApplySubmitReq, EnjoyPaySubmitBo enjoyPaySubmitBo, PayType payType, RepaySubmitReq repaySubmitReq, RepayCheckReq repayCheckReq, String behaviorId, RepayCheckResp repayCheckResp) {
        RepaySubmitResp repaySubmitResp;
        RepayApplySubmitResp repayApplySubmitResp;
        String parentLogId = repayApplySubmitReq.getBizSerial();
        if (StringUtils.isBlank(repayApplySubmitReq.getBizSerial())) {
            parentLogId = UUID.randomUUID().toString();
        }

        try {
            HashMap<String, String> extend = new HashMap<>();
            extend.put("behaviorId", behaviorId);
            repayApplySubmitReq.setExtInfoMap(extend);
            // 增加场景码
            repayApplySubmitReq.setSceneCode(RepaymentSceneCode.pickSeneCode(ParameterThreadLocal.getRequestChannel()));
            repayApplySubmitResp = repayengineFeignClient.repaySubmit(repayApplySubmitReq);
            log.info("还款走repayEngine submit,结果:{},r_i:{}", JSON.toJSONString(repayApplySubmitResp), ParameterThreadLocal.getRequestId());

        } catch (Exception e) {
            throw new CjjClientException(REPAY_PIPELINE_INSERT_ERROR_CODE, REPAY_PIPELINE_INSERT_ERROR_MSG, e);
        }
        if (repayApplySubmitResp != null) {
            if (RepayStatus.FAILURE.name().equals(repayApplySubmitResp.getStatus().name())) {
                throw new CjjClientException(REPAY_PIPELINE_INSERT_ERROR_CODE, repayApplySubmitResp.getDesc());
            } else if (RepayStatus.INIT_ABORT.name().equals(repayApplySubmitResp.getStatus().name())) {
                throw new CjjClientException(9525, StringUtils.substringAfter(repayApplySubmitResp.getDesc(), "原因："));
            } else {
                if (null != repayCheckResp) {
                    repayCheckResp.setWechatParam(weChatRepayService.buildAppWechatParams(repayApplySubmitResp));
                    repayCheckResp.setPayParam(weChatRepayService.buildAppWechatParams(repayApplySubmitResp));
                }
                boolean isPack = null != repayApplySubmitReq.getBillNoList() && repayApplySubmitReq.getBillNoList().size() > 1;
                RepayLog repayLog = new RepayLog();
                repayLog.setUid(repayApplySubmitReq.getUid());
                repayLog.setRepayLogId(parentLogId);
                repayLog.setParentLogId(null);
                repayLog.setRepayAmount(repayApplySubmitReq.getRepayAmount());
                repayLog.setRepayCardId(PayType.DEBIT_CARD.equals(payType) ? repaySubmitReq.getCardId() : "");
                repayLog.setBusinessType(BusinessTypeEnum.ENJOY_PAY.name());
                repayLog.setStatus(repayConfirmService.transferRepayLogStatus(repayApplySubmitResp));
                repayLog.setFailCause(repayApplySubmitResp.getDesc());
                repayLog.setExtend(weChatRepayService.pickWechatBizSerial(repayApplySubmitResp));
                repayLog.setOrderNo(null);
                repayLog.setPlanNo(null);
                repayLog.setIsPack(isPack);
                repayLog.setRepayChannel(enjoyPaySubmitBo.getRepayMethod());
                repayLogService.insertRepayLog(repayLog);
                if (PayType.DEBIT_CARD.equals(payType)) {
                    insertTransLog(parentLogId, repayApplySubmitReq.getUid(), enjoyPaySubmitBo.getActualRepayAmount(), repaySubmitReq.getCardId(), repaySubmitReq.getOverPayment(), PayType.DEBIT_CARD, repaySubmitReq.isDefaultSelected());
                }
                if (PayType.WECHAT_PAY.equals(payType)) {
                    insertTransLog(parentLogId, repayApplySubmitReq.getUid(), enjoyPaySubmitBo.getActualRepayAmount(), null, repayCheckReq.getOverPayment(), PayType.WECHAT_PAY, repayCheckReq.isDefaultSelected());
                }
                repaySubmitResp = RepaySubmitResp.builder()
                        .describe("银行处理存在延时，请您耐心等待")
                        .title("还款处理中")
                        .statusTitle("还款处理中")
                        .status(RepayResultStatusEnum.RESULT_STATUS_PROCESSING.name())
                        .build();
            }
        } else {
            throw new CjjClientException(REPAY_PIPELINE_INSERT_ERROR_CODE, REPAY_PIPELINE_INSERT_ERROR_MSG);
        }
        return repaySubmitResp;
    }

    /**
     * 获取Re还款提交 bo
     *
     * @param bizSerial
     * @param enjoyPaySubmitBo
     * @param uid
     * @return
     */
    private RepayApplySubmitReq buildRepaySubmitBo(String bizSerial, EnjoyPaySubmitBo enjoyPaySubmitBo, String uid) {
        if (CollectionUtils.isEmpty(enjoyPaySubmitBo.getBillCycleList())) {
            enjoyPaySubmitBo.setBillCycleList(Lists.newArrayList());
        }
        if (1 == configs.getEnjoyPackSwitch()) {
            return RepayApplySubmitReq.builder()
                    .bizSerial(bizSerial)
                    .billNoList(enjoyPaySubmitBo.getBillCycleList())
                    .payItemList(enjoyPaySubmitBo.getPayItemList())
                    .repayAmount(enjoyPaySubmitBo.getActualRepayAmount())
                    .repayType(RepayType.BY_AMOUNT)
                    .repayWay(RepayWay.MANUAL_REPAY)
                    .stagePlanItemList(enjoyPaySubmitBo.getStagePlanItemList())
                    .grayVersion(configs.getRepayApplyVersion())
                    .grayTag("UpdateMultiBillRepay")
                    .uid(uid)
                    .requestSource("hbloandeal")
                    .build();
        } else {
            return RepayApplySubmitReq.builder()
                    .bizSerial(bizSerial)
                    .billCycle(enjoyPaySubmitBo.getBillCycleList().get(0))
                    .payItemList(enjoyPaySubmitBo.getPayItemList())
                    .repayAmount(enjoyPaySubmitBo.getActualRepayAmount())
                    .repayType(RepayType.BY_AMOUNT)
                    .repayWay(RepayWay.MANUAL_REPAY)
                    .stagePlanItemList(enjoyPaySubmitBo.getStagePlanItemList())
                    .grayVersion(configs.getRepayApplyVersion())
                    .grayTag(RepaymentConstant.WECHAT_TAG)
                    .uid(uid)
                    .requestSource("hbloandeal")
                    .build();
        }
    }

}

