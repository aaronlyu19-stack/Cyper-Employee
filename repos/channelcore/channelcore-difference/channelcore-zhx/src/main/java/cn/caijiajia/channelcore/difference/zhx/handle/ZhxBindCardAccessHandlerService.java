package cn.caijiajia.channelcore.difference.zhx.handle;

import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import javax.annotation.Resource;

import cn.caijiajia.channelcore.service.bo.lend.LendRouteV3BO;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.BindCardWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.BindCard;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrderExt;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.difference.zhx.entity.webvo.card.ZhxBindCardAccessRequest;
import cn.caijiajia.channelcore.difference.zhx.entity.webvo.card.ZhxBindCardAccessResponse;
import cn.caijiajia.channelcore.difference.zhx.entity.webvo.card.ZhxBindCardAccessResponse.ZhxBindCardInfo;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendTrialRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendTrialResponse;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.module.remoting.AbsRestFulHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RestFulHandler;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.lend.impl.LendBasicServiceImpl;
import cn.caijiajia.channelcore.service.common.user.IUserService;
import cn.caijiajia.channelcore.service.consts.CommonConsts;
import cn.caijiajia.channelcore.service.defaults.ILendHandlerService;
import cn.caijiajia.channelcore.service.localized.UserApplyLocalService;
import cn.hutool.core.lang.UUID;
import cn.hutool.core.util.StrUtil;

@RestFulHandler(name = "zhxBindCardAccess", describe = "【接口】二次绑卡准入")
public class ZhxBindCardAccessHandlerService extends AbsRestFulHandlerService<ZhxBindCardAccessRequest, ZhxBindCardAccessResponse>{
	@Autowired
    private ILendHandlerService lendHandlerService;
	@Resource
    private IUserService userService;
	@Autowired
	private UserApplyLocalService userApplyLocalService;
	@Resource
    private BindCardWrapMapper bindCardWrapMapper;
	@Autowired
	private LendBasicServiceImpl lendBasicServiceImpl;
	
	@Override
	public void verifyParameter(ZhxBindCardAccessRequest request) throws BizException {
		String thirdOrdeNo = request.getThirdOrderNo();
		///借款二次绑卡准入
		if (StringUtils.isBlank(thirdOrdeNo)) {
			///借款金额不能小于50000（分）
			if ( (request.getAmount() == null 
					|| request.getAmount() < 50000) ) {
				throw new BizException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode(),"参数不合法,借款金额不能小于500元");
			}
			if (request.getStage() == null)
				throw new BizException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode(),"参数不合法,借款期数不能为空");
		}
		UserInfo userInfo = userService.queryByCuidAndChannel(request.getUserId(), HttpReqContextLocal.getChannel());
        if (userInfo == null) {
            throw new BizException(ChannelBusinessErrorEnum.USER_NOT_EXIST.getCode(),
                    ChannelBusinessErrorEnum.USER_NOT_EXIST.getMsg());
        }
	}

	@Override
	public ZhxBindCardAccessResponse handle(ZhxBindCardAccessRequest request) throws ServiceException {
		String assetBank = screenAssetBankVal(request);
		List<BindCard> bindCards = bindCardWrapMapper.getUserCards(request.getUserId(), HttpReqContextLocal.getChannel(), "DEBIT", "Y");
		Map<String,Integer> totalSignNumGroup = null;
		if (!bindCards.isEmpty()) {
			final String filterAssetBank = StringUtils.defaultIfBlank(assetBank, CommonConsts.PAYMENT_BIND_CARD);
			totalSignNumGroup =
					bindCards.stream()
					.filter(bindCardsByPayment -> 
					    filterAssetBank.equals(bindCardsByPayment.getAssetBank())
					    &&
					    request.getBankCardNo().equals(bindCardsByPayment.getBankCardNo())
					    )
					.collect(
							Collectors.groupingBy(
									bindCard -> StrUtil.format("{}_{}_{}_{}", 
											bindCard.getBankCardNo(),
											bindCard.getIdNo(),
											bindCard.getName(),
											bindCard.getAssetBank() 
											),Collectors.summingInt(BindCard::getSignNum)));
		}
		return convertToDto(totalSignNumGroup);
	}

	/**
	 * <strong>筛选出资金方</strong>
	 * 
	 * @param request
	 * @return
	 */
	private String screenAssetBankVal(ZhxBindCardAccessRequest request) {
		String assetBank = null;
		/////二次绑卡还款准入
		if (StringUtils.isNotBlank(request.getThirdOrderNo())) {
			LendOrderExt lendOrder = lendBasicServiceImpl.queryExtBySerialAndChannel(request.getThirdOrderNo(), HttpReqContextLocal.getChannel());
			if (lendOrder == null) {
	            throw new BizException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode(),"参数不合法,借款订单号非法");
	        }
			assetBank = lendOrder.getBank();
		} else { /////二次绑卡借款准入
			   UserApply ua = userApplyLocalService
					      .getUserApplyPassByCuid(request.getUserId(), HttpReqContextLocal.getChannel());
			   if (ua == null) { ///首借-二次绑卡借款准入
				   assetBank = CommonConsts.PAYMENT_BIND_CARD; // 默认绑定 ’PAYMENT‘
			   } else { ///复借-二次绑卡借款准入
				   /// 因借款试算无法返回路由不到资方的情况,所以需要单独调用借款路由接口,有异常抛出交给上游处理
				   lendBasicServiceImpl.getLendRoute(LendRouteV3BO.assembleLendRouteV3BO(ua.getUid(), ua.getChannel(), request.getAmount(), request.getStage(),null, null));

				   LendTrialResponse lendTrial = null;
				   try {
					   lendTrial = lendHandlerService.lendTrial(LendTrialRequest.builder().userId(request.getUserId())
								.requestNo(UUID.randomUUID().toString()).amount(request.getAmount()).stage(request.getStage())
								.build());
					   assetBank = lendTrial.getAssetBank();
				   } catch (Exception e) {
					   logger.warn("[二次绑卡准入]借款试算失败" , e);
				   }
			   }
		}
		return assetBank;
	}
	
	@Override
	public Object convertToDo(Request request) {
		return null;
	}

	@SuppressWarnings("unchecked")
	@Override
	public ZhxBindCardAccessResponse convertToDto(Object var1) {
		if (var1 == null) {
			//返回准入失败
			return ZhxBindCardAccessResponse.ZhxBindCardAccessResponse().allowed(false)
					.build();
		}
		/////只会有一条
		Map<String,Integer> totalSignNumGroup = (Map<String,Integer>)var1;
		if (totalSignNumGroup.isEmpty()) {
			//返回准入失败
			return ZhxBindCardAccessResponse.ZhxBindCardAccessResponse().allowed(false)
					.build();
		}
		Iterator<String> keys = totalSignNumGroup.keySet().iterator();
		ZhxBindCardAccessResponse.ZhxBindCardAccessResponseBuilder builder = 
				ZhxBindCardAccessResponse.ZhxBindCardAccessResponse();
		builder.allowed(true);
		String sp[] = null;
		Integer totalSignNum = 0;
		while (keys.hasNext()) {
			String key = (String) keys.next();
			totalSignNum = totalSignNumGroup.get(key);
			sp = key.split("_");
			break;
		}
		ZhxBindCardInfo info = new ZhxBindCardInfo();
		                info.setBankCardNo(sp[0]);
		                info.setIdNo(sp[1]);
		                info.setName(sp[2]);
		                info.setAssetBank(sp[3]);
		                info.setSignNum(totalSignNum);
		return builder.zhxBindCardInfo(info).build();
		
	}

}
