package cn.caijiajia.channelcore.difference.aqy.conver.loan;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.difference.aqy.conver.AqyGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.aqy.entity.webvo.loan.AqyLoanQueryRequest;
import cn.caijiajia.channelcore.difference.aqy.entity.webvo.loan.AqyLoanQueryResponse;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import com.alibaba.fastjson.JSON;

/**
 * @author wuxiaoxing
 * @date 2022/11/7 16:25
 */
@HttpHandlerConvertor(routeName = SystemConstant.AQY_ROUTENAME, routeKey = "loanQuery")
public class AqyLoanQueryConvert extends AqyGroovyHttpConvertor {
    @Override
    public Request convertorToRequest(Object obj) {
        AqyLoanQueryRequest request = JSON
                .parseObject(obj.toString(), AqyLoanQueryRequest.class);
        ValidateUtil.validate(request);
        return request;
    }

    @Override
    public Response convertToDto(Object obj) {
        return (AqyLoanQueryResponse) obj;
    }
}
