package cn.caijiajia.channelcore.difference.tckj.conver.loan;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.difference.tckj.conver.TckjGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.tckj.entity.webvo.loan.TckjLoanQueryRequest;
import cn.caijiajia.channelcore.difference.tckj.entity.webvo.loan.TckjLoanQueryResponse;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import com.alibaba.fastjson.JSON;

/**
 * @author wuxiaoxing
 * @date 2022/11/7 16:25
 */
@HttpHandlerConvertor(routeName = SystemConstant.TCKJ_ROUTENAME, routeKey = "loanQuery")
public class TckjLoanQueryConvert extends TckjGroovyHttpConvertor {
    @Override
    public Request convertorToRequest(Object obj) {
        TckjLoanQueryRequest request = JSON
                .parseObject(obj.toString(), TckjLoanQueryRequest.class);
        ValidateUtil.validate(request);
        return request;
    }

    @Override
    public Response convertToDto(Object obj) {
        return (TckjLoanQueryResponse)obj;
    }
}
