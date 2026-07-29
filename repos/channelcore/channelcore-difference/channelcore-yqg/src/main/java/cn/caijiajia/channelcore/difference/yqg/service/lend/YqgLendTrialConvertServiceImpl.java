package cn.caijiajia.channelcore.difference.yqg.service.lend;

import cn.caijiajia.channelcore.config.service.difference.IConvertService;
import cn.caijiajia.channelcore.config.service.handle.RepayFieldHandleService;
import cn.caijiajia.channelcore.config.service.handle.item.NumberFieldHandleVo;
import cn.caijiajia.channelcore.config.service.handle.item.RepayFieldHandleVo;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.difference.yqg.constants.YqgMethods;
import cn.caijiajia.channelcore.difference.yqg.constants.YqgResponseEnum;
import cn.caijiajia.channelcore.difference.yqg.constants.lend.YqgLoanType;
import cn.caijiajia.channelcore.difference.yqg.entity.Lend.YqgLendTrialResponse;
import cn.caijiajia.channelcore.difference.yqg.entity.YqgResponse;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import cn.caijiajia.channelcore.entity.entity.EquityInfoVO;
import cn.caijiajia.channelcore.entity.entity.EquityLendTrialVO;
import cn.caijiajia.channelcore.entity.entity.LendTrialVO;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendTrialPlanResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendTrialRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendTrialResponse;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.Indicator;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.SwitchEnum;
import cn.caijiajia.channelcore.utils.PriceFormatUtils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONPath;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;


/**
 * @author wuxiaoxing
 * @date 2023/5/23 13:46
 */
@Service
public class YqgLendTrialConvertServiceImpl implements IConvertService {

    private static final Integer NOT_SUPPORT_LEND_TYPE = 2;

    @Autowired
    private RepayFieldHandleService repayFieldHandleService;
    @Autowired
    private ConfigsUtil configsUtil;

    @Override
    public String scene() {
        return YqgMethods.LOAN_TRIAL.getRouteKey();
    }

    @Override
    public Request convertorToRequest(Object req, RestFulRequestBody requestBody) {
        LendTrialRequest lendTrialRequest = (LendTrialRequest) requestBody;
        if(StringUtils.isEmpty(lendTrialRequest.getUserId())){
            throw new ServiceException(ChannelBusinessErrorEnum.USER_NOT_EXIST.getCode(),
                    ChannelBusinessErrorEnum.USER_NOT_EXIST.getMsg());
        }
        Integer type = JSONPath.read(req.toString(), "$.data.loan_pricing_type", Integer.class);
        if (type != null && type.equals(YqgLoanType.EQUITY.getCode())) {
            lendTrialRequest.setChannelSupportEquityLend(Indicator.Y);
        }
        return requestBody;
    }

    @Override
    public Object convertToDto(DefaultResponseBody responseBody, Object resp, Request request) {
        YqgLendTrialResponse yqgLendTrialResponse = JSON.parseObject(JSON.toJSONString(resp),YqgLendTrialResponse.class);
        LendTrialResponse lendTrialResponse = (LendTrialResponse) responseBody;
        LendTrialRequest lendTrialRequest = (LendTrialRequest) request;
        if(lendTrialRequest.getChannelSupportEquityLend() == Indicator.Y) {
            if (lendTrialResponse.getEquityLendTrialInfo() != null && lendTrialResponse.getEquityLendTrialInfo().getLendTrialInfo() != null
                    && lendTrialResponse.getEquityLendTrialInfo().getEquityInfo() != null) {
                EquityLendTrialVO equityLendTrialInfo = lendTrialResponse.getEquityLendTrialInfo();
                EquityInfoVO equityInfo = equityLendTrialInfo.getEquityInfo();
                LendTrialVO lendTrialInfo = equityLendTrialInfo.getLendTrialInfo();
                yqgLendTrialResponse = new YqgLendTrialResponse();
                yqgLendTrialResponse.setStatus(1);
                yqgLendTrialResponse.setActualAmount(lendTrialInfo.getPrincipal());
                yqgLendTrialResponse.setAmount(lendTrialInfo.getAmount());
                yqgLendTrialResponse.setPrincipal(lendTrialInfo.getPrincipal());
                yqgLendTrialResponse.setInterest(lendTrialInfo.getFee());
                yqgLendTrialResponse.setServiceFee(lendTrialInfo.getWarrantyFee());
                yqgLendTrialResponse.setOtherFee(0);
                RepayFieldHandleVo repayFieldHandleVo = new RepayFieldHandleVo();
                repayFieldHandleVo.setChannel(SystemConstant.YQG_ROUTENAME);
                yqgLendTrialResponse.setCanPrepay(repayFieldHandleService.yqgCanPrepay(repayFieldHandleVo));
                NumberFieldHandleVo numberFieldHandleVo = new NumberFieldHandleVo();
                numberFieldHandleVo.setDividend(lendTrialInfo.getInterestRate());
                numberFieldHandleVo.setDivisor(BigDecimal.valueOf(100));
                numberFieldHandleVo.setReserve(4);
                BigDecimal loanYearRate = division(numberFieldHandleVo);
                if (loanYearRate != null) {
                    yqgLendTrialResponse.setRate(loanYearRate);
                }

                YqgLendTrialResponse.RightInfo rightInfo = getRightInfo(equityInfo);
                yqgLendTrialResponse.setRightInfo(rightInfo);

                List<LendTrialVO.RepayPlan> repayPlanList = lendTrialInfo.getRepayPlanList();
                if (CollectionUtils.isNotEmpty(repayPlanList)) {
                    List<YqgLendTrialResponse.StagePlan> loanRepayPlanList = repayPlanList.stream().map(this::convertPlan).collect(Collectors.toList());
                    yqgLendTrialResponse.setDetailPlans(loanRepayPlanList);
                }

            } else {
                yqgLendTrialResponse = YqgLendTrialResponse.builder()
                        .status(2)
                        .build();
            }

        } else {
            BigDecimal loanYearRate = getCustomerIRR(lendTrialResponse.getCustomerIRR());
            if (loanYearRate != null) {
                yqgLendTrialResponse.setRate(loanYearRate);
            }
            yqgLendTrialResponse.setStatus(1);
        }
        if (Objects.equals(yqgLendTrialResponse.getStatus(), 1)) {
            // 设置AMC金额
            Integer otherFee = Optional.ofNullable(yqgLendTrialResponse.getOtherFee()).orElse(0);
            Integer totalAmcFee = Optional.ofNullable(lendTrialResponse.getTotalAmcFee()).orElse(0);

            String channel = channel();
            // 是否是AMC订单
            boolean isAmcOrder = totalAmcFee > 0;
            // 是否使用固定利率
            boolean useFixedRate = configsUtil.getChannelCoreSwitch(channel, SwitchEnum.CHANNEL_AMC_RETURN_FIXED_INTEREST_RATE);
            // 是AMC订单 & 使用固定利率
            if (isAmcOrder && useFixedRate) {
                yqgLendTrialResponse.setRate(new BigDecimal("0.2399"));
            }

            // 获取 periodNo -> amcFee 的 Map
            Map<Integer, Integer> periodAmcFeeMap = Optional.ofNullable(lendTrialResponse.getRepayPlans())
                    .orElse(Collections.emptyList())
                    .stream()
                    .collect(Collectors.toMap(
                            LendTrialPlanResponse::getPeriodNo,
                            plan -> Optional.ofNullable(plan.getAmcFee()).orElse(0),
                            (existing, replacement) -> existing
                    ));

            // 设置remark，remark中其他费用不包含AMC费用，债务管理费设置为AMC费用
            yqgLendTrialResponse.setRemark(String.format("含本金%s元，利息%s元，服务费%s元，债务管理费%s元，其他费用%s元",
                    PriceFormatUtils.getStringFormatValue(yqgLendTrialResponse.getPrincipal(), true),
                    PriceFormatUtils.getStringFormatValue(yqgLendTrialResponse.getInterest(), true),
                    PriceFormatUtils.getStringFormatValue(yqgLendTrialResponse.getServiceFee(), true),
                    PriceFormatUtils.getStringFormatValue(totalAmcFee, true),
                    PriceFormatUtils.getStringFormatValue(yqgLendTrialResponse.getOtherFee(), true)
            ));
            // 最终的其他费用为：其他费用 + AMC费用
            yqgLendTrialResponse.setOtherFee(otherFee + totalAmcFee);
            yqgLendTrialResponse.getDetailPlans().forEach(e -> {
                Integer amcFee = periodAmcFeeMap.get(e.getPeriodNo());
                // 设置remark，remark中其他费用不包含AMC费用，债务管理费设置为AMC费用
                e.setRemark(String.format("含本金%s元，利息%s元，服务费%s元，债务管理费%s元，其他费用%s元",
                        PriceFormatUtils.getStringFormatValue(e.getPrincipal(), true),
                        PriceFormatUtils.getStringFormatValue(e.getInterest(), true),
                        PriceFormatUtils.getStringFormatValue(e.getServiceFee(), true),
                        PriceFormatUtils.getStringFormatValue(amcFee, true),
                        PriceFormatUtils.getStringFormatValue(e.getOtherFee(), true)
                ));
                // 最终的其他费用为：其他费用 + AMC费用
                e.setOtherFee(e.getOtherFee() + amcFee);
            });
        }
        return yqgLendTrialResponse;


    }

    /**
     * 获取年利率
     * @param customerIRR irr
     * @return BigDecimal
     */
    public BigDecimal getCustomerIRR(BigDecimal customerIRR) {
        NumberFieldHandleVo numberFieldHandleVo = new NumberFieldHandleVo();
        numberFieldHandleVo.setDividend(customerIRR);
        numberFieldHandleVo.setDivisor(BigDecimal.valueOf(100));
        numberFieldHandleVo.setReserve(4);
        return division(numberFieldHandleVo);
    }

    private  YqgLendTrialResponse.RightInfo getRightInfo(EquityInfoVO equityInfo) {
        YqgLendTrialResponse.RightInfo rightInfo = new YqgLendTrialResponse.RightInfo();
        if (CollectionUtils.isNotEmpty(equityInfo.getEquityUrlList())) {
            rightInfo.setUrl(equityInfo.getEquityUrlList().get(0));
        }
        rightInfo.setAmount(equityInfo.getAmount());
        rightInfo.setType(1);
        rightInfo.setPhone(equityInfo.getEquityProviderContact());
        rightInfo.setFundCode(5);
        return rightInfo;
    }

    @Override
    public Response exceptionConvert(Throwable throwable, Request request) {
        YqgLendTrialResponse yqgLendTrialResponse = new  YqgLendTrialResponse();
        yqgLendTrialResponse.setStatus(NOT_SUPPORT_LEND_TYPE);
        yqgLendTrialResponse.setOtherFee(null);
        return YqgResponse.builder()
                .code(YqgResponseEnum.SUCCESS.getCode())
                .message(YqgResponseEnum.SUCCESS.getMessage())
                .data(JSON.parseObject(JSON.toJSONString(yqgLendTrialResponse)))
                .build();
    }

    @Override
    public String channel() {
        return SystemConstant.YQG_ROUTENAME;
    }

    private BigDecimal division(NumberFieldHandleVo numberFieldHandleVo) {
        if (Objects.isNull(numberFieldHandleVo.getDividend())) {
            return null;
        }
        return numberFieldHandleVo.getDividend().divide(numberFieldHandleVo.getDivisor(), numberFieldHandleVo.getReserve(),
                StringUtils.isNotBlank(numberFieldHandleVo.getRoundingMode()) ? RoundingMode.valueOf(numberFieldHandleVo.getRoundingMode()) : RoundingMode.HALF_UP);
    }
    private YqgLendTrialResponse.StagePlan convertPlan(LendTrialVO.RepayPlan repayPlan) {
        YqgLendTrialResponse.StagePlan loanRepayPlan = new YqgLendTrialResponse.StagePlan();
        loanRepayPlan.setPeriodNo(repayPlan.getStageNo());
        loanRepayPlan.setCanRepayTime(repayPlan.getDueDate());
        loanRepayPlan.setDueTime(repayPlan.getDueDate());
        loanRepayPlan.setAmount(repayPlan.getAmount());
        loanRepayPlan.setPrincipal(repayPlan.getPrincipal());
        loanRepayPlan.setInterest(repayPlan.getFee());
        loanRepayPlan.setServiceFee(repayPlan.getWarrantyFee());
        loanRepayPlan.setOtherFee(0);
        return loanRepayPlan;

    }}
