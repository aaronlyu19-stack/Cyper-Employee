package cn.caijiajia.channelcore.service.common.credit.impl;

import java.util.List;
import java.util.Optional;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserInfoWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyLog;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditApplyRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.FaceInfoReq;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.IdentificationInfoReq;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.ImageInfoReq;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.UserBaseInfoReq;
import cn.caijiajia.channelcore.integration.http.feign.riskbizcore.AuditRealNameAuthentiReq;
import cn.caijiajia.channelcore.integration.http.feign.riskbizcore.AuditRealNameAuthentiResp;
import cn.caijiajia.channelcore.integration.http.feign.riskbizcore.RiskbizcoreFeignClient;
import cn.caijiajia.channelcore.service.bo.credit.CreditRealNameMobileChanngeBO;
import cn.caijiajia.channelcore.service.common.credit.ICreditBeforeRealNameAuthenService;
import cn.caijiajia.channelcore.service.common.credit.ICreditSubmitService;
import cn.caijiajia.channelcore.service.consts.ChannelBizflowFactsContants;
import cn.caijiajia.channelcore.utilities.encrptor.des.MD5Util;
import cn.caijiajia.userauth.common.req.ApiChangeMobileReq;
import cn.caijiajia.userauth.feignclient.UserauthFeignClient;
import cn.hutool.core.util.StrUtil;

@Service
public class CreditBeforeRealNameAuthenServiceImpl implements ICreditBeforeRealNameAuthenService{
	protected final Logger logger = LoggerFactory.getLogger(getClass());
	@Autowired
	private List<ICreditSubmitService> creditSubmitServiceList;
	@Autowired
	private UserApplyLogWrapMapper userApplyLogWrapMapper;
	@Autowired
	private UserInfoWrapMapper userInfoWrapMapper;
	@Autowired
	private RiskbizcoreFeignClient riskbizcoreFeignClient;
	@Autowired
	private UserauthFeignClient userauthFeignClient;
	
	@Override
	public CreditRealNameMobileChanngeBO realNameMobileChannge(String channel, String lawId, String uid, CreditApplyRequest car){
		ICreditSubmitService creditSubService = creditSubmitServiceList.stream().filter(service -> service.getCreditChannel().equals(channel))
				.findFirst().orElseThrow(() -> new IllegalStateException("警告,ICreditSubmitService 为空！请在渠道实现具体逻辑"));
		if (car == null) {
			UserApplyLog ualog = userApplyLogWrapMapper.getUserApplyLogByLawIdLatest(lawId, channel);
			car = JSON.parseObject(ualog.getApplyInfo(), CreditApplyRequest.class);
		}
		car.setUid(uid);car.setLawId(lawId);car.setChannel(channel);
		JSONObject channelParams = car.getChannelParams();
		Optional<Object> realName = Optional.ofNullable(channelParams.get(ChannelBizflowFactsContants.FACTS_CREDIT_REALNAME_MOBILE_CHANNGE));
		if (!realName.isPresent() || realName.get() == Boolean.FALSE) {
			String errStr = "没有满足实名修改条件";
			logger.info("实名修改条件不满足! 原因:{} channel:{} lawid:{}",errStr,channel,lawId);
			return CreditRealNameMobileChanngeBO.builder()
					.result(CreditRealNameMobileChanngeBO.RealNameMbileChanngeResultEnum.NO_NEED)
					.buildCreditApplyRequest(car)
					.message(errStr)
					.build();
		}
		IdentificationInfoReq identif =  car.getIdentificationInfoBO();
		FaceInfoReq faceInfo = car.getFaceInfoBO();
		// 风险实名要求大头照必传
		if (StringUtils.isBlank(Optional.ofNullable(faceInfo).map(FaceInfoReq::getFacePhoto)
				.map(ImageInfoReq::getBucketName).orElse(null)) ) {
			creditSubService.beforeCreditSubmitDowloadImgagew(car);
		}
		String fpBucketname = Optional.ofNullable(faceInfo).map(FaceInfoReq::getFacePhoto).map(ImageInfoReq::getBucketName).orElse(null);
		String fpFileName = Optional.ofNullable(faceInfo).map(FaceInfoReq::getFacePhoto).map(ImageInfoReq::getFileName).orElse(null);
		String fpFilePath = Optional.ofNullable(faceInfo).map(FaceInfoReq::getFacePhoto).map(ImageInfoReq::getFilePath).orElse(null);
		ImageInfoReq idCardFront = Optional.ofNullable(identif).map(IdentificationInfoReq::getIdCardFront).orElse(null);
		ImageInfoReq idCardBack = Optional.ofNullable(identif).map(IdentificationInfoReq::getIdCardBack).orElse(null);
		if (StringUtils.isBlank(fpBucketname) || StringUtils.isBlank(fpFileName) || StringUtils.isBlank(fpFilePath)) {
			String errStr = "渠道下载影像件失败不能执行后续动作";
			logger.info("实名修改条件不满足! 原因:{} channel:{} lawid:{}",errStr,channel,lawId);
			return CreditRealNameMobileChanngeBO.builder()
					.result(CreditRealNameMobileChanngeBO.RealNameMbileChanngeResultEnum.FAIL)
					.buildCreditApplyRequest(car)
					.message(errStr)
					.build();
		}
		UserBaseInfoReq base = car.getUserBaseInfoBO();
		AuditRealNameAuthentiResp realNameAuth = null;
		try {
			realNameAuth = riskbizcoreFeignClient.realName(AuditRealNameAuthentiReq.builder()
					.name(base.getName()).mobile(base.getMobile()).idNo(base.getIdentificationNo()).idBack(idCardBack).idFront(idCardFront)
					.liveNess(faceInfo.getFacePhoto()).bizSerialNo(MD5Util.md5Hex(car.getApplyNo()))
					.uid(MD5Util.md5Hex(StrUtil.format("{}{}", base.getIdentificationNo(),base.getMobile()))).channel(channel)
					.build());
		} catch (Exception e) {
			String errStr = "实名认证调用riskbizcore异常";
			logger.info("实名修改条件不满足! 原因:{} channel:{} lawid:{}",errStr,channel,lawId);
			return CreditRealNameMobileChanngeBO.builder()
					.result(CreditRealNameMobileChanngeBO.RealNameMbileChanngeResultEnum.UNKNOWN)
					.buildCreditApplyRequest(car)
					.message(errStr)
					.build();
		}
		if (realNameAuth.isAuditing()) {
			String errStr = "实名认证审核中";
			logger.info("实名修改条件不满足! 原因:{} channel:{} lawid:{}",errStr,channel,lawId);
			return CreditRealNameMobileChanngeBO.builder()
					.result(CreditRealNameMobileChanngeBO.RealNameMbileChanngeResultEnum.AUDIT)
					.buildCreditApplyRequest(car)
					.message(errStr)
					.build();
		} else {
			if (realNameAuth.isReject()) {
				String errStr = "实名认证不通过,进件提交失败处理";
				logger.info("实名修改条件不满足! 原因:{} channel:{} lawid:{}",errStr,channel,lawId);
				userInfoWrapMapper.deleteByUidAndChannel(uid, channel);
				return CreditRealNameMobileChanngeBO.builder()
						.result(CreditRealNameMobileChanngeBO.RealNameMbileChanngeResultEnum.FAIL)
						.buildCreditApplyRequest(car)
						.message(errStr)
						.build();
			}
		}
		try {
			ApiChangeMobileReq channelMobile = new ApiChangeMobileReq();
			channelMobile.setApiChannel(channel);
			channelMobile.setNewMobile(car.getUserBaseInfoBO().getMobile());
			channelMobile.setUid(uid);
			channelMobile.setLawId(lawId);
			userauthFeignClient.apiChangeMobile(channelMobile);
		} catch (Exception e) {
			String errStr = "实名手机号修改失败";
			logger.info("实名修改条件不满足! 原因:{} channel:{} lawid:{}",errStr,channel,lawId);
			return CreditRealNameMobileChanngeBO.builder()
					.result(CreditRealNameMobileChanngeBO.RealNameMbileChanngeResultEnum.FAIL)
					.buildCreditApplyRequest(car)
					.message(errStr)
					.build();
		}
		return CreditRealNameMobileChanngeBO.builder()
				.result(CreditRealNameMobileChanngeBO.RealNameMbileChanngeResultEnum.SUCCESS)
				.buildCreditApplyRequest(car)
				.build();
	}

}
