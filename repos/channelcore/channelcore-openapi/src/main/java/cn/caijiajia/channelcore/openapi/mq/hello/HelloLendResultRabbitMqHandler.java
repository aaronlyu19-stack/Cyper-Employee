package cn.caijiajia.channelcore.openapi.mq.hello;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendOrderExtWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrderExt;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.entity.RabbitMqProcessResponse;
import cn.caijiajia.channelcore.entity.mqdto.LendResultRabbitMqRequest;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.AbsRabbitmqHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RabbitMqHandler;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.bizflow.BizFlowExeService;
import cn.caijiajia.channelcore.service.common.user.IUserService;
import cn.caijiajia.channelcore.service.consts.BizFact;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.Map;

/**
 * 借款结果推送处理器
 */
@Slf4j
@RabbitMqHandler(routeName = SystemConstant.HELLO_ROUTENAME, routeKey = "channelcore.queue.lendResult", describe = "【消息】借款结果消息")
public class HelloLendResultRabbitMqHandler extends AbsRabbitmqHandlerService<LendResultRabbitMqRequest, RabbitMqProcessResponse> {

    @Resource
    private IUserService userService;
    @Autowired
    private BizFlowExeService bizFlowExeService;
    @Resource
    private LendOrderExtWrapMapper lendOrderExtWrapMapper;

    /**
     * 验证参数的正确性
     * 此方法主要用于验证借贷结果通知中的用户参数是否有效
     * @param request 借贷结果通知请求对象，包含用户ID等信息
     * @throws BizException 如果用户信息无效，则抛出业务异常
     */
    @Override
    public void verifyParameter(LendResultRabbitMqRequest request) throws BizException {
        // 根据请求中的用户ID查询用户信息
        UserInfo userInfo = userService.queryByUid(request.getUid());
        // 如果查询到的用户信息为空，则记录警告日志并抛出业务异常
        if (userInfo == null) {
            logger.warn("非api渠道用户，拒绝处理....");
            throw new BizException("非api渠道用户，拒绝处理....");
        }
    }

    /**
     * 处理借贷结果消息
     *
     * @param request 借贷结果请求对象
     * @return 返回处理响应对象
     */
    @Override
    public RabbitMqProcessResponse handle(LendResultRabbitMqRequest request) {
        logger.info("{}借款结果消息:  {}",SystemConstant.HELLO_ROUTENAME, JSON.toJSON(request));
        LendOrderExt lendOrderExt;
        // 根据请求中的innerSerial或orderNo查询订单扩展信息
        if (StringUtils.isNotBlank(request.getInnerSerial())) {
            //借款异步提交失败超过最大次数根据innerSerial获取记录
            lendOrderExt = lendOrderExtWrapMapper.queryExtByInnerSerial(request.getInnerSerial());
        } else {
            // 如果innerSerial为空，通过订单号查询订单扩展信息
            lendOrderExt = lendOrderExtWrapMapper.queryExtByOrderNo(request.getOrderNo());
        }
        //如果返回的firstOrderNo和orderNo不一样，那么发生了订单重建，需要更新translog的orderNo和firstOrderNo
        if (lendOrderExt == null && !request.getOrderNo().equals(request.getFirstOrderNo())) {
            //根据第一次生成的订单号获取订单扩展信息
            lendOrderExt = lendOrderExtWrapMapper.queryExtByOrderNo(request.getFirstOrderNo());
        }
        // 如果查询不到订单扩展信息，记录警告日志，并返回null
        if (null == lendOrderExt) {
            logger.warn("API用户:{}在还呗APP借款，订单号为：{}", request.getUid(), request.getOrderNo());
            return null;
        }

        // 准备事实数据，包括借款结果请求数据、渠道来源、异步处理标识和处理来源
        Map<String, Object> facts = Maps.newHashMap();
        facts.put(BizFact.LEND_RESULT_RABBIT_MQ_REQUEST.getCode(), JSON.toJSONString(request));
        facts.put(BizFact.CHANNEL.getCode(), HttpReqContextLocal.getChannel());
        facts.put(BizFact.ASYN_HANDLE.getCode(), "Y");
        facts.put(BizFact.PROCESS_HANDLE_SOURCE.getCode(), "MQ");
        // 调用业务流程执行服务，回调业务流程
        bizFlowExeService.callBackBizFlow(lendOrderExt.getInnerSerial(), facts);
        // 返回空的处理响应
        return RabbitMqProcessResponse.builder().build();
    }


    /**
     * 将请求对象转换为业务对象
     *
     * 本函数是系统中处理请求时的关键步骤之一它负责接收一个请求（Request）对象，并将其转换为适合业务处理的格式
     * 由于本示例中未提供具体的业务逻辑，因此直接返回null在实际应用中，这里可能会进行复杂的转换逻辑
     *
     * @param request 包含请求信息的Request对象，它是从客户端接收到的原始请求数据
     * @return Object 返回转换后的业务对象，这里根据具体需求返回适当的对象类型，示例中直接返回null
     */
    @Override
    public Object convertToDo(Request request) {
        return null;
    }

    /**
     * 将给定的值对象转换为Response对象
     * 此方法主要用于将业务逻辑层处理的结果转换为传输对象，以便进行后续的处理或传输
     *
     * @param value 业务逻辑层处理的结果对象，类型为Object，实际类型可能多种多样
     * @return 返回一个初始化的Response对象，此处使用了Builder模式进行创建
     *         返回的Response对象将用于进一步的处理，例如填充实际数据或发送到其他系统
     */
    @Override
    public Response convertToDto(Object value) {
        return RabbitMqProcessResponse.builder().build();
    }

}
