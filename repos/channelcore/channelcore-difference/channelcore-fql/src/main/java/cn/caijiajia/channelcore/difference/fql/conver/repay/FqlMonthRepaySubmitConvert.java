package cn.caijiajia.channelcore.difference.fql.conver.repay;

import cn.caijiajia.channelcore.difference.fql.conver.FqlGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.fql.entity.webvo.repay.FqlMonthRepaySubmitRequest;
import cn.caijiajia.channelcore.difference.fql.entity.webvo.repay.FqlRepaySubmitResponse;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import com.alibaba.fastjson.JSON;

import static cn.caijiajia.channelcore.constants.SystemConstant.FQL_ROUTENAME;

/**
 *
 * @author wangtaotao
 */
@HttpHandlerConvertor(routeName = FQL_ROUTENAME, routeKey = "monthRepaySubmit")
public class FqlMonthRepaySubmitConvert extends FqlGroovyHttpConvertor {

    @Override
    public Request convertorToRequest(Object obj) {
        FqlMonthRepaySubmitRequest fqlMonthRepaySubmitRequest = JSON.parseObject(obj.toString(), FqlMonthRepaySubmitRequest.class);
        ValidateUtil.validate(fqlMonthRepaySubmitRequest);
        HttpReqContextLocal.getArgs().put("fqlMonthRepaySubmitRequest", fqlMonthRepaySubmitRequest);
        return fqlMonthRepaySubmitRequest;
    }

    @Override
    public Response convertToDto(Object obj) {
        FqlMonthRepaySubmitRequest fqlMonthRepayRequest= (FqlMonthRepaySubmitRequest) HttpReqContextLocal.getArgs().get("fqlMonthRepaySubmitRequest");
        return FqlRepaySubmitResponse.builder().partnerTransId("H"+fqlMonthRepayRequest.getFqlTransId()).build();
    }

}
