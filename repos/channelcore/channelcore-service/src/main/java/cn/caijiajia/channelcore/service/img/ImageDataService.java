package cn.caijiajia.channelcore.service.img;

import cn.caijiajia.channelcore.service.util.UuidUtil;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.imagedata.common.FacePhotoReq;
import cn.caijiajia.imagedata.common.bo.ImgInfoBO;
import cn.caijiajia.imagedata.common.constant.*;
import cn.caijiajia.imagedata.common.msg.IDCardPhotoEventMsg;
import cn.caijiajia.imagedata.common.req.CheckPhotoValidReq;
import cn.caijiajia.imagedata.common.req.GeneralQueryImgInfo;
import cn.caijiajia.imagedata.common.req.SaveBatchImgReq;
import cn.caijiajia.imagedata.common.resp.ImgInfoResp;
import cn.caijiajia.imagedata.common.resp.QueryImageInfoResp;
import cn.caijiajia.imagedata.feignclient.ImagedataFeignClient;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

/**
 * 影像件资料处理service
 * 影像件治理详细设计 http://wiki.caijj.net/pages/viewpage.action?pageId=197868472
 */
@Service
@Slf4j
public class ImageDataService {

    @Autowired
    private ImagedataFeignClient imagedataFeignClient;

    private static final String SCENE_CODE = "APPLY";
    private static final String BIZ_IMG_TYPE_ID_CARD = "idcard";


    /**
     * 影像件资料保存
     *
     * @param uid
     * @param channel
     * @param faceImages   人脸
     * @param idCardImages 身份证正反
     * @return
     */
    public List<ImgInfoResp> saveBatchImg(String uid, String channel, Map<String, String> faceImages,
                                          Map<String, String> idCardImages) {
        SaveBatchImgReq saveBatchImgReq = new SaveBatchImgReq();
        String uuid = UuidUtil.randomUUID();
        saveBatchImgReq.setUid(uid);
        saveBatchImgReq.setSceneCode(SCENE_CODE);
        saveBatchImgReq.setBatchNo(uuid);
        saveBatchImgReq.setBizSerial(uuid);
        saveBatchImgReq.setChannel(channel);
        List<ImgInfoResp> imgInfoRespList = new ArrayList<>();
        if (MapUtils.isNotEmpty(faceImages)) {
            imgInfoRespList.addAll(this.saveFaceImg(saveBatchImgReq, uid, channel, faceImages));
        }

        if (MapUtils.isNotEmpty(idCardImages)) {
            imgInfoRespList.addAll(this.saveIdCardImg(saveBatchImgReq, uid, channel, idCardImages));
        }
        return imgInfoRespList;
    }
    
    /**
     * <strong>影像件资料保存</strong>
     * 
     * @param bizerial 传进件流水号
     * @param uid 还呗UID
     * @param channel 渠道
     * @param faceImages 人脸
     * @param idCardImages 身份证正反
     * @return
     */
    public List<ImgInfoResp> saveBatchImg(String bizerial, String uid, String channel, Map<String, String> faceImages,Map<String, String> idCardImages){
    	 SaveBatchImgReq saveBatchImgReq = new SaveBatchImgReq();
         saveBatchImgReq.setUid(uid);
         saveBatchImgReq.setSceneCode(SCENE_CODE);
         saveBatchImgReq.setBatchNo(bizerial);
         saveBatchImgReq.setBizSerial(bizerial);
         saveBatchImgReq.setChannel(channel);
         List<ImgInfoResp> imgInfoRespList = new ArrayList<>();
         if (MapUtils.isNotEmpty(faceImages)) {
             imgInfoRespList.addAll(this.saveFaceImg(saveBatchImgReq, uid, channel, faceImages));
         }

         if (MapUtils.isNotEmpty(idCardImages)) {
             imgInfoRespList.addAll(this.saveIdCardImg(saveBatchImgReq, uid, channel, idCardImages));
         }
         return imgInfoRespList;
    }


    /**
     * 影像件资料保存[人脸]
     */
    private List<ImgInfoResp> saveFaceImg(SaveBatchImgReq saveBatchImgReq, String uid, String channel, Map<String, String> images) {
        //图片信息（新逻辑需要）
        List<ImgInfoBO> imgInfoBOList = this.getImgInfoBOList(images);
        saveBatchImgReq.setImgInfoBOList(imgInfoBOList);
        //保存人脸照片（老逻辑需要，后期可去除）
        saveBatchImgReq.setFunctionCode(FunctionCodeEnum.saveFacephoto);
        FacePhotoReq facePhotoReq = FacePhotoReq.builder()
                .uid(uid)
                .event(FacePhotoEventEnum.API)
                .channel(channel)
                .supplier(FaceSupplier.QCLOUD)
                .uploadTime(DateUtil.getNewDate())
                .build();
        saveBatchImgReq.setFacePhotoReq(facePhotoReq);
        log.info("ImagedataService saveFaceImg channel={},uid={},batchNo={},sceneCode={}",channel,uid,saveBatchImgReq.getBatchNo(),saveBatchImgReq.getSceneCode());
        return imagedataFeignClient.saveBatchImg(saveBatchImgReq);
    }

    /**
     * 影像件资料保存[身份证]
     */
    private List<ImgInfoResp> saveIdCardImg(SaveBatchImgReq saveBatchImgReq, String uid, String channel, Map<String, String> images) {
        //图片信息（新逻辑需要）
        List<ImgInfoBO> imgInfoBOList = this.getImgInfoBOList(images);
        saveBatchImgReq.setImgInfoBOList(imgInfoBOList);
        //保存身份证照片（老逻辑需要，后期可去除）
        saveBatchImgReq.setFunctionCode(FunctionCodeEnum.exchangeSaveIdCardPhoto);
        IDCardPhotoEventMsg idCardPhotoEventMsg = IDCardPhotoEventMsg.builder()
                .uid(uid)
                .event("APPLY")
                .channel(channel)
                .uploadTime(DateUtil.getNewDate())
                .build();
        saveBatchImgReq.setIdCardPhotoEventMsg(idCardPhotoEventMsg);
        log.info("ImagedataService saveIdCardImg channel={},uid={},batchNo={},sceneCode={}",channel,uid,saveBatchImgReq.getBatchNo(),saveBatchImgReq.getSceneCode());
        return imagedataFeignClient.saveBatchImg(saveBatchImgReq);
    }

    /**
     * 封装图片信息
     */
    private List<ImgInfoBO> getImgInfoBOList(Map<String, String> images) {
        List<ImgInfoBO> imgInfoBOList = new ArrayList<>();
        Iterator<Map.Entry<String, String>> iterator = images.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<String, String> image = iterator.next();
            ImgInfoBO imgInfoBO = ImgInfoBO.builder()
                    .imgBase64(image.getValue())
                    .imgType(image.getKey())
                    .supplier(FaceSupplier.QCLOUD.name())
                    .fileType(FileTypeEnum.IMG)
//                .fileFormat()
                    .encryptFlag(YesOrNoEnum.N)
                    .collectAt(DateUtil.getNewDate())
                    .build();
            imgInfoBOList.add(imgInfoBO);
        }
        return imgInfoBOList;
    }

    /**
     * 检查图片base64是否合法
     * @param checkPhotoValidReq
     * @return
     */
    public Boolean checkPhotoValid(CheckPhotoValidReq checkPhotoValidReq) {
        return imagedataFeignClient.checkPhotoValid(checkPhotoValidReq);
    }

    /**
     * 查身份证base64
     * @param uid
     * @return
     */
    public List<QueryImageInfoResp> queryIdCardImageInfo(String uid){
        GeneralQueryImgInfo generalQueryImgInfo = new GeneralQueryImgInfo();
        generalQueryImgInfo.setUid(uid);
        generalQueryImgInfo.setBizImgType(BIZ_IMG_TYPE_ID_CARD);
        generalQueryImgInfo.setQueryLatestPhoto(true);
        generalQueryImgInfo.setQueryBase64(true);
        final List<QueryImageInfoResp> queryImageInfoResps = imagedataFeignClient.generalQueryImgInfo(generalQueryImgInfo);
        return CollectionUtils.isNotEmpty(queryImageInfoResps) ? queryImageInfoResps : Lists.newArrayList();
    }

}
