package cn.caijiajia.channelcore.difference.ppd.processor.rabbitmq;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.difference.ppd.constants.PPdSystemConstant;
import cn.caijiajia.channelcore.difference.ppd.entity.webvo.PPdNotifOutDTO;
import cn.caijiajia.channelcore.difference.ppd.entity.webvo.credit.PPdAdjustlimitAndFeeNotifyBo;
import cn.caijiajia.channelcore.entity.RabbitMqProcessResponse;
import cn.caijiajia.channelcore.entity.mqdto.AdjustLimitList;
import cn.caijiajia.channelcore.entity.mqdto.AdjustPriceList;
import cn.caijiajia.channelcore.entity.mqdto.AvailableQuotaChangeRabbitMqRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditResponse;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.AbsRabbitmqHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RabbitMqHandler;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.common.credit.ICreditQueryService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.collections.CollectionUtils;

import javax.annotation.Resource;
import java.util.List;

@RabbitMqHandler(routeName = PPdSystemConstant.RouteName_Code,routeKey = "channelcore.queue.availableQuota.change",describe = "【消息】拍拍贷调额通知")
public class PPdQuotaChangeRabbitMqHandler extends AbsRabbitmqHandlerService<AvailableQuotaChangeRabbitMqRequest, RabbitMqProcessResponse> {
    @Resource
    private CommonService commonService;
    @Resource
    private ICreditQueryService creditQueryService;
    @Resource
    private ConfigsUtil configsUtil;
    @Resource
    private UserApplyWrapMapper userApplyWrapMapper;
    
	@Override
	public void verifyParameter(AvailableQuotaChangeRabbitMqRequest request) 
			throws BizException {
	}

	@Override
	public RabbitMqProcessResponse handle(AvailableQuotaChangeRabbitMqRequest request) 
			         throws ServiceException {
		logger.info("拍拍贷调额消息:{}",JSONObject.toJSONString(request));
		//查询授信信息
        QueryCreditResponse queryCreditResponse = creditQueryService.creditQuery(request.getUid()
        		,request.getChannel());
        if (!RespChannelCoreCode.STATUS_S.getCode().equals(queryCreditResponse.getResult())) {
        	logger.info("三方进件号:{} 状态不是审核通过，非法!忽略",queryCreditResponse.getApplyNo());
        	throw new BizException("非法的状态!");
        }
		PPdAdjustlimitAndFeeNotifyBo notify = PPdAdjustlimitAndFeeNotifyBo.builder()
				.orderNo(queryCreditResponse.getApplyNo())
				.build();
		List<Integer> loanTerm = queryCreditResponse.getLoanTerm();
		if(CollectionUtils.isNotEmpty(loanTerm)){
			notify.setPeriods(loanTerm);//	审批范围-期数	string	否	string需要按照如”[1,2,3]”格式返回
		}

        if(request.getAdjustLimitList()!=null){
			AdjustLimitList adjustLimit=request.getAdjustLimitList();
        	//调额
			UserApply applyLocalData = userApplyWrapMapper.getUserApply(request.getUid(),request.getChannel());
            //原始额度
            notify.setOriginalTotalAmount(applyLocalData.getCreditLimit());
			if (adjustLimit.getLimit().intValue() !=
					applyLocalData.getCreditLimit().intValue()) {
				UserApply userApply = new UserApply();
				userApply.setId(queryCreditResponse.getUserApplyPrimaryId());
				userApply.setCreditLimit(adjustLimit.getLimit());
				userApply.setAssetLimit(queryCreditResponse.getLimit());
				userApplyWrapMapper.updateByPrimaryKeySelective(userApply);
			}
			notify.setAmountChangeType(adjustLimit.getChangeType().contains("UP")?"101":"102");
			notify.setCurrentTotalAmount(adjustLimit.getLimit());
			notify.setAvailableAmount(queryCreditResponse.getMaxAmount());
			notify.setMinAmount(queryCreditResponse.getMinAmount());
		}
		if(request.getAdjustPriceList()!=null){
			AdjustPriceList adjustPrice=request.getAdjustPriceList();
        	//调价
			notify.setRateChangeType(adjustPrice.getMsgType().contains("UP")?"101":"102");
			//新费率
			List<Float> loanRates = queryCreditResponse.getLoanRate();
			notify.setCurrentRate(String.valueOf(loanRates.get(loanRates.size() - 1) * 100));
		}


        //调额通知第三方
        PPdNotifOutDTO outDto = commonService.
        		egressPost(request.getChannel(), "availableQuotaChangeNotify", notify, PPdNotifOutDTO.class);
        if (outDto.getCode() != 200) {
        	logger.warn("调额通知返回结果非成功! code:"+outDto.getCode()+";mgs:"+outDto.getMsg());
        	throw new ServiceException(new RuntimeException(outDto.getMsg()));
        }
		return RabbitMqProcessResponse.builder().build();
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
