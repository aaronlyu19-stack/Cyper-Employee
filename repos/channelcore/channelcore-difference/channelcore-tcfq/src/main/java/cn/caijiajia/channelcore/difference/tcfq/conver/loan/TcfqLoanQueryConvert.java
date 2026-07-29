package cn.caijiajia.channelcore.difference.tcfq.conver.loan;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.difference.tcfq.conver.TcfqGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.tcfq.entity.webvo.loan.TcfqLoanQueryRequest;
import cn.caijiajia.channelcore.difference.tcfq.entity.webvo.loan.TcfqLoanQueryResponse;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import com.alibaba.fastjson.JSON;

/**
 * @author wuxiaoxing
 * @date 2022/11/7 16:25
 */
@HttpHandlerConvertor(routeName = SystemConstant.TCFQ_ROUTENAME, routeKey = "loanQuery")
public class TcfqLoanQueryConvert extends TcfqGroovyHttpConvertor {
    @Override
    public Request convertorToRequest(Object obj) {
        TcfqLoanQueryRequest request = JSON
                .parseObject(obj.toString(), TcfqLoanQueryRequest.class);
        ValidateUtil.validate(request);
        return request;
    }

    @Override
    public Response convertToDto(Object obj) {
        return (TcfqLoanQueryResponse) obj;
    }
}
