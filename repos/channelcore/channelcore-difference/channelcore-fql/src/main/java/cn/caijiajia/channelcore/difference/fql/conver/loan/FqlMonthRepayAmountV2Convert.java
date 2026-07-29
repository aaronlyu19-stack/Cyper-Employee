package cn.caijiajia.channelcore.difference.fql.conver.loan;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.difference.fql.conver.FqlGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.fql.entity.webvo.loan.FqlMonthRepayAmountRequest;
import cn.caijiajia.channelcore.difference.fql.entity.webvo.loan.FqlMonthRepayAmountV2Response;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.exception.TerminationException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import com.alibaba.fastjson.JSON;

/**
 * 查询月账单V2
 *
 * @author wangtaotao
 */
@HttpHandlerConvertor(routeName = SystemConstant.FQL_ROUTENAME, routeKey = "monthRepayAmountV2")
public class FqlMonthRepayAmountV2Convert extends FqlGroovyHttpConvertor {

    @Override
    public Request convertorToRequest(Object obj) {
        FqlMonthRepayAmountRequest fqlMonthRepayAmountRequest = JSON.parseObject(obj.toString(), FqlMonthRepayAmountRequest.class);
        ValidateUtil.validate(fqlMonthRepayAmountRequest);
        return fqlMonthRepayAmountRequest;
    }

    @Override
    public Response convertToDto(Object obj) {
        return (FqlMonthRepayAmountV2Response) obj;
    }

    @Override
    public Response exceptionConvert(Throwable throwable) {
        String code = RespChannelCoreCode.STATUS_500.getCode();
        String msg = RespChannelCoreCode.STATUS_500.getMsg();
        if (throwable instanceof BizException) {
            BizException ex = (BizException) throwable;
            code = ex.getErrorCode();
            msg = ex.getErrorMessage();
        }
        if (throwable instanceof ServiceException) {
            ServiceException ex = (ServiceException) throwable;
            code = ex.getErrorCode();
            msg = ex.getErrorMessage();
        }
        if (throwable instanceof TerminationException) {
            TerminationException ex = (TerminationException) throwable;
            msg = ex.getMessage();
        }
        FqlMonthRepayAmountV2Response monthRepayAmountV2Response = new FqlMonthRepayAmountV2Response();
        monthRepayAmountV2Response.setCode(code);
        monthRepayAmountV2Response.setMsg(msg);
        return monthRepayAmountV2Response;
    }
}
