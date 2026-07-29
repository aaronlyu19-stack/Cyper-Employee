package cn.caijiajia.channelcore.difference.bairong.processor.rabbitmq;

import cn.caijiajia.channelcore.difference.bairong.constants.BairongSystemConstant;
import cn.caijiajia.channelcore.entity.RabbitMqProcessResponse;
import cn.caijiajia.channelcore.entity.mqdto.CreditAssetResultRabbitMqRequest;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.module.remoting.AbsRabbitmqHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RabbitMqHandler;
import cn.caijiajia.channelcore.service.common.credit.CreditApplyResultService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;


/**
 * 授信资方审核结果通知
 *
 * @author wangtaotao
 */
@RabbitMqHandler(routeName = BairongSystemConstant.RouteName_Code, routeKey = "channelcore.queue.asset.auditResult", describe = "【消息】百融授信资方审核结果通知")
public class BairongCreditAssetResultRabbitMqHandler extends AbsRabbitmqHandlerService<CreditAssetResultRabbitMqRequest, RabbitMqProcessResponse> {

    @Resource
    private ConfigsUtil configsUtil;
    @Autowired
    private CreditApplyResultService creditApplyResultService;


    /**
     * 核实参数方法
     * 此方法用于在发送消息到RabbitMQ前，对请求参数进行验证
     * 该方法目前未实现具体的验证逻辑，预留作扩展用
     *
     * @param request 待验证的请求对象，包含与信用资产结果相关的数据
     */
    @Override
    public void verifyParameter(CreditAssetResultRabbitMqRequest request) {
    }

    /**
     * 处理信用资产结果的RabbitMQ请求
     * 该方法主要负责将接收到的信用资产结果通知请求进行处理和通知发送
     *
     * @param request 信用资产结果的RabbitMQ请求对象，包含信用申请结果的相关信息
     * @return 返回一个构建的RabbitMqProcessResponse对象，表示处理结果
     *         这里使用了链式调用方式构建响应对象，以便于扩展和维护
     */
    @Override
    public RabbitMqProcessResponse handle(CreditAssetResultRabbitMqRequest request) {
        creditApplyResultService.dealResultAndNotify(request);
        return RabbitMqProcessResponse.builder().build();
    }

    /**
     * 将请求转换为RabbitMQ处理的响应对象
     *
     * @param request 请求对象，包含需要转换的数据
     * @return 返回一个构建好的RabbitMqProcessResponse对象
     *
     * 此方法的作用是将传入的请求对象转换为一个RabbitMQ处理的响应对象
     * 使用RabbitMqProcessResponse.builder()构建器来创建响应对象，目前不需要设置具体属性
     */
    @Override
    public Object convertToDo(Request request) {
        return RabbitMqProcessResponse.builder().build();
    }

    /**
     * 将给定值转换为RabbitMqProcessResponse对象
     * 主要用于处理从RabbitMQ接收的消息，将其转换为统一的响应对象格式
     *
     * @param value 接收到的消息对象，类型为Object，表示从RabbitMQ接收到的原始消息
     * @return 返回一个构建的RabbitMqProcessResponse对象，该对象将用于统一处理和响应消息
     *         此处使用了链式调用模式构建响应对象
     */
    @Override
    public RabbitMqProcessResponse convertToDto(Object value) {
        return RabbitMqProcessResponse.builder().build();
    }



}
