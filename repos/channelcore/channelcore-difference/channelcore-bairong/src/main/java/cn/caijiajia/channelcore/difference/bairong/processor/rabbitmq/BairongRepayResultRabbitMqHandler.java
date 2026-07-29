package cn.caijiajia.channelcore.difference.bairong.processor.rabbitmq;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.RepayOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.difference.bairong.constants.BairongSystemConstant;
import cn.caijiajia.channelcore.difference.bairong.entity.mqdto.BairongNotifOutDTO;
import cn.caijiajia.channelcore.difference.bairong.entity.mqdto.BairongRepayResultNotifyBo;
import cn.caijiajia.channelcore.entity.RabbitMqProcessResponse;
import cn.caijiajia.channelcore.entity.mqdto.RepayResultRabbitMqRequest;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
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
import com.alibaba.fastjson.JSON;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;

/**
 * 还款结果推送处理器
 */
@RabbitMqHandler(routeName = BairongSystemConstant.RouteName_Code, routeKey = "channelcore.queue.repayResult", describe = "【消息】百融还款结果消息")
public class BairongRepayResultRabbitMqHandler extends AbsRabbitmqHandlerService<RepayResultRabbitMqRequest, RabbitMqProcessResponse> {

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
        logger.info("百融接收还款结果消息 : {}", JSON.toJSON(request));

        //由于轮询结果时已经更新了还款订单状态，所以不需要执行公共更新操作了
        //这条消息并没有解析到channel
        RepayOrder repayOrder = repayBasicService.queryBySerialAndChannel(request.getRepaymentId(), request.getChannel());
        LendOrder lendOrder = lendBasicService.queryByOrderNoAndChannel(repayOrder.getOrderNo(), repayOrder.getChannel());
        BairongRepayResultNotifyBo requestBody = BairongRepayResultNotifyBo.builder()
                .loanId(Integer.parseInt(lendOrder.getSerial()))
                .swiftNumber(repayOrder.getInnerSerial())
                .status("REPAY_SUCCESS".equals(repayOrder.getStatus()) ? 8001 : 8003)
                .repaymentType(1)
                .periods(repayOrder.getStages().replace("[", "").replace("]", ""))
                .remark(repayOrder.getMessage())
                .build();

        if ("REPAY_SUCCESS".equals(repayOrder.getStatus())) {
            requestBody.setRemark(repayOrder.getMessage());
            requestBody.setAmount(request.getAmount());
            requestBody.setSuccessTime(repayOrder.getUpdatedAt().getTime());
        }

        //推送还款结果
        String channel = repayOrder.getChannel();
        BairongNotifOutDTO notifOut = commonService.egressPost(channel, "repayResultNotify", requestBody, BairongNotifOutDTO.class);
        if (notifOut == null || notifOut.getCode() != 0) {
        	if (notifOut != null && notifOut.getCode() == 50003) {
        		logger.info("回调联通结果消息 {}" , notifOut.getMessage());
        	} else {
        		throw new ServiceException(new RuntimeException((notifOut == null)?"回调异常"
        				:notifOut.getMessage()));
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
