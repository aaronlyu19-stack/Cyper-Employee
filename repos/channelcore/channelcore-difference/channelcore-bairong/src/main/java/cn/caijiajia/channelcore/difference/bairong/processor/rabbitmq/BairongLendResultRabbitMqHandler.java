package cn.caijiajia.channelcore.difference.bairong.processor.rabbitmq;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrderExt;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.difference.bairong.constants.BairongSystemConstant;
import cn.caijiajia.channelcore.difference.bairong.entity.mqdto.BairongLendResultNotifyBo;
import cn.caijiajia.channelcore.difference.bairong.entity.mqdto.BairongNotifOutDTO;
import cn.caijiajia.channelcore.entity.RabbitMqProcessResponse;
import cn.caijiajia.channelcore.entity.mqdto.LendResultRabbitMqRequest;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.module.remoting.AbsRabbitmqHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RabbitMqHandler;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.common.credit.ICreditQueryService;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.user.IUserService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.lendengine.common.constant.LendStatusCode;
import com.alibaba.fastjson.JSON;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;

@RabbitMqHandler(routeName = BairongSystemConstant.RouteName_Code, routeKey = "channelcore.queue.lendResult", describe = "【消息】借款结果消息")
public class BairongLendResultRabbitMqHandler extends AbsRabbitmqHandlerService<LendResultRabbitMqRequest, RabbitMqProcessResponse> {
    @Resource
    private IUserService userService;
    @Resource
    private ILendBasicService lendBasicService;
    @Resource
    private CommonService commonService;
    @Resource
    private ICreditQueryService creditQueryService;
    @Autowired
    private ConfigsUtil configsUtil;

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
        logger.info("百融接收借款结果消息 : {}" ,JSON.toJSON(request));
        String channel = HttpReqContextLocal.getChannel();
        //判断是不是channelcore授信通过用户，如果是推送额度变更通知
        UserApply ua = creditQueryService.getUserApplyPass(request.getUid(), channel);
        if (null == ua) {
            logger.info("百融借款成功推送额度变更授信成功记录不存在.uid:{}", request.getUid());
            return RabbitMqProcessResponse.builder().build();
        }
        //调用公共借款结果处理逻辑
        LendOrder lendOrder = lendBasicService.dealLendResult(request);
        if (lendOrder == null) {
            logger.warn("API用户在还呗APP借款或已经处理完毕的放款消息");
            return RabbitMqProcessResponse.builder().build();
        }
        LendOrderExt lendOrderExt = lendBasicService.queryExtBySerialAndChannel(lendOrder.getSerial(),lendOrder.getChannel());

        BairongLendResultNotifyBo requestBody = BairongLendResultNotifyBo.builder()
                .loanId(Integer.parseInt(lendOrder.getSerial()))
                .build();

        if (request.getLendStatus() == LendStatusCode.lent) {
            requestBody.setStatus(7001);
            requestBody.setLoanAmount(lendOrder.getAmount().intValue());
            requestBody.setRepayAmount(lendOrder.getAmount().intValue());
            requestBody.setLoanDate(lendOrder.getLentTime().getTime());
            requestBody.setYearRate(String.format("%.4f",request.getCustomerIRR().doubleValue()));
            requestBody.setFundName(configsUtil.getAssetBankName(lendOrderExt.getBank()));
        } else if (request.getLendStatus() == LendStatusCode.rejected || request.getLendStatus() == LendStatusCode.lendFailed) {
            requestBody.setStatus(7003);
            requestBody.setRemark(lendOrder.getMessage());
        } else {
            requestBody.setStatus(7002);
        }
        //推送借款结果
        BairongNotifOutDTO notifOut = commonService.egressPost(channel, "lendResultNotify", requestBody, BairongNotifOutDTO.class);
        if ( notifOut == null || notifOut.getCode() != 0 ) {
        	if (notifOut != null && notifOut.getCode() == 50003) {
        		logger.info("回调联通结果消息 {}" , notifOut.getMessage());
        	} else {
        		throw new ServiceException(new RuntimeException((notifOut == null)?"回调异常"
        				:notifOut.getMessage()));
        	}
        }
        return RabbitMqProcessResponse.builder().build();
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
