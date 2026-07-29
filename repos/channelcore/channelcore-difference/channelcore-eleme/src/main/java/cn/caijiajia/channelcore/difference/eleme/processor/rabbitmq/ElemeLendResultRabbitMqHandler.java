package cn.caijiajia.channelcore.difference.eleme.processor.rabbitmq;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.difference.eleme.constants.ElemeSystemConstant;
import cn.caijiajia.channelcore.difference.eleme.entity.mqdto.ElemeLendResultNotifyBo;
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

import javax.annotation.Resource;
import java.math.BigDecimal;

@RabbitMqHandler(routeName = ElemeSystemConstant.ROUTENAME_CODE, routeKey = "channelcore.queue.lendResult", describe = "【消息】借款结果消息")
public class ElemeLendResultRabbitMqHandler extends AbsRabbitmqHandlerService<LendResultRabbitMqRequest, RabbitMqProcessResponse>{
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
        logger.info("饿了么接收借款结果消息 : {}" , JSON.toJSON(request));
        String channel = HttpReqContextLocal.getChannel();
        //判断是不是channelcore授信通过用户
        UserApply ua = creditQueryService.getUserApplyPass(request.getUid(), channel);
        if (null == ua) {
            logger.info("饿了么借款消息处理授信成功记录不存在.uid:{}", request.getUid());
            return RabbitMqProcessResponse.builder().build();
        }

        if (!"API_ELMAPI".equals(request.getLendSource())) {
            logger.info("饿了么借款消息处理非ELMAPI借款.uid:{}", request.getUid());
            return RabbitMqProcessResponse.builder().build();
        }

        //调用公共借款结果处理逻辑
        LendOrder lendOrder = lendBasicService.dealLendResult(request);
        if(HttpReqContextLocal.getArgs().get("lendOrderExtIsNull")!=null&&(Boolean) HttpReqContextLocal.getArgs().get("lendOrderExtIsNull")){
            throw new ServiceException("饿了么用户借款结果记录未匹配");
        }
        if (lendOrder == null) {
            logger.warn("API用户在还呗APP借款或已经处理完毕的放款消息");
            return RabbitMqProcessResponse.builder().build();
        }
        //将cuid放入threadLocal方便加密层取值
        HttpReqContextLocal.get().getArguments().put("cuid", lendOrder.getCuid());
        ElemeLendResultNotifyBo.ElemeLendResultNotifyBoBuilder requestBody =
                ElemeLendResultNotifyBo.builder();
        if (request.getLendStatus() == LendStatusCode.lent) {
        	requestBody.loanOrderNo(lendOrder.getSerial())
                    .loanStatus("true")
                    .loanSubmitTime(DateUtil.format(lendOrder.getLentTime(), "yyyy-MM-dd hh:mm:ss"))
                    .loanAmount(String.format("%.2f",NumberUtil.div(new BigDecimal(lendOrder.getAmount()),100)))
                    .loanTerm(lendOrder.getStage().toString())
                    .loanRate(String.format("%.6f",NumberUtil.div(request.getCustomerIRR(), 100)))
                    .userId(lendOrder.getCuid())
        	;
        } else if (request.getLendStatus() == LendStatusCode.rejected || request.getLendStatus() == LendStatusCode.lendFailed) {
            requestBody.loanOrderNo(lendOrder.getSerial())
        	        .loanSubmitTime(DateUtil.format(lendOrder.getUpdatedAt(), "yyyy-MM-dd hh:mm:ss"))
                    .loanAmount(String.format("%.2f",NumberUtil.div(new BigDecimal(lendOrder.getAmount()),100)))
                    .loanStatus("false")
                    .userId(lendOrder.getCuid())
        	;
        } else {
        	logger.info("状态非法 {} {}" , request.getLendStatus() , request.getOrderNo());
        	return RabbitMqProcessResponse.builder().build();
        }
        //推送借款结果
        commonService.egressPost(channel, "lendResultNotify", requestBody.build(), null);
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
