package cn.caijiajia.channelcore.openapi.service.htjr;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import cn.caijiajia.channelcore.config.exception.ParamCheckException;
import cn.caijiajia.channelcore.config.service.notify.ConfigNotifyService;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.constants.enums.PoUserApplyFileTypeEnum;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditApplyRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.FaceInfoReq;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.IdentificationInfoReq;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.ImageInfoReq;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.openapi.entity.htjr.FileDownRequestDto;
import cn.caijiajia.channelcore.openapi.entity.htjr.HtjrDownFileResponse;
import cn.caijiajia.channelcore.service.bo.file.ImagewareBO;
import cn.caijiajia.channelcore.service.common.credit.ICreditSubmitService;
import cn.caijiajia.channelcore.service.common.file.IFileTransferService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.ImageTypeEnum;
import cn.caijiajia.channelcore.service.img.ImageDataService;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import cn.caijiajia.channelcore.utilities.encrptor.des.MD5Util;
import cn.caijiajia.imagedata.common.resp.ImgInfoResp;
import cn.hutool.core.util.StrUtil;

/**
 * oppo授信前置
 *
 * @author wangtaotao
 */
@Service
@Profile(value = {"prod", "pre", "sit", "local", "dev"})
public class HtjrCreditSubmitServiceImpl implements ICreditSubmitService, InitializingBean {
	protected final Logger logger = LoggerFactory.getLogger(getClass());
    @Autowired
    private ImageDataService imageDataService;
    @Autowired
    private ConfigsUtil configsUtil;
    @Autowired
    private ConfigNotifyService configNotifyService;
    @Autowired
    private IFileTransferService fileTransferService;

    @Override
    public String getCreditChannel() {
        return SystemConstant.HTJR_ROUTENAME;
    }

    @Override
    public Boolean beforeCreditSubmitDowloadImgagew(CreditApplyRequest applyRequest) {
    	Map<String, String> imageware = extrImagewareConvert(applyRequest);
    	if (imageware.isEmpty()) {
    		logger.error("警告!影像件转换返回参数为空 异常场景");
    		return true;
    	};
    	//映射BO对象
    	Map<String, ImagewareBO> imagewares = imageware.entrySet().stream().collect(
				Collectors.toMap(p -> p.getKey(), p -> {return ImagewareBO.builder().imgBase64(p.getValue()).build();}));
    	//影像件保存
    	fileTransferService.imagewareSaveIdempotence(applyRequest.getApplyNo(),applyRequest.getCuid(),applyRequest.getChannel(),imagewares);
    	applyRequest.getIdentificationInfoBO().setIdCardFront(Optional.ofNullable(imagewares.get(PoUserApplyFileTypeEnum.IDCARD_FRONT.getImagedata())).map(p ->{
    		return ImageInfoReq.builder().bucketName(p.getBucketName()).fileName(p.getFileName()).filePath(p.getFilePath()).build();
    	}).orElse(applyRequest.getIdentificationInfoBO().getIdCardFront()));
    	applyRequest.getIdentificationInfoBO().setIdCardBack(Optional.ofNullable(imagewares.get(PoUserApplyFileTypeEnum.IDCARD_BACK.getImagedata())).map(p ->{
    		return ImageInfoReq.builder().bucketName(p.getBucketName()).fileName(p.getFileName()).filePath(p.getFilePath()).build();
    	}).orElse(applyRequest.getIdentificationInfoBO().getIdCardBack()));
    	applyRequest.getFaceInfoBO().setFacePhoto(Optional.ofNullable(imagewares.get(PoUserApplyFileTypeEnum.FACE_PHOTO.getImagedata())).map(p ->{
    		return ImageInfoReq.builder().bucketName(p.getBucketName()).fileName(p.getFileName()).filePath(p.getFilePath()).build();
    	}).orElse(applyRequest.getFaceInfoBO().getFacePhoto()));
    	applyRequest.getFaceInfoBO().setPhoto1(Optional.ofNullable(imagewares.get(PoUserApplyFileTypeEnum.FACE01.getImagedata())).map(p ->{
    		return ImageInfoReq.builder().bucketName(p.getBucketName()).fileName(p.getFileName()).filePath(p.getFilePath()).build();
    	}).orElse(applyRequest.getFaceInfoBO().getPhoto1()));
    	applyRequest.getFaceInfoBO().setPhoto2(Optional.ofNullable(imagewares.get(PoUserApplyFileTypeEnum.FACE02.getImagedata())).map(p ->{
    		return ImageInfoReq.builder().bucketName(p.getBucketName()).fileName(p.getFileName()).filePath(p.getFilePath()).build();
    	}).orElse(applyRequest.getFaceInfoBO().getPhoto2()));
    	applyRequest.getFaceInfoBO().setPhoto3(Optional.ofNullable(imagewares.get(PoUserApplyFileTypeEnum.FACE03.getImagedata())).map(p ->{
    		return ImageInfoReq.builder().bucketName(p.getBucketName()).fileName(p.getFileName()).filePath(p.getFilePath()).build();
    	}).orElse(applyRequest.getFaceInfoBO().getPhoto3()));
    	applyRequest.getFaceInfoBO().setPhoto4(Optional.ofNullable(imagewares.get(PoUserApplyFileTypeEnum.FACE04.getImagedata())).map(p ->{
    		return ImageInfoReq.builder().bucketName(p.getBucketName()).fileName(p.getFileName()).filePath(p.getFilePath()).build();
    	}).orElse(applyRequest.getFaceInfoBO().getPhoto4()));
    	return true;
    }
    
    /**
     * 授信前置
     * @param applyRequest 进件报文
     * @return true/ false
     */
    @Override
    public Boolean beforeCreditSubmit(CreditApplyRequest applyRequest) {
        String channel = applyRequest.getChannel();
        String uid = applyRequest.getUid();
        Map<String, String> imageware = extrImagewareConvert(applyRequest);
        // 上传影像件服务
        final List<ImgInfoResp> imgInfoResps = imageDataService.saveBatchImg(
        		MD5Util.md5Hex(StrUtil.format("{}_{}", applyRequest.getApplyNo(),channel)), uid, channel, 
        		        imageware.entrySet().stream().filter(
        		        		map -> Arrays.asList(ImageTypeEnum.FACE_PHOTO.name(),ImageTypeEnum.FACE01.name(),ImageTypeEnum.FACE02.name(),ImageTypeEnum.FACE03.name(),ImageTypeEnum.FACE04.name()).contains(map.getKey())
        		        		).collect(Collectors.toMap(p -> p.getKey(), p -> p.getValue())),
        		        imageware.entrySet().stream().filter(
        		        		map -> Arrays.asList(ImageTypeEnum.IDCARD_FRONT.name(),ImageTypeEnum.IDCARD_BACK.name()).contains(map.getKey())
        		        		).collect(Collectors.toMap(p -> p.getKey(), p -> p.getValue())));
        logger.info("转换用户图片 = {}", JSON.toJSONString(imgInfoResps));
        // 置空，不需要传给AC
        applyRequest.getIdentificationInfoBO().setIdCardFront(null);
        applyRequest.getIdentificationInfoBO().setIdCardBack(null);
        applyRequest.setFaceInfoBO(null);
        return true;
    }

	private Map<String, String> extrImagewareConvert(CreditApplyRequest applyRequest) {
		Map<String , ImagewareBO> uaFile = fileTransferService
				.findImagewareConvBo(applyRequest.getApplyNo(),applyRequest.getChannel(),true);
		// 获取photoUrl
        FaceInfoReq faceInfoBO = applyRequest.getFaceInfoBO();
        String facePhoto = faceInfoBO.getFacePhoto().getFilePath();
        IdentificationInfoReq identificationInfoBO = applyRequest.getIdentificationInfoBO();
        String idCardFront = identificationInfoBO.getIdCardFront().getFilePath();
        String idCardBack = identificationInfoBO.getIdCardBack().getFilePath();
        PreconditionUtil.checkArgument(StringUtils.isNotBlank(facePhoto), () -> new ParamCheckException("人脸照片不能为空"));
        PreconditionUtil.checkArgument(StringUtils.isNotBlank(idCardFront), () -> new ParamCheckException("身份证正面照片不能为空"));
        PreconditionUtil.checkArgument(StringUtils.isNotBlank(idCardBack), () -> new ParamCheckException("身份证反面照片不能为空"));
        Map<String,String> imageware = Maps.newHashMap();
        //++++++++人脸数据
        ImagewareBO imagewareBOfacePhoto = uaFile.get(PoUserApplyFileTypeEnum.FACE_PHOTO.name());
        ImageInfoReq facePhotoImg = new ImageInfoReq();
        // 判断是否存OSS桶
        if (imagewareBOfacePhoto != null) {
        	//读本地OSS桶
        	facePhotoImg.setImgBase64(imagewareBOfacePhoto.getImgBase64());
        } else {
        	//下载渠道图片
        	try {
        		facePhotoImg = this.conventPhoto(facePhoto, applyRequest);
			} catch (Exception e) {
				logger.error("下载人脸照片-大头照失败",e);
			}
        }
        imageware.put(PoUserApplyFileTypeEnum.FACE_PHOTO.name(), facePhotoImg.getImgBase64());
        imageware.put(PoUserApplyFileTypeEnum.FACE01.name(), facePhotoImg.getImgBase64());
        imageware.put(PoUserApplyFileTypeEnum.FACE02.name(), facePhotoImg.getImgBase64());
        imageware.put(PoUserApplyFileTypeEnum.FACE03.name(), facePhotoImg.getImgBase64());
        imageware.put(PoUserApplyFileTypeEnum.FACE04.name(), facePhotoImg.getImgBase64());
        
        //++++++++身份证正面
        ImagewareBO imagewareBOidcardFront = uaFile.get(PoUserApplyFileTypeEnum.IDCARD_FRONT.name());
        ImageInfoReq idCardFrontImg = new ImageInfoReq();
        if (imagewareBOidcardFront != null) {
        	//读本地OSS桶
        	idCardFrontImg.setImgBase64(imagewareBOidcardFront.getImgBase64());
        } else {
        	//下载渠道图片
        	try {
        		idCardFrontImg = this.conventPhoto(idCardFront, applyRequest);
			} catch (Exception e) {
				logger.error("下载身份证正面",e);
			}
        }
        imageware.put(PoUserApplyFileTypeEnum.IDCARD_FRONT.name(), idCardFrontImg.getImgBase64());
        //++++++++身份证反面
        ImagewareBO imagewareBOidcardBack = uaFile.get(PoUserApplyFileTypeEnum.IDCARD_BACK.name());
        ImageInfoReq idCardBackImg = new ImageInfoReq();
        if (imagewareBOidcardBack != null) {
        	//读本地OSS桶
        	idCardBackImg.setImgBase64(imagewareBOidcardBack.getImgBase64());
        } else {
        	//下载渠道图片
        	try {
        		idCardBackImg = this.conventPhoto(idCardBack, applyRequest);
			} catch (Exception e) {
				logger.error("下载身份证反面",e);
			}
        }
        imageware.put(PoUserApplyFileTypeEnum.IDCARD_BACK.name(), idCardBackImg.getImgBase64());
		return imageware;
	}

    /**
     * 根据图片URL和信用申请请求，转换为图片信息请求。
     * 该方法主要用于通过URL获取图片信息，为信用申请流程中的图片处理步骤。
     *
     * @param url 图片的URL地址，用于获取图片信息。
     * @param applyRequest 信用申请请求对象，其中包含用户ID等信息。
     * @return ImageInfoReq对象，包含转换后的图片基本信息。
     * @throws ServiceException 如果URL为空或无效，抛出服务异常。
     */
    public ImageInfoReq conventPhoto(String url, CreditApplyRequest applyRequest) {
        PreconditionUtil.checkArgument(StringUtils.isNotBlank(url), () -> new ServiceException(ChannelBusinessErrorEnum.UNKONW_PHOTO));
        // 获取渠道配置，用于通知设置
        ChannelConfig channelConfig = configsUtil.fetchChannelConfigGray(SystemConstant.HTJR_ROUTENAME);
        String fileEgressAlias = channelConfig.getChannelBaseConfig().getFileEgressAlias();
        String fileDownloadNotify = channelConfig.getCreditConfig().getFileDownloadNotify();
        FileDownRequestDto requestDto = FileDownRequestDto.builder().fileUrls(Collections.singletonList(url)).userId(applyRequest.getCuid()).build();
        // 发送信用结果通知
        HtjrDownFileResponse result = configNotifyService.egressPost(SystemConstant.HTJR_ROUTENAME, fileEgressAlias, "getImageInfo", fileDownloadNotify, JSON.toJSONString(requestDto)
                , Maps.newHashMap(), HtjrDownFileResponse.class, true);
        String value = result.getFileInfos().get(0).getValue();
        return ImageInfoReq.builder().imgBase64(value).build();

    }

    @Override
    public void afterPropertiesSet() throws Exception {
    	logger.info("HtjrCreditSubmitServiceImpl start");
    }


}
