package cn.caijiajia.channelcore.difference.eleme.processor.rabbitmq;

import cn.caijiajia.bizevent.service.EventProducer;
import cn.caijiajia.channelcore.constants.ChannelcoreExchangeConstants;
import cn.caijiajia.channelcore.constants.EventCode;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.difference.eleme.constants.ElemeSystemConstant;
import cn.caijiajia.channelcore.entity.RabbitMqProcessResponse;
import cn.caijiajia.channelcore.entity.mqdto.RepayResultRabbitMqRequest;
import cn.caijiajia.channelcore.enums.RepayOrderStatusEnum;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.integration.mq.ChannelcoreProductImpl;
import cn.caijiajia.channelcore.module.remoting.AbsRabbitmqHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RabbitMqHandler;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.common.card.ICardBasicService;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayPlanService;
import cn.caijiajia.channelcore.service.common.user.IUserService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.rabbitmq.client.CjjRabbitTemplate;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.Date;

/**
 * 还款结果推送处理器
 */
@RabbitMqHandler(routeName = ElemeSystemConstant.ROUTENAME_CODE, routeKey = "channelcore.queue.repayResult", describe = "【消息】饿了么还款结果消息")
public class ElemeRepayResultRabbitMqHandler extends AbsRabbitmqHandlerService<RepayResultRabbitMqRequest, RabbitMqProcessResponse> {

    @Resource
    private IUserService userService;
    @Resource
    private IRepayBasicService repayBasicService;
    @Resource
    private CommonService commonService;
    @Resource
    private IRepayPlanService repayPlanService;
    @Resource
    private ILendBasicService lendBasicService;
    @Autowired
    private ChannelcoreProductImpl channelcoreProductImpl;
    @Resource
    private ICardBasicService cardBasicService;
    @Resource(name = "rabbitTemplate")
    private CjjRabbitTemplate rabbitTemplate;
    @Autowired
    private EventProducer eventProducer;
    @Autowired
    private ConfigsUtil configsUtil;

    @Override
    public void verifyParameter(RepayResultRabbitMqRequest request) throws BizException {
        RepayResultRabbitMqRequest req = (RepayResultRabbitMqRequest) request;
        UserInfo userInfo = userService.queryByUid(req.getUid());
        if (userInfo == null) {
            logger.warn("非api渠道用户，拒绝处理....");
            throw new BizException("非api渠道用户，拒绝处理....");
        }
    }

    @Override
    public RabbitMqProcessResponse handle(RepayResultRabbitMqRequest request) {
        logger.info("饿了么接收还款结果消息 : {}", JSON.toJSON(request));

        //由于轮询结果时已经更新了还款订单状态，所以不需要执行公共更新操作了
        //这条消息并没有解析到channel
//        RepayOrder repayOrder = repayBasicService.queryBySerialAndChannel(request.getRepaymentId(), request.getChannel());
//        LendOrder lendOrder = lendBasicService.queryByOrderNoAndChannel(repayOrder.getOrderNo(), repayOrder.getChannel());
//        HttpReqContextLocal.get().getArguments().put("cuid", lendOrder.getCuid());
//        ElemeRepayResultNotifyBo requestBody = this.convertRepayResultResponse(lendOrder, repayOrder, request);

//        //推送还款结果
//        ElemeNotifOutDTO notifOut = commonService.egressPost(request.getChannel(), "repayResultNotify", requestBody, ElemeNotifOutDTO.class);
//        if (notifOut == null || !"0000".equals(notifOut.getCode())) {
//            throw new ServiceException(new RuntimeException(notifOut.getMsg()));
//        }
        //根据场景码给用户发送短信
        if (StringUtils.isNotBlank(request.getSceneCode())) {
            JSONObject repayMsg = new JSONObject();
            repayMsg.put("repayStatus", RepayOrderStatusEnum.REPAY_SUCCESS.name().equals(request.getResult()) ? "SUCCESS" : "FAILURE");
            repayMsg.put("failCauseForCustomer", request.getHandleDesc());
            repayMsg.put("repaySuccessAmount", request.getActualAmount());
            repayMsg.put("repayFailureAmount", request.getAmount() - request.getActualAmount());
            repayMsg.put("repayWay", request.getRepayApplyResultResp().getRepayWay());
            repayMsg.put("businessType", "API_ASSET");
            repayMsg.put("sceneCode", request.getSceneCode());
            repayMsg.put("uid", request.getUid());
            repayMsg.put("channel", request.getChannel());
            logger.info("发送主动还款场景码短信通知：{}", repayMsg);

            if(configsUtil.sendEvent(request.getChannel())){
                logger.info("{} send by bizevent ：{}", ChannelcoreExchangeConstants.MANUL_REPAY_SCENE_MESSAGE,JSON.toJSONString(repayMsg));
                eventProducer.send(EventCode.USR_RPY_API, (new Date()).getTime(),request.getUid(), repayMsg);
            }else {
                logger.info("{} send by mq ：{}",ChannelcoreExchangeConstants.MANUL_REPAY_SCENE_MESSAGE, JSON.toJSONString(repayMsg));
                rabbitTemplate.convertAndSend(ChannelcoreExchangeConstants.MANUL_REPAY_SCENE_MESSAGE, null, repayMsg);
            }

        }
        return convertToDto(null);
    }

    @Override
    public Object convertToDo(Request request) {
        return null;
    }

    @Override
    public RabbitMqProcessResponse convertToDto(Object value) {
        return RabbitMqProcessResponse.builder().build();
    }


}
