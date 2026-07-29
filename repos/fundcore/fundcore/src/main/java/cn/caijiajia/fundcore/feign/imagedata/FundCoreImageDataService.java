package cn.caijiajia.fundcore.feign.imagedata;

import cn.caijiajia.fundcore.feign.imagedata.bo.BusinessLicenseOcrInfoBo;
import cn.caijiajia.fundcore.feign.imagedata.bo.IdCardImageInfoBo;
import cn.caijiajia.fundcore.feign.imagedata.bo.ImageDataFacePhotoBo;
import cn.caijiajia.fundcore.feign.imagedata.bo.QueryImageInfoBo;
import cn.caijiajia.fundcore.util.RemoteCallConvertUtil;
import cn.caijiajia.imagedata.common.req.GeneralQueryImgInfo;
import cn.caijiajia.imagedata.common.resp.BusinessLicenseOcrInfoResp;
import cn.caijiajia.imagedata.common.resp.GetFacePhotoFileResp;
import cn.caijiajia.imagedata.common.resp.IdcardImageResp;
import cn.caijiajia.imagedata.common.resp.QueryImageInfoResp;
import cn.caijiajia.imagedata.feignclient.ImagedataFeignClient;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.function.Supplier;

/**
 * imagedata 服务调用
 * @author 黄士民
 * @date 2025/11/3 17:30
 */
@Slf4j
@Service
public class FundCoreImageDataService {

    @Autowired
    private ImagedataFeignClient imagedataFeignClient;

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
        List<QueryImageInfoBo> queryImageInfoResps = generalQueryImgInfo(uid, "idcard", false);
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
        List<QueryImageInfoBo> queryImageInfoResps = generalQueryImgInfo(uid, "face", false);
        for (QueryImageInfoBo imageInfoResp : queryImageInfoResps) {
            JSONObject object = new JSONObject();
            object.put("supplier", imageInfoResp.getSupplier());
            object.put("collectAt", imageInfoResp.getCollectAt());
            dataObj.putIfAbsent(imageInfoResp.getImgType(), object);
        }
        return dataObj;
    }

    /**
     * 获取最新人脸信息
     *
     * @param uid 用户 UID
     * @return 最新人脸信息
     */
    public ImageDataFacePhotoBo getLastFacePhoto(String uid) {
        Supplier<GetFacePhotoFileResp> facePhotoSupplier = () -> imagedataFeignClient.getLastFacePhoto(uid);
        return RemoteCallConvertUtil.callAndCopyByBeanUtils(uid, "uid={}", facePhotoSupplier, ImageDataFacePhotoBo.class, "imagedata获取人脸信息异常");
    }

    /**
     * 获取最新身份证信息
     * @param uid 用户 UID
     * @return 最新身份证信息
     */
    public IdCardImageInfoBo getLastIdCardPhoto(String uid) {
        Supplier<IdcardImageResp> idCardSupplier = () -> imagedataFeignClient.getLastIdCardPhoto(uid);
        return RemoteCallConvertUtil.callAndCopyByBeanUtils(uid, "uid={}", idCardSupplier, IdCardImageInfoBo.class, "imagedata获取身份证信息异常");
    }

    /**
     * TODO 待用新接口
     * 获取最新营业执照信息
     * @param uid 用户 UID
     * @return 最新营业执照信息
     */
    public BusinessLicenseOcrInfoBo getLastBusinessLicenseOcrInfo(String uid) {
        try {
            BusinessLicenseOcrInfoResp source = imagedataFeignClient.getBusinessLicenseOcrInfo(uid, null);
            // 检查返回对象是否为空对象（所有关键字段都为null）
            if (source == null || source.getLicenseImageInfoBO() == null) {
                log.info("imagedata返回空营业执照信息, uid={}", uid);
                return new BusinessLicenseOcrInfoBo();
            }

            BusinessLicenseOcrInfoBo target = new BusinessLicenseOcrInfoBo();
            target.setCreditCode(source.getCreditCode());
            target.setEntName(source.getEntName());
            target.setEntType(source.getEntType());
            target.setAddress(source.getAddress());
            target.setFrName(source.getFrName());
            target.setRegCap(source.getRegCap());
            target.setEsDate(source.getEsDate());

            if (source.getLicenseImageInfoBO() != null) {
                BusinessLicenseOcrInfoBo.LicenseOcrBO licenseOcrBO =
                        new BusinessLicenseOcrInfoBo.LicenseOcrBO();
                licenseOcrBO.setBucketName(source.getLicenseImageInfoBO().getBucketName());
                licenseOcrBO.setPath(source.getLicenseImageInfoBO().getPath());
                licenseOcrBO.setFileName(source.getLicenseImageInfoBO().getFileName());
                licenseOcrBO.setTag(source.getLicenseImageInfoBO().getTag());
                target.setLicenseImageInfoBO(licenseOcrBO);
            }
            return target;
        } catch (Exception e) {
            log.warn("imagedata获取营业执照信息异常, uid={}", uid, e);
        }
        return null;
    }

    /**
     * 查询影像信息
     *
     * @param uid 用户 UID
     * @param bizImgType 业务影像类型
     * @param queryBase64 是否查询 base64
     * @return 影像信息列表
     */
    public List<QueryImageInfoBo> generalQueryImgInfo(String uid, String bizImgType, boolean queryBase64) {
        Supplier<List<QueryImageInfoResp>> queryImageInfoSupplier = () -> imagedataFeignClient.generalQueryImgInfo(GeneralQueryImgInfo.builder()
                .uid(uid)
                .bizImgType(bizImgType)
                .queryBase64(queryBase64)
                .build());
        List<QueryImageInfoBo> imageInfoBoList = RemoteCallConvertUtil.callAndCopyListByBeanUtils(new Object[]{uid, bizImgType, queryBase64},
                "uid={}, bizImgType={}, queryBase64={}",
                queryImageInfoSupplier,
                QueryImageInfoBo.class,
                "imagedata查询影像信息异常");
        imageInfoBoList.sort(Comparator.comparing(QueryImageInfoBo::getCollectAt).reversed());
        return imageInfoBoList;
    }
}
