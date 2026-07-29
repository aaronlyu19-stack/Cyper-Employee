package cn.caijiajia.channelcore.openapi.mq.ksjq;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.entity.RabbitMqProcessResponse;
import cn.caijiajia.channelcore.entity.mqdto.CreditAssetResultRabbitMqRequest;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.exception.TerminationException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.AbsRabbitmqHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RabbitMqHandler;
import cn.caijiajia.channelcore.openapi.mq.ksqb.KsqbCreditAssetResultRabbitMqHandler;
import org.springframework.beans.factory.annotation.Autowired;


/**
 * 快手钱包P24授信资方审核结果通知
 */
@RabbitMqHandler(routeName = SystemConstant.KSJQ_ROUTENAME, routeKey = "channelcore.queue.asset.auditResult", describe = "【消息】快手钱包P24授信资方审核结果通知")
public class KsjqCreditAssetResultRabbitMqHandler extends AbsRabbitmqHandlerService<CreditAssetResultRabbitMqRequest, RabbitMqProcessResponse> {

    @Autowired
    private KsqbCreditAssetResultRabbitMqHandler handle;

    /**
     * 校验CreditAssetResultRabbitMqRequest对象中的参数是否有效
     * 此方法主要用于确保接收到的CreditAssetResultRabbitMqRequest对象中的参数符合业务规则和预期
     * 它通过调用handle的verifyParameter方法来执行实际的参数验证逻辑
     *
     * @param creditAssetResultRabbitMqRequest 待验证的CreditAssetResultRabbitMqRequest对象，包含需要校验的参数
     * @throws BizException 如果参数验证失败，则抛出BizException异常，用于处理业务逻辑异常
     */
    @Override
    public void verifyParameter(CreditAssetResultRabbitMqRequest creditAssetResultRabbitMqRequest) throws BizException {
        handle.verifyParameter(creditAssetResultRabbitMqRequest);
    }

    /**
     * 处理授信资方审核结果消息
     *
     * @param request 消息请求对象，包含授信审核结果的相关信息
     * @return 处理响应对象，表示消息处理的结果
     * @throws TerminationException 当渠道配置不合法或审核结果非最终状态时抛出终止异常
     */
    @Override
    public RabbitMqProcessResponse handle(CreditAssetResultRabbitMqRequest request) throws ServiceException {
        return handle.handleByChannel(request,SystemConstant.KSJQ_ROUTENAME);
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
        return handle.convertToDo(request);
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
        return handle.convertToDto(o);
    }
}
