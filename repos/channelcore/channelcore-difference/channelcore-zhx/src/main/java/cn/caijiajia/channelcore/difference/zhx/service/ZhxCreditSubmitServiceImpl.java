package cn.caijiajia.channelcore.difference.zhx.service;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.ImageInfoReq;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.CommonGraySwitch;
import cn.caijiajia.imagedata.common.resp.ImgInfoResp;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import cn.caijiajia.channelcore.difference.zhx.constants.ZhxSystemConstant;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditApplyRequest;
import cn.caijiajia.channelcore.service.common.credit.ICreditSubmitService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Map;
@Slf4j
@Service
public class ZhxCreditSubmitServiceImpl implements ICreditSubmitService{

	@Autowired
	private ConfigsUtil configsUtil;

	@Autowired
	private ZhxUserImageService zhxUserImageService;

	@Autowired
	private ZhxUserImageNewService zhxUserImageNewService;
	
	@Override
	public String getCreditChannel() {
		return ZhxSystemConstant.ROUTENAME_CODE_VIVO;
	}

	@Override
	public Boolean beforeCreditSubmit(CreditApplyRequest applyRequest) {
		String uid = applyRequest.getUid();
		String channel = applyRequest.getChannel();
		// 文件处理
		// 是否灰度内
		boolean isGray = configsUtil.commonInGray(CommonGraySwitch.IMG_DATA, channel, uid);
		// 新流程
		if (isGray) {
			log.info("走新流程imgData服务,channel = {},uid = {}, ext = {}", channel, uid,
					JSON.toJSONString(applyRequest.getExtendData()));
			newImgDataBeforeCreditSubmit(applyRequest);
		} else {
			// 老流程
			log.info("走老流程上传oss,channel = {},uid = {}", channel, uid);
			oldBeforeCreditSubmit(applyRequest);
		}
		return true;
	}


	/**
	 * 老逻辑-上传OSS
	 */
	private void oldBeforeCreditSubmit(CreditApplyRequest applyRequest) {
		Map<String, ImageInfoReq> userImages = zhxUserImageService.getUserImages(applyRequest.getApplyNo(),
				applyRequest.getChannel());
		//身份证正反面
		ImageInfoReq certFrontImageId = userImages.get("idCardFront");
		ImageInfoReq certBackImageId = userImages.get("idCardBack");
		applyRequest.getIdentificationInfoBO().setIdCardFront(certFrontImageId);
		applyRequest.getIdentificationInfoBO().setIdCardBack(certBackImageId);
		// 人脸
		applyRequest.getFaceInfoBO().setFacePhoto(userImages.get("facePhoto"));
		applyRequest.getFaceInfoBO().setPhoto1(userImages.get("facePhoto"));
		applyRequest.getFaceInfoBO().setPhoto2(userImages.get("facePhoto"));
		applyRequest.getFaceInfoBO().setPhoto3(userImages.get("facePhoto"));
		applyRequest.getFaceInfoBO().setPhoto4(userImages.get("facePhoto"));
	}


	/**
	 * 新逻辑-图片上传到imgData服务
	 *
	 * @param applyRequest
	 */
	private void newImgDataBeforeCreditSubmit(CreditApplyRequest applyRequest) {
		List<ImgInfoResp> userImages = zhxUserImageNewService.getUserImages(applyRequest.getApplyNo(),
				applyRequest.getChannel(), applyRequest.getUid());
		log.info("{}转换用户图片 = {}",applyRequest.getChannel(),JSON.toJSONString(userImages));
		// 置空，不需要传给AC
		applyRequest.getIdentificationInfoBO().setIdCardFront(null);
		applyRequest.getIdentificationInfoBO().setIdCardBack(null);
		applyRequest.setFaceInfoBO(null);
	}

}
