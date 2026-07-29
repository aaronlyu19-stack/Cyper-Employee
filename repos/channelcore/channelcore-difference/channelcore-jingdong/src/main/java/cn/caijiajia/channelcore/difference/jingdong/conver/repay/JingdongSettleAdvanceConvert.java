package cn.caijiajia.channelcore.difference.jingdong.conver.repay;

import cn.caijiajia.channelcore.difference.jingdong.constants.JingdongSystemConstant;
import cn.caijiajia.channelcore.difference.jingdong.conver.JingdongGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.jingdong.entity.webvo.repay.JingdongSettleAdvanceRequest;
import cn.caijiajia.channelcore.difference.jingdong.entity.webvo.repay.JingdongSettleAdvanceResponse;
import cn.caijiajia.channelcore.difference.jingdong.enums.RespJingdongSysCode;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.SettleAdvanceRequest;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;

/**
 * 代客结清
 */
@Slf4j
@HttpHandlerConvertor(routeName = JingdongSystemConstant.RouteName_Code, routeKey = "settleAdvance")
public class JingdongSettleAdvanceConvert extends JingdongGroovyHttpConvertor {

    /**
     * 重写convertorToRequest方法，将特定对象转换为请求对象
     * 该方法专门处理从京东预结算请求对象到通用结算请求对象的转换
     *
     * @param obj 输入的原始请求对象，预期为一个可以转换为JingdongSettleAdvanceRequest的JSON对象
     * @return 返回一个构建好的SettleAdvanceRequest对象，用于后续的预结算处理
     */
    @Override
    public Request convertorToRequest(Object obj) {
        // 将输入对象解析为JingdongSettleAdvanceRequest类型的实例
        JingdongSettleAdvanceRequest jingdongSettleAdvanceRequest = JSON.parseObject(obj.toString(), JingdongSettleAdvanceRequest.class);
        // 对解析后的请求对象进行校验，确保其符合预期的业务规则和数据完整性要求
        ValidateUtil.validate(jingdongSettleAdvanceRequest);
        // 构建并返回一个SettleAdvanceRequest对象，设置必要的参数，包括渠道标识、序列号和客户唯一标识
        return SettleAdvanceRequest.builder()
                .channel(JingdongSystemConstant.RouteName_Code)
                .serial(jingdongSettleAdvanceRequest.getPaymentNo())
                .cuid(jingdongSettleAdvanceRequest.getUserId())
                .build();
    }

    /**
     * 重写convertToDto方法，将对象转换为DTO（数据传输对象）
     * 此方法专门用于处理京东预结算响应对象的转换
     *
     * @param obj 待转换的对象，预期为DefaultResponseBody类型
     * @return 返回转换后的JingdongSettleAdvanceResponse对象
     */
    @Override
    public Response convertToDto(Object obj) {
        // 将传入的对象强制转换为DefaultResponseBody类型
        DefaultResponseBody response = (DefaultResponseBody) obj;
        // 创建一个新的京东预结算响应对象
        JingdongSettleAdvanceResponse jingdongSettleAdvanceResponse = new JingdongSettleAdvanceResponse();
        // 设置业务代码和业务消息为成功
        jingdongSettleAdvanceResponse.setBizCode(RespJingdongSysCode.SUCCESS.getCode());
        jingdongSettleAdvanceResponse.setBizMsg(RespJingdongSysCode.SUCCESS.getMsg());

        // 根据response的结果码判断是否成功
        if (RespChannelCoreCode.STATUS_S.getCode().equals(response.getResult())) {
            // 如果成功，设置结果码为"1"
            jingdongSettleAdvanceResponse.setResult("1");
        } else {
            // 如果不成功，设置结果码为"2"，并设置失败原因
            jingdongSettleAdvanceResponse.setResult("2");
            jingdongSettleAdvanceResponse.setReason(response.getReasonMsg());
        }
        // 返回转换后的京东预结算响应对象
        return jingdongSettleAdvanceResponse;
    }

}
