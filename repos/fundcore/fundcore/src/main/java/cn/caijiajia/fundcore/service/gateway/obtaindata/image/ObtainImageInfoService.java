package cn.caijiajia.fundcore.service.gateway.obtaindata.image;

import cn.caijiajia.awsservice.S3Service;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.feature.FeatureKeyConstant;
import cn.caijiajia.fundcore.feign.imagedata.FundCoreImageDataService;
import cn.caijiajia.fundcore.feign.imagedata.bo.IdCardImageInfoBo;
import cn.caijiajia.fundcore.feign.imagedata.bo.ImageDataFacePhotoBo;
import cn.caijiajia.fundcore.feign.imagedata.bo.QueryImageInfoBo;
import cn.caijiajia.fundcore.service.fundcore.common.GrayReleaseService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.base.ObtainDataAdaptor;
import cn.caijiajia.fundcore.service.gateway.obtaindata.image.resp.ImageInfoResp;
import cn.caijiajia.fundcore.util.CompressPictureUtil;
import cn.caijiajia.utils.crypto.Base64Utils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Strings;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.io.IOException;
import java.io.InputStream;
import java.util.*;

/**
 * 客户影像资料获取
 *
 * @Author wangjingyuan
 * @Date 2019-06-22 12:14
 * @Version 1.0
 **/
@Slf4j
@Service
@Deprecated
public class ObtainImageInfoService {

    @Autowired
    private ObtainDataAdaptor obtainDataAdaptor;
    @Autowired
    private S3Service s3Service;

    @Autowired
    private Configs configs;

    private static CompressPictureUtil compressPictureUtil = new CompressPictureUtil();

    @Autowired
    private FundCoreImageDataService fundCoreImageDataService;

    @Autowired
    private GrayReleaseService grayReleaseService;

    /**
     * 获取用户影像资料信息
     *
     * @param uid
     * @return
     */
    public ImageInfoResp getImageInfo(String uid) {
        ImageInfoResp imageInfoResp = new ImageInfoResp();
        // 调用新的输入项，重新获取身份证信息
        IdCardImageInfoBo lastIdCardImage = getLastIdCardImage(uid);
        Optional.ofNullable(lastIdCardImage).filter(v -> StringUtils.isNotBlank(v.getS3BucketName()))
                .ifPresent(lastIdCardResp -> {
                    imageInfoResp.setBucketName(lastIdCardResp.getS3BucketName());
                    ImageInfoResp.IdCardInfo idCardInfo = ImageInfoResp.IdCardInfo.builder()
                            .idCardFont(String.join("/", lastIdCardResp.getIdcardFrontFolderName(), lastIdCardResp.getIdcardFront()))
                            .idCardBack(String.join("/", lastIdCardResp.getIdcardBackFolderName(), lastIdCardResp.getIdcardBack()))
                            .build();
                    imageInfoResp.setIdCardBo(idCardInfo);
                });


        ImageDataFacePhotoBo lastFacePhotoBo = getLastFacePhoto(uid);
        Optional.ofNullable(lastFacePhotoBo).filter(v -> StringUtils.isNotBlank(v.getS3BucketName()))
                .ifPresent(facePhoto -> {
                    List<String> livePhotos = new ArrayList<>();
                    livePhotos.add(String.join("/", facePhoto.getFolderName(), facePhoto.getPhoto1()));
                    try {
                        Optional.ofNullable(facePhoto.getPhoto2()).filter(StringUtils::isNotBlank)
                                .ifPresent(photo2 -> {
                                    String livePhoto2 = String.join("/", facePhoto.getFolderName(), facePhoto.getPhoto2());
                                    imageInfoResp.setLivePhotos2(Collections.singletonList(livePhoto2));
                                });
                        Optional.ofNullable(facePhoto.getPhoto3()).filter(StringUtils::isNotBlank)
                                .ifPresent(photo3 -> {
                                    String livePhoto3 = String.join("/", facePhoto.getFolderName(), facePhoto.getPhoto3());
                                    imageInfoResp.setLivePhotos3(Collections.singletonList(livePhoto3));
                                });
                        Optional.ofNullable(facePhoto.getPhoto4()).filter(StringUtils::isNotBlank)
                                .ifPresent(photo4 -> {
                                    String livePhoto4 = String.join("/", facePhoto.getFolderName(), facePhoto.getPhoto4());
                                    imageInfoResp.setLivePhotos4(Collections.singletonList(livePhoto4));
                                });
                    } catch (Exception e) {
                        log.warn("uid = {} 设置活体其他照片异常", uid, e);
                    }
                    imageInfoResp.setLivePhotos(livePhotos);
                    if (Strings.isNullOrEmpty(imageInfoResp.getBucketName())) {
                        imageInfoResp.setBucketName(facePhoto.getS3BucketName());
                    }
                });

        return imageInfoResp;
    }


    /**
     * 获取用户人脸最新照片（支持两阶段灰度）
     *
     * 灰度策略（单配置，通过枚举后缀区分阶段）：
     * - API_REPLACE_FEATURE_GRAY_COMP：阶段1-影子流量验证（使用旧API返回，异步比对新API）
     * - API_REPLACE_FEATURE_GRAY_SWITCH：阶段2-流量切换（使用新API返回，异常时返回null）
     *
     * TODO 灰度完成后的下线步骤：
     * 1. 删除灰度调用，直接调用 getLastFacePhotoNew 方法
     * 2. 删除 getLastFacePhotoOld 方法
     *
     * @param uid 用户 UID
     * @return 用户人脸最新照片
     */
    public ImageDataFacePhotoBo getLastFacePhoto(String uid) {
        return grayReleaseService.executeGrayByBizIdentifier(
                uid,                                                        // 用户UID
                () -> getLastFacePhotoOld(uid),                            // 旧API
                () -> getLastFacePhotoNew(uid),                            // 新API
                "获取用户人脸照片-facePhotoInfo"                                          // 业务标识
        );
    }

    /**
     * 获取用户人脸最新照片 - 新API（imagedata服务）
     *
     * @param uid 用户 UID
     * @return 用户人脸最新照片
     */
    private ImageDataFacePhotoBo getLastFacePhotoNew(String uid) {
        return fundCoreImageDataService.getLastFacePhoto(uid);
    }

    /**
     * 获取用户人脸最新照片 - 旧API（待下线）
     * TODO 灰度完成后：删除此方法
     *
     * @param uid 用户 UID
     * @return 用户人脸最新照片
     * @deprecated 使用新imagedata API替代
     */
    @Deprecated
    private ImageDataFacePhotoBo getLastFacePhotoOld(String uid) {
        try {
            Map<String, Object> params = Maps.newHashMap();
            params.put("uid", uid);
            JSON json = obtainDataAdaptor.obtainData(FeatureKeyConstant.IMAGE_DATA_LAST_FACE_PHOTO_KEY, params);
            Object obj = ((JSONObject) json).get(FeatureKeyConstant.IMAGE_DATA_LAST_FACE_PHOTO_KEY);
            String objJson = JSON.toJSONString(obj);
            log.info("[旧API] LastFacePhotoResp:{}", objJson);
            // 将旧的返回类型转换为新的统一类型
            return JSON.parseObject(objJson, ImageDataFacePhotoBo.class);
        } catch (Exception e) {
            log.warn("[旧API] 获取人脸照片失败, uid={}", uid, e);
            return null;
        }
    }

    /**
     * 获取最新身份证照片(支持两阶段灰度)
     * 直接调用 getLastIdCardImageNew 方法
     * @param uid 用户 UID
     * @return 最新身份证照片
     */
    public IdCardImageInfoBo getLastIdCardImage(String uid) {
        return grayReleaseService.executeGrayByBizIdentifier(
                uid,                                                        // 用户UID
                () -> getLastIdCardImageOld(uid),                          // 旧API
                () -> getLastIdCardImageNew(uid),                          // 新API
                "获取用户身份证照片-idCardImageInfo"                                        // 业务标识
        );
    }

    /**
     * 获取最新身份证照片 - 新API(imagedata服务)
     * @param uid 用户 UID
     * @return 最新身份证照片
     */
    private IdCardImageInfoBo getLastIdCardImageNew(String uid) {
        return fundCoreImageDataService.getLastIdCardPhoto(uid);
    }

    /**
     * 获取最新身份证照片 - 旧API(待下线)
     * TODO 灰度完成后:删除此方法
     *
     * @param uid 用户 UID
     * @return 最新身份证照片
     * @deprecated 使用新imagedata API替代
     */
    @Deprecated
    private IdCardImageInfoBo getLastIdCardImageOld(String uid) {
        try {
            Map<String, Object> params = Maps.newHashMap();
            params.put("uid", uid);
            JSON json = obtainDataAdaptor.obtainData(FeatureKeyConstant.IMAGE_DATA_LAST_ID_CARD_PHOTO_KEY, params);
            Object obj = ((JSONObject) json).get(FeatureKeyConstant.IMAGE_DATA_LAST_ID_CARD_PHOTO_KEY);
            String objJson = JSON.toJSONString(obj);
            log.info("[旧API] IdCardImageInfoBo:{}", objJson);
            return JSON.parseObject(objJson, IdCardImageInfoBo.class);
        } catch (Exception e) {
            log.warn("[旧API] 获取身份证照片失败, uid={}", uid, e);
            return null;
        }
    }

    /**
     * 获取影像文件流
     *
     * @param uid
     * @return
     */
    public JSONObject getImageInfoBase64(String uid) {
        try {
            ImageInfoResp rsp = getImageInfo(uid);
            ImageInfoResp.IdCardInfo idCardInfo = rsp.getIdCardBo();
            List<String> livePhotos = rsp.getLivePhotos();
            if (idCardInfo == null || CollectionUtils.isEmpty(livePhotos)) {
                return null;
            }
            JSONObject imageInfo = new JSONObject();
            imageInfo.put("idCardBack", getCompressPic(getFileContent(rsp.getBucketName(), idCardInfo.getIdCardBack())));
            imageInfo.put("idCardFont", getCompressPic(getFileContent(rsp.getBucketName(), idCardInfo.getIdCardFont())));
            imageInfo.put("livePhoto1", getCompressPic(getFileContent(rsp.getBucketName(), livePhotos.get(0))));
            return imageInfo;
        } catch (Exception e) {
            log.warn("getImageInfoBase64获取影像文件失败uid={},{}", uid, e);
        }
        return null;
    }

    private String getCompressPic(byte[] fileByte) throws IOException {
        if (configs.getOffsetSize() > fileByte.length) {
            return Base64Utils.encodeBase64String(fileByte);
        }
        byte[] compressPicByQuality = compressPictureUtil.compressPicByQuality(fileByte, configs.getOffsetSize(), "jpg");
        return Base64Utils.encodeBase64String(compressPicByQuality);
    }

    /**
     * 获取文件流
     *
     * @param bucketName 桶
     * @param s3filePath s3路径
     * @return
     * @throws Exception
     */
    private byte[] getFileContent(String bucketName, String s3filePath) throws Exception {
        InputStream inputStream = null;
        byte[] fileByte;
        try {
            inputStream = s3Service.downloadFile(bucketName, s3filePath);
            fileByte = IOUtils.toByteArray(inputStream);
        } catch (Exception e) {
            log.warn("S3下载附件异常：" + e.getMessage(), e);
            throw new CjjServerException(e);
        } finally {
            if (inputStream != null) {
                inputStream.close();
            }
        }
        return fileByte;
    }

    /**
     * 获取用户影像信息
     *
     * @param uid
     * @param bizImgType 业务影像类型 （必填） 1.传大类：获取身份证正反面时传大类身份证 idcard ；IDCARD_FRONT/IDCARD_BACK
     *                   获取人脸照片第1/2/3/4张时，传face
     *                   2.传子项：补件提额,比如：微信分，借呗
     */
    public List<QueryImageInfoBo> queryImageDataInfo(String uid, String bizImgType) {
        return fundCoreImageDataService.generalQueryImgInfo(uid, bizImgType, false);
    }

    /**
     * 获取人脸、身份证供应商，SPEL表达式在用
     *
     * @param uid
     * @return
     */
    public JSONObject idImageAndLiveImageSupplier(String uid) {
        JSONObject idImageSupplier = idImageSupplierHandler(uid);
        JSONObject liveImageSupplier = liveImageSupplierHandler(uid);
        idImageSupplier.putAll(liveImageSupplier);
        return idImageSupplier;
    }

    /**
     * 获取身份证供应商
     * imgType：IDCARD_FRONT/IDCARD_BACK/FACE01-04
     *
     * @param uid
     */
    public JSONObject idImageSupplierHandler(String uid) {
        JSONObject dataObj = new JSONObject();
        List<QueryImageInfoBo> queryImageInfoResps = queryImageDataInfo(uid, "idcard");
        for (QueryImageInfoBo imageInfoResp : queryImageInfoResps) {
            JSONObject object = new JSONObject();
            object.put("supplier", imageInfoResp.getSupplier());
            object.put("collectAt", imageInfoResp.getCollectAt());
            dataObj.putIfAbsent(imageInfoResp.getImgType(), object);
        }
        return dataObj;
    }

    /**
     * 获取人脸供应商
     *
     * @param uid
     */
    public JSONObject liveImageSupplierHandler(String uid) {
        JSONObject dataObj = new JSONObject();
        List<QueryImageInfoBo> queryImageInfoResps = queryImageDataInfo(uid, "face");
        for (QueryImageInfoBo imageInfoResp : queryImageInfoResps) {
            JSONObject object = new JSONObject();
            object.put("supplier", imageInfoResp.getSupplier());
            object.put("collectAt", imageInfoResp.getCollectAt());
            dataObj.putIfAbsent(imageInfoResp.getImgType(), object);
        }
        return dataObj;
    }
}
