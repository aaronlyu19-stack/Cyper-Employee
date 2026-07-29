package cn.caijiajia.channelcore.difference.fql.conver.contract;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.difference.fql.conver.FqlGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.fql.entity.webvo.contract.FqlCreditSignRequest;
import cn.caijiajia.channelcore.difference.fql.entity.webvo.contract.FqlSignResponse;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import com.alibaba.fastjson.JSON;

/**
 * @author wuxiaoxing
 * @date 2022/12/13 10:10
 */
@HttpHandlerConvertor(routeName = SystemConstant.FQL_ROUTENAME, routeKey = "creditSign")
public class FqlCreditSignConvert extends FqlGroovyHttpConvertor {

    @Override
    public Request convertorToRequest(Object obj) {
        FqlCreditSignRequest fqlCreditSignRequest = JSON.parseObject(obj.toString(), FqlCreditSignRequest.class);
        ValidateUtil.validate(fqlCreditSignRequest);
        return fqlCreditSignRequest;
    }

    @Override
    public Response convertToDto(Object obj) {
        return (FqlSignResponse)obj;
    }


}