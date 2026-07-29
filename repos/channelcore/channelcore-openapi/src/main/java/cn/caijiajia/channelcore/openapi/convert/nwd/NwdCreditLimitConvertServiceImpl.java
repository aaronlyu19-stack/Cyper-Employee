package cn.caijiajia.channelcore.openapi.convert.nwd;

import cn.caijiajia.channelcore.config.constants.RouteKey;
import cn.caijiajia.channelcore.config.service.difference.IConvertService;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.constants.enums.AccountStatusEnum;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditLimitRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditLimitResponse;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.openapi.constant.nwd.NwdQuotaStatus;
import cn.caijiajia.channelcore.openapi.entity.nwd.NwdCreditLimitResponse;
import cn.caijiajia.channelcore.service.consts.CreditStatusEnum;
import cn.caijiajia.riskaccountengine.common.resp.BlockCodeQueryResp;
import cn.caijiajia.riskaccountengine.feignclient.BlockCodeFeignClient;
import com.alibaba.fastjson.JSONPath;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Objects;


/**
 * <pre>
 * 你我贷额度查询
 * </pre>
 */
@Slf4j
@Service
public class NwdCreditLimitConvertServiceImpl extends NwdBaseConvertService<NwdCreditLimitResponse> implements IConvertService {

    @Autowired
    private BlockCodeFeignClient blockCodeFeignClient;
    @Autowired
    private UserApplyWrapMapper userApplyWrapMapper;

    @Override
    public String scene() {
        return RouteKey.CREDIT_LIMIT;
    }

    @Override
    public Request convertorToRequest(Object req, RestFulRequestBody requestBody) {
        CreditLimitRequest creditLimitRequest = (CreditLimitRequest)requestBody;
        UserApply ua = userApplyWrapMapper.getUserApplyBySerial(((CreditLimitRequest) requestBody).getApplyNo(), channel());
        if (Objects.isNull(ua)) {
            log.warn("授信查询serial:{} 不存在..", creditLimitRequest.getApplyNo());
            throw new ServiceException(ChannelBusinessErrorEnum.CREDIT_NOT_EXIST.getCode(),
                    ChannelBusinessErrorEnum.CREDIT_NOT_EXIST.getMsg());
        }
        if (!CreditStatusEnum.isAccepted(ua.getStatus())) {
            throw new ServiceException(ChannelBusinessErrorEnum.CREDIT_NOT_PASS.getCode(),
                    ChannelBusinessErrorEnum.CREDIT_NOT_PASS.getMsg());
        }
        return requestBody;
    }

    @Override
    public Object convertToDto(DefaultResponseBody responseBody, Object resp, Request request) {
        CreditLimitResponse creditLimitResponse = (CreditLimitResponse) responseBody;
        JSONPath.set(resp, "$.payload.status", NwdQuotaStatus.NORMAL.getCode());

        //校验管制
        List<BlockCodeQueryResp> blockCodeQueryResps = blockCodeFeignClient.listBlockCodes(creditLimitResponse.getUid(), null, null);
        if (CollectionUtils.isNotEmpty(blockCodeQueryResps)) {
            JSONPath.set(resp, "$.payload.status", NwdQuotaStatus.FROZEN.getCode());
        }
        // 额度失效
        if (Objects.nonNull(creditLimitResponse.getAccoExpireDate()) && creditLimitResponse.getAccoExpireDate().before(new Date())) {
            JSONPath.set(resp, "$.payload.status", NwdQuotaStatus.INACTIVE.getCode());
        }
        // 账户状态异常
        final String accountStatus = creditLimitResponse.getAccountStatus();
        if (StringUtils.isNotBlank(accountStatus)) {
            if (AccountStatusEnum.BLOCKED.name().equals(accountStatus)
                    || AccountStatusEnum.FROZEN.name().equals(accountStatus)) {
                JSONPath.set(resp, "$.payload.status", NwdQuotaStatus.FROZEN.getCode());
            }
        }
        return resp;
    }

    @Override
    public Response exceptionConvert(Throwable throwable, Request request) {
        if (throwable instanceof ServiceException) {
            ServiceException se = (ServiceException) throwable;
            // 服务降级,统一返回额度失效,可重新进件
            if (ChannelBusinessErrorEnum.SERVICE_DEGRADATION.getCode().equals(se.getErrorCode())) {
                final NwdCreditLimitResponse creditLimitResponse = NwdCreditLimitResponse.builder().status(NwdQuotaStatus.INACTIVE.getCode()).build();
                return super.success(creditLimitResponse);
            }
        }
        return null;
    }

    @Override
    public String channel() {
        return SystemConstant.NWD_ROUTENAME;
    }
}
