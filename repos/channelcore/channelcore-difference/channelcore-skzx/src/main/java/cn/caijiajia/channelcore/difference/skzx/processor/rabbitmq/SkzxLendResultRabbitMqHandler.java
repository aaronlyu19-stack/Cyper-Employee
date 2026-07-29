package cn.caijiajia.channelcore.difference.skzx.processor.rabbitmq;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendOrderExtWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrderExt;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.entity.RabbitMqProcessResponse;
import cn.caijiajia.channelcore.entity.mqdto.LendResultRabbitMqRequest;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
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
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.Map;

/**
 * @author wuxiaoxing
 * @date 2022/12/15 14:04
 */
@RabbitMqHandler(routeName = SystemConstant.SKZX_ROUTENAME, routeKey = "channelcore.queue.lendResult", describe = "【消息】360借款结果消息")
public class SkzxLendResultRabbitMqHandler extends AbsRabbitmqHandlerService<LendResultRabbitMqRequest, RabbitMqProcessResponse> {

    @Resource
    private IUserService userService;

    @Autowired
    private BizFlowExeService bizFlowExeService;

    @Resource
    private LendOrderExtWrapMapper lendOrderExtWrapMapper;

    @Override
    public void verifyParameter(LendResultRabbitMqRequest request) throws BizException {
        UserInfo userInfo = userService.queryByUid(request.getUid());
        if (userInfo == null) {
            logger.warn("非api渠道用户，拒绝处理....");
            throw new BizException("非api渠道用户，拒绝处理....");
        }
    }

    @Override
    public RabbitMqProcessResponse handle(LendResultRabbitMqRequest request) throws ServiceException {
        logger.info("360数科，借款结果消息:  {}", JSON.toJSON(request));
        LendOrderExt lendOrderExt;
        if (StringUtils.isNotBlank(request.getInnerSerial())) {
            //借款异步提交失败超过最大次数根据innerSerial获取记录
            lendOrderExt = lendOrderExtWrapMapper.queryExtByInnerSerial(request.getInnerSerial());
        } else {
            lendOrderExt = lendOrderExtWrapMapper.queryExtByOrderNo(request.getOrderNo());
        }
        //如果返回的firstOrderNo和orderNo不一样，那么发生了订单重建，需要更新translog的orderNo和firstOrderNo
        if (lendOrderExt == null && !request.getOrderNo().equals(request.getFirstOrderNo())) {
            //根据第一次生成的订单号获取订单扩展信息
            lendOrderExt = lendOrderExtWrapMapper.queryExtByOrderNo(request.getFirstOrderNo());
        }
        if (null == lendOrderExt) {
            logger.warn("API用户:{}在还呗APP借款，订单号为：{}", request.getUid(), request.getOrderNo());
            return null;
        }

        Map<String, Object> facts = Maps.newHashMap();
        facts.put(BizFact.LEND_RESULT_RABBIT_MQ_REQUEST.getCode(), JSON.toJSONString(request));
        facts.put(BizFact.CHANNEL.getCode(), HttpReqContextLocal.getChannel());
        facts.put(BizFact.ASYN_HANDLE.getCode(), "Y");
        facts.put(BizFact.PROCESS_HANDLE_SOURCE.getCode(), "MQ");
        bizFlowExeService.callBackBizFlow(lendOrderExt.getInnerSerial(), facts);
        return RabbitMqProcessResponse.builder().build();
    }

    @Override
    public Object convertToDo(Request request) {
        return null;
    }

    @Override
    public Response convertToDto(Object value) {
        return null;
    }
}
