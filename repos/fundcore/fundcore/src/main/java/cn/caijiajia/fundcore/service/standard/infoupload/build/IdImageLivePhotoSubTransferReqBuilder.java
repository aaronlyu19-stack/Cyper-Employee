package cn.caijiajia.fundcore.service.standard.infoupload.build;

import cn.caijiajia.filegw.common.req.SubFileTransferReq;
import cn.caijiajia.fundcore.annotation.SupportFileCollect;
import cn.caijiajia.fundcore.bo.common.FileTransferRecordBo;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.service.CommonService;
import cn.caijiajia.fundcore.service.fundcore.common.FileTransferRecordService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.image.resp.LastFacePhotoResp;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import cn.caijiajia.fundcore.service.standard.bo.SparklingStrategyOutBo;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static cn.caijiajia.fundcore.constant.CommonConstant.*;

/**
 * @author zengxiaojie
 */
@Slf4j
@Service
@SupportFileCollect(support = DecisionInputConstant.ID_IMAGE_NEED_FOR_UPLOAD)
public class IdImageLivePhotoSubTransferReqBuilder extends AbstractSubFileTransferReqBuilder {

    private static String FACE_PHOTO_INFO_KEY = "facePhotoInfo";

    @Autowired
    private FileTransferRecordService fileTransferRecordService;

    @Autowired
    private ObtainUserInfoService obtainUserInfoService;

    @Autowired
    private CommonService commonService;

    /**
     * 从策略输出中取出要生成文件的配置信息，并调用上下文信息对文件名进行替换
     *
     * @param lendTransBo
     * @param facts
     * @return
     */
    @Override
    protected List<SubFileTransferReq> buildSubFileTransferReqInternal(LendTransBo lendTransBo, Map<String, Object> facts) {

        String fileConfigKey = getFileConfigKey(facts);
        // 获取需要上传影像的配置信息
        if (MapUtils.getObject(facts, fileConfigKey) == null) {
            return null;
        }
        Object uploadInfo = MapUtils.getObject(facts, fileConfigKey);
        List<SparklingStrategyOutBo.FileGenerateConfig> fileGenerateConfigs = JSONArray.parseArray(JSON.toJSONString(uploadInfo), SparklingStrategyOutBo.FileGenerateConfig.class);
        List<SparklingStrategyOutBo.FileNameConfig> fileNameConfigs = fileGenerateConfigs.stream().filter(fileGenerateConfig -> fileGenerateConfig.getFileType().equals("idImage"))
                .findFirst()
                .map(fileGenerateConfig -> fileGenerateConfig.getFileNameConfigs())
                .orElse(null);
        if (!CollectionUtils.isNotEmpty(fileNameConfigs)) {
            return null;
        }
        List<SubFileTransferReq> list = new ArrayList<>();
        JSONObject dataJson = lendTransBo.getDataJson();
        // 从授信取数里面取值
        String bucketName = dataJson.getString("bucketName");

        Pair<String, String> livePhotoInfo = livePhotoInfo(dataJson,"livePhotos");
        if (livePhotoInfo == null) {
            return new ArrayList<>();
        }
        String facePhotoBucket = livePhotoInfo.getLeft();
        String facePhotoPath = livePhotoInfo.getRight();
        if (Strings.isNullOrEmpty(facePhotoBucket)) {
            facePhotoBucket = bucketName;
        }

        List<String> fileNameKeys = Lists.newArrayList("idCardFont", "idCardBack", "livePhoto1","livePhoto3","livePhoto2","livePhoto4");
        String finalFacePhotoBucket = facePhotoBucket;
        UserApplyInfoResp userInfo = obtainUserInfoService.getUserInfo(lendTransBo.getUid());

        fileNameConfigs.stream().forEach(fileNameConfig -> {
            String s = fileNameKeys.stream().filter(str -> str.equals(fileNameConfig.getFileNameKey())).findFirst().orElse(null);
            if (s != null) {
                if ((s.equals("livePhoto1")) && !Strings.isNullOrEmpty(facePhotoPath)) {
                    list.add(subFileTransferReq(finalFacePhotoBucket, facePhotoPath, resolveValue(fileNameConfig.getFileNameValue()), s));
                    // 修改活体文件
                    updateFileTransferRecord(lendTransBo,facePhotoPath);
                }else if(!s.equals("livePhoto1") && s.contains("livePhoto") ){//振兴银行OCR识别截图选取第三张上传
                    Pair<String, String> livePhotoInfoPair = convertLivePhotoInfo(dataJson,s);//取非第一张图
                    if(!Strings.isNullOrEmpty(livePhotoInfoPair.getRight())){
                        list.add(subFileTransferReq(finalFacePhotoBucket, livePhotoInfoPair.getRight(), resolveValue(fileNameConfig.getFileNameValue()), s));
                        // 修改活体文件
                        updateFileTransferRecord(lendTransBo,livePhotoInfoPair.getRight());
                    }else{//如果只有第一张图，则取第一张图
                        list.add(subFileTransferReq(finalFacePhotoBucket, facePhotoPath, resolveValue(fileNameConfig.getFileNameValue()), s));
                        // 修改活体文件
                        updateFileTransferRecord(lendTransBo,facePhotoPath);
                    }
                } else {
                    list.add(subFileTransferReq(bucketName, dataJson.getString(s), resolveValue(fileNameConfig.getFileNameValue()), s));
                    // 修改身份证文件传输信息
                    try {
                        fileTransferRecordService.updateFileTransferRecord(FileTransferRecordBo.builder()
                                .bizSerial(lendTransBo.getBizSerial())
                                .stageOrderNo(lendTransBo.getStageOrderNo())
                                .fileType(DATA_JSON_ID_CARD_FRONT_KEY.equals(s) ? TRANSFER_FILE_TYPE_ID_CARD_FRONT : TRANSFER_FILE_TYPE_ID_CARD_BACK)
                                .filePath(dataJson.getString(s))
                                .idCardStart(commonService.getIdCardValidTime(userInfo.getCardValidDate(), 0))
                                .idCardEnd(commonService.getIdCardValidTime(userInfo.getCardValidDate(), 1))
                                .build());
                    } catch (Exception e) {
                        log.warn("update live photo file transfer record error.", e);
                    }
                }
            }
        });

        return list;
    }

    private Pair<String, String> convertLivePhotoInfo(JSONObject jsonObject,String fileName){
        String fileNameStr = StringUtils.join("livePhotos",fileName.replaceAll("livePhoto", ""));
        Pair<String, String> livePhotoFileName = livePhotoInfo(jsonObject,fileNameStr);
        return livePhotoFileName;
    }

    private void updateFileTransferRecord(LendTransBo lendTransBo,String facePhotoPath){
        // 修改活体文件
        try {
            fileTransferRecordService.updateFileTransferRecord(FileTransferRecordBo.builder()
                    .bizSerial(lendTransBo.getBizSerial())
                    .stageOrderNo(lendTransBo.getStageOrderNo())
                    .fileType(TRANSFER_FILE_TYPE_LIVE_PHOTO)
                    .filePath(facePhotoPath)
                    .build());
        } catch (Exception e) {
            log.warn("update id image file transfer record error.", e);
        }
    }

    /**
     * 获取活体照片路径
     *
     * @param jsonObject
     * @return
     */
    private Pair<String, String> livePhotoInfo(JSONObject jsonObject,String livePhotoFileName) {
        JSONArray livePhotos = jsonObject.getJSONArray(livePhotoFileName);
        if (!CollectionUtils.isEmpty(livePhotos)) {
            return Pair.of(null, livePhotos.get(0).toString());
        } else if (MapUtils.getObject(jsonObject, FACE_PHOTO_INFO_KEY) != null) {
            LastFacePhotoResp facePhotoResp = jsonObject.getObject(FACE_PHOTO_INFO_KEY, LastFacePhotoResp.class);
            return Pair.of(facePhotoResp.getS3BucketName(), String.join("/", facePhotoResp.getFolderName(), facePhotoResp.getPhoto1()));
        }
        return null;
    }
}
