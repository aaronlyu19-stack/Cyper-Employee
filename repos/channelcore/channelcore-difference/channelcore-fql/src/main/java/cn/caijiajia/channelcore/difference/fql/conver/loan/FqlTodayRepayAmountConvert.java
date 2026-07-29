package cn.caijiajia.channelcore.difference.fql.conver.loan;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.difference.fql.conver.FqlGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.fql.entity.webvo.loan.FqlTodayRepayAmountRequest;
import cn.caijiajia.channelcore.difference.fql.entity.webvo.loan.FqlTodayRepayAmountResponse;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import com.alibaba.fastjson.JSON;

/**
 * 还款计划查询
 *
 * @author wangtaotao
 */
@HttpHandlerConvertor(routeName = SystemConstant.FQL_ROUTENAME, routeKey = "todayRepayAmount")
public class FqlTodayRepayAmountConvert extends FqlGroovyHttpConvertor {

    @Override
    public Request convertorToRequest(Object obj) {
        FqlTodayRepayAmountRequest fqlTodayRepayAmountRequest = JSON.parseObject(obj.toString(), FqlTodayRepayAmountRequest.class);
        ValidateUtil.validate(fqlTodayRepayAmountRequest);
        return fqlTodayRepayAmountRequest;
    }

    @Override
    public Response convertToDto(Object obj) {
        return (FqlTodayRepayAmountResponse) obj;
    }

}
