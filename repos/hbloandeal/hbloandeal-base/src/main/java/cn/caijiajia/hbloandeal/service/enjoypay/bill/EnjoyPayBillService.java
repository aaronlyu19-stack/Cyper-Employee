package cn.caijiajia.hbloandeal.service.enjoypay.bill;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.bo.AppVersionEnum;
import cn.caijiajia.hbloandeal.common.bo.repay.BreakCashAmountInfo;
import cn.caijiajia.hbloandeal.common.constant.BillTypeEnum;
import cn.caijiajia.hbloandeal.common.enums.EarlySettleDeductEnum;
import cn.caijiajia.hbloandeal.common.resp.enjoypay.*;
import cn.caijiajia.hbloandeal.configuration.AppVersionConfig;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.delegator.TradeOrderFeignClient;
import cn.caijiajia.hbloandeal.service.memoization.account.AccountService;
import cn.caijiajia.hbloandeal.util.DateUtil;
import cn.caijiajia.hbloandeal.util.LPUtils;
import cn.caijiajia.loan.common.bo.BillDetailBo;
import cn.caijiajia.loan.common.constants.bill.BillStatusEnum;
import cn.caijiajia.loan.common.req.bill.BillQueryReq;
import cn.caijiajia.loan.common.req.bill.CurrentBillReq;
import cn.caijiajia.loan.common.req.order.QueryPlanListReq;
import cn.caijiajia.loan.common.resp.StagePlanResp;
import cn.caijiajia.loan.common.resp.account.AccountResp;
import cn.caijiajia.loan.common.resp.bill.BillQueryResp;
import cn.caijiajia.loan.common.resp.bill.CurrentBillResp;
import cn.caijiajia.loan.common.resp.order.StageOrdersResp;
import cn.caijiajia.loan.proxy.LoanBillFeignClientProxy;
import cn.caijiajia.loan.proxy.LoanFeignClientProxy;
import cn.caijiajia.loan.proxy.LoanOrderFeignClientProxy;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import cn.caijiajia.tradecommon.tradebase.bo.ButtonInfo;
import cn.caijiajia.tradecommon.tradeutil.TradeUtils;
import cn.caijiajia.tradeorder.common.bo.OrderBillBo;
import cn.caijiajia.tradeorder.common.bo.SubOrderBillBo;
import cn.caijiajia.tradeorder.common.req.SubOrderQueryReq;
import cn.caijiajia.tradeorder.common.req.TradeOrderBillsQueryReq;
import cn.caijiajia.tradeorder.common.resp.OrderBillsResp;
import cn.caijiajia.tradeorder.common.resp.SubOrderBillsResp;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.joda.time.DateTime;
import org.joda.time.Days;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

import static cn.caijiajia.loanproduct.common.constant.ErrorResponseConstants.ENJOY_PAY_BILL_ERROR;
import static cn.caijiajia.loanproduct.common.constant.ErrorResponseConstants.ENJOY_PAY_BILL_ERROR_MSG;

/**
 * 还享花，我的账单
 *
 * @author wangtingting
 **/

@Slf4j
@Service
public class EnjoyPayBillService {

    @Autowired
    private LoanBillFeignClientProxy loanBillFeignClient;

    @Autowired
    private TradeOrderFeignClient tradeOrderFeignClient;

    @Autowired
    private AccountService accountService;

    @Autowired
    private LoanOrderFeignClientProxy loanStagePlanFeignClient;

    @Autowired
    private LoanFeignClientProxy loanFeignClient;

    @Autowired
    private Configs configs;

    public static final Integer PAGE_SIZE = 10;

    /**
     * 我的账单信息查询
     * 应还，待还，历史账单
     *
     * @param pageNo       页码
     * @param billTypeEnum 页签类型
     */
    public MyBillDetailResp getMyBillDetail(Integer pageNo, BillTypeEnum billTypeEnum) {
        String uid = ParameterThreadLocal.getUid();

        //应还，待还，历史都需查
        Integer repayPageNo = 0;
        Integer toRepayPageNo = 0;
        Integer hisPageNo = 0;
        BillAmountInfo billAmountInfo = getAmountInfo(uid);

        //查询应还及待还账单
        CurrentBillReq currentBillReq = new CurrentBillReq();
        currentBillReq.setUid(uid);
        //获取开户时间
        String createAccountDate = getCreateAccountDate(uid);
        CurrentBillResp currentBillResp = null;
        try {
            currentBillResp = loanBillFeignClient.currentBills(currentBillReq);
        } catch (Exception e) {
            throw new CjjClientException(ENJOY_PAY_BILL_ERROR, ENJOY_PAY_BILL_ERROR_MSG);
        }
        BillDetailBo previous = null;
        BillDetailBo current = null;
        Integer previousRepayAmount = 0;
        if (currentBillResp != null) {
            previous = currentBillResp.getPrevious();
            current = currentBillResp.getCurrent();
            if (previous != null && previous.getLeftAmount() != null) {
                previousRepayAmount = previous.getLeftAmount();
            }
        }

        MyBillDetailResp.RepayBillDetail repayBillDetail = null;
        MyBillDetailResp.RepayBillDetail toRepayBillDetail = null;

        if (BillTypeEnum.REPAY.equals(billTypeEnum)) {
            repayPageNo = pageNo;
            repayBillDetail = buildBillDeail(uid, previous, repayPageNo, BillTypeEnum.REPAY, billAmountInfo, 0);
        } else if (BillTypeEnum.TO_REPAY.equals(billTypeEnum)) {
            toRepayPageNo = pageNo;
            toRepayBillDetail = buildBillDeail(uid, current, toRepayPageNo, BillTypeEnum.TO_REPAY, billAmountInfo, previousRepayAmount);
        } else if (billTypeEnum == null) {
            repayBillDetail = buildBillDeail(uid, previous, repayPageNo, BillTypeEnum.REPAY, billAmountInfo, 0);
            toRepayBillDetail = buildBillDeail(uid, current, toRepayPageNo, BillTypeEnum.TO_REPAY, billAmountInfo, previousRepayAmount);
        } else {
            hisPageNo = pageNo;
        }

        //获取历史账单
        MyBillDetailResp.HisBill hisBill = getHisBills(previous, uid, hisPageNo, createAccountDate, billAmountInfo);

        return MyBillDetailResp.builder()
                .repayBillDetail(repayBillDetail)
                .toRepayBillDetail(toRepayBillDetail)
                .hisBillDetail(hisBill)
                .build();



    }

    /**
     * 获取历史账单
     *
     * @param previous          应还
     * @param uid               用户ID
     * @param hisPageNo         历史账单页码
     * @param createAccountDate 开户日期
     */
    private MyBillDetailResp.HisBill getHisBills(BillDetailBo previous, String uid, Integer hisPageNo, String createAccountDate, BillAmountInfo billAmountInfo) {
        //查询历史账单
        BillQueryReq billQueryReq = new BillQueryReq();
        billQueryReq.setUid(uid);
        BillQueryResp billQueryResp = null;
        List<String> dateList = Lists.newArrayList();
        if (previous != null) {
            hisPageNo = hisPageNo == null ? 0 : hisPageNo;
            //计算历史账单显示月区间
            String startBillCycle = DateUtil.getLastMonth(previous.getBillCycle(), -(hisPageNo + 1) * PAGE_SIZE);
            if (DateUtil.compareDate(startBillCycle, createAccountDate) >= 0) {
                startBillCycle = createAccountDate;
            }
            String endBillCycle = DateUtil.getLastMonth(previous.getBillCycle(), -1 - hisPageNo * PAGE_SIZE);
            if (DateUtil.compareDate(endBillCycle, createAccountDate) <= 0) {
                dateList = getBetweenDate(startBillCycle, endBillCycle);
                BillQueryReq.QueryBillCycleRage queryBillCycleRage = new BillQueryReq.QueryBillCycleRage(startBillCycle, endBillCycle);
                billQueryReq.setQueryBillCycleRage(queryBillCycleRage);
                try {
                    billQueryResp = loanBillFeignClient.billQuery(billQueryReq);
                } catch (Exception e) {
                    throw new CjjClientException(ENJOY_PAY_BILL_ERROR, ENJOY_PAY_BILL_ERROR_MSG);
                }
            }
        }

        Map<String, BillDetailBo> billDetailBoMap = Maps.newHashMap();
        if (billQueryResp != null && CollectionUtils.isNotEmpty(billQueryResp.getBills())) {
            billDetailBoMap = billListToMap(billQueryResp.getBills());
        }

        boolean isShowEnjoyPayNew = AppVersionConfig.supported(AppVersionEnum.ENJOY_PAY_NEW, configs);

        if (isShowEnjoyPayNew){
            return buildHisBillDetailV2(dateList, billDetailBoMap, hisPageNo, billAmountInfo);
        }
        return buildHisBillDetail(dateList, billDetailBoMap, hisPageNo, billAmountInfo);
    }

    /**
     * 获取对应月份账单信息
     *
     * @param billCycle 账期
     * @param pageNo    页码
     */
    public MyBillDetailResp.RepayBillDetail getMonthBillDetail(String billCycle, Integer pageNo) {
        String uid = ParameterThreadLocal.getUid();
        pageNo = pageNo == null ? 0 : pageNo;
        BillQueryReq billQueryReq = new BillQueryReq();
        BillQueryReq.QueryBillCycleRage queryBillCycleRage = new BillQueryReq.QueryBillCycleRage(billCycle, billCycle);
        billQueryReq.setUid(uid);
        billQueryReq.setQueryBillCycleRage(queryBillCycleRage);
        BillQueryResp currentBillResp = loanBillFeignClient.billQuery(billQueryReq);
        BillAmountInfo billAmountInfo = getAmountInfo(uid);
        if (currentBillResp != null && currentBillResp.getBills() != null && CollectionUtils.isNotEmpty(currentBillResp.getBills())) {
            return buildBillDeail(uid, currentBillResp.getBills().get(0), pageNo, null, billAmountInfo, 0);
        } else {
            BillDetailBo billDetailBo = new BillDetailBo();
            billDetailBo.setBillCycle(billCycle);
            return buildBillDeail(uid, billDetailBo, pageNo, null, billAmountInfo, 0);
        }
    }

    public GoodsOrderDetailResp getGoodsInfo(String goodsOrderNo, String orderType) {
        String uid = ParameterThreadLocal.getUid();
        GoodsOrderDetailResp goodsOrderDetailResp = null;

        SubOrderQueryReq subOrderQueryReq = new SubOrderQueryReq();
        subOrderQueryReq.setUid(uid);
        subOrderQueryReq.setTradeId(goodsOrderNo);
        subOrderQueryReq.setOrderType(orderType);
        SubOrderBillsResp subOrderBillsResp = null;

        try {
            subOrderBillsResp = tradeOrderFeignClient.getSubbills(subOrderQueryReq);
        } catch (Exception e) {
            log.warn("获取账单信息失败");
        }

        if (subOrderBillsResp != null) {
            String transAmountDesc = "";
            String transStatusInfo = "";
            if ("NORMAL".equals(subOrderBillsResp.getOrderBillBo().getOrderType())) {
                transAmountDesc = "-" + TradeUtils.fenInteger2YuanBigDecimal(subOrderBillsResp.getOrderBillBo().getAmount());
                transStatusInfo = "交易成功";
            } else {
                transAmountDesc = "+" + TradeUtils.fenInteger2YuanBigDecimal(subOrderBillsResp.getOrderBillBo().getAmount());
                transStatusInfo = "退款成功";
            }
            List<GoodsOrderDetailResp.GoodsOrderDescribeItem> goodsOrderDescribeItemList = Lists.newArrayList();
            List<GoodsOrderDetailResp.RelationGoodsOrder> relationGoodsOrderList = Lists.newArrayList();
            GoodsOrderDetailResp.GoodsOrderDescribeItem goodsOrderDescribeItemOrderNo = GoodsOrderDetailResp.GoodsOrderDescribeItem.builder()
                    .itemCaption("订单号")
                    .itemContent(subOrderBillsResp.getOrderBillBo().getTradeId())
                    .build();
            GoodsOrderDetailResp.GoodsOrderDescribeItem goodsOrderDescribeItemTransTime = GoodsOrderDetailResp.GoodsOrderDescribeItem.builder()
                    .itemCaption("交易时间")
                    .itemContent(DateUtil.convert2Str(subOrderBillsResp.getOrderBillBo().getDate(), DateUtil.NYRSF))
                    .build();
            GoodsOrderDetailResp.GoodsOrderDescribeItem goodsOrderDescribeItemDesc = GoodsOrderDetailResp.GoodsOrderDescribeItem.builder()
                    .itemCaption("交易摘要")
                    .itemContent(subOrderBillsResp.getOrderBillBo().getMerchantName())
                    .build();
            GoodsOrderDetailResp.GoodsOrderDescribeItem goodsOrderDescribeItemAmount = GoodsOrderDetailResp.GoodsOrderDescribeItem.builder()
                    .itemCaption("交易金额")
                    .itemContent(TradeUtils.fenInteger2YuanBigDecimal(subOrderBillsResp.getOrderBillBo().getAmount()).toString())
                    .build();
            goodsOrderDescribeItemList.add(goodsOrderDescribeItemOrderNo);
            goodsOrderDescribeItemList.add(goodsOrderDescribeItemTransTime);
            goodsOrderDescribeItemList.add(goodsOrderDescribeItemDesc);
            goodsOrderDescribeItemList.add(goodsOrderDescribeItemAmount);
            if (CollectionUtils.isNotEmpty(subOrderBillsResp.getSubOrderBillBos())) {
                for (SubOrderBillBo subOrderBillBo : subOrderBillsResp.getSubOrderBillBos()) {
                    String subTransAmountDesc = "";
                    if ("NORMAL".equals(subOrderBillBo.getOrderType())) {
                        subTransAmountDesc = "-" + TradeUtils.fenInteger2YuanBigDecimal(subOrderBillBo.getAmount());
                    } else {
                        subTransAmountDesc = "+" + TradeUtils.fenInteger2YuanBigDecimal(subOrderBillBo.getAmount());
                    }
                    GoodsOrderDetailResp.RelationGoodsOrder relationGoodsOrder = GoodsOrderDetailResp.RelationGoodsOrder.builder()
                            .orderDesc(subOrderBillBo.getMerchantName())
                            .relationOrderNo(subOrderBillBo.getTradeId())
                            .transDateStr(DateUtil.convert2Str(subOrderBillBo.getDate(), DateUtil.NYR))
                            .relationOrderUrl("huanbei://enjoyPayBillDetail?goodsOrderNo=" + subOrderBillBo.getTradeId() + "&orderType=" + subOrderBillBo.getOrderType())
                            .transAmountDesc(subTransAmountDesc)
                            .build();
                    relationGoodsOrderList.add(relationGoodsOrder);
                }
            }
            goodsOrderDetailResp = GoodsOrderDetailResp.builder()
                    .transAmountDesc(transAmountDesc)
                    .transStatusInfo(transStatusInfo)
                    .goodsOrderDescribeItemList(goodsOrderDescribeItemList)
                    .relationBillList(relationGoodsOrderList)
                    .build();
        }

        return goodsOrderDetailResp;
    }

    /**
     * 月账单处理
     *
     * @param uid          用户uid
     * @param billDetailBo 月账单信息
     * @param pageNo       页码
     * @param billTypeEnum 页签类型
     */
    private MyBillDetailResp.RepayBillDetail buildBillDeail(String uid, BillDetailBo billDetailBo, Integer pageNo, BillTypeEnum billTypeEnum, BillAmountInfo billAmountInfo, Integer previousRepayAmount) {

        String topTitle = "";
        if (billDetailBo != null) {
            if (BillTypeEnum.REPAY.equals(billTypeEnum)) {
                topTitle = DateUtil.getYearAndMonth(TradeUtils.toDate(billDetailBo.getBillCycle() + "01", DateUtil.YYYYMMDD))[1] + "月应还";
            } else if (BillTypeEnum.TO_REPAY.equals(billTypeEnum)) {
                topTitle = DateUtil.getYearAndMonth(TradeUtils.toDate(billDetailBo.getBillCycle() + "01", DateUtil.YYYYMMDD))[1] + "月待还";
            } else {
                topTitle = DateUtil.getYearAndMonth(TradeUtils.toDate(billDetailBo.getBillCycle() + "01", DateUtil.YYYYMMDD))[0] + "年" +
                        DateUtil.getYearAndMonth(TradeUtils.toDate(billDetailBo.getBillCycle() + "01", DateUtil.YYYYMMDD))[1] + "月账单";
            }

            Integer payAmount = 0;
            //如果逾期，还款金额为逾期
            if (billAmountInfo.getLeftAmount() > 0) {
                payAmount = billAmountInfo.getLeftAmount();
            } else if(previousRepayAmount > 0) {
                payAmount = previousRepayAmount;
            } else {
                payAmount = billDetailBo.getLeftAmount();
            }
            if (billDetailBo.getBillCycleStartDate() != null) {
                MyBillDetailResp.BillGeneralCard billGeneralCard = buildBillGeneralCard(uid, billDetailBo, billAmountInfo.getPayingAmount(), billTypeEnum);
                MyBillDetailResp.RepayBillDetail repayBillDetail = MyBillDetailResp.RepayBillDetail.builder()
                        .topTitle(topTitle)
                        .billGeneralCard(billGeneralCard)
                        .bottomBar(buildBottomBar(payAmount, billAmountInfo, billTypeEnum))
                        .goodsInfoList(getGoodsInfoList(billDetailBo, pageNo, uid))
                        .pageNo(pageNo)
                        .build();
                return repayBillDetail;
            }

        }
        return MyBillDetailResp.RepayBillDetail.builder()
                .billGeneralCard(buildBillGeneralCard(uid, null, billAmountInfo.getPayingAmount(), null))
                .goodsInfoList(Lists.<MyBillDetailResp.GoodsInfo>newArrayList())
                .pageNo(pageNo)
                .topTitle(topTitle)
                .build();
    }

    /**
     * 商品列表
     *
     * @param billDetailBo 月账单信息
     * @param pageNo       页码
     * @param uid
     */
    private List<MyBillDetailResp.GoodsInfo> getGoodsInfoList(BillDetailBo billDetailBo, Integer pageNo, String uid) {
        TradeOrderBillsQueryReq tradeOrderBillsQueryReq = TradeOrderBillsQueryReq.builder()
                .uid(uid)
                .beginDate(billDetailBo.getBillCycleStartDate())
                .endDate(billDetailBo.getOutAccountDate())
                .curPage(pageNo + 1)
                .pageSize(PAGE_SIZE)
                .build();
        List<MyBillDetailResp.GoodsInfo> goodsInfoList = Lists.newArrayList();
        OrderBillsResp orderBillsResp = null;
        try {
            orderBillsResp = tradeOrderFeignClient.getBills(tradeOrderBillsQueryReq);
        } catch (Exception e) {
            log.warn("调用tradeorder失败，获取商品列表异常");
        }

        String goodsAmountDesc = "";
        String goodsAmount = "";
        if (orderBillsResp != null && CollectionUtils.isNotEmpty(orderBillsResp.getOrderBillBos())) {
            for (OrderBillBo orderBillBo : orderBillsResp.getOrderBillBos()) {
                if ("REPAYMENT".equals(orderBillBo.getOrderType())) {
                    goodsAmountDesc = "<font size='15' color='#FF322C'><number>-" + TradeUtils.fenInteger2YuanBigDecimal(orderBillBo.getAmount()) + "</number></font>";
                    goodsAmount = "-" + TradeUtils.fenInteger2YuanBigDecimal(orderBillBo.getAmount());
                } else {
                    goodsAmountDesc = "<font size='15' color='#333E45'><number>" + TradeUtils.fenInteger2YuanBigDecimal(orderBillBo.getAmount()) + "</number></font>";
                    goodsAmount = TradeUtils.fenInteger2YuanBigDecimal(orderBillBo.getAmount()).toString();
                }
                MyBillDetailResp.GoodsInfo goodsInfo = MyBillDetailResp.GoodsInfo.builder()
                        .occurDateStr(DateUtil.convert2Str(orderBillBo.getDate(), DateUtil.MD))
                        .goodsOrderNo(orderBillBo.getTradeId())
                        .goodsDesc(orderBillBo.getMerchantName())
                        .goodsAmountDesc(goodsAmountDesc)
                        .goodsAmount(goodsAmount)
                        .occurDate(DateUtil.convert2Str(orderBillBo.getDate(), DateUtil.MD))
                        .goodsDetailJumpUrl("huanbei://enjoyPayBillDetail?goodsOrderNo=" + orderBillBo.getTradeId() + "&orderType=" + orderBillBo.getOrderType())
                        .build();
                goodsInfoList.add(goodsInfo);
            }
        }
        return goodsInfoList;
    }

    /**
     * 历史账单处理 v2
     *
     * @param dateList        日期列表
     * @param billDetailBoMap 账单信息
     * @param hisPageNo       历史账单页码
     */
    private MyBillDetailResp.HisBill buildHisBillDetailV2(List<String> dateList, Map<String, BillDetailBo> billDetailBoMap, Integer hisPageNo, BillAmountInfo billAmountInfo) {
        if (CollectionUtils.isNotEmpty(dateList)) {
            MyBillDetailResp.BillGeneralCard billGeneralCard = MyBillDetailResp.BillGeneralCard.builder().build();
            BottomBar bottomBar = null;

            //待还金额下方说明条目
            StringBuilder billAmountExtItemRichText = new StringBuilder();

            //TODO 说明条目下面的展开详情
//            BillAmountDetailInfo billAmountDetailInfo = buildBillAmountDetailInfo(billDetailBo, billAmountExtItemExceed, payingAmount, billTypeEnum, billCleared);

            BillAmountExtItem billAmountExtItemExceed = null;
            ButtonInfo buttonInfo = null;
            if (billAmountInfo.getLeftAmount() > 0) {
                bottomBar = BottomBar.builder().build();
                billGeneralCard.setBillCleared(false);
                billGeneralCard.setCardTitle("逾期待还总金额(元)");
                billGeneralCard.setRepayAmountDesc(TradeUtils.fenInteger2YuanBigDecimal(billAmountInfo.getLeftAmount()).toString());
                billAmountExtItemRichText.append("<font size='12' color='#FF322C'><number>已有").append(billAmountInfo.getExccedCount()).append("期逾期，逾期总金额： &nbsp;").append(TradeUtils.fenInteger2YuanBigDecimal(billAmountInfo.getLeftAmount())).append("</number></font>");
                bottomBar.setRepayAmountDesc("<font size='12' color='#FF322C'>逾期待还</font><font size='24' color='#333E45'><number>" + TradeUtils.fenInteger2YuanBigDecimal(billAmountInfo.getLeftAmount()) + "</number></font>");
                buttonInfo = ButtonInfo.builder()
                        .url("huanbei://enjoyPayRepay?productType=" + BusinessTypeEnum.ENJOY_PAY)
                        .disabled(false)
                        .buttonDesc("立即还款")
                        .build();
                if (billAmountInfo.getPayingAmount() > 0) {
                    billAmountExtItemRichText.append("  &nbsp;<font size='12' color='#9A9DA0'>还款处理中</font><font size='12' color='#333E45'>  &nbsp;-").append(TradeUtils.fenInteger2YuanBigDecimal(billAmountInfo.getPayingAmount())).append("</font>");
                    buttonInfo.setDisabled(true);
                    buttonInfo.setButtonDesc("还款中");
                    bottomBar.setRepayingTip(String.valueOf(configs.getEnjoyPayNewConfig().get("repayingTip")));
                }
                bottomBar.setButtonInfo(buttonInfo);
            } else {
                billGeneralCard.setBillCleared(true);
            }
            billGeneralCard.setBillAmountExtItemRichText(billAmountExtItemRichText.toString());
            if (billGeneralCard.isBillCleared()) {
                billGeneralCard.setBillClearTitle("历史账单已结清");
                billGeneralCard.setBillClearDesc("<font size='12' color='#9A9DA0'>好棒！给自己点赞</font>");
            }

            return MyBillDetailResp.HisBill.builder()
                    .topTitle("历史账单")
                    .billGeneralCard(billGeneralCard)
                    .monthBillInfoList(getMonthBillInfoList(dateList, billDetailBoMap))
                    .pageNo(hisPageNo)
                    .bottomBar(bottomBar)
                    .build();
        } else {
            MyBillDetailResp.BillGeneralCard billGeneralCard = MyBillDetailResp.BillGeneralCard.builder()
                    .billClearTitle("暂无历史账单")
                    .billClearDesc("<font size='12' color='#9A9DA0'>账单空空如也~</font>")
                    .billCleared(true).build();
            return MyBillDetailResp.HisBill.builder()
                    .pageNo(hisPageNo)
                    .topTitle("历史账单")
                    .billGeneralCard(billGeneralCard)
                    .monthBillInfoList(Lists.<MyBillDetailResp.HisBill.MonthBillInfo>newArrayList())
                    .build();
        }

    }

    /**
     * 历史账单处理
     *
     * @param dateList        日期列表
     * @param billDetailBoMap 账单信息
     * @param hisPageNo       历史账单页码
     */
    private MyBillDetailResp.HisBill buildHisBillDetail(List<String> dateList, Map<String, BillDetailBo> billDetailBoMap, Integer hisPageNo, BillAmountInfo billAmountInfo) {
        if (CollectionUtils.isNotEmpty(dateList)) {
            MyBillDetailResp.BillGeneralCard billGeneralCard = MyBillDetailResp.BillGeneralCard.builder().build();
            BottomBar bottomBar = null;

            //待还金额下方说明条目
            List<BillAmountExtItem> billAmountExtItemList = Lists.newArrayList();
            BillAmountExtItem billAmountExtItemExceed = null;
            ButtonInfo buttonInfo = null;
            if (billAmountInfo.getLeftAmount() > 0) {
                bottomBar = BottomBar.builder().build();
                billGeneralCard.setBillCleared(false);
                billGeneralCard.setCardTitle("逾期待还总金额(元)");
                billGeneralCard.setRepayAmountDesc(TradeUtils.fenInteger2YuanBigDecimal(billAmountInfo.getLeftAmount()).toString());
                billAmountExtItemExceed = BillAmountExtItem.builder()
                        .content("<font size='12' color='#FF322C'><number>已有" + billAmountInfo.getExccedCount() + "期逾期，逾期总金额：" + TradeUtils.fenInteger2YuanBigDecimal(billAmountInfo.getLeftAmount()) + "</number></font>")
                        .build();
                billAmountExtItemList.add(billAmountExtItemExceed);
                bottomBar.setRepayAmountDesc("<font size='12' color='#FF322C'>逾期待还</font><font size='24' color='#333E45'><number>" + TradeUtils.fenInteger2YuanBigDecimal(billAmountInfo.getLeftAmount()) + "</number></font>");
                buttonInfo = ButtonInfo.builder()
                        .url("huanbei://enjoyPayRepay?productType=" + BusinessTypeEnum.ENJOY_PAY)
                        .disabled(false)
                        .buttonDesc("立即还款")
                        .build();
                if (billAmountInfo.getPayingAmount() > 0) {
                    BillAmountExtItem billAmountExtItemPaying = BillAmountExtItem.builder()
                            .content("<font size='12' color='#9A9DA0'>还款处理中</font><font size='12' color='#333E45'>-" + TradeUtils.fenInteger2YuanBigDecimal(billAmountInfo.getPayingAmount()) + "</font>")
                            .build();
                    billAmountExtItemList.add(billAmountExtItemPaying);
                    buttonInfo.setDisabled(true);
                    buttonInfo.setButtonDesc("还款中");
                }
                bottomBar.setButtonInfo(buttonInfo);
            } else {
                billGeneralCard.setBillCleared(true);
            }

            billGeneralCard.setBillAmountExtItemList(billAmountExtItemList);
            if (billGeneralCard.isBillCleared()) {
                billGeneralCard.setBillClearTitle("历史账单已结清");
                billGeneralCard.setBillClearDesc("<font size='12' color='#9A9DA0'>好棒！给自己点赞</font>");
            }

            return MyBillDetailResp.HisBill.builder()
                    .topTitle("历史账单")
                    .billGeneralCard(billGeneralCard)
                    .monthBillInfoList(getMonthBillInfoList(dateList, billDetailBoMap))
                    .pageNo(hisPageNo)
                    .bottomBar(bottomBar)
                    .build();
        } else {
            MyBillDetailResp.BillGeneralCard billGeneralCard = MyBillDetailResp.BillGeneralCard.builder()
                    .billClearTitle("暂无历史账单")
                    .billClearDesc("<font size='12' color='#9A9DA0'>账单空空如也~</font>")
                    .billCleared(true).build();
            return MyBillDetailResp.HisBill.builder()
                    .pageNo(hisPageNo)
                    .topTitle("历史账单")
                    .billGeneralCard(billGeneralCard)
                    .monthBillInfoList(Lists.<MyBillDetailResp.HisBill.MonthBillInfo>newArrayList())
                    .build();
        }

    }

    /**
     * 月账单列表
     *
     * @param dateList        日期列表
     * @param billDetailBoMap 账单信息
     */
    private List<MyBillDetailResp.HisBill.MonthBillInfo> getMonthBillInfoList(List<String> dateList, Map<String, BillDetailBo> billDetailBoMap) {
        List<MyBillDetailResp.HisBill.MonthBillInfo> monthBillInfoList = Lists.newArrayList();
        for (String month : dateList) {
            MyBillDetailResp.HisBill.MonthBillInfo monthBillInfo = null;
            String billRepayAmountDesc = "0.00";
            String statusDesc = "";
            if (billDetailBoMap.get(month) != null) {
                if (BillStatusEnum.EXCEED.equals(billDetailBoMap.get(month).getStatus())) {
                    billRepayAmountDesc = "逾期待还" + TradeUtils.fenInteger2YuanBigDecimal(billDetailBoMap.get(month).getLeftAmount());
                    statusDesc = "<font size='12' color='#FF322C'>已逾期</font>";
                } else if (BillStatusEnum.PAY_OFF.equals(billDetailBoMap.get(month).getStatus())) {
                    billRepayAmountDesc = TradeUtils.fenInteger2YuanBigDecimal(billDetailBoMap.get(month).getAmount()).toString();
                    statusDesc = "<font size='12' color='#9A9DA0'>已结清</font>";
                } else {
                    billRepayAmountDesc = TradeUtils.fenInteger2YuanBigDecimal(billDetailBoMap.get(month).getAmount()).toString();
                    statusDesc = "<font size='12' color='#9A9DA0'>" + billDetailBoMap.get(month).getStatus().getDesc() + "</font>";
                }
                monthBillInfo = MyBillDetailResp.HisBill.MonthBillInfo.builder()
                        .billYearStr(DateUtil.getYearAndMonth(DateUtil.String2Date(billDetailBoMap.get(month).getBillCycle(), DateUtil.YYYYMM))[0] + "年")
                        .billMonthStr("<font size='14' color='#333E45'>" + DateUtil.getYearAndMonth(DateUtil.String2Date(billDetailBoMap.get(month).getBillCycle(), DateUtil.YYYYMM))[1] + "月账单" + "</font>")
                        .statusDesc(statusDesc)
                        .billRepayAmountDesc("<font size='12' color='#333E45'>" + billRepayAmountDesc + "</font>")
                        .billDetailJumpUrl("huanbei://enjoyPayMonthlyBill?billCycle=" + billDetailBoMap.get(month).getBillCycle())
                        .build();
            } else {
                monthBillInfo = MyBillDetailResp.HisBill.MonthBillInfo.builder()
                        .billYearStr(DateUtil.getYearAndMonth(DateUtil.String2Date(month, DateUtil.YYYYMM))[0] + "年")
                        .billMonthStr("<font size='14' color='#333E45'>" + DateUtil.getYearAndMonth(DateUtil.String2Date(month, DateUtil.YYYYMM))[1] + "月账单" + "</font>")
                        .statusDesc("<font size='12' color='#9A9DA0'>本月无消费</font>")
                        .billRepayAmountDesc("<font size='12' color='#333E45'>" + billRepayAmountDesc + "</font>")
                        .billDetailJumpUrl("huanbei://enjoyPayMonthlyBill?billCycle=" + month)
                        .build();
            }
            monthBillInfoList.add(monthBillInfo);
        }
        return monthBillInfoList;
    }

    /**
     * 我的订单卡片组装
     *
     * @param billDetailBo 月账单详情
     * @param payingAmount 还款处理中金额
     */
    private MyBillDetailResp.BillGeneralCard buildBillGeneralCard(String uid, BillDetailBo billDetailBo, Integer payingAmount, BillTypeEnum billTypeEnum) {
        //账单状态，NOT_OUT_ACCOUNT("未出账"),OUT_ACCOUNT("已经出账"),PAY_OFF("已经还清"),EXCEED("逾期")
        //判断是否出账
        if (billDetailBo != null) {
            String cardTag = "";
            String cardTagColor = "";
            if (BillStatusEnum.NOT_OUT_ACCOUNT.equals(billDetailBo.getStatus())) {
                cardTag = "未出账";
                cardTagColor = "#3BBDDF";
            }

            //已逾期返回逾期待还总金额
            String cardTitle = "";
            String repayDateDesc = "";
            String billClearTitle = "";
            BillAmountExtItem billAmountExtItemExceed = null;

            //已结清返回结清
            boolean billCleared = false;
            if (BillStatusEnum.PAY_OFF.equals(billDetailBo.getStatus())) {
                billClearTitle = "本期账单已结清";
                billCleared = true;
            } else {
                cardTitle = "剩余待还(元)";
                if (BillStatusEnum.EXCEED.equals(billDetailBo.getStatus())) {
                    if (billTypeEnum != null) {
                        //提示逾期信息
                        billAmountExtItemExceed = BillAmountExtItem.builder()
                                .content("<font size='14' color='#FF322C'><number>当期已逾期，逾期总金额：" + TradeUtils.fenInteger2YuanBigDecimal(billDetailBo.getLeftAmount()) + "</number></font>")
                                .build();
                        cardTitle = "逾期剩余应还金额(元)";
                    } else {
                        cardTag = "已逾期";
                        cardTagColor = "#FF322C";
                        //最后还款日提醒
                        repayDateDesc = "<font size='12' color='#9A9DA0'>最后还款日</font><font size='12' color='#FF322C'><number>" + DateUtil.convert2Str(billDetailBo.getRepayDate(), DateUtil.MD) + "</number></font>";
                    }
                } else {
                    //如果没逾期显示最后还款日提醒
                    Integer days = Days.daysBetween(DateUtil.getStartDateTimeOfDay(new Date()), new DateTime(billDetailBo.getRepayDate())).getDays();
                    repayDateDesc = "<font size='12' color='#9A9DA0'>最后还款日</font><font size='12' color='#FF322C'><number>" + DateUtil.convert2Str(billDetailBo.getRepayDate(), DateUtil.MD) + "(" + days + "天后)</number></font>";
                }
            }

            //待还金额下方说明条目
            List<BillAmountExtItem> billAmountExtItemList = buildBillAmountExtItemList(billDetailBo, billAmountExtItemExceed, payingAmount, billTypeEnum, billCleared);

            boolean isShowEnjoyPayNew = AppVersionConfig.supported(AppVersionEnum.ENJOY_PAY_NEW, configs);
            String billAmountExtItemRichText = "";
            BillAmountDetailInfo billAmountDetailInfo = null;
            if (isShowEnjoyPayNew){
                //待还金额下方说明条目V2
                billAmountExtItemRichText = buildBillAmountExtItemRichText(billAmountExtItemExceed,payingAmount,billTypeEnum,billCleared);
                //说明条目下面的展开详情V2
                billAmountDetailInfo = buildBillAmountDetailInfo(uid, billDetailBo,payingAmount);
            }
            MyBillDetailResp.BillGeneralCard billGeneralCard = MyBillDetailResp.BillGeneralCard.builder().build();

            if (isShowEnjoyPayNew){
                billGeneralCard = MyBillDetailResp.BillGeneralCard.builder()
                        .cardTitle(cardTitle)
                        .repayDateDesc(repayDateDesc)
                        .cardTag(cardTag)
                        .cardTagColor(cardTagColor)
                        .billCleared(billCleared)
                        .billClearTitle(billClearTitle)
                        .repayAmountDesc("<font size='36' color='#333E45'><number>" + TradeUtils.fenInteger2YuanBigDecimal(billDetailBo.getLeftAmount()).toString() + "</number></font>")
                        .billAmountExtItemRichText(billAmountExtItemRichText)//v2
                        .billAmountDetailInfo(billAmountDetailInfo)//v2
                        .build();
            }else {
                billGeneralCard = MyBillDetailResp.BillGeneralCard.builder()
                        .cardTitle(cardTitle)
                        .repayDateDesc(repayDateDesc)
                        .cardTag(cardTag)
                        .cardTagColor(cardTagColor)
                        .billCleared(billCleared)
                        .billClearTitle(billClearTitle)
                        .repayAmountDesc("<font size='36' color='#333E45'><number>" + TradeUtils.fenInteger2YuanBigDecimal(billDetailBo.getLeftAmount()).toString() + "</number></font>")
                        .billAmountExtItemList(billAmountExtItemList)
                        .build();
            }

            return billGeneralCard;
        }
        return MyBillDetailResp.BillGeneralCard.builder()
                .billClearTitle("暂无消费账单")
                .billClearDesc("<font size='12' color='#9A9DA0'>本期未使用还享花消费</font>")
                .billCleared(true)
                .build();

    }

    /**
     * 底部按钮组装
     *
     * @param amount       月账金额
     */
    private BottomBar buildBottomBar(Integer amount, BillAmountInfo billAmountInfo, BillTypeEnum billTypeEnum) {
        if (amount > 0) {
            String repayAmountDesc = "";
            //已逾期返回逾期待还总金额
            ButtonInfo buttonInfo = ButtonInfo.builder()
                    .buttonDesc("立即还款")
                    .disabled(false)
                    .url("huanbei://enjoyPayRepay?productType=" + BusinessTypeEnum.ENJOY_PAY)
                    .build();
            if (billAmountInfo.getLeftAmount() > 0) {
                repayAmountDesc = "<font size='12' color='#FF322C'>逾期待还</font><font size='24' color='#333E45'><number>" + TradeUtils.fenInteger2YuanBigDecimal(billAmountInfo.getLeftAmount()) + "</number></font>";
            } else {
                repayAmountDesc = "<font size='12' color='#9A9DA0'>待还金额</font><font size='24' color='#333E45'><number>" + TradeUtils.fenInteger2YuanBigDecimal(amount) + "</number></font>";
            }

            String repayingTip = "";
            if (billAmountInfo.getPayingAmount() > 0) {
                buttonInfo.setButtonDesc("还款中");
                buttonInfo.setDisabled(true);
                if (AppVersionConfig.supported(AppVersionEnum.ENJOY_PAY_NEW, configs)){
                    repayingTip = String.valueOf(configs.getEnjoyPayNewConfig().get("repayingTip"));
                }
            }
            if (BillTypeEnum.TO_REPAY.equals(billTypeEnum) && billAmountInfo.getLeftAmount() == 0) {
                buttonInfo.setButtonDesc("提前还款");
            }
            return BottomBar.builder()
                    .repayAmountDesc(repayAmountDesc)
                    .buttonInfo(buttonInfo)
                    .repayingTip(repayingTip)
                    .build();
        }
        return null;
    }

    /**
     * 账单底部交易信息 V2 富文本格式
     *
     * @param billAmountExtItemExceed 逾期条目
     * @param payingAmount            处理中金额
     */
    private String buildBillAmountExtItemRichText(BillAmountExtItem billAmountExtItemExceed, Integer payingAmount, BillTypeEnum billTypeEnum, boolean billCleared) {
        //待还金额下方说明条目
        StringBuilder billAmountExtItemRichText = new StringBuilder();
        //逾期
        if (billAmountExtItemExceed != null && billTypeEnum != null) {
            billAmountExtItemRichText.append(billAmountExtItemExceed.getContent());
        }
        if (!billCleared) {
            StringBuilder repayAmountInfo = new StringBuilder();
            if (payingAmount > 0) {
                String text = "  &nbsp;<font size='12' color='#9A9DA0'>还款处理中</font><font size='12' color='#333E45'>  &nbsp;-" + TradeUtils.fenInteger2YuanBigDecimal(payingAmount) + "</font>";
                repayAmountInfo.append(text);
            }
            if (!"".equals(repayAmountInfo.toString())) {
                billAmountExtItemRichText.append(repayAmountInfo);
            }
        }
        return billAmountExtItemRichText.toString();
    }



    private BillAmountDetailInfo buildBillAmountDetailInfo(String uid, BillDetailBo billDetailBo, Integer payingAmount){
        Map<String, Object> enjoyPayNewMap = configs.getEnjoyPayNewConfig();
        String darkRichText = String.valueOf(enjoyPayNewMap.get("darkRichText"));
        String brightRichText = String.valueOf(enjoyPayNewMap.get("brightRichText"));
        String accountRichText = String.valueOf(enjoyPayNewMap.get("accountRichText"));

        /**上半部分暗区*/
        List<BillAmountDetailInfo.BillAmountDescribeItem> darkInfo = Lists.newArrayList();
        //账单总交易本金
        darkInfo.add(BillAmountDetailInfo.BillAmountDescribeItem.builder()
                .itemCaption(darkRichText.replace("$","账单总交易本金"))
                .itemContent(darkRichText.replace("$",String.valueOf(TradeUtils.fenInteger2YuanBigDecimal(billDetailBo.getPrincipal())))).build());
        //账单总交易产生利息
        darkInfo.add(BillAmountDetailInfo.BillAmountDescribeItem.builder()
                .itemCaption(darkRichText.replace("$","账单总交易利息"))
                .itemContent(darkRichText.replace("$",String.valueOf(TradeUtils.fenInteger2YuanBigDecimal(billDetailBo.getFee())))).build());
        //逾期滞纳金
        if (billDetailBo.getLateFee() != null && billDetailBo.getLateFee() > 0) {
            darkInfo.add(BillAmountDetailInfo.BillAmountDescribeItem.builder()
                    .itemCaption(darkRichText.replace("$","逾期滞纳金"))
                    .itemContent(darkRichText.replace("$",String.valueOf(TradeUtils.fenInteger2YuanBigDecimal(billDetailBo.getLateFee())))).build());
        }
        //逾期罚息
        if (billDetailBo.getInterest() != null && billDetailBo.getInterest() > 0) {
            darkInfo.add(BillAmountDetailInfo.BillAmountDescribeItem.builder()
                    .itemCaption(darkRichText.replace("$","逾期罚息"))
                    .itemContent(darkRichText.replace("$",String.valueOf(TradeUtils.fenInteger2YuanBigDecimal(billDetailBo.getInterest())))).build());
        }

        /**下半部分亮区*/
        List<BillAmountDetailInfo.BillAmountDescribeItem> brightInfo = Lists.newArrayList();
        //账单总金额
        brightInfo.add(BillAmountDetailInfo.BillAmountDescribeItem.builder()
                .content(accountRichText)
                .itemCaption(brightRichText.replace("$","账单总金额"))
                .itemContent(brightRichText.replace("$",String.valueOf(TradeUtils.fenInteger2YuanBigDecimal(billDetailBo.getAmount())))).build());
        //退款
        if(billDetailBo.getRefundAmount() != null && billDetailBo.getRefundAmount() > 0){
            brightInfo.add(BillAmountDetailInfo.BillAmountDescribeItem.builder()
                    .itemCaption(brightRichText.replace("$","退款"))
                    .itemContent(brightRichText.replace("$",String.valueOf(TradeUtils.fenInteger2YuanBigDecimal(billDetailBo.getRefundAmount())))).build());
        }
        //已还
        if (billDetailBo.getRepaidAmount() != null && billDetailBo.getRepaidAmount() > 0) {
            brightInfo.add(BillAmountDetailInfo.BillAmountDescribeItem.builder()
                    .itemCaption(brightRichText.replace("$", "已还"))
                    .itemContent(brightRichText.replace("$", String.valueOf(TradeUtils.fenInteger2YuanBigDecimal(billDetailBo.getRepaidAmount())))).build());
            //还款返现
            BreakCashAmountInfo breakCashAmount = buildBreakCashAmountInfo(uid, billDetailBo.getPlanNos());
            if (breakCashAmount != null) {
                Map<String, String> earlySettleContentConfig = configs.getEnjoyPayEarlySettleContentConfig();
                Integer cashBackAmount = LPUtils.nvl(breakCashAmount.getCashBackAmount(), 0);
                Integer breakAmount = LPUtils.nvl(breakCashAmount.getBreakAmount(), 0);
                if (breakAmount > 0) {
                    brightInfo.add(BillAmountDetailInfo.BillAmountDescribeItem.builder()
                            .itemCaption(brightRichText.replace("$", "还款减免"))
                            .itemContent(brightRichText.replace("$", String.valueOf(TradeUtils.fenInteger2YuanBigDecimal(breakAmount))))
                            .content(earlySettleContentConfig.get(EarlySettleDeductEnum.AMOUNT_BREAK.name()))
                            .build());
                }

                if (cashBackAmount > 0) {
                    brightInfo.add(BillAmountDetailInfo.BillAmountDescribeItem.builder()
                            .itemCaption(brightRichText.replace("$", "还款返现"))
                            .itemContent(brightRichText.replace("$", String.valueOf(TradeUtils.fenInteger2YuanBigDecimal(cashBackAmount))))
                            .content(earlySettleContentConfig.get(EarlySettleDeductEnum.CASH_BACK.name()))
                            .build());
                }
            }
        }
        return BillAmountDetailInfo.builder().darkInfo(darkInfo).brightInfo(brightInfo).build();
    }


    /**
     * 账单底部交易信息
     *
     * @param billDetailBo            月账信息
     * @param billAmountExtItemExceed 逾期条目
     * @param payingAmount            处理中金额
     */
    private List<BillAmountExtItem> buildBillAmountExtItemList(BillDetailBo billDetailBo, BillAmountExtItem billAmountExtItemExceed, Integer payingAmount, BillTypeEnum billTypeEnum, boolean billCleared) {
        //待还金额下方说明条目
        List<BillAmountExtItem> billAmountExtItemList = Lists.newArrayList();
        //逾期
        if (billAmountExtItemExceed != null && billTypeEnum != null) {
            billAmountExtItemList.add(billAmountExtItemExceed);
        } else {
            billAmountExtItemList.add(buildBillAmountExtItem(billDetailBo));
        }

        if (!billCleared) {
            StringBuilder repayAmountInfo = new StringBuilder();
            if (billDetailBo.getRefundAmount() != null && billDetailBo.getRefundAmount() > 0) {
                String text = "<font size='12' color='#9A9DA0'>退款</font><font size='12' color='#333E45'>-" + TradeUtils.fenInteger2YuanBigDecimal(billDetailBo.getRefundAmount()) + "</font>";
                repayAmountInfo.append(text);
            }
            if (billDetailBo.getRepaidAmount() != null && billDetailBo.getRepaidAmount() > 0) {
                if (repayAmountInfo.length() > 0) {
                    String text = "<font size='12' color='#9A9DA0'>，已还</font><font size='12' color='#333E45'>-" + TradeUtils.fenInteger2YuanBigDecimal(billDetailBo.getRepaidAmount()) + "</font>";
                    repayAmountInfo.append(text);
                } else {
                    String text = "<font size='12' color='#9A9DA0'>已还</font><font size='12' color='#333E45'>-" + TradeUtils.fenInteger2YuanBigDecimal(billDetailBo.getRepaidAmount()) + "</font>";
                    repayAmountInfo.append(text);
                }
            }
            if (payingAmount > 0) {
                if (repayAmountInfo.length() > 0) {
                    String text = "<font size='12' color='#9A9DA0'>，还款处理中</font><font size='12' color='#333E45'>-" + TradeUtils.fenInteger2YuanBigDecimal(payingAmount) + "</font>";
                    repayAmountInfo.append(text);
                } else {
                    String text = "<font size='12' color='#9A9DA0'>还款处理中</font><font size='12' color='#333E45'>-" + TradeUtils.fenInteger2YuanBigDecimal(payingAmount) + "</font>";
                    repayAmountInfo.append(text);
                }
            }
            if (!"".equals(repayAmountInfo.toString())) {
                BillAmountExtItem billAmountExtItemOther = BillAmountExtItem.builder()
                        .content(repayAmountInfo.toString())
                        .build();
                billAmountExtItemList.add(billAmountExtItemOther);
            }
        }
        return billAmountExtItemList;
    }

    /**
     * 账单条目信息组装
     *
     * @param billDetailBo 月账信息
     */
    public BillAmountExtItem buildBillAmountExtItem(BillDetailBo billDetailBo) {
        //账单金额说明
        List<BillAmountExtItem.BillAmountDescribeItem> billAmountDescribeItemList = Lists.newArrayList();
        //本金
        BillAmountExtItem.BillAmountDescribeItem billAmountDescribeItemPrinciple = BillAmountExtItem.BillAmountDescribeItem.builder()
                .itemCaption("账单总交易本金")
                .itemContent("￥" + TradeUtils.fenInteger2YuanBigDecimal(billDetailBo.getPrincipal()))
                .build();

        //利息
        BillAmountExtItem.BillAmountDescribeItem billAmountDescribeItemFee = BillAmountExtItem.BillAmountDescribeItem.builder()
                .itemCaption("账单总交易利息")
                .itemContent("￥" + TradeUtils.fenInteger2YuanBigDecimal(billDetailBo.getFee()))
                .build();

        billAmountDescribeItemList.add(billAmountDescribeItemPrinciple);
        billAmountDescribeItemList.add(billAmountDescribeItemFee);

        //逾期时有滞纳金
        if (billDetailBo.getLateFee() != null && billDetailBo.getLateFee() > 0) {
            BillAmountExtItem.BillAmountDescribeItem billAmountDescribeItemLateFee = BillAmountExtItem.BillAmountDescribeItem.builder()
                    .itemCaption("逾期滞纳金")
                    .itemContent("￥" + TradeUtils.fenInteger2YuanBigDecimal(billDetailBo.getLateFee()))
                    .build();
            billAmountDescribeItemList.add(billAmountDescribeItemLateFee);
        }

        //逾期罚息
        if (billDetailBo.getInterest() != null && billDetailBo.getInterest() > 0) {
            BillAmountExtItem.BillAmountDescribeItem billAmountDescribeItemInterest = BillAmountExtItem.BillAmountDescribeItem.builder()
                    .itemCaption("逾期罚息")
                    .itemContent("￥" + TradeUtils.fenInteger2YuanBigDecimal(billDetailBo.getInterest()))
                    .build();
            billAmountDescribeItemList.add(billAmountDescribeItemInterest);
        }

        BillAmountExtItem.BillAmountDescribe billAmountDescribe = BillAmountExtItem.BillAmountDescribe.builder()
                .content("每期账单金额=每笔消费金额本金+利息的总和；按日计息，计息时间为交易日至还款日。")
                .billAmountDescribeItemList(billAmountDescribeItemList)
                .build();

        return BillAmountExtItem.builder()
                .content("<font size='12' color='#9A9DA0'>账单总金额</font><font size='12' color='#333E45'>&nbsp;" + TradeUtils.fenInteger2YuanBigDecimal(billDetailBo.getAmount()) + "</font>")
                .billAmountDescribe(billAmountDescribe)
                .build();
    }

    /**
     * 获取用户逾期金额及处理中金额
     *
     * @param uid 用户uid
     */
    public BillAmountInfo getAmountInfo(String uid) {
        BillQueryReq billQueryReq = new BillQueryReq();
        billQueryReq.setUid(uid);
        BillQueryResp billQueryResp = null;
        try {
            billQueryResp = loanBillFeignClient.billQuery(billQueryReq);
        } catch (Exception e) {
            log.warn("获取账单信息失败");
            throw new CjjClientException(ENJOY_PAY_BILL_ERROR, ENJOY_PAY_BILL_ERROR_MSG);
        }

        Integer leftAmount = 0;
        Integer payingAmount = 0;
        Integer exceedCount = 0;
        Integer principle = 0;
        Integer interest = 0;
        Integer fee = 0;
        Integer lateFee = 0;
        Integer repaidAmount = 0;
        Integer refundAmount = 0;

        List<String> billCycleList = Lists.newArrayList();
        if (billQueryResp != null && CollectionUtils.isNotEmpty(billQueryResp.getBills())) {
            //dcp分期交易，逾期账单只取最早的一笔
            List<BillDetailBo> getBills = billQueryResp.getBills().stream()
                    .filter(x ->BillStatusEnum.EXCEED.equals(x.getStatus()))
                    .sorted(Comparator.comparing(BillDetailBo::getBillCycle)).collect(Collectors.toList());
            if(CollectionUtils.isNotEmpty(getBills)){
                leftAmount = getBills.get(0).getLeftAmount();
                principle = getBills.get(0).getLeftPrincipal();
                interest = LPUtils.nvl(getBills.get(0).getLeftInterest(), 0);
                fee = getBills.get(0).getLeftFee();
                lateFee = LPUtils.nvl(getBills.get(0).getLeftLateFee(), 0);
                repaidAmount = LPUtils.nvl(getBills.get(0).getRepaidAmount(), 0);
                refundAmount = LPUtils.nvl(getBills.get(0).getRefundAmount(), 0);
                billCycleList.add(getBills.get(0).getBillCycle());
            }
            payingAmount = billQueryResp.getPayingAmount();
        }
        return BillAmountInfo.builder()
                .leftAmount(leftAmount)
                .principle(principle)
                .interest(interest)
                .fee(fee)
                .lateFee(lateFee)
                .repaidAmount(repaidAmount)
                .refundAmount(refundAmount)
                .payingAmount(payingAmount)
                .exccedCount(exceedCount)
                .billCycleList(billCycleList)
                .build();
    }

    /**
     * 获取用户开户时间
     *
     * @param uid 用户uid
     */
    private String getCreateAccountDate(String uid) {
        AccountResp account = null;
        try {
            account = accountService.getAccountLimit(uid, BusinessTypeEnum.ENJOY_PAY.name());
        } catch (Exception e) {
            log.warn("获取溢缴款账户失败");
        }
        if (account != null) {
            return DateUtil.convert2Str(account.getCreatedAt(), DateUtil.YYYYMM);
        }
        return null;
    }

    /**
     * 历史账单信息转换map
     *
     * @param billDetailBoList 历史账单信息列表
     */
    private Map<String, BillDetailBo> billListToMap(List<BillDetailBo> billDetailBoList) {
        Map<String, BillDetailBo> billDetailBoMap = Maps.newHashMap();
        for (BillDetailBo billDetailBo : billDetailBoList) {
            billDetailBoMap.put(billDetailBo.getBillCycle(), billDetailBo);
        }
        return billDetailBoMap;
    }

    /**
     * 获取日期区间日期列表
     *
     * @param startBillDate 开始日期
     * @param endBillDate   结束日期
     */
    public static List<String> getBetweenDate(String startBillDate, String endBillDate) {
        List<String> dateList = Lists.newArrayList();
        try {
            Date d1 = new SimpleDateFormat(DateUtil.YYYYMM).parse(startBillDate);
            Date d2 = new SimpleDateFormat(DateUtil.YYYYMM).parse(endBillDate);
            Calendar dd = Calendar.getInstance();
            dd.setTime(d1);
            while (dd.getTime().before(d2)) {
                SimpleDateFormat sdf = new SimpleDateFormat(DateUtil.YYYYMM);
                String str = sdf.format(dd.getTime());
                dateList.add(str);
                dd.add(Calendar.MONTH, 1);
            }
            dateList.add(endBillDate);
        } catch (Exception e) {
            log.warn("取得日期区间失败");
        }
        Collections.sort(dateList, new DateComparator());
        return dateList;
    }

    /**
     * 比较日期排序
     */
    public static class DateComparator implements Comparator {
        @Override
        public int compare(Object object1, Object object2) {
            String str1 = (String) object1;
            String str2 = (String) object2;
            return DateUtil.compareDate(str1, str2);
        }
    }

    /**
     * 获取减免金额
     *
     * @param uid
     * @param planNos
     * @return
     */
    private BreakCashAmountInfo buildBreakCashAmountInfo(String uid, List<String> planNos) {
        List<StagePlanResp> stagePlanDtoList = loanStagePlanFeignClient.getPlanInfo(QueryPlanListReq.builder()
                .uid(uid)
                .planNoList(planNos)
                .build());
        Set<String> orderNos = stagePlanDtoList.stream().map(StagePlanResp::getOrderNo).collect(Collectors.toSet());
        StageOrdersResp ordersInfo = loanFeignClient.getOrdersInfo(uid, null, Lists.newArrayList(orderNos), null, false, null);
        if (ordersInfo != null && CollectionUtils.isNotEmpty(ordersInfo.getOrdersInfoList())) {
            return BreakCashAmountInfo.builder()
                    .cashBackAmount(ordersInfo.getOrdersInfoList().stream().mapToInt(orderInfo -> Optional.ofNullable(orderInfo.getRefundAmount()).orElse(0)).sum())
                    .breakAmount(ordersInfo.getOrdersInfoList().stream().mapToInt(orderInfo -> Optional.ofNullable(orderInfo.getEarlySettleReduceAmount()).orElse(0)).sum()).build();
        }
        return null;
    }

}

