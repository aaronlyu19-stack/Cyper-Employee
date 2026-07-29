package cn.caijiajia.channelcore.difference.fql.handle.loan;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendOrderWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.difference.fql.constants.repay.RepayStateEnum;
import cn.caijiajia.channelcore.difference.fql.constants.repay.RepaySubStateEnum;
import cn.caijiajia.channelcore.difference.fql.entity.webvo.loan.*;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.integration.http.feign.loancore.LoanCoreDelegator;
import cn.caijiajia.channelcore.module.remoting.AbsRestFulHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RestFulHandler;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.channelcore.utils.NumberUtil;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import cn.sunline.cls.param.enums.LoanStatus;
import cn.sunline.cls.param.enums.TermStatus;
import cn.sunline.feignclient.constants.BnpTypeEnum;
import cn.sunline.feignclient.model.tnq.bill.LoanInfoNewItemFeignV2;
import cn.sunline.feignclient.model.tnq.bill.LoanTermNewItemFeignV2;
import cn.sunline.feignclient.model.tnq.bill.TnqBillRespFeignV2;
import cn.sunline.feignclient.utils.LoanInfoMapping;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.*;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import static cn.caijiajia.channelcore.constants.SystemConstant.FQL_ROUTENAME;
import static cn.caijiajia.channelcore.utils.DateUtil.STANDARD_DATE_FORMAT;

/**
 * 查询月账单V2
 *
 * @author wangtaotao
 */
@RestFulHandler(name = "fqlRepayPlanV2", describe = "【接口】查询月账单V2")
public class FqlRepayPlanV2Handler extends AbsRestFulHandlerService<FqlRepayPlanRequest, FqlRepayPlanV2Response> {

    @Resource
    private LendOrderWrapMapper lendOrderWrapMapper;
    @Autowired
    private LoanCoreDelegator loanCoreDelegator;
    @Resource
    private ConfigsUtil configsUtil;

    @Override
    public void verifyParameter(FqlRepayPlanRequest request) throws BizException {
        return;
    }

    @Override
    public FqlRepayPlanV2Response handle(FqlRepayPlanRequest request) throws ServiceException {

        final String fqlOrderId = request.getFqlOrderId();
        final String partnerOrderId = request.getPartnerOrderId();
        final FqlRepayPlanV2Response defaultResponse = this.getDefaultResponse(fqlOrderId, partnerOrderId);

        // 查询时间范围内的订单
        LendOrder lendOrder = lendOrderWrapMapper.queryLendSuccessOrdersBySerialAndChannel(fqlOrderId, FQL_ROUTENAME);
        if (lendOrder == null) {
            return defaultResponse;
        }
        // 查询客户账订单
        final LoanInfoNewItemFeignV2 loanInfo = loanCoreDelegator.tnqBill(lendOrder.getUid(), lendOrder.getOrderNo(), true);
        if (loanInfo == null || CollectionUtils.isEmpty(loanInfo.getTermList())) {
            return defaultResponse;
        }

        List<FqlRepayPlanV2Response.RepayDetail> repayDetailList = Lists.newArrayList();
        Integer dueAmount = 0;
        Integer paidAmount = 0;
        Integer repayAmount = 0;
        Integer paidFqNum = 0;
        final List<LoanTermNewItemFeignV2> termList = loanInfo.getTermList();
        for (LoanTermNewItemFeignV2 termInfo : termList) {
            FqlRepayPlanV2Response.RepayDetail repayDetail = FqlRepayPlanV2Response.RepayDetail.builder()
                    .fqIndex(Integer.valueOf(termInfo.getTermNo()))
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
                    .dueFeeDetail(this.convertDueFeeDetail(termInfo))
                    .paidFeeDetail(this.convertPaidFeeDetail(termInfo))
                    .build();
            repayDetailList.add(repayDetail);
            dueAmount += LoanInfoMapping.getTermSchdTotalAmt(termInfo);
            paidAmount += LoanInfoMapping.getTermPaidAmt(termInfo);
            repayAmount += LoanInfoMapping.getTermLeftAmt(termInfo);
            if (TermStatus.S.equals(termInfo.getTermStatus()) || TermStatus.A.equals(termInfo.getTermStatus())) {
                paidFqNum++;
            }
        }

        defaultResponse.setDueAmount(NumberUtil.fen2YuanDouble(dueAmount));
        defaultResponse.setPaidAmount(NumberUtil.fen2YuanDouble(paidAmount));
        defaultResponse.setRepayAmount(NumberUtil.fen2YuanDouble(repayAmount));
        defaultResponse.setRepayDetailList(repayDetailList);
        defaultResponse.setCapitalAmount(NumberUtil.fen2YuanDouble(loanInfo.getLoanPrin()));
        defaultResponse.setFqNum(loanInfo.getLoanTerm());
        defaultResponse.setRatioYear(loanInfo.getInterestRate().multiply(new BigDecimal(100)).intValue());
        defaultResponse.setOrderCreateTime(DateUtil.convert2Str(loanInfo.getCreatedAt(), STANDARD_DATE_FORMAT));
        defaultResponse.setPaidFqNum(paidFqNum);
        defaultResponse.setRepayState(this.convertOrderStatus(loanInfo));
        defaultResponse.setNotAllowRepay(configsUtil.fetchChannelConfigGray(FQL_ROUTENAME).getRepayConfig().getCanPrepay());
        defaultResponse.setRepayDay(DateUtil.getDayOfMonth(loanInfo.getTermList().get(0).getPmtDueDate().getTime()));
        return defaultResponse;
    }

    /**
     * 订单状态映射
     * @param loanInfo
     * @return
     */
    private Integer convertOrderStatus(LoanInfoNewItemFeignV2 loanInfo) {
        final LoanStatus loanStatus = LoanStatus.valueOf(loanInfo.getLoanStatus());
        switch (loanStatus) {
            case S:
            case A:
                return RepayStateEnum.PAY_OFF.getCode();
            case O:
            case T:
                return RepayStateEnum.EXCEED.getCode();
            default:
                return RepayStateEnum.LENDING.getCode();
        }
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
     * @param fqlOrderId
     * @param fqlOrderId
     * @return
     */
    private FqlRepayPlanV2Response getDefaultResponse(String fqlOrderId, String partnerOrderId) {
        FqlRepayPlanV2Response response = new FqlRepayPlanV2Response();
        response.setCode("0");
        response.setMsg("success");
        response.setFqlOrderId(fqlOrderId);
        response.setPartnerOrderId(partnerOrderId);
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
