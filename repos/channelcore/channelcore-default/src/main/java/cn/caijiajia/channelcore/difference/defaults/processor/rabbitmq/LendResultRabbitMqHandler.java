package cn.caijiajia.channelcore.difference.defaults.processor.rabbitmq;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.entity.RabbitMqProcessResponse;
import cn.caijiajia.channelcore.entity.mqdto.LendResultRabbitMqRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendResultPush;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.LendOrderStatusEnum;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.AbsRabbitmqHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RabbitMqHandler;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.user.IUserService;
import com.alibaba.fastjson.JSON;

import javax.annotation.Resource;

/**
 * 借款结果推送处理器
 */
@RabbitMqHandler(routeKey = "channelcore.queue.lendResult", describe = "【消息】借款结果消息")
public class LendResultRabbitMqHandler extends AbsRabbitmqHandlerService<LendResultRabbitMqRequest, RabbitMqProcessResponse> {

    @Resource
    private IUserService userService;
    @Resource
    private ILendBasicService lendBasicService;
    @Resource
    private CommonService commonService;

    @Override
    public void verifyParameter(LendResultRabbitMqRequest request) throws BizException {
        LendResultRabbitMqRequest req = (LendResultRabbitMqRequest) request;
        UserInfo userInfo = userService.queryByUid(req.getUid());
        if (userInfo == null) {
            logger.warn("非api渠道用户，拒绝处理....");
            throw new BizException("非api渠道用户，拒绝处理....");
        }
    }

    @Override
    public RabbitMqProcessResponse handle(LendResultRabbitMqRequest request) {
    	String logJsonStr = JSON.toJSONString(request);
        logger.info("接收借款结果消息 : {}" ,logJsonStr);

        //调用公共借款结果处理逻辑
        LendOrder lendOrder = lendBasicService.dealLendResult(request);
        if (lendOrder == null) {
            logger.warn("API用户在还呗APP借款或已经处理完毕的放款消息");
            return null;
        }
        //直接调用借款结果查询接口返回消息体
        LendResultPush lendResultPush = getOrderInfo(lendOrder.getSerial(), lendOrder.getCuid());
        //推送借款结果
        String channel = lendOrder.getChannel();
        commonService.egressPost(channel, "lendResultNotify", lendResultPush, null);
        return (RabbitMqProcessResponse) convertToDto(null);
    }

    private LendResultPush getOrderInfo(String thirdOrderNo, String userId) {
        String channel = HttpReqContextLocal.getChannel();


        LendOrder lendOrder = lendBasicService.queryBySerialAndChannel(thirdOrderNo, channel);
        if (lendOrder == null) {
            throw new BizException(ChannelBusinessErrorEnum.ORDER_NOT_EXIST.getCode(),
                    ChannelBusinessErrorEnum.ORDER_NOT_EXIST.getMsg());
        }

        LendResultPush lendResultPush = LendResultPush.builder()
                .userId(userId)
                .thirdOrderNo(thirdOrderNo)
                .build();

        convertResult(lendOrder, lendResultPush);
        lendResultPush.setResultTime(lendOrder.getUpdatedAt().getTime());
        return lendResultPush;
    }

    private void convertResult(LendOrder lendOrder, LendResultPush response) {
        LendOrderStatusEnum status = LendOrderStatusEnum.valueOf(lendOrder.getLoanStatus());
        switch (status) {
            case SUBMIT_FAIL:
                response.setResult(RespChannelCoreCode.STATUS_F.getCode());
                response.setReasonCode(ChannelBusinessErrorEnum.SUBMIT_FAIL.getCode());
                response.setReasonMsg(ChannelBusinessErrorEnum.SUBMIT_FAIL.getMsg());
                break;
            case LEND_FAIL: {
                response.setResult(RespChannelCoreCode.STATUS_F.getCode());
                response.setReasonCode(ChannelBusinessErrorEnum.LEND_FAIL.getCode());
                response.setReasonMsg(ChannelBusinessErrorEnum.LEND_FAIL.getMsg());
                break;
            }
            case LEND_SUCCESS:
            case PAY_OFF:
                response.setResult(RespChannelCoreCode.STATUS_S.getCode());
                break;
            case PROCESSING:
                response.setResult(RespChannelCoreCode.STATUS_P.getCode());
                break;
            case CREATED:
                response.setResult(RespChannelCoreCode.STATUS_U.getCode());
                break;
            default:
                response.setResult(RespChannelCoreCode.STATUS_U.getCode());
        }

    }

    @Override
    public Object convertToDo(Request request) {
        return null;
    }

    @Override
    public Response convertToDto(Object value) {
        return RabbitMqProcessResponse.builder().build();
    }

}
