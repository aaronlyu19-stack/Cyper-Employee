package cn.caijiajia.channelcore.difference.jingdong.conver.repay;

import cn.caijiajia.channelcore.dal.mybatis.model.RepayOrder;
import cn.caijiajia.channelcore.difference.jingdong.constants.JingdongSystemConstant;
import cn.caijiajia.channelcore.difference.jingdong.conver.JingdongGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.jingdong.entity.webvo.repay.JingdongRepayResultToAssetRequest;
import cn.caijiajia.channelcore.difference.jingdong.entity.webvo.repay.JingdongRepayResultToAssetResponse;
import cn.caijiajia.channelcore.difference.jingdong.enums.RespJingdongSysCode;
import cn.caijiajia.channelcore.entity.mqdto.ManualRepayResultInfoRabbitMqRequest;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.integration.mq.ChannelcoreProductImpl;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.repay.IRepayBasicService;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;

@HttpHandlerConvertor(routeName = JingdongSystemConstant.RouteName_Code, routeKey = "jingdongRepayResultToAsset")
public class JingdongRepayResultToAssetConvert extends JingdongGroovyHttpConvertor {

    @Autowired
    private ChannelcoreProductImpl channelcoreProductImpl;
    @Resource
    private IRepayBasicService repayBasicService;

    @Override
    public Response exceptionConvert(Throwable throwable) {
        return super.exceptionConvert(throwable);
    }

    @Override
    public Request convertorToRequest(Object obj) {
        JingdongRepayResultToAssetRequest jingdongRepayResultToAssetRequest = JSON.parseObject(obj.toString(), JingdongRepayResultToAssetRequest.class);
        String channel = HttpReqContextLocal.getChannel();
        RepayOrder repayOrder = repayBasicService.queryBySerialAndChannel(jingdongRepayResultToAssetRequest.getRepaymentNo(), channel);
        //转发入账结果，不对接入账消息
        ManualRepayResultInfoRabbitMqRequest manualRepayResultInfoRabbitMqRequest=JSONObject.parseObject(repayOrder.getResultInfo(), ManualRepayResultInfoRabbitMqRequest.class);
        manualRepayResultInfoRabbitMqRequest.setThirdRepaymentNo(repayOrder.getSerial());
        channelcoreProductImpl.sendRouterEventExceedMsg(repayOrder.getChannel(), "channelcore.queue.manual.repayResult",manualRepayResultInfoRabbitMqRequest);
        logger.info("京东分发主动还款结果入账逻辑：{}",repayOrder.getResultInfo());
        return jingdongRepayResultToAssetRequest;
    }

    @Override
    public Response convertToDto(Object obj) {
        JingdongRepayResultToAssetResponse data = JingdongRepayResultToAssetResponse.builder().build();
        data.setBizCode(RespJingdongSysCode.SUCCESS.getCode());
        data.setBizMsg(RespJingdongSysCode.SUCCESS.getMsg());
        return data;
    }
}
