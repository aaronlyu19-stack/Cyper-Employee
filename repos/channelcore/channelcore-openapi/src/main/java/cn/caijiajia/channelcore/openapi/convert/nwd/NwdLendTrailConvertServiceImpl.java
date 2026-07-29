package cn.caijiajia.channelcore.openapi.convert.nwd;

import cn.caijiajia.channelcore.config.constants.RouteKey;
import cn.caijiajia.channelcore.config.exception.ParamCheckException;
import cn.caijiajia.channelcore.config.service.difference.IConvertService;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import cn.caijiajia.channelcore.entity.entity.EquityInfoVO;
import cn.caijiajia.channelcore.entity.entity.EquityLendTrialVO;
import cn.caijiajia.channelcore.entity.entity.EquitySubItemVO;
import cn.caijiajia.channelcore.entity.entity.LendTrialVO;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendTrialRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendTrialResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.QueryBankResponse;
import cn.caijiajia.channelcore.enums.Indicator;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.openapi.constant.nwd.NwdConstants;
import cn.caijiajia.channelcore.openapi.constant.nwd.NwdLendTrailStatus;
import cn.caijiajia.channelcore.openapi.constant.nwd.NwdResCode;
import cn.caijiajia.channelcore.openapi.entity.nwd.NwdBenefitInfo;
import cn.caijiajia.channelcore.openapi.entity.nwd.NwdBizResponse;
import cn.caijiajia.channelcore.openapi.entity.nwd.NwdRepayPlanBenefit;
import com.alibaba.fastjson.JSONPath;
import jodd.util.CollectionUtil;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;


/**
 * <pre>
 * 你我贷借款试算
 * </pre>
 */
@Service("nwdLendTrailConvertServiceImpl")
public class NwdLendTrailConvertServiceImpl extends NwdBaseConvertService<NwdBizResponse> implements IConvertService {

    @Override
    public String scene() {
        return RouteKey.LEND_TRIAL;
    }

    @Override
    public Request convertorToRequest(Object req, RestFulRequestBody requestBody) {
        LendTrialRequest lendTrialRequest = (LendTrialRequest) requestBody;
        Boolean benefitCheck = JSONPath.read(req.toString(), "$.data.benefitCheck", Boolean.class);
        if (benefitCheck != null && benefitCheck) {
            lendTrialRequest.setChannelSupportEquityLend(Indicator.Y);
        }
        return lendTrialRequest;
    }

    @Override
    public Object convertToDto(DefaultResponseBody responseBody, Object resp, Request request) {
        LendTrialResponse lendTrialResponse = (LendTrialResponse) responseBody;
        if (lendTrialResponse.getEquityLendTrialInfo() != null && lendTrialResponse.getEquityLendTrialInfo().getLendTrialInfo() != null && lendTrialResponse.getEquityLendTrialInfo().getEquityInfo() != null) {
            EquityLendTrialVO equityLendTrialInfo = lendTrialResponse.getEquityLendTrialInfo();
            EquityInfoVO equityInfo = equityLendTrialInfo.getEquityInfo();
            LendTrialVO lendTrialInfo = equityLendTrialInfo.getLendTrialInfo();
            JSONPath.set(resp, "$.payload.benefitStatus","1");
            JSONPath.set(resp, "$.payload.compositeRateBenefit",formatDecimalToChinesePercent(lendTrialInfo.getInterestRate()));
            List<LendTrialVO.RepayPlan> repayPlanList = lendTrialInfo.getRepayPlanList();
            if (CollectionUtils.isNotEmpty(repayPlanList)) {
                List<NwdRepayPlanBenefit> collect = repayPlanList.stream().map(this::convertPlan).collect(Collectors.toList());
                JSONPath.set(resp, "$.payload.repayPlanBenefit",collect);
            }
            if (CollectionUtils.isNotEmpty(equityInfo.getEquitySubItemList())) {
                NwdBenefitInfo nwdBenefitInfo = new NwdBenefitInfo();
                // 权益名称 你我贷限制4个字
                String benefitName = Optional.ofNullable(equityInfo.getProductName()).map(productName -> productName.length() > 4 ? productName.substring(0, 4) : productName).orElse(null);
                nwdBenefitInfo.setBenefitName(benefitName);
                nwdBenefitInfo.setBenefitAmount(equityInfo.getAmount());
                if (CollectionUtils.isNotEmpty(equityInfo.getEquityUrlList())) {
                    nwdBenefitInfo.setBenefitUrl(equityInfo.getEquityUrlList().get(0));
                }
                nwdBenefitInfo.setDiscountNumber(equityInfo.getEquityNum());
                nwdBenefitInfo.setDiscountAmount(equityInfo.getSavingAmount());
                nwdBenefitInfo.setFinanceBenefit("FAST,PASS_RATE,SERVICE");
                nwdBenefitInfo.setBenefitExpireDay(equityInfo.getEquityValidDays());
                JSONPath.set(resp, "$.payload.benefitInfo",nwdBenefitInfo);
            }

        } else {
            JSONPath.set(resp, "$.payload.benefitStatus","0");
        }
        if (lendTrialResponse.getCustomerIRR() != null) {
            JSONPath.set(resp, "$.payload.compositeRate",formatDecimalToChinesePercent(lendTrialResponse.getCustomerIRR()));
        }
        return resp;
    }

    private NwdRepayPlanBenefit convertPlan(LendTrialVO.RepayPlan repayPlan) {
        NwdRepayPlanBenefit nwdRepayPlanBenefit = new NwdRepayPlanBenefit();
        nwdRepayPlanBenefit.setIndex(repayPlan.getStageNo());
        nwdRepayPlanBenefit.setTotalAmount(repayPlan.getAmount());
        nwdRepayPlanBenefit.setPrincipalAmount(repayPlan.getPrincipal());
        nwdRepayPlanBenefit.setInterestAmount(repayPlan.getFee());
        nwdRepayPlanBenefit.setFeeAmount(repayPlan.getWarrantyFee());
        return nwdRepayPlanBenefit;

    }

    @Override
    public Response exceptionConvert(Throwable throwable, Request request) {
        if (throwable instanceof ParamCheckException) {
            ParamCheckException ex = (ParamCheckException) throwable;
            return super.error(NwdResCode.PARAM_ERROR, ex.getErrorMessage());
        }
        if (throwable instanceof ServiceException) {
            ServiceException ex = (ServiceException) throwable;
            final String errorMessage = ex.getErrorMessage();
            NwdBizResponse bizResponse = NwdBizResponse.builder()
                    .bizCode(NwdLendTrailStatus.FAILED.getCode())
                    .desc(StringUtils.defaultIfBlank(errorMessage, NwdLendTrailStatus.FAILED.getMsg()))
                    .build();
            return super.success(bizResponse);
        }
        if (throwable instanceof BizException) {
            BizException ex = (BizException) throwable;
            final String errorMessage = ex.getErrorMessage();
            NwdBizResponse bizResponse = NwdBizResponse.builder()
                    .bizCode(NwdLendTrailStatus.FAILED.getCode())
                    .desc(StringUtils.defaultIfBlank(errorMessage, NwdLendTrailStatus.FAILED.getMsg()))
                    .build();
            return super.success(bizResponse);
        }
        return null;
    }

    /**
     * 将 Decimal 格式化为 XX.XX% 形式
     */
    private  String formatDecimalToChinesePercent(BigDecimal value) {
        if (value == null) {
            return null; // 处理 null 值
        }
        // 2. 去除末尾多余的零（如 35.00 → 35）
        // 保留2位小数 + 添加百分号
        return value.setScale(2, RoundingMode.HALF_UP) + "%";
    }

    @Override
    public String channel() {
        return SystemConstant.NWD_ROUTENAME;
    }
}
