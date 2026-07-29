package cn.caijiajia.channelcore.openapi.convert.nwd;

import cn.caijiajia.channelcore.config.constants.RouteKey;
import cn.caijiajia.channelcore.config.exception.ParamCheckException;
import cn.caijiajia.channelcore.config.service.difference.IConvertService;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendOrderWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendSubmitRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendTrialRequest;
import cn.caijiajia.channelcore.enums.Indicator;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.openapi.constant.nwd.NwdLendSubmitStatus;
import cn.caijiajia.channelcore.openapi.constant.nwd.NwdLoanStatus;
import cn.caijiajia.channelcore.openapi.constant.nwd.NwdResCode;
import cn.caijiajia.channelcore.openapi.entity.nwd.NwdLendSubmitResponse;
import com.alibaba.fastjson.JSONPath;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * <pre>
 * 你我贷用户借款提交
 * </pre>
 */
@Service("nwdLendSubmitConvertServiceImpl")
public class NwdLendSubmitConvertServiceImpl extends NwdBaseConvertService<NwdLendSubmitResponse> implements IConvertService {

    @Autowired
    private LendOrderWrapMapper lendOrderWrapMapper;
    @Override
    public String scene() {
        return RouteKey.LEND_SUBMIT;
    }

    @Override
    public Request convertorToRequest(Object req, RestFulRequestBody requestBody) {
        LendSubmitRequest request = (LendSubmitRequest) requestBody;
        Boolean benefitChecked = JSONPath.read(req.toString(), "$.data.benefitChecked", Boolean.class);
        if (benefitChecked != null && benefitChecked) {
            request.setChooseEquityLend(Indicator.Y);
            request.setChannelEquityOrderNo(JSONPath.read(req.toString(), "$.data.benefitOrderId", String.class));
        }
        return request;
    }

    @Override
    public Object convertToDto(DefaultResponseBody responseBody, Object resp, Request request) {
        NwdLendSubmitResponse lendSubmitResponse = NwdLendSubmitResponse.builder().status(NwdLendSubmitStatus.SUCCESS.getCode()).build();

        String channel = (String) HttpReqContextLocal.getArgs().get(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME);
        LendSubmitRequest lendSubmitRequest = (LendSubmitRequest) request;
        List<LendOrder> lendOrders = lendOrderWrapMapper.queryLendSuccessOrdersByCuidAndChannel(lendSubmitRequest.getUserId(), channel);
        Integer loanStatus = NwdLoanStatus.FIRST_LOAN.getCode();
        if(CollectionUtils.isNotEmpty(lendOrders)){
            List<LendOrder> lendSuccessOrders = lendOrders.stream().filter(e -> !e.getSerial().equals(lendSubmitRequest.getThirdOrderNo())).collect(Collectors.toList());
            if(CollectionUtils.isNotEmpty(lendSuccessOrders)){
                loanStatus = NwdLoanStatus.OLD_LOAN.getCode();
            }
        }
        lendSubmitResponse.setLoanStatus(loanStatus);
        return super.success(lendSubmitResponse);
    }

    @Override
    public Response exceptionConvert(Throwable throwable, Request request) {
        if (throwable instanceof ParamCheckException) {
            ParamCheckException ex = (ParamCheckException) throwable;
            return super.error(NwdResCode.PARAM_ERROR, ex.getErrorMessage());
        }
        if (throwable instanceof ServiceException || throwable instanceof BizException) {
            NwdLendSubmitResponse lendSubmitResponse = NwdLendSubmitResponse.builder().status(NwdLendSubmitStatus.FAILED.getCode()).build();
            return super.success(lendSubmitResponse);
        }
        return null;
    }

    @Override
    public String channel() {
        return SystemConstant.NWD_ROUTENAME;
    }
}
