package cn.caijiajia.channelcore.difference.yqg.service.lend;

import cn.caijiajia.channelcore.config.service.difference.IConvertService;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.difference.yqg.constants.YqgMethods;
import cn.caijiajia.channelcore.difference.yqg.constants.YqgResponseEnum;
import cn.caijiajia.channelcore.difference.yqg.constants.lend.YqgLoanType;
import cn.caijiajia.channelcore.difference.yqg.entity.Lend.YqgLendSubmitResponse;
import cn.caijiajia.channelcore.difference.yqg.entity.YqgResponse;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendSubmitRequest;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.Indicator;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import com.alibaba.fastjson.JSONPath;
import org.springframework.stereotype.Service;


/**
 * @author wuxiaoxing
 * @date 2023/5/23 13:46
 */
@Service
public class YqgLendSubmitConvertServiceImpl implements IConvertService {


    @Override
    public String scene() {
        return YqgMethods.LOAN_CONFIRM.getRouteKey();
    }

    @Override
    public Request convertorToRequest(Object req, RestFulRequestBody requestBody) {
        LendSubmitRequest lendSubmitRequest = (LendSubmitRequest) requestBody;
        Integer type = JSONPath.read(req.toString(), "$.data.loan_pricing_type", Integer.class);
        if (type != null && type.equals(YqgLoanType.EQUITY.getCode())) {
            lendSubmitRequest.setChooseEquityLend(Indicator.Y);
            lendSubmitRequest.setChannelEquityOrderNo(JSONPath.read(req.toString(), "$.data.right_info.right_no", String.class));
        }
        return requestBody;
    }

    @Override
    public Object convertToDto(DefaultResponseBody responseBody, Object resp, Request request) {
        LendSubmitRequest lendSubmitRequest = (LendSubmitRequest) request;
        return YqgLendSubmitResponse.builder()
                .agencyOrderNo(lendSubmitRequest.getThirdOrderNo())
                .build();
    }

    @Override
    public Response exceptionConvert(Throwable throwable, Request request) {
        if (throwable instanceof ServiceException) {
            ServiceException ex = (ServiceException) throwable;
            String errorCode = ex.getErrorCode();
            if (ChannelBusinessErrorEnum.BIND_CARD_NEED_SIGN.getCode().equals(errorCode)) {
                String seqNo = (String) HttpReqContextLocal.get().getArguments().get("seqNo");
                LendSubmitRequest lendSubmitRequest = (LendSubmitRequest) request;
                return YqgLendSubmitResponse.builder()
                       .codeVerifyNo(seqNo)
                       .agencyOrderNo(lendSubmitRequest.getThirdOrderNo())
                       .build();
            }
        }
        return YqgResponse.builder().code(YqgResponseEnum.LEND_ERROR_CODE.getCode()).message(throwable.getMessage()).build();
    }

    @Override
    public String channel() {
        return SystemConstant.YQG_ROUTENAME;
    }
}
