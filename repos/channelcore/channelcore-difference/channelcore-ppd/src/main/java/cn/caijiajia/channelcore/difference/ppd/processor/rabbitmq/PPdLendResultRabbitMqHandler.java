package cn.caijiajia.channelcore.difference.ppd.processor.rabbitmq;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.difference.ppd.constants.PPdSystemConstant;
import cn.caijiajia.channelcore.difference.ppd.entity.webvo.PPdNotifOutDTO;
import cn.caijiajia.channelcore.difference.ppd.entity.webvo.lend.PPdLendResultPush;
import cn.caijiajia.channelcore.entity.RabbitMqProcessResponse;
import cn.caijiajia.channelcore.entity.mqdto.LendResultRabbitMqRequest;
import cn.caijiajia.channelcore.entity.mqdto.LoanAccrualRabbitMqRequest;
import cn.caijiajia.channelcore.enums.LendOrderStatusEnum;
import cn.caijiajia.channelcore.enums.LimitChangeEnum;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.integration.mq.ChannelcoreProductImpl;
import cn.caijiajia.channelcore.module.remoting.AbsRabbitmqHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RabbitMqHandler;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.common.card.ICardBasicService;
import cn.caijiajia.channelcore.service.common.credit.ICreditQueryService;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.lend.ILendQueryService;
import cn.caijiajia.channelcore.service.common.user.IUserService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.lendengine.common.constant.LendStatusCode;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.ImmutableMap;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.Arrays;

/**
 * 借款结果推送处理器
 */
@Slf4j
@RabbitMqHandler(routeName = PPdSystemConstant.RouteName_Code, routeKey = "channelcore.queue.lendResult", describe = "【消息】借款结果消息")
public class PPdLendResultRabbitMqHandler extends AbsRabbitmqHandlerService<LendResultRabbitMqRequest, RabbitMqProcessResponse> {

    @Resource
    private IUserService userService;
    @Resource
    private ILendBasicService lendBasicService;
    @Resource
    private CommonService commonService;
    @Resource
    private ICardBasicService cardBasicService;
    @Resource
    private ILendQueryService lendQueryService;
    @Resource
    private ConfigsUtil configsUtil;
    @Resource
    private ICreditQueryService creditQueryService;
    @Autowired
    private ChannelcoreProductImpl channelcoreProductImpl;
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
        logger.info("拍拍贷接收借款结果消息 : " + JSON.toJSONString(request));
        String channel = HttpReqContextLocal.getChannel();
        //判断是不是channelcore授信通过用户，如果是推送额度变更通知
        UserApply ua = creditQueryService.getUserApplyPass(request.getUid(), channel);
        if (null == ua) {
            log.info("拍拍贷借款成功推送额度变更授信成功记录不存在.uid:{}", request.getUid());
            return RabbitMqProcessResponse.builder().build();
        }
        //调用公共借款结果处理逻辑
        LendOrder lendOrder = lendBasicService.dealLendResult(request);
        if (lendOrder == null) {
            logger.warn("API用户在还呗APP借款或已经处理完毕的放款消息");
            return RabbitMqProcessResponse.builder().build();
        }

        PPdLendResultPush ppdLendResultPush = PPdLendResultPush.builder()
                .orderNo(ua.getSerial())
                .loanNo(lendOrder.getSerial())
                .assetType(1)
                .orderStatus(convertOrderStatus(LendOrderStatusEnum.valueOf(lendOrder.getLoanStatus())))
//                .assetStatus()
//                .subStatus()
                .loanAmount(lendOrder.getAmount())
                .loanPeriod(lendOrder.getStage())
                .updateTime(lendOrder.getUpdatedAt().getTime()/1000)
                .reason(request.getFailedReason())
//                .addProductOrderNo()
                .canApplyTime(System.currentTimeMillis()/1000)
//                .remark()
                .build();

        if (request.getLendStatus() == LendStatusCode.lent) {
            //放款成功且是本渠道授信通过用户推送额度
            ppdLendResultPush.setLoanTime(request.getLendResultTime().getTime()/1000);
            ppdLendResultPush.setAssetStatus(ImmutableMap.of("type",1,"status",1));
        }else if(request.getLendStatus() == LendStatusCode.rejected || request.getLendStatus() == LendStatusCode.lendFailed){
            ppdLendResultPush.setAssetStatus(ImmutableMap.of("type",1,"status",-1));
        }
        //推送借款结果
        PPdNotifOutDTO outDto =commonService.egressPost(lendOrder.getChannel(), "lendResultNotify", ppdLendResultPush, PPdNotifOutDTO.class);
        if (outDto.getCode() != 200) {
            logger.warn("返回结果非成功! code:"+outDto.getCode()+";mgs:"+outDto.getMsg());
            throw new ServiceException(new RuntimeException(outDto.getMsg()));
        }
        //借款成功 发送还款计划消息
        if (LendOrderStatusEnum.isLendSuccess(lendOrder.getLoanStatus())) {
            LoanAccrualRabbitMqRequest req = new LoanAccrualRabbitMqRequest();
            req.setChannel(channel);
            req.setOrderNos(Arrays.asList(request.getOrderNo()));
            req.setLimitChangeType(LimitChangeEnum.DOWN);
            req.setUid(lendOrder.getUid());
            channelcoreProductImpl.sendRouterEventExceedMsg(channel, "channelcore.queue.loanCalc", req);
        }
        return (RabbitMqProcessResponse) convertToDto(null);
    }
    private int convertOrderStatus(LendOrderStatusEnum lendOrderStatus) {
        switch (lendOrderStatus) {
            case CREATED:
            case PROCESSING:
                return 160;
            case SUBMIT_FAIL:
            case LEND_FAIL:
                return 169;
            case LEND_SUCCESS:
                return 170;
            case PAY_OFF:
                return 200;
            default:
                return 90;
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
