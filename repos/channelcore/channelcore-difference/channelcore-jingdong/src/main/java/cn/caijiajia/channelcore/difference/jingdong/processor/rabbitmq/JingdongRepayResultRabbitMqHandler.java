package cn.caijiajia.channelcore.difference.jingdong.processor.rabbitmq;

import cn.caijiajia.bizevent.service.EventProducer;
import cn.caijiajia.channelcore.constants.ChannelcoreExchangeConstants;
import cn.caijiajia.channelcore.constants.EventCode;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.RepayOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.difference.jingdong.constants.JingdongSystemConstant;
import cn.caijiajia.channelcore.difference.jingdong.entity.mqdto.JingdongNotifOutDTO;
import cn.caijiajia.channelcore.difference.jingdong.entity.mqdto.JingdongRepayResultNotifyBo;
import cn.caijiajia.channelcore.difference.jingdong.entity.webvo.JingdongResponseBody;
import cn.caijiajia.channelcore.difference.jingdong.enums.RespJingdongSysCode;
import cn.caijiajia.channelcore.entity.RabbitMqProcessResponse;
import cn.caijiajia.channelcore.entity.mqdto.RepayResultRabbitMqRequest;
import cn.caijiajia.channelcore.enums.RepayOrderStatusEnum;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.module.remoting.AbsRabbitmqHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RabbitMqHandler;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayBasicService;
import cn.caijiajia.channelcore.service.common.user.IUserService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.utilities.json.JsonPathBuildUtils;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.rabbitmq.client.CjjRabbitTemplate;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;

import java.util.Date;

import static cn.caijiajia.channelcore.difference.jingdong.constants.JingdongCommonConstant.DATE_TIME_FORMAT;

/**
 * 还款结果推送处理器
 */
@RabbitMqHandler(routeName = JingdongSystemConstant.RouteName_Code, routeKey = "channelcore.queue.repayResult", describe = "【消息】京东还款结果消息")
public class JingdongRepayResultRabbitMqHandler extends AbsRabbitmqHandlerService<RepayResultRabbitMqRequest, RabbitMqProcessResponse> {

    @Resource
    private IUserService userService;
    @Resource
    private IRepayBasicService repayBasicService;
    @Resource
    private CommonService commonService;
    @Resource
    private ILendBasicService lendBasicService;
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
        logger.info("京东接收还款结果消息 : {}", JSON.toJSON(request));
        //由于轮询结果时已经更新了还款订单状态，所以不需要执行公共更新操作了
        //这条消息并没有解析到channel
        RepayOrder repayOrder = repayBasicService.queryBySerialAndChannel(request.getRepaymentId(), request.getChannel());
        Integer tradeAmt =StringUtils.isEmpty(repayOrder.getResultInfo())?0:JsonPathBuildUtils.read(repayOrder.getResultInfo(), "repayAmount", 0);
        String tradeStatus=RepayOrderStatusEnum.REPAY_SUCCESS.name().equals(request.getResult())?"SUCCESS":"FAILURE";
        JingdongRepayResultNotifyBo jingdongRepayResultNotifyBo = JingdongRepayResultNotifyBo.builder()
                .repaymentNo(repayOrder.getSerial())
                .tradeNo(repayOrder.getInnerSerial())
                .tradeType("PAY")
                .tradeStatus(tradeStatus)
                .bizCode("SUCCESS".equals(tradeStatus)? RespJingdongSysCode.SUCCESS.getCode() : RespJingdongSysCode.INV40011.getCode())
                .bizMsg("SUCCESS".equals(tradeStatus)? RespJingdongSysCode.SUCCESS.getMsg() : request.getHandleDesc())
                .tradeAmt(tradeAmt)
                .tradeFinishTime(DateUtil.convert2Str(repayOrder.getUpdatedAt(), DATE_TIME_FORMAT))
                .build();
        //推送还款结果
        JingdongResponseBody notifOut=commonService.egressPost(request.getChannel(), "repayResultNotify", jingdongRepayResultNotifyBo, JingdongResponseBody.class);
        if (notifOut.getBizInfo() == null || ! RespJingdongSysCode.SUCCESS.getCode().equals(notifOut.getBizInfo().getBizCode())) {
            throw new ServiceException(new RuntimeException(notifOut.getBizInfo().getBizMsg()));
        }

        //如果推送对方结果成功，根据场景码给用户发送短信
        if(StringUtils.isNotBlank(request.getSceneCode())){
            JSONObject repayMsg=new JSONObject();
            repayMsg.put("repayStatus", RepayOrderStatusEnum.REPAY_SUCCESS.name().equals(request.getResult())?"SUCCESS":"FAILURE");
            repayMsg.put("failCauseForCustomer",request.getHandleDesc() );
            repayMsg.put("repaySuccessAmount",request.getActualAmount() );
            repayMsg.put("repayFailureAmount", request.getAmount()-request.getActualAmount());
            repayMsg.put("repayWay",request.getRepayApplyResultResp().getRepayWay());
            repayMsg.put("businessType", "API_ASSET");
            repayMsg.put("sceneCode",request.getSceneCode() );
            repayMsg.put("uid", request.getUid());
            repayMsg.put("channel", request.getChannel());
            logger.info("京东发送主动还款场景码短信通知：{}", repayMsg);

            if(configsUtil.sendEvent(request.getChannel())){
                logger.info("{} send by bizevent ：{}",ChannelcoreExchangeConstants.MANUL_REPAY_SCENE_MESSAGE, JSON.toJSONString(repayMsg));
                eventProducer.send(EventCode.USR_RPY_API, (new Date()).getTime(),request.getUid(), repayMsg);
            }else{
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
