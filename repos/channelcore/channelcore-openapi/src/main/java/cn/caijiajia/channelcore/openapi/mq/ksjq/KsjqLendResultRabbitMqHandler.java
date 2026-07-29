package cn.caijiajia.channelcore.openapi.mq.ksjq;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.entity.RabbitMqProcessResponse;
import cn.caijiajia.channelcore.entity.mqdto.LendResultRabbitMqRequest;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.AbsRabbitmqHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RabbitMqHandler;
import cn.caijiajia.channelcore.openapi.mq.ksqb.KsqbLendResultRabbitMqHandler;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 快手钱包借款结果消息
 *
 * @author wuxiaoxing
 * @date 2022/11/2 17:09
 */
@RabbitMqHandler(routeName = SystemConstant.KSJQ_ROUTENAME, routeKey = "channelcore.queue.lendResult", describe = "【消息】快手钱包借款结果消息")
public class KsjqLendResultRabbitMqHandler extends AbsRabbitmqHandlerService<LendResultRabbitMqRequest, RabbitMqProcessResponse> {

    @Autowired
    private KsqbLendResultRabbitMqHandler handler;

    /**
     * 校验借款结果消息队列请求参数
     * 该方法重写自父类，用于确保接收到的消息队列请求参数符合预期的格式和规则
     * 使用此方法进行参数校验可以提高系统的健壮性和安全性，避免不合法或不合理的参数导致的错误或异常
     *
     * @param lendResultRabbitMqRequest 借款结果消息队列请求对象，包含了需要校验的参数
     * @throws BizException 如果参数校验不通过，则抛出业务异常，告知调用者参数不合法的原因
     */
    @Override
    public void verifyParameter(LendResultRabbitMqRequest lendResultRabbitMqRequest) throws BizException {
        handler.verifyParameter(lendResultRabbitMqRequest);
    }

    /**
     * 处理快手钱包借款结果的消息。
     *
     * @param request 借款结果的RabbitMQ请求对象，包含订单信息和借款状态等。
     * @return RabbitMqProcessResponse 返回一个空的RabbitMqProcessResponse对象，表示处理完成。
     * @throws ServiceException 如果处理过程中发生错误，则抛出服务异常。
     */
    @Override
    public RabbitMqProcessResponse handle(LendResultRabbitMqRequest request) throws ServiceException {
        return handler.handle(request);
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
