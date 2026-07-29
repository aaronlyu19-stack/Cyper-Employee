package cn.caijiajia.channelcore.difference.fql.conver.credit;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.difference.fql.conver.FqlGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.fql.entity.webvo.credit.FqlQueryCreditRequest;
import cn.caijiajia.channelcore.difference.fql.entity.webvo.credit.FqlQueryCreditResponse;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import com.alibaba.fastjson.JSONObject;


/**
 * <pre>
 * 查询授信额度请求参数转换
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/10/27
 */
@HttpHandlerConvertor(routeName = SystemConstant.FQL_ROUTENAME, routeKey = "fqlCreditLimit")
public class FqlCreditLimitConvertor extends FqlGroovyHttpConvertor {

    @Override
    public Request convertorToRequest(Object obj) {
        FqlQueryCreditRequest fqlQueryCreditRequest = JSONObject.parseObject(obj.toString(), FqlQueryCreditRequest.class);
        ValidateUtil.validate(fqlQueryCreditRequest);
        return fqlQueryCreditRequest;
    }

    @Override
    public Response convertToDto(Object obj) {
        return (FqlQueryCreditResponse) obj;
    }

}
