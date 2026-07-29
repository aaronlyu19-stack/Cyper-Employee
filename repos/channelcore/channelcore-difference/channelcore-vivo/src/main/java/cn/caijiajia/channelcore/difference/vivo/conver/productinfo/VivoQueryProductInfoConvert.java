package cn.caijiajia.channelcore.difference.vivo.conver.productinfo;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.difference.vivo.constants.VivoSystemConstant;
import cn.caijiajia.channelcore.difference.vivo.conver.VivoGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.vivo.entity.webvo.VivoResponseBody;
import cn.caijiajia.channelcore.difference.vivo.entity.webvo.productinfo.VivoQueryProductInfoRequest;
import cn.caijiajia.channelcore.difference.vivo.entity.webvo.productinfo.VivoQueryProductInfoResponse;
import cn.caijiajia.channelcore.difference.vivo.enums.RespVivoSysCode;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendCheckRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendCheckResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditResponse;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.RejectReasonEnum;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.credit.ICreditQueryService;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.ImmutableMap;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@HttpHandlerConvertor(routeName = VivoSystemConstant.RouteName_Code, routeKey = "lendCheck")
public class VivoQueryProductInfoConvert extends VivoGroovyHttpConvertor {
    @Resource
    private UserApplyWrapMapper userApplyWrapMapper;
    @Resource
    private ICreditQueryService creditQueryService;

    @Override
    public Request convertorToRequest(Object obj) {
        VivoQueryProductInfoRequest request = JSON.parseObject(obj.toString(), VivoQueryProductInfoRequest.class);
        ValidateUtil.validate(request);

        //根据orderNo查询用户信息表
        UserApply userApply = userApplyWrapMapper.getUserApplyBySerial(request.getCreditRefNo(), HttpReqContextLocal.getChannel());
        if (userApply == null) {
            throw new ServiceException(ChannelBusinessErrorEnum.CREDIT_NOT_EXIST);
        }
        HttpReqContextLocal.getArgs().put("userApply", userApply);
        LendCheckRequest lendTrialRequest = LendCheckRequest.builder()
                .uid(userApply.getUid())
                .channel(userApply.getChannel())
                .build();
        return lendTrialRequest;
    }

    @Override
    public Response convertToDto(Object obj) {
        if (!(obj instanceof LendCheckResponse)) {
            logger.error("非法的响应对象");
            throw new RuntimeException("返回的格式非法.");
        }
        LendCheckResponse response = (LendCheckResponse) obj;
        RejectReasonEnum reason = response.getReason();
        if (!response.getCanLoan()) {
            throw new ServiceException(ChannelBusinessErrorEnum.USER_LEND_ROUTE_STAGES_ERROR.getCode(),
                    reason.getDescribe());
        }
        UserApply userApply = (UserApply) HttpReqContextLocal.getArgs().get("userApply");
        //调用授信查询获取费率
        QueryCreditResponse queryCreditResponse = creditQueryService.creditQuery(userApply.getUid()
                , userApply.getChannel());

        VivoQueryProductInfoResponse productInfo = new VivoQueryProductInfoResponse();
        //从借款路由获取实时的可借期数
        List<Integer> loanTerms = response.getPeriods();
        //期数从小到大排序
        loanTerms.stream().sorted((o1,o2)->{return o1<o2?-1:1;}).collect(Collectors.toList());
        List<Float> loanRates = queryCreditResponse.getLoanRate();
        List<Integer> installTotalCnt = new ArrayList<>();
        Map<String, String> dayInterestRateMap = new HashMap<>();
        Map<String, String> monthInterestRateMap = new HashMap<>();
        Map<String, String> yearInterestRateMap = new HashMap<>();
        Map<String, String> repaymentTypeMap = ImmutableMap.of("PS001", "等额本息");
        Float yearRate = loanRates.get(loanRates.size() - 1);
        for (int i = 0; i < loanTerms.size(); i++) {
            Integer loanTerm = loanTerms.get(i);
            installTotalCnt.add(loanTerm);
            dayInterestRateMap.put(String.valueOf(loanTerm), String.format("%.6f", yearRate / 360));
            monthInterestRateMap.put(String.valueOf(loanTerm), String.format("%.6f", yearRate / 12));
            yearInterestRateMap.put(String.valueOf(loanTerm), String.format("%.6f", yearRate));
        }
        productInfo.setInstallTotalCnt(installTotalCnt);
        productInfo.setDayInterestRateMap(dayInterestRateMap);
        productInfo.setMonthInterestRateMap(monthInterestRateMap);
        productInfo.setYearInterestRateMap(yearInterestRateMap);
        productInfo.setRepaymentTypeMap(repaymentTypeMap);
        VivoResponseBody vivoResponseBody = VivoResponseBody.builder().build();
        vivoResponseBody.setData(productInfo);
        return vivoResponseBody;
    }


    @Override
    public Response exceptionConvert(Throwable throwable) {
        logger.warn("VIVO查询定价信息异常", throwable);
        if (throwable instanceof ServiceException) {
            ServiceException se = (ServiceException) throwable;
            if (ChannelBusinessErrorEnum.CREDIT_NOT_EXIST.getCode().equals(se.getErrorCode())) {
                return VivoResponseBody.failure(RespVivoSysCode.NO_ORDER_NO);
            } else if (ChannelBusinessErrorEnum.USER_NOT_EXIST.getCode().equals(se.getErrorCode())) {
                return VivoResponseBody.failure(RespVivoSysCode.USER_NOT_EXIST);
            } else {
                return VivoResponseBody.failure(RespVivoSysCode.BIZ_ERROR.getCode(), se.getErrorMessage());
            }
        } else if (throwable instanceof BizException) {
            BizException se = (BizException) throwable;
            return VivoResponseBody.failure(RespVivoSysCode.BIZ_ERROR.getCode(), se.getErrorMessage());
        } else {
            return VivoResponseBody.failure(RespVivoSysCode.BIZ_ERROR.getCode(), throwable.toString());
        }
    }

}
