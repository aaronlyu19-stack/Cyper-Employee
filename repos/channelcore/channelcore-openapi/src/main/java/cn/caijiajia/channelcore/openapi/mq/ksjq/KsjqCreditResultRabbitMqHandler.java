package cn.caijiajia.channelcore.openapi.mq.ksjq;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.entity.RabbitMqProcessResponse;
import cn.caijiajia.channelcore.entity.mqdto.CreditResultRabbitMqRequest;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.AbsRabbitmqHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RabbitMqHandler;
import cn.caijiajia.channelcore.openapi.mq.ksqb.KsqbCreditResultRabbitMqHandler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 快手钱包授信结果通知
 */
@Slf4j
@RabbitMqHandler(routeName = SystemConstant.KSJQ_ROUTENAME, routeKey = "channelcore.queue.auditResultMsg", describe = "【消息】快手钱包授信结果通知")
public class KsjqCreditResultRabbitMqHandler extends AbsRabbitmqHandlerService<CreditResultRabbitMqRequest, RabbitMqProcessResponse> {

    @Autowired
    private KsqbCreditResultRabbitMqHandler handler;

    /**
     * 校验信贷结果RabbitMQ请求的参数
     *
     * 该方法重写了父类或接口的方法，确保对传入的信贷结果RabbitMQ请求进行必要的参数校验
     * 参数校验是防止不合法或不合适的参数值导致后续处理流程出错的重要步骤
     *
     * @param creditResultRabbitMqRequest 信贷结果RabbitMQ请求对象，包含需要校验的参数
     * @throws BizException 如果参数校验失败，则抛出业务异常，说明参数不合法或不符合预期
     */
    @Override
    public void verifyParameter(CreditResultRabbitMqRequest creditResultRabbitMqRequest) throws BizException {
        handler.verifyParameter(creditResultRabbitMqRequest);
    }

    /**
     * 处理渠道通知不被消费的情况
     * 当接收到特定渠道的风险授信结果通知时，此方法将处理不再消费该通知的逻辑
     * 主要用于记录日志信息，表明某个渠道的风险授信结果通知将不再被系统消费
     *
     * @param request  包含通知信息的请求对象，用于获取贷款ID等信息
     * @return 返回一个空的RabbitMqProcessResponse对象，表示不进行进一步的处理
     */
    @Override
    public RabbitMqProcessResponse handle(CreditResultRabbitMqRequest request) throws ServiceException {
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
