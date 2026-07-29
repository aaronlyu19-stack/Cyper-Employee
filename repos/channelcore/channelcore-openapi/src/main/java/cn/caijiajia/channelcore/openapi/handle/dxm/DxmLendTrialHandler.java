package cn.caijiajia.channelcore.openapi.handle.dxm;

import cn.caijiajia.channelcore.difference.defaults.handle.lend.LendTrialHandlerService;
import cn.caijiajia.channelcore.difference.defaults.handle.lend.LendTrialWithoutUidHandlerService;
import cn.caijiajia.channelcore.entity.entity.LendTrialVO;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendTrialPlanResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendTrialRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendTrialResponse;
import cn.caijiajia.channelcore.enums.ApiBusinessTypeEnum;
import cn.caijiajia.channelcore.enums.Indicator;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.AbsRestFulHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RestFulHandler;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.openapi.entity.dxm.DxmLendTrialResponse;
import cn.caijiajia.channelcore.service.common.credit.ICreditQueryService;
import cn.caijiajia.channelcore.service.util.UuidUtil;
import cn.caijiajia.channelcore.utils.DateUtil;
import com.google.common.collect.Lists;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * @author wuxiaoxing
 * @date 2022/11/7 16:50
 */
@RestFulHandler(name = "dxmLendTrial", describe = "【接口】度小满借款试算")
public class DxmLendTrialHandler extends AbsRestFulHandlerService<LendTrialRequest, DxmLendTrialResponse> {
    @Autowired
    private LendTrialHandlerService lendTrialHandlerService;

    @Override
    public void verifyParameter(LendTrialRequest request) throws BizException {
        if (CollectionUtils.isNotEmpty(request.getStages())) {
            request.setStage(request.getStages().get(0));
        }
        lendTrialHandlerService.verifyParameter(request);
    }

    @Override
    public DxmLendTrialResponse handle(LendTrialRequest request) throws ServiceException {

        List<DxmLendTrialResponse.LoanTrialResult> loanTrialResultList = Lists.newArrayList();
        List<DxmLendTrialResponse.LoanTrialResult> primeLoanTrialResultList = Lists.newArrayList();

        request.getStages().forEach(e -> {
            request.setStage(e);
            request.setRequestNo(UuidUtil.uuid());
            LendTrialResponse lendTrialResponse = lendTrialHandlerService.handle(request);
            //判断是否权益试算
            if (lendTrialResponse.getEquityLendTrialInfo() != null && lendTrialResponse.getEquityLendTrialInfo().getLendTrialInfo() != null) {
                LendTrialVO lendTrialInfo = lendTrialResponse.getEquityLendTrialInfo().getLendTrialInfo();
                DxmLendTrialResponse.LoanTrialResult loanTrialResult = getEquityLoanTrialResult(e, lendTrialInfo);
                primeLoanTrialResultList.add(loanTrialResult);
            }
            DxmLendTrialResponse.LoanTrialResult loanTrialResult = getLoanTrialResult(e, lendTrialResponse);
            loanTrialResultList.add(loanTrialResult);

        });
        DxmLendTrialResponse lendTrialResponse = new DxmLendTrialResponse();
        lendTrialResponse.setLoanTrialResultList(loanTrialResultList);
        lendTrialResponse.setPrimeLoanTrialResultList(primeLoanTrialResultList);
        return lendTrialResponse;
    }

    /**
     * 获取正常无权益试算结果
     * @param e 试算期数
     * @param lendTrialResponse 试算结果响应
     * @return  试算结果
     */
    private DxmLendTrialResponse.LoanTrialResult getLoanTrialResult(Integer e, LendTrialResponse lendTrialResponse) {
        String loanStartDate = null;
        String loanEndDate = null;

        List<DxmLendTrialResponse.RepaymentPlan> repaymentPlanList = Lists.newArrayList();

        for (LendTrialPlanResponse trialPlanResponse : lendTrialResponse.getRepayPlans()) {
            Date repaymentDate = new Date(trialPlanResponse.getDueTime());
            String interestStartTime = DateUtil.convert2Str(DateUtil.minusDay(repaymentDate,30),DateUtil.STANDARD_DATE_FORMAT);
            if(1==trialPlanResponse.getPeriodNo()){
                loanStartDate = interestStartTime;
            }
            if(e ==trialPlanResponse.getPeriodNo()){
                loanEndDate = DateUtil.convert2Str(repaymentDate,DateUtil.STANDARD_DATE_FORMAT);
            }
            DxmLendTrialResponse.RepaymentPlan repaymentPlan = DxmLendTrialResponse.RepaymentPlan.builder()
                    .period(trialPlanResponse.getPeriodNo())
                    .interestStartTime(interestStartTime)
                    .interestEndTime(DateUtil.convert2Str(repaymentDate,DateUtil.STANDARD_DATE_FORMAT))
                    .repaymentDate(DateUtil.convert2Str(repaymentDate,DateUtil.STANDARD_DATE_FORMAT))
                    .totalAmount((long) trialPlanResponse.getAmount())
                    .principalAmount((long) trialPlanResponse.getPrincipal())
                    .interestAmount((long) trialPlanResponse.getFee())
                    .chargeAmount((long) trialPlanResponse.getWarrantyFee())
                    .build();
            repaymentPlanList.add(repaymentPlan);
        }

        return DxmLendTrialResponse.LoanTrialResult.builder()
                .repaymentTotalAmount((long) lendTrialResponse.getRepayAmount())
                .principalAmount(lendTrialResponse.getPrincipal().longValue())
                .interest(lendTrialResponse.getFee().longValue())
                .periods(e)
                .loanStartDate(loanStartDate)
                .loanEndDate(loanEndDate)
                .repaymentPlanList(repaymentPlanList)
                .annualRate(formatDecimalToPercent(lendTrialResponse.getCustomerIRR()))
                .build();
    }

    /**
     * 权益试算结果
     * @param e 试算期数
     * @param lendTrialInfo 试算结果
     * @return
     */
    private DxmLendTrialResponse.LoanTrialResult getEquityLoanTrialResult(Integer e, LendTrialVO lendTrialInfo) {
        String loanStartDate = null;
        String loanEndDate = null;
        List<DxmLendTrialResponse.RepaymentPlan> repaymentPlanList = Lists.newArrayList();

        for (LendTrialVO.RepayPlan repayPlan : lendTrialInfo.getRepayPlanList()) {
            Date repaymentDate = new Date(repayPlan.getDueDate());
            String interestStartTime = DateUtil.convert2Str(DateUtil.minusDay(repaymentDate,30),DateUtil.STANDARD_DATE_FORMAT);
            if(1==repayPlan.getStageNo()){
                loanStartDate = interestStartTime;
            }
            if(Objects.equals(e, repayPlan.getStageNo())){
                loanEndDate = DateUtil.convert2Str(repaymentDate,DateUtil.STANDARD_DATE_FORMAT);
            }
            DxmLendTrialResponse.RepaymentPlan repaymentPlan = DxmLendTrialResponse.RepaymentPlan.builder()
                    .period(repayPlan.getStageNo())
                    .interestStartTime(interestStartTime)
                    .interestEndTime(DateUtil.convert2Str(repaymentDate,DateUtil.STANDARD_DATE_FORMAT))
                    .repaymentDate(DateUtil.convert2Str(repaymentDate,DateUtil.STANDARD_DATE_FORMAT))
                    .totalAmount((long) repayPlan.getAmount())
                    .principalAmount((long) repayPlan.getPrincipal())
                    .interestAmount((long) repayPlan.getFee())
                    .chargeAmount((long) repayPlan.getWarrantyFee())
                    .build();
            repaymentPlanList.add(repaymentPlan);
        }

        return DxmLendTrialResponse.LoanTrialResult.builder()
                .repaymentTotalAmount((long) lendTrialInfo.getAmount())
                .principalAmount(lendTrialInfo.getPrincipal().longValue())
                .interest(lendTrialInfo.getFee().longValue())
                .periods(e)
                .loanStartDate(loanStartDate)
                .loanEndDate(loanEndDate)
                .repaymentPlanList(repaymentPlanList)
                .annualRate(formatDecimalToPercent(lendTrialInfo.getInterestRate()))
                .build();
    }

    @Override
    public Object convertToDo(Request request) {
        return null;
    }

    @Override
    public Response convertToDto(Object value) {
        return null;
    }

    /**
     * 将 Decimal 格式化为 XX.XX 形式
     */
    private  String formatDecimalToPercent(BigDecimal value) {
        if (value == null) {
            return null; // 处理 null 值
        }
        // 2. 去除末尾多余的零（如 35.00 → 35）
        // 保留2位小数 
        return value.setScale(2, RoundingMode.HALF_UP).toString();
    }
}
