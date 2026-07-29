package cn.caijiajia.channelcore.openapi.convert.lxj;

import cn.caijiajia.accountbalance.common.constant.AccountStatusEnum;
import cn.caijiajia.channelcore.config.constants.RouteKey;
import cn.caijiajia.channelcore.config.exception.ParamCheckException;
import cn.caijiajia.channelcore.config.service.difference.IConvertService;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditLimitResponse;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.openapi.constant.lxj.LxjLimitStatus;
import cn.caijiajia.channelcore.openapi.constant.lxj.LxjResponseCode;
import cn.caijiajia.channelcore.openapi.entity.lxj.LXJSubmitResponse;
import cn.caijiajia.riskaccountengine.common.resp.BlockCodeQueryResp;
import cn.caijiajia.riskaccountengine.feignclient.BlockCodeFeignClient;
import com.alibaba.fastjson.JSONPath;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;


/**
 * <pre>
 * 乐享借用户信息查询
 * </pre>
 */
@Service
public class LxjCreditLimitConvertServiceImpl implements IConvertService {

    @Autowired
    private BlockCodeFeignClient blockCodeFeignClient;

    @Override
    public String scene() {
        return RouteKey.CREDIT_LIMIT;
    }

    @Override
    public Request convertorToRequest(Object req, RestFulRequestBody requestBody) {
        return requestBody;
    }

    @Override
    public Object convertToDto(DefaultResponseBody responseBody, Object resp, Request request) {
        CreditLimitResponse creditLimitResponse = (CreditLimitResponse) responseBody;

        List<BlockCodeQueryResp> blockCodeQueryResps = blockCodeFeignClient.listBlockCodes(creditLimitResponse.getUid(), null, null);

        //校验管制
        if (CollectionUtils.isNotEmpty(blockCodeQueryResps)) {
            BigDecimal zero = new BigDecimal(0).setScale(2);
            JSONPath.set(resp, "$.content.bizData.status", LxjLimitStatus.NORMAL.getCode());
            JSONPath.set(resp, "$.content.bizData.availableAmt", zero);
            JSONPath.set(resp, "$.content.bizData.maxAvailableAmt", zero);
            JSONPath.set(resp, "$.content.bizData.minAvailableAmt", zero);
        }
        //校验账户状态
        if (!AccountStatusEnum.ACTIVE.name().equals(creditLimitResponse.getAccountStatus()) ||
                (Objects.isNull(creditLimitResponse.getAccoExpireDate()) && creditLimitResponse.getAccoExpireDate().before(new Date()))) {
            JSONPath.set(resp, "$.content.bizData.status", LxjLimitStatus.EXPIRED.getCode());
        }
        return resp;
    }

    @Override
    public Response exceptionConvert(Throwable throwable, Request request) {
        LXJSubmitResponse.Data data = LXJSubmitResponse.Data.builder().code(LxjResponseCode.OK.getCode()).msg(throwable.getMessage()).bizData(null).build();
        if (throwable instanceof ServiceException) {
            data.setCode(LxjResponseCode.PARAM_ERROR.getCode());
        } else if(throwable instanceof ParamCheckException){
            data.setCode(LxjResponseCode.PARAM_ERROR.getCode());
        }
        LXJSubmitResponse response = LXJSubmitResponse.builder().timestamp(System.currentTimeMillis()).content(data).build();
        return response;
    }


    @Override
    public String channel() {
        return SystemConstant.LXJ_ROUTENAME;
    }
}
