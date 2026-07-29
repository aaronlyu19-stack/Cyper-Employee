package cn.caijiajia.channelcore.openapi.mq.msxj;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendOrderExtWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrderExt;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.entity.RabbitMqProcessResponse;
import cn.caijiajia.channelcore.entity.mqdto.LendResultRabbitMqRequest;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.module.remoting.AbsRabbitmqHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RabbitMqHandler;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.bizflow.BizFlowExeService;
import cn.caijiajia.channelcore.service.common.user.IUserService;
import cn.caijiajia.channelcore.service.consts.BizFact;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.Map;

/**
 * 借款结果消息
 *
 * @author wuxiaoxing
 * @date 2022/11/2 17:09
 */
@RabbitMqHandler(routeName = SystemConstant.MSXJ_ROUTENAME, routeKey = "channelcore.queue.lendResult", describe = "【消息】借款结果消息")
public class MsxjLendResultRabbitMqHandler extends AbsRabbitmqHandlerService<LendResultRabbitMqRequest, RabbitMqProcessResponse> {

    @Resource
    private IUserService userService;
    @Autowired
    private BizFlowExeService bizFlowExeService;
    @Resource
    private LendOrderExtWrapMapper lendOrderExtWrapMapper;

    /**
     * 校验传入的请求参数是否有效。
     *
     * @param request 包含用户ID等信息的RabbitMQ请求对象，类型为LendResultRabbitMqRequest。
     * @throws BizException 如果用户信息不存在，则抛出业务异常。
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
     * 处理快手钱包借款结果的消息。
     *
     * @param request 借款结果的RabbitMQ请求对象，包含订单信息和借款状态等。
     * @return RabbitMqProcessResponse 返回一个空的RabbitMqProcessResponse对象，表示处理完成。
     * @throws ServiceException 如果处理过程中发生错误，则抛出服务异常。
     */
    @Override
    public RabbitMqProcessResponse handle(LendResultRabbitMqRequest request) throws ServiceException {
        logger.info("{}借款结果消息:  {}",SystemConstant.MSXJ_ROUTENAME, JSON.toJSON(request));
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
     * 将请求转换为待处理的RabbitMQ响应对象。
     *
     * 此方法目前仅用于构建一个空的RabbitMQ处理响应对象。具体的响应构建逻辑可能根据实际业务需求进行扩展。
     *
     * @param request 来自客户端的请求对象，当前未使用，但保留以备将来可能的使用。
     * @return 返回一个空的RabbitMQ处理响应对象。
     */
    @Override
    public Object convertToDo(Request request) {
        return RabbitMqProcessResponse.builder().build();
    }


    /**
     * 将给定的值转换为RabbitMqProcessResponse对象。
     * 此方法目前实现在不使用传入值的情况下创建一个空的RabbitMqProcessResponse对象。
     *
     * @param value 传入的值，当前实现中未使用。
     * @return 返回一个新的、空的RabbitMqProcessResponse对象。
     */
    @Override
    public RabbitMqProcessResponse convertToDto(Object value) {
        return RabbitMqProcessResponse.builder().build();
    }
}
