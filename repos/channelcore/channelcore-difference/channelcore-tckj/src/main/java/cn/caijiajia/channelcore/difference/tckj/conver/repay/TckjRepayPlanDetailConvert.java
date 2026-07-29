package cn.caijiajia.channelcore.difference.tckj.conver.repay;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.difference.tckj.conver.TckjGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.tckj.entity.webvo.repay.TckjRepayPlanDetailRequest;
import cn.caijiajia.channelcore.difference.tckj.entity.webvo.repay.TckjRepayPlanDetailResponse;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import com.alibaba.fastjson.JSON;

/**
 * @author wuxiaoxing
 * @date 2022/11/5 13:58
 */
@HttpHandlerConvertor(routeName = SystemConstant.TCKJ_ROUTENAME, routeKey = "repayPlanDetail")
public class TckjRepayPlanDetailConvert extends TckjGroovyHttpConvertor {
    @Override
    public Request convertorToRequest(Object obj) {
        TckjRepayPlanDetailRequest request = JSON
                .parseObject(obj.toString(), TckjRepayPlanDetailRequest.class);
        ValidateUtil.validate(request);
        return request;
    }

    @Override
    public Response convertToDto(Object obj) {
      return (TckjRepayPlanDetailResponse)obj;
    }
}
