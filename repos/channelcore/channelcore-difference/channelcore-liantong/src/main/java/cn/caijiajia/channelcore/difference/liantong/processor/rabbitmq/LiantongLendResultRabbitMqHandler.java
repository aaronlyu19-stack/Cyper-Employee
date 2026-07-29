package cn.caijiajia.channelcore.difference.liantong.processor.rabbitmq;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.difference.liantong.constants.LiantongSystemConstant;
import cn.caijiajia.channelcore.difference.liantong.entity.mqdto.LiantongLendResultNotifyBo;
import cn.caijiajia.channelcore.difference.liantong.entity.mqdto.LiantongNotifOutDTO;
import cn.caijiajia.channelcore.difference.liantong.enums.RespLiantongSysCode;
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
import cn.caijiajia.lendengine.common.constant.LendStatusCode;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.NumberUtil;
import com.alibaba.fastjson.JSON;
import org.apache.commons.lang3.StringUtils;

import javax.annotation.Resource;

@RabbitMqHandler(routeName = LiantongSystemConstant.RouteName_Code, routeKey = "channelcore.queue.lendResult", describe = "【消息】借款结果消息")
public class LiantongLendResultRabbitMqHandler extends AbsRabbitmqHandlerService<LendResultRabbitMqRequest, RabbitMqProcessResponse>{
    @Resource
    private IUserService userService;
    @Resource
    private ILendBasicService lendBasicService;
    @Resource
    private CommonService commonService;
    @Resource
    private ICreditQueryService creditQueryService;
    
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
        logger.info("联通接收借款结果消息 : {}" , JSON.toJSON(request));
        String channel = HttpReqContextLocal.getChannel();
        //判断是不是channelcore授信通过用户，如果是推送额度变更通知
        UserApply ua = creditQueryService.getUserApplyPass(request.getUid(), channel);
        if (null == ua) {
            logger.info("联通借款成功推送额度变更授信成功记录不存在.uid:{}", request.getUid());
            return RabbitMqProcessResponse.builder().build();
        }
        //调用公共借款结果处理逻辑
        LendOrder lendOrder = lendBasicService.dealLendResult(request);
        if (lendOrder == null) {
            logger.warn("API用户在还呗APP借款或已经处理完毕的放款消息");
            return RabbitMqProcessResponse.builder().build();
        }
        //将cuid放入threadLocal方便加密层取值
        HttpReqContextLocal.get().getArguments().put("cuid", lendOrder.getCuid());
        LiantongLendResultNotifyBo.LiantongLendResultNotifyBoBuilder requestBody = 
        		LiantongLendResultNotifyBo.builder();
        if (request.getLendStatus() == LendStatusCode.lent) {
        	requestBody.loanNo(lendOrder.getSerial()).hzfLoanNo(lendOrder.getOrderNo())
        	.loanTime(DateUtil.format(lendOrder.getLentTime(), "yyyyMMddHHmmss"))
        	.withdrawAmount(String.valueOf(lendOrder.getAmount() / 100))
        	.withdrawCardNo(lendOrder.getBankCardNo())
        	.totalInstallmentNo(lendOrder.getStage().toString())
        	.interestRate(String.format("%.4f",NumberUtil.div(request.getCustomerIRR(), 100)))
        	;
        } else if (request.getLendStatus() == LendStatusCode.rejected || request.getLendStatus() == LendStatusCode.lendFailed) {
        	requestBody.loanNo(lendOrder.getSerial()).hzfLoanNo(lendOrder.getOrderNo())
        	.loanTime(DateUtil.format(lendOrder.getUpdatedAt(), "yyyyMMddHHmmss")).status("F")
        	.resultMsg(lendOrder.getMessage())
        	;
        } else {
        	logger.info("状态非法 {} {}" , request.getLendStatus() , request.getOrderNo());
        	return RabbitMqProcessResponse.builder().build();
        }
        requestBody.creditNo(ua.getSerial());
        //推送借款结果
        LiantongNotifOutDTO notifOut = commonService.egressPost(channel, "lendResultNotify", 
        		requestBody.build(), LiantongNotifOutDTO.class);
        if (notifOut == null || notifOut.getCode().equals(RespLiantongSysCode.FAIL.getCode()) ) {
            throw new ServiceException(new RuntimeException(StringUtils
            		.defaultString((null == notifOut)?"回调联通借款结果异常":notifOut.getMsg())));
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
