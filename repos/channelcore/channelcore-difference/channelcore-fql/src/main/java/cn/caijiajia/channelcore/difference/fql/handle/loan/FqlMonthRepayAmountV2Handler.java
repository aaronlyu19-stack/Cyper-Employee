package cn.caijiajia.channelcore.difference.fql.handle.loan;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendOrderWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.difference.fql.constants.repay.RepayStateEnum;
import cn.caijiajia.channelcore.difference.fql.constants.repay.RepaySubStateEnum;
import cn.caijiajia.channelcore.difference.fql.entity.webvo.loan.FqlMonthRepayAmountRequest;
import cn.caijiajia.channelcore.difference.fql.entity.webvo.loan.FqlMonthRepayAmountResponse;
import cn.caijiajia.channelcore.difference.fql.entity.webvo.loan.FqlMonthRepayAmountResponse.Item;
import cn.caijiajia.channelcore.difference.fql.entity.webvo.loan.FqlMonthRepayAmountV2Response;
import cn.caijiajia.channelcore.difference.fql.entity.webvo.loan.FeeDetail;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.integration.http.feign.loancore.LoanCoreDelegator;
import cn.caijiajia.channelcore.module.remoting.AbsRestFulHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RestFulHandler;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.channelcore.utils.NumberUtil;
import cn.sunline.cls.param.enums.TermStatus;
import cn.sunline.feignclient.constants.BnpTypeEnum;
import cn.sunline.feignclient.model.tnq.bill.LoanInfoNewItemFeignV2;
import cn.sunline.feignclient.model.tnq.bill.LoanTermNewItemFeignV2;
import cn.sunline.feignclient.model.tnq.bill.TnqBillRespFeignV2;
import cn.sunline.feignclient.utils.LoanInfoMapping;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

import static cn.caijiajia.channelcore.constants.SystemConstant.FQL_ROUTENAME;
import static cn.caijiajia.channelcore.utils.DateUtil.STANDARD_DATE_FORMAT;

/**
 * 查询月账单V2
 *
 * @author wangtaotao
 */
@RestFulHandler(name = "monthRepayAmountV2", describe = "【接口】查询月账单V2")
public class FqlMonthRepayAmountV2Handler extends AbsRestFulHandlerService<FqlMonthRepayAmountRequest, FqlMonthRepayAmountV2Response> {

    @Resource
    private LendOrderWrapMapper lendOrderWrapMapper;
    @Autowired
    private LoanCoreDelegator loanCoreDelegator;


    @Override
    public void verifyParameter(FqlMonthRepayAmountRequest request) throws BizException {
        return;
    }

    @Override
    public FqlMonthRepayAmountV2Response handle(FqlMonthRepayAmountRequest request) throws ServiceException {
        final Integer year = request.getYear();
        final Integer month = request.getMonth();
        final YearMonth yearMonth = YearMonth.of(year, month);
        String queryMonth = yearMonth.format(DateTimeFormatter.ofPattern("yyyyMM"));
        final FqlMonthRepayAmountV2Response defaultResponse = this.getDefaultResponse(year, month);

        // 查询时间范围内的订单
        List<LendOrder> lendOrderList = lendOrderWrapMapper.queryLendSuccessOrdersByCuidAndChannel(request.getOpenId(), FQL_ROUTENAME);
        if (CollectionUtils.isEmpty(lendOrderList)) {
            return defaultResponse;
        }
        Map<String, LendOrder> lendOrderMap = lendOrderList.stream().collect(Collectors.toMap(LendOrder::getOrderNo, Function.identity()));
        // 查询客户账订单
        final List<String> orderNos = lendOrderList.stream().map(LendOrder::getOrderNo).collect(Collectors.toList());
        final TnqBillRespFeignV2 tnqBillResp = loanCoreDelegator.tnqBill(lendOrderList.get(0).getUid(), orderNos, true);
        if (tnqBillResp == null || CollectionUtils.isEmpty(tnqBillResp.getLoanList())) {
            return defaultResponse;
        }

        List<FqlMonthRepayAmountV2Response.Item> itemList = Lists.newArrayList();
        final List<LoanInfoNewItemFeignV2> loanList = tnqBillResp.getLoanList();
        Integer dueAmount = 0;
        Integer paidAmount = 0;
        Integer repayAmount = 0;
        for (LoanInfoNewItemFeignV2 loanInfo : loanList) {
            final List<LoanTermNewItemFeignV2> termList = loanInfo.getTermList();
            final LendOrder lendOrder = lendOrderMap.get(loanInfo.getBillNo());
            if (CollectionUtils.isNotEmpty(termList)) {
                for (LoanTermNewItemFeignV2 termInfo : termList) {
                    final String stmtNo = StringUtils.defaultIfBlank(termInfo.getStmtNo(), DateUtil.convert2Str(termInfo.getPmtDueDate(), "yyyyMM"));
                    if (!stmtNo.equals(queryMonth)) {
                        continue;
                    }
                    FqlMonthRepayAmountV2Response.Item item = FqlMonthRepayAmountV2Response.Item.builder()
                            .fqIndex(Integer.valueOf(termInfo.getTermNo()))
                            .fqNum(loanInfo.getLoanTerm())
                            .fqlOrderId(lendOrder.getSerial())
                            .partnerOrderId("H" + lendOrder.getSerial())
                            .partnerRepayId(termInfo.getTermId())
                            .monPay(NumberUtil.fen2YuanDouble(LoanInfoMapping.getTermSchdTotalAmt(termInfo)))
                            .repayState(this.convertRepayState(termInfo))
                            .repaySubstate(this.convertRepaySubState(termInfo))
                            .yearRate(loanInfo.getInterestRate().multiply(new BigDecimal(100)).intValue())
                            .repayDate(DateUtil.convert2Str(termInfo.getPmtDueDate(), STANDARD_DATE_FORMAT))
                            .realRepayDate(termInfo.getPaidOutDate() != null ? DateUtil.convert2Str(termInfo.getPaidOutDate(), STANDARD_DATE_FORMAT) : null)
                            .overdueDate(TermStatus.O.equals(termInfo.getTermStatus()) ? DateUtil.convert2Str(new DateTime(termInfo.getPmtDueDate()).plusDays(1).withTimeAtStartOfDay().toDate(), STANDARD_DATE_FORMAT) : null)
                            .overdueDays(termInfo.getOverDueDays())
                            .allowRepayState(new Date().after(new DateTime(termInfo.getPmtDueDate()).withTimeAtStartOfDay().toDate()) ? 1 : 2)
                            .dueFeeDetail(this.convertDueFeeDetail(termInfo))
                            .paidFeeDetail(this.convertPaidFeeDetail(termInfo))
                            .repayFeeDetail(this.convertRepayFeeDetail(termInfo))
                            .build();
                    itemList.add(item);
                    dueAmount += LoanInfoMapping.getTermSchdTotalAmt(termInfo);
                    paidAmount += LoanInfoMapping.getTermPaidAmt(termInfo);
                    repayAmount += LoanInfoMapping.getTermLeftAmt(termInfo);
                }
            }
        }
        itemList.sort(Comparator.comparing(FqlMonthRepayAmountV2Response.Item::getRepayDate));
        defaultResponse.setDueAmount(NumberUtil.fen2YuanDouble(dueAmount));
        defaultResponse.setPaidAmount(NumberUtil.fen2YuanDouble(paidAmount));
        defaultResponse.setRepayAmount(NumberUtil.fen2YuanDouble(repayAmount));
        defaultResponse.setRepayDetailList(itemList);
        return defaultResponse;
    }

    /**
     * 应还明细
     *
     * @param termInfo
     * @return
     */
    private FeeDetail convertDueFeeDetail(LoanTermNewItemFeignV2 termInfo) {
        FeeDetail feeDetail = new FeeDetail();
        feeDetail.setTotalAmount(NumberUtil.fen2YuanDouble(LoanInfoMapping.getTermSchdTotalAmt(termInfo)));
        feeDetail.setCapitalAmount(NumberUtil.fen2YuanDouble(LoanInfoMapping.getBnpSchdTotalAmt(BnpTypeEnum.PRINCIPAL, termInfo)));
        feeDetail.setFeeAmount(NumberUtil.fen2YuanDouble(LoanInfoMapping.getBnpSchdTotalAmt(BnpTypeEnum.INTEREST, termInfo) +
                LoanInfoMapping.getBnpSchdTotalAmt(BnpTypeEnum.GUARANTEE_FEE, termInfo) +
                LoanInfoMapping.getBnpSchdTotalAmt(BnpTypeEnum.PENALTY, termInfo) +
                LoanInfoMapping.getBnpSchdTotalAmt(BnpTypeEnum.ADV_SETTLE_FEE, termInfo)));
        feeDetail.setServiceFee(NumberUtil.fen2YuanDouble(LoanInfoMapping.getBnpSchdTotalAmt(BnpTypeEnum.INTEREST, termInfo)));
        feeDetail.setGuaranteeFee(NumberUtil.fen2YuanDouble(LoanInfoMapping.getBnpSchdTotalAmt(BnpTypeEnum.GUARANTEE_FEE, termInfo)));
        feeDetail.setPenaltyAmount(NumberUtil.fen2YuanDouble(LoanInfoMapping.getBnpSchdTotalAmt(BnpTypeEnum.PENALTY, termInfo)));
        feeDetail.setLdAmount(NumberUtil.fen2YuanDouble(LoanInfoMapping.getBnpSchdTotalAmt(BnpTypeEnum.ADV_SETTLE_FEE, termInfo)));
        feeDetail.setReduceAmount(NumberUtil.fen2YuanDouble(LoanInfoMapping.getTermAdjAmt(termInfo)));
        return feeDetail;
    }

    /**
     * 已还明细
     *
     * @param termInfo
     * @return
     */
    private FeeDetail convertPaidFeeDetail(LoanTermNewItemFeignV2 termInfo) {
        FeeDetail feeDetail = new FeeDetail();
        feeDetail.setTotalAmount(NumberUtil.fen2YuanDouble(LoanInfoMapping.getTermPaidAmt(termInfo)));
        feeDetail.setCapitalAmount(NumberUtil.fen2YuanDouble(LoanInfoMapping.getBnpPaidAmt(BnpTypeEnum.PRINCIPAL, termInfo)));
        feeDetail.setFeeAmount(NumberUtil.fen2YuanDouble(LoanInfoMapping.getBnpPaidAmt(BnpTypeEnum.INTEREST, termInfo) +
                LoanInfoMapping.getBnpPaidAmt(BnpTypeEnum.GUARANTEE_FEE, termInfo) +
                LoanInfoMapping.getBnpPaidAmt(BnpTypeEnum.PENALTY, termInfo) +
                LoanInfoMapping.getBnpPaidAmt(BnpTypeEnum.ADV_SETTLE_FEE, termInfo)));
        feeDetail.setServiceFee(NumberUtil.fen2YuanDouble(LoanInfoMapping.getBnpPaidAmt(BnpTypeEnum.INTEREST, termInfo)));
        feeDetail.setGuaranteeFee(NumberUtil.fen2YuanDouble(LoanInfoMapping.getBnpPaidAmt(BnpTypeEnum.GUARANTEE_FEE, termInfo)));
        feeDetail.setPenaltyAmount(NumberUtil.fen2YuanDouble(LoanInfoMapping.getBnpPaidAmt(BnpTypeEnum.PENALTY, termInfo)));
        feeDetail.setLdAmount(NumberUtil.fen2YuanDouble(LoanInfoMapping.getBnpPaidAmt(BnpTypeEnum.ADV_SETTLE_FEE, termInfo)));
        feeDetail.setReduceAmount(0.00);
        return feeDetail;
    }

    /**
     * 未还明细
     *
     * @param termInfo
     * @return
     */
    private FeeDetail convertRepayFeeDetail(LoanTermNewItemFeignV2 termInfo) {
        FeeDetail feeDetail = new FeeDetail();
        feeDetail.setTotalAmount(NumberUtil.fen2YuanDouble(LoanInfoMapping.getTermLeftAmt(termInfo)));
        feeDetail.setCapitalAmount(NumberUtil.fen2YuanDouble(LoanInfoMapping.getBnpLeftAmt(BnpTypeEnum.PRINCIPAL, termInfo)));
        feeDetail.setFeeAmount(NumberUtil.fen2YuanDouble(LoanInfoMapping.getBnpLeftAmt(BnpTypeEnum.INTEREST, termInfo) +
                LoanInfoMapping.getBnpLeftAmt(BnpTypeEnum.GUARANTEE_FEE, termInfo) +
                LoanInfoMapping.getBnpLeftAmt(BnpTypeEnum.PENALTY, termInfo) +
                LoanInfoMapping.getBnpLeftAmt(BnpTypeEnum.ADV_SETTLE_FEE, termInfo)));
        feeDetail.setServiceFee(NumberUtil.fen2YuanDouble(LoanInfoMapping.getBnpLeftAmt(BnpTypeEnum.INTEREST, termInfo)));
        feeDetail.setGuaranteeFee(NumberUtil.fen2YuanDouble(LoanInfoMapping.getBnpLeftAmt(BnpTypeEnum.GUARANTEE_FEE, termInfo)));
        feeDetail.setPenaltyAmount(NumberUtil.fen2YuanDouble(LoanInfoMapping.getBnpLeftAmt(BnpTypeEnum.PENALTY, termInfo)));
        feeDetail.setLdAmount(NumberUtil.fen2YuanDouble(LoanInfoMapping.getBnpLeftAmt(BnpTypeEnum.ADV_SETTLE_FEE, termInfo)));
        feeDetail.setReduceAmount(0.00);
        return feeDetail;
    }

    /**
     * 账单子状态映射
     *
     * @param termInfo
     * @return
     */
    private Integer convertRepaySubState(LoanTermNewItemFeignV2 termInfo) {
        if (TermStatus.S.equals(termInfo.getTermStatus()) || TermStatus.A.equals(termInfo.getTermStatus())) {
            if (termInfo.getPaidOutTime().before(termInfo.getPmtDueDate())) {
                return RepaySubStateEnum.EARLY_PAY_OFF.getCode();
            } else if (termInfo.getPaidOutTime().after(new DateTime(termInfo.getPmtDueDate()).plusDays(1).withTimeAtStartOfDay().toDate())) {
                return RepaySubStateEnum.EXCEED_PAY_OFF.getCode();
            } else {
                return RepaySubStateEnum.PAY_OFF.getCode();
            }
        }
        final Integer paidAmount = termInfo.getPaidAmt();
        if (TermStatus.O.equals(termInfo.getTermStatus())) {
            if (paidAmount > 0) {
                return RepaySubStateEnum.EXCEED_PART_REPAY.getCode();
            } else {
                return RepaySubStateEnum.EXCEED.getCode();
            }
        }
        if (TermStatus.X.equals(termInfo.getTermStatus())) {
            return RepaySubStateEnum.LENDING_PART_REPAY.getCode();
        }
        return RepaySubStateEnum.LENDING.getCode();
    }

    /**
     * 账单状态映射
     *
     * @param termInfo
     * @return
     */
    private Integer convertRepayState(LoanTermNewItemFeignV2 termInfo) {
        if (TermStatus.S.equals(termInfo.getTermStatus()) || TermStatus.A.equals(termInfo.getTermStatus())) {
            return RepayStateEnum.PAY_OFF.getCode();
        }
        if (TermStatus.O.equals(termInfo.getTermStatus())) {
            return RepayStateEnum.EXCEED.getCode();
        }
        return RepayStateEnum.LENDING.getCode();
    }

    /**
     * 构建默认响应
     *
     * @param year
     * @param month
     * @return
     */
    private FqlMonthRepayAmountV2Response getDefaultResponse(Integer year, Integer month) {
        FqlMonthRepayAmountV2Response response = new FqlMonthRepayAmountV2Response();
        response.setCode("0");
        response.setMsg("success");
        response.setYear(year);
        response.setMonth(month);
        response.setDueAmount(0.00);
        response.setPaidAmount(0.00);
        response.setRepayAmount(0.00);
        return response;
    }

    @Override
    public Object convertToDo(Request request) {
        return null;
    }

    @Override
    public Response convertToDto(Object value) {
        return null;
    }
}
