package cn.caijiajia.channelcore.openapi.mq.ksjq;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.entity.RabbitMqProcessResponse;
import cn.caijiajia.channelcore.entity.mqdto.RepayApplyResultMsg;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.AbsRabbitmqHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RabbitMqHandler;
import cn.caijiajia.channelcore.openapi.mq.ksqb.KsqbRepayResultRabbitMqHandler;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 快手钱包入账结果消息
 *
 * @author wuxiaoxing
 * @date 2022/11/6 19:04
 */
@RabbitMqHandler(routeName = SystemConstant.KSJQ_ROUTENAME, routeKey = "channelcore.queue.repayengine.repayResult", describe = "【消息】快手钱包入账结果消息")
public class KsjqRepayResultRabbitMqHandler extends AbsRabbitmqHandlerService<RepayApplyResultMsg, RabbitMqProcessResponse> {

    @Autowired
    private KsqbRepayResultRabbitMqHandler handler;

    /**
     * 校验还款申请参数
     * 确保还款申请的消息参数符合业务规则和格式要求
     *
     * @param repayApplyResultMsg 还款申请结果消息，包含需要校验的参数
     * @throws BizException 如果参数校验失败，则抛出业务异常，指示参数不合法或业务规则校验失败
     */
    @Override
    public void verifyParameter(RepayApplyResultMsg repayApplyResultMsg) throws BizException {
        handler.verifyParameter(repayApplyResultMsg);
    }

    /**
     * 处理还款申请结果消息
     *
     * @param request 偿还申请结果消息，包含还款的详细信息
     * @return 处理结果，返回一个RabbitMqProcessResponse对象
     */
    @Override
    public RabbitMqProcessResponse handle(RepayApplyResultMsg request) throws ServiceException {
        return handler.handleByChannel(request,SystemConstant.KSJQ_ROUTENAME);
    }

    /**
     * 将请求对象转换为DO对象
     * 此方法重写自父类，目的是根据具体的业务逻辑将请求数据转换为DO（Data Object）层对象
     * 使用@Override注解表明此方法是在重写父类的方法
     *
     * @param request 请求对象，包含了请求的数据和信息
     * @return Object 返回转换后的DO对象，由于返回类型为Object，具体类型需要根据业务逻辑确定
     */
    @Override
    public Object convertToDo(Request request) {
        return handler.convertToDo(request);
    }

    /**
     * 重写convertToDto方法，将实体对象转换为DTO（数据传输对象）
     * 此方法旨在利用handle对象的功能，将传入的对象转换成DTO形式
     * 主要用于在不同的层次或系统间传输数据，同时减少数据的冗余
     *
     * @param o 待转换的实体对象，可以是任何类型，但通常是领域模型对象
     * @return 返回一个Response对象，其中包含了转换后的DTO对象
     */
    @Override
    public Response convertToDto(Object o) {
        return handler.convertToDto(o);
    }
}
