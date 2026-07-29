package cn.caijiajia.channelcore.difference.tckj.conver.lend;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.difference.tckj.conver.TckjGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.tckj.entity.webvo.lend.TckjLendQueryRequest;
import cn.caijiajia.channelcore.difference.tckj.entity.webvo.lend.TckjLendAuditQueryResponse;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import com.alibaba.fastjson.JSON;

/**
 * @author wuxiaoxing
 * @date 2022/10/28 10:27
 */
@HttpHandlerConvertor(routeName = SystemConstant.TCKJ_ROUTENAME, routeKey = "lendAuditQuery")
public class TckjLendAuditQueryConvert extends TckjGroovyHttpConvertor {

    @Override
    public Request convertorToRequest(Object obj) {
        TckjLendQueryRequest tckjLendQueryRequest = JSON
                .parseObject(obj.toString(), TckjLendQueryRequest.class);
        ValidateUtil.validate(tckjLendQueryRequest);
        return tckjLendQueryRequest;
    }

    @Override
    public Response convertToDto(Object obj) {
        return (TckjLendAuditQueryResponse)obj;
    }
}
