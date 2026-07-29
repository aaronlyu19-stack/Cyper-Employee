package cn.caijiajia.channelcore.difference.skzx.conver.lend;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.difference.skzx.constants.lend.PlanStatusEnum;
import cn.caijiajia.channelcore.difference.skzx.constants.lend.ReasonCodeEnum;
import cn.caijiajia.channelcore.difference.skzx.constants.lend.ResultStatusEnum;
import cn.caijiajia.channelcore.difference.skzx.conver.SkzxGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.skzx.entity.webvo.equity.MemBenefits;
import cn.caijiajia.channelcore.difference.skzx.entity.webvo.equity.ServiceFeePlanInfo;
import cn.caijiajia.channelcore.difference.skzx.entity.webvo.lend.Agreement;
import cn.caijiajia.channelcore.difference.skzx.entity.webvo.lend.PlanInfo;
import cn.caijiajia.channelcore.difference.skzx.entity.webvo.lend.SkzxLendTrialRequest;
import cn.caijiajia.channelcore.difference.skzx.entity.webvo.lend.SkzxLendTrialResponse;
import cn.caijiajia.channelcore.difference.skzx.exception.ParamConvertException;
import cn.caijiajia.channelcore.difference.skzx.service.equity.SkzxEquityService;
import cn.caijiajia.channelcore.difference.skzx.service.lend.SkzxAgreementService;
import cn.caijiajia.channelcore.entity.entity.EquityInfoVO;
import cn.caijiajia.channelcore.entity.entity.EquityOrderInfoVO;
import cn.caijiajia.channelcore.entity.entity.LendTrialVO;
import cn.caijiajia.channelcore.entity.webvo.defaults.ContractUrlRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendTrialRequest;
import cn.caijiajia.channelcore.enums.Indicator;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.bo.lend.LendTrialResp;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.channelcore.utils.NumberUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

import static cn.caijiajia.channelcore.difference.skzx.constants.SkzxEquityConstants.*;

/**
 * 360数科智信借款试算转换器
 *
 * @author wuxiaoxing
 * @date 2022/10/26 18:19
 */
@HttpHandlerConvertor(routeName = SystemConstant.SKZX_ROUTENAME, routeKey = "lendTrial")
public class SkzxLendTrialConvert extends SkzxGroovyHttpConvertor {

    @Autowired
    private ConfigsUtil configsUtil;

    @Autowired
    private UserApplyWrapMapper userApplyWrapMapper;

    @Autowired
    private SkzxAgreementService skzxAgreementService;

    @Autowired
    private SkzxEquityService skzxEquityService;


    @Override
    public Request convertorToRequest(Object obj) {
        SkzxLendTrialRequest skzxLendTrialRequest = JSON.parseObject(obj.toString(), SkzxLendTrialRequest.class);
        HttpReqContextLocal.get().getArguments().put("skzxLendTrialRequest", skzxLendTrialRequest);
        ValidateUtil.validate(skzxLendTrialRequest);
        String channel = HttpReqContextLocal.getChannel();
        JSONObject channelParam = configsUtil.getChannelParam(channel);
        UserApply ua = userApplyWrapMapper.getUserApplyPassByCuid(skzxLendTrialRequest.getUserId(), channel);
        if (ua == null) {
            throw new ParamConvertException("平台授信流水号参数不合法");
        }
        return LendTrialRequest.builder()
                .amount(NumberUtil.yuan2Fen(skzxLendTrialRequest.getLoanAmt()))
                .requestNo(skzxLendTrialRequest.getLoanApplyNo())
                .stage(Integer.valueOf(skzxLendTrialRequest.getTerm()))
                .productId(channelParam.getString("productId"))
                .userId(ua.getCuid())
                .extInfo(JSON.toJSONString(skzxLendTrialRequest))
                .termUnit(2)
                .channelSupportEquityLend(Indicator.Y)
                .build();
    }

    @Override
    public Response convertToDto(Object obj) {
        LendTrialResp trialResp = (LendTrialResp) HttpReqContextLocal.getArgs().get("serviceData");
        SkzxLendTrialRequest skzxLendTrialRequest = (SkzxLendTrialRequest) HttpReqContextLocal.getArgs().get("skzxLendTrialRequest");
        UserApply ua = userApplyWrapMapper.getUserApplyPassByCuid(skzxLendTrialRequest.getUserId(), SystemConstant.SKZX_ROUTENAME);
        SkzxLendTrialResponse skzxLendTrialResponse = SkzxLendTrialResponse.builder()
                .userId(skzxLendTrialRequest.getUserId())
                .loanApplyNo(skzxLendTrialRequest.getLoanApplyNo())
                .partnerLoanNo(skzxLendTrialRequest.getLoanApplyNo())
                .result(ResultStatusEnum.SUCCESS.getCode())
//                .reasonCode()
//                .reasonMsg()
//                .lender()
//                .enhancer()
//                .enhancerUrl()
                .certificationCode("LEND_" + skzxLendTrialRequest.getLoanApplyNo())
//                .yearRate()
                .rateType("0")
                .agreementList(Lists.newArrayList(buildAgreement(skzxLendTrialRequest, ua)))
                .planInfoList(buildPlanInfoList(skzxLendTrialRequest, trialResp))
                .build();

        // 设置支持模式
        String supportModel = getSupportModel(trialResp);
        skzxLendTrialResponse.setSupportModel(supportModel);

        // 无权益时，直接返回
        if (SUPPORT_MODEL_OP.equals(supportModel)) {
            return skzxLendTrialResponse;
        }

        // 权益信息
        skzxLendTrialResponse.setMemBenefits(buildMemBenefits(trialResp));

        // 24%+权益的还款计划
        List<PlanInfo> benPlanInfoList = buildBenPlanInfoList(skzxLendTrialRequest.getLoanApplyNo(), trialResp);
        if (CollectionUtils.isNotEmpty(benPlanInfoList)) {
            skzxLendTrialResponse.setBenPlanInfoList(benPlanInfoList);
            skzxLendTrialResponse.setBenLoanYearRate(EQUITY_BEN_LOAN_YEAR_RATE);
        }

        // 权益扣费计划
        List<ServiceFeePlanInfo> serviceFeePlanInfoList = buildServiceFeePlanInfoList(skzxLendTrialRequest.getLoanApplyNo(), trialResp);
        if (CollectionUtils.isNotEmpty(serviceFeePlanInfoList)) {
            skzxLendTrialResponse.setServiceFeePlanInfoList(serviceFeePlanInfoList);
        }

        return skzxLendTrialResponse;
    }

    private Agreement buildAgreement(SkzxLendTrialRequest skzxLendTrialRequest, UserApply ua) {
        return skzxAgreementService.buildAgreement(ContractUrlRequest.builder()
                .contractPage(2)
                .term(Integer.parseInt(skzxLendTrialRequest.getTerm()))
                .amount(Integer.parseInt(skzxLendTrialRequest.getLoanAmt()) * 100)
                .uid(ua.getUid())
                .termUnit(2)
                .userId(ua.getCuid())
                .build());
    }

    private List<PlanInfo> buildPlanInfoList(SkzxLendTrialRequest skzxLendTrialRequest, LendTrialResp trialResp) {
        List<PlanInfo> planInfoList = Lists.newArrayList();
        trialResp.getPlanResps().forEach(e -> {
                    String startDate = DateUtil.convert2Str(new Date(), DateUtil.NYR);
                    if (1 != e.getPeriod()) {
                        LendTrialResp.PlanResp planInfo = trialResp.getPlanResps().stream().filter(e1 -> e.getPeriod() - 1 == e1.getPeriod()).findFirst().orElse(null);
                        if (Objects.nonNull(planInfo)) {
                            startDate = DateUtil.convert2Str(new Date(planInfo.getRepaymentDate()), DateUtil.SECOND_DATE_FORMAT);
                        }
                    }
                    PlanInfo planInfo = PlanInfo.builder()
                            .planNo(skzxLendTrialRequest.getLoanApplyNo() + "_" + e.getPeriod())
                            .term(e.getPeriod().toString())
                            .startDate(startDate)
                            .dueDate(DateUtil.convert2Str(new Date(e.getRepaymentDate()), DateUtil.NYR))
                            .planStatus(PlanStatusEnum.NORMAL.getCode())
                            .prinAmt(NumberUtil.fen2Yuan(e.getPrincipal()))
                            .intAmt(NumberUtil.fen2Yuan(e.getFee()))
                            .guaranteeAmt(NumberUtil.fen2Yuan(e.getWarrantyFee()))
                            .otherAmt(NumberUtil.fen2Yuan(e.getAmcFee()))
                            .graceDate(DateUtil.convert2Str(new Date(e.getRepaymentDate()), DateUtil.NYR))
                            .build();
                    planInfoList.add(planInfo);
                }
        );
        return planInfoList;
    }


    private String getSupportModel(LendTrialResp trialResp) {
        if (trialResp == null) {
            return null;
        }
        return trialResp.getEquityLendTrialInfo() != null
                && trialResp.getEquityLendTrialInfo().getLendTrialInfo() != null
                && trialResp.getEquityLendTrialInfo().getEquityInfo() != null
                ? SUPPORT_MODEL_BP : SUPPORT_MODEL_OP;
    }

    private MemBenefits buildMemBenefits(LendTrialResp trialResp) {
        if (trialResp == null
                || trialResp.getEquityLendTrialInfo() == null
                || trialResp.getEquityLendTrialInfo().getEquityInfo() == null) {
            return null;
        }
        EquityInfoVO equityInfo = trialResp.getEquityLendTrialInfo().getEquityInfo();

        EquityOrderInfoVO equityOrderInfoVO = new EquityOrderInfoVO();
        equityOrderInfoVO.setEquityInfo(equityInfo);

        return skzxEquityService.buildMemBenefits(null, equityOrderInfoVO);
    }

    private List<PlanInfo> buildBenPlanInfoList(String loanApplyNo, LendTrialResp trialResp) {
        if (trialResp == null
                || trialResp.getEquityLendTrialInfo() == null
                || trialResp.getEquityLendTrialInfo().getLendTrialInfo() == null) {
            return new ArrayList<>();
        }
        LendTrialVO lendTrialInfo = trialResp.getEquityLendTrialInfo().getLendTrialInfo();
        if (CollectionUtils.isEmpty(lendTrialInfo.getRepayPlanList())) {
            return new ArrayList<>();
        }

        Map<Integer, LendTrialVO.RepayPlan> stageNoMap = lendTrialInfo.getRepayPlanList().stream()
                .collect(Collectors.toMap(LendTrialVO.RepayPlan::getStageNo, Function.identity()));

        List<PlanInfo> planInfoList = Lists.newArrayList();
        lendTrialInfo.getRepayPlanList().forEach(e -> {
                    String startDate = DateUtil.convert2Str(new Date(), DateUtil.NYR);
                    if (1 != e.getStageNo()) {
                        LendTrialVO.RepayPlan planInfo = stageNoMap.get(e.getStageNo() - 1);
                        if (Objects.nonNull(planInfo)) {
                            startDate = DateUtil.convert2Str(new Date(planInfo.getDueDate()), DateUtil.SECOND_DATE_FORMAT);
                        }
                    }
                    PlanInfo planInfo = PlanInfo.builder()
                            .planNo(loanApplyNo + "_" + e.getStageNo())
                            .term(e.getStageNo().toString())
                            .startDate(startDate)
                            .dueDate(DateUtil.convert2Str(new Date(e.getDueDate()), DateUtil.NYR))
                            .planStatus(PlanStatusEnum.NORMAL.getCode())
                            .prinAmt(NumberUtil.fen2Yuan(e.getPrincipal()))
                            .intAmt(NumberUtil.fen2Yuan(e.getFee()))
                            .guaranteeAmt(NumberUtil.fen2Yuan(e.getWarrantyFee()))
                            .graceDate(DateUtil.convert2Str(new Date(e.getDueDate()), DateUtil.NYR))
                            .build();
                    planInfoList.add(planInfo);
                }
        );
        return planInfoList;
    }

    private List<ServiceFeePlanInfo> buildServiceFeePlanInfoList(String loanApplyNo, LendTrialResp trialResp) {
        if (trialResp == null
                || trialResp.getEquityLendTrialInfo() == null
                || trialResp.getEquityLendTrialInfo().getEquityInfo() == null) {
            return Collections.emptyList();
        }
        EquityInfoVO equityInfoVO = trialResp.getEquityLendTrialInfo().getEquityInfo();
        List<ServiceFeePlanInfo> serviceFeePlanInfoList = new ArrayList<>();
        // 权益包价格
        String amount = equityInfoVO.getAmount() == null ? null : NumberUtil.fen2Yuan(equityInfoVO.getAmount());
        ServiceFeePlanInfo serviceFeePlanInfo = ServiceFeePlanInfo.builder()
                .planNo(loanApplyNo)
                .term("1")
                .startDate(DateUtil.convert2Str(new Date(), DateUtil.SECOND_DATE_FORMAT))
                .dueDate(DateUtil.convert2Str(new Date(), DateUtil.SECOND_DATE_FORMAT))
                // 0-未结清 2-结清
                .planStatus("0")
                .serviceFeeAmt(amount)
                .actServiceFeeAmt("0")
                .build();
        serviceFeePlanInfoList.add(serviceFeePlanInfo);
        return serviceFeePlanInfoList;
    }

    @Override
    public Response exceptionConvert(Throwable throwable) {
        SkzxLendTrialRequest skzxLendTrialRequest = (SkzxLendTrialRequest) HttpReqContextLocal.getArgs().get("skzxLendTrialRequest");
        return SkzxLendTrialResponse.builder()
                .userId(skzxLendTrialRequest.getUserId())
                .loanApplyNo(skzxLendTrialRequest.getLoanApplyNo())
                .result(ResultStatusEnum.FAIL.getCode())
                .reasonCode(ReasonCodeEnum.REJECT.getCode())
                .reasonMsg(throwable.getMessage())
                .certificationCode("LEND_" + skzxLendTrialRequest.getLoanApplyNo())
                .build();
    }
}
