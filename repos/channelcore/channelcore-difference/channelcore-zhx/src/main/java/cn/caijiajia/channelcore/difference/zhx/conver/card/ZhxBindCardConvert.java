package cn.caijiajia.channelcore.difference.zhx.conver.card;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendTrailLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrderExt;
import cn.caijiajia.channelcore.dal.mybatis.model.LendTrailLog;
import cn.caijiajia.channelcore.difference.zhx.constants.ZhxSystemConstant;
import cn.caijiajia.channelcore.difference.zhx.conver.ZhxGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.zhx.entity.webvo.card.ZhxBindCardRequest;
import cn.caijiajia.channelcore.difference.zhx.entity.webvo.card.ZhxBindCardResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.BindCardRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.BindCardResponse;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.sunline.common.StringUtils;
import com.alibaba.fastjson.JSON;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;

@HttpHandlerConvertor(routeName = ZhxSystemConstant.ROUTENAME_CODE_PREFIX, routeKey = "bindCard")
public class ZhxBindCardConvert extends ZhxGroovyHttpConvertor{

	@Resource
	private ILendBasicService lendBasicService;

	@Autowired
	private LendTrailLogWrapMapper lendTrailLogWrapMapper;


	@Override
	public Request convertorToRequest(Object obj) {
		ZhxBindCardRequest request = null ;
		if(obj instanceof String) {
			request = JSON.parseObject((String)obj, ZhxBindCardRequest.class);
			logger.info("zhx绑卡验证码请求参数:{}", obj);
		} else request = (ZhxBindCardRequest)obj;
		if (StringUtils.isNotBlank(request.getLendTrialSerial())){
			LendOrderExt lendOrderExt = lendBasicService.queryExtBySerialAndChannel(request.getLendTrialSerial(), HttpReqContextLocal.getChannel());
			if (lendOrderExt==null) {
				throw new ServiceException(ChannelBusinessErrorEnum.ORDER_NOT_EXIST.getCode(), ChannelBusinessErrorEnum.ORDER_NOT_EXIST.getMsg());
			}
			request.setAssetBank(lendOrderExt.getBank());
			request.setAssetId(lendOrderExt.getAssetId());
		} else {
			LendTrailLog lendTrailLog = lendTrailLogWrapMapper.getLendTrailLogByCuidAndChannelLatest(request.getUserId(),HttpReqContextLocal.getChannel());
			if (lendTrailLog != null) {
				request.setAssetBank(lendTrailLog.getBank());
				request.setAssetId(lendTrailLog.getAssetId());
			}
		}
		return JSON.parseObject(JSON.toJSONString(request), BindCardRequest.class);
	}

	@Override
	public Response convertToDto(Object obj) {
		BindCardResponse response=(BindCardResponse)obj;
		return JSON.parseObject(JSON.toJSONString(response), ZhxBindCardResponse.class);
	}

}
