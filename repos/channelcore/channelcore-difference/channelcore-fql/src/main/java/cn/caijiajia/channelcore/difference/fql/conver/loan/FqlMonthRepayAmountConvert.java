package cn.caijiajia.channelcore.difference.fql.conver.loan;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.difference.fql.conver.FqlGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.fql.entity.webvo.loan.FqlMonthRepayAmountRequest;
import cn.caijiajia.channelcore.difference.fql.entity.webvo.loan.FqlMonthRepayAmountResponse;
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
@HttpHandlerConvertor(routeName = SystemConstant.FQL_ROUTENAME, routeKey = "monthRepayAmount")
public class FqlMonthRepayAmountConvert extends FqlGroovyHttpConvertor {

    @Override
    public Request convertorToRequest(Object obj) {
        FqlMonthRepayAmountRequest fqlMonthRepayAmountRequest = JSON.parseObject(obj.toString(), FqlMonthRepayAmountRequest.class);
        ValidateUtil.validate(fqlMonthRepayAmountRequest);
        return fqlMonthRepayAmountRequest;
    }

    @Override
    public Response convertToDto(Object obj) {
        return (FqlMonthRepayAmountResponse) obj;
    }

}
