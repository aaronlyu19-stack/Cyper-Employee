package cn.caijiajia.channelcore.difference.fql.conver.lend;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.difference.fql.conver.FqlGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.fql.entity.webvo.lend.FqlLendOrderListRequest;
import cn.caijiajia.channelcore.difference.fql.entity.webvo.lend.FqlLendOrderListResponse;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import com.alibaba.fastjson.JSON;

/**
 * @author wuxiaoxing
 * @date 2022/12/13 10:10
 */
@HttpHandlerConvertor(routeName = SystemConstant.FQL_ROUTENAME, routeKey = "lendOrderList")
public class FqlLendOrderListConvert extends FqlGroovyHttpConvertor {

    @Override
    public Request convertorToRequest(Object obj) {
        FqlLendOrderListRequest fqlLendOrderListRequest = JSON.parseObject(obj.toString(), FqlLendOrderListRequest.class);
        ValidateUtil.validate(fqlLendOrderListRequest);
        return fqlLendOrderListRequest;
    }

    @Override
    public Response convertToDto(Object obj) {
        return (FqlLendOrderListResponse)obj;
    }



}