package cn.caijiajia.channelcore.openapi.convert.ksqb.credit;

import cn.caijiajia.channelcore.config.constants.RouteKey;
import cn.caijiajia.channelcore.config.service.difference.IConvertService;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfoClosed;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditLimitResponse;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.integration.http.feign.user.UserFeignClient;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.openapi.constant.ksqb.KsqbCreditContractState;
import cn.caijiajia.channelcore.openapi.constant.ksqb.KsqbRespCode;
import cn.caijiajia.channelcore.openapi.entity.ksqb.KsqbCreditLimittResponse;
import cn.caijiajia.channelcore.openapi.entity.ksqb.KsqbResponse;
import cn.caijiajia.channelcore.service.common.user.UserInfoHelper;
import cn.caijiajia.channelcore.service.consts.CreditStatusEnum;
import cn.caijiajia.user.common.constant.Meta;
import cn.caijiajia.user.common.resp.UserVo;
import com.alibaba.fastjson.JSONPath;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


import java.util.Comparator;
import java.util.Objects;
import java.util.function.Function;

import static cn.caijiajia.channelcore.constants.ChannelParamConstants.CLOSED_USER_INFO;


/**
 * 授信额度查询
 *
 * @author wangtaotao
 * @date 2023/5/22
 */
@Service
public class KsqbCreditLimitConvertServiceImpl implements IConvertService {
    private static final String CONTEXT_USERINFO = "creditLimitHandlerService_request_context_userinfo";
    @Override
    public String scene() {
        return RouteKey.CREDIT_LIMIT;
    }

    @Autowired
    private UserFeignClient userFeignClient;
    @Autowired
    private UserInfoHelper userInfoHelper;

    @Override
    public Request convertorToRequest(Object req, RestFulRequestBody requestBody) {
        return requestBody;
    }

    /**
     * 将信用额度响应体转换为DTO（数据传输对象）。
     * 此方法会尝试从信用额度响应体中提取年费率信息，并将其设置到响应对象中的特定路径。
     *
     * @param responseBody 信用额度的默认响应体，包含费用率信息列表。
     * @param resp         原始响应对象，年费率信息将被设置到这个对象中。
     * @param request      请求对象，当前方法不直接使用该参数，但可能会在后续扩展中使用。
     * @return 修改后的响应对象，其中可能已经包含了设置好的年费率信息。
     */
    @Override
    public Object convertToDto(DefaultResponseBody responseBody, Object resp, Request request) {
        // 将响应体强制转换为信用额度响应体
        CreditLimitResponse creditLimitResponse = (CreditLimitResponse) responseBody;

        // 从费用率信息列表中提取最小的年费率
        Float annualFeeRate = creditLimitResponse.getFeeRateInfoList().stream()
                .map(CreditLimitResponse.FeeRateResp::getAnnualFeeRate)
                .min(Comparator.comparing(Function.identity())).orElse(null);
        // 如果找到了年费率，则将其设置到响应对象的指定路径
        if (Objects.nonNull(annualFeeRate)) {
            JSONPath.set(resp, "$.data.rate_list[0].loan_rate", annualFeeRate);
        }

        UserVo userVo = userFeignClient.getUserInfo(creditLimitResponse.getUid());
        if (userInfoHelper.isUserCancelled(userVo)) {
            JSONPath.set(resp, "$.data.credit_contract_state", KsqbCreditContractState.EXPIRED.name());
            if (Objects.nonNull(userVo.getUpdatedAt())) {
                JSONPath.set(resp, "$.data.expire_time", userVo.getUpdatedAt().getTime());
            }
        }

        return resp;
    }

    /**
     * 将异常转换为响应
     * 此方法用于捕获特定类型的异常，并将其转换为HTTP响应
     * 主要用于处理服务异常，特别是与账户关闭相关的错误
     *
     * @param throwable 可抛出对象，代表捕获的异常
     * @param request   来自客户端的请求对象
     * @return 返回包含错误信息的响应对象，或者在不处理的异常情况下返回null
     */
    @Override
    public Response exceptionConvert(Throwable throwable, Request request) {
        // 判断异常是否为服务异常
        if (throwable instanceof ServiceException) {
            ServiceException ex = (ServiceException) throwable;
            // 检查错误代码是否为账户关闭错误
            if (ChannelBusinessErrorEnum.ACCOUNT_CLOSED.getCode().equals(ex.getErrorCode())) {
                // 获取用户关闭信息
                UserInfoClosed userInfoClosed = (UserInfoClosed) HttpReqContextLocal.getArgs().get(CLOSED_USER_INFO);

                // 构建信用限额响应对象，反映账户关闭状态
                KsqbCreditLimittResponse ksqbCreditLimittResponse = new KsqbCreditLimittResponse()
                        .setCreditContractState(KsqbCreditContractState.EXPIRED.name())
                        .setExpireTime(userInfoClosed.getClosedAt().getTime())
                        .setCode(KsqbRespCode.SUCCESS.name())
                        .setMsg(ex.getErrorMessage());

                // 构建并返回包含信用限额响应的响应对象
                return KsqbResponse.builder()
                        .data(ksqbCreditLimittResponse)
                        .build();
            }
        }
        if(throwable instanceof BizException){
            BizException ex = (BizException) throwable;
            if (ChannelBusinessErrorEnum.CREDIT_NOT_PASS.getCode().equals(ex.getErrorCode())) {
                // 此处需要判断是否二次进件被拒绝,如果是二次进件拒绝,返回额度过期
                UserApply userApply = (UserApply) HttpReqContextLocal.getArgs().get(CONTEXT_USERINFO);

                KsqbCreditLimittResponse ksqbCreditLimittResponse = new KsqbCreditLimittResponse()
                        .setCreditContractState(KsqbCreditContractState.EXPIRED.name())
                        .setCode(KsqbRespCode.SUCCESS.name())
                        .setMsg(ex.getErrorMessage());
                if(Objects.nonNull(userApply) && CreditStatusEnum.ACCEPTED.name().equals(userApply.getStatus())){
                    ksqbCreditLimittResponse.setExpireTime(userApply.getAssetAccountExpireDate().getTime());
                    ksqbCreditLimittResponse.setCreditLimitFen(userApply.getCreditLimit().longValue());
                }

                // 构建并返回包含信用限额响应的响应对象
                return KsqbResponse.builder()
                        .data(ksqbCreditLimittResponse)
                        .build();
            }
        }
        // 如果异常类型不匹配或错误代码不匹配，则返回null
        return null;
    }


    @Override
    public String channel() {
        return SystemConstant.KSQB_ROUTENAME;
    }
}
