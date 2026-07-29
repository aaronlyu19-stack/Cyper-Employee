package cn.caijiajia.fundcore.service.pipeline.creditportrait;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundcore.bo.common.FileTransferBo;
import cn.caijiajia.fundcore.bo.common.FileTransferNode;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.CommonConfigs;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.enums.ObtainTypeEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.feign.imagedata.bo.ImageDataFacePhotoBo;
import cn.caijiajia.fundcore.service.fundcore.obtaindata.impl.ObtainDataFlowService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.image.ObtainImageInfoService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.image.resp.ImageInfoResp;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.tools.ant.util.ReflectUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.*;

/**
 * @Description: 华通授信影像
 * @Author: zhanghua
 * @CreateDate: 2019/12/30 4:30 下午
 * @UpdateUser: zhanghua
 * @UpdateDate: 2019/12/30 4:30 下午
 * @UpdateRemark:
 * @Version: 1.0
 */
@Slf4j
@Component
public class HtOcrProcess extends AutoNameProcess<LendTransBo> {

    private static final String U_ID_BACK = "u.%s.id.back";
    private static final String U_ID_FRONT = "u.%s.id.front";
    private static final String U_ID_LIVEPHOTO = "u.%s.livephoto";
    private static String UID_KEY = "uid";
    /**
     * 身份证重新取数配置开关key
     */
    private static String SPECIAL_ID_IMAGE_TYPE = "idImage";
    /**
     * 身份证反面在取数返回JSON中的key
     */
    private static String ID_CARD_BACK_KEY = "idCardBack";
    /**
     * 身份证正面在取数返回JSON中的key
     */
    private static String ID_CARD_FRONT_KEY = "idCardFont";

    @Autowired
    private ObtainUserInfoService obtainUserInfoService;
    @Autowired
    private ObtainDataFlowService obtainDataFlowService;

    @Autowired
    private CommonConfigs commonConfigs;

    @Autowired
    private ObtainImageInfoService obtainImageInfoService;

    /**
     * 授信申请
     *
     * @param context
     * @param lendTransBo
     * @return
     */
    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> context, LendTransBo lendTransBo) {
        try {
            lendTransBo.setFileTransferBo(getFileTransferProcess(lendTransBo));
            context.addFact(DecisionInputConstant.FACT_CREDIT_CHECK_STATUS, StatusEnum.SUCCESS);
            return ProcessResult.builder().
                    processExecStatus(BizFlowStatus.SUCCESS).
                    build();
        } catch (Exception e) {
            log.warn("调用{}异常{}", getName(), e);
            return ProcessResult.builder().
                    processExecStatus(BizFlowStatus.PAUSED).
                    build();
        }
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }

    public FileTransferBo getFileTransferProcess(LendTransBo lendTransBo) throws Exception {
        FileTransferBo fileTransferBo = new FileTransferBo();
        FileTransferNode fileTransferNode = null;
        String bank = lendTransBo.getBank();
        Date date = new Date();
        Date cashDate = new Date();
        if (lendTransBo.getLendProcess() != null) {
            if (lendTransBo.getLendProcess().getEntrustDt() != null) {
                date = lendTransBo.getLendProcess().getEntrustDt();
            }
            if (lendTransBo.getLendProcess().getDocTime() != null) {
                cashDate = lendTransBo.getLendProcess().getDocTime();
            }
        }
        //桶名
        Map<String, Object> params = Maps.newHashMap();
        params.put("uid", lendTransBo.getUid());
        JSONObject jsonObject = obtainDataFlowService.obtainData(lendTransBo.getBank(), ObtainTypeEnum.UPDATE, params);
        resetObtainData(params, jsonObject);

        if (Strings.isNullOrEmpty(JSONObject.toJSONString(jsonObject))) {
            log.warn("获取{}影像文件异常", lendTransBo.getUid());
            throw new Exception("空指针异常");
        }
        //成功后，将名称和路径保存到上下文
        Map<String, String> imagesFile = new HashMap<>(jsonObject.size());
        imagesFile.put("bucketName", jsonObject.getString("bucketName"));
        imagesFile.put(ID_CARD_FRONT_KEY, jsonObject.getString(ID_CARD_FRONT_KEY));
        imagesFile.put(ID_CARD_BACK_KEY, jsonObject.getString(ID_CARD_BACK_KEY));
        JSONArray livePhotos = jsonObject.getJSONArray(LIVE_PHOTO_KEY);
        int count = 1;
        for (int i = 0; i < livePhotos.size(); i++) {
            imagesFile.put("livePhoto" + count++, livePhotos.get(i).toString());
        }
        lendTransBo.setImageBucket(jsonObject.getString("bucketName"));
        lendTransBo.setImagesFile(imagesFile);
        for (Map.Entry<String, String> entry : imagesFile.entrySet()) {
            String interfaceId = null;
            if (entry.getKey().equals("bucketName")) {
                continue;
            } else if (entry.getKey().equals(ID_CARD_FRONT_KEY)) {
                interfaceId = String.format(U_ID_FRONT, bank.toLowerCase());
            } else if (entry.getKey().equals(ID_CARD_BACK_KEY)) {
                interfaceId = String.format(U_ID_BACK, bank.toLowerCase());
            } else if (entry.getKey().equals("livePhoto1")) {
                interfaceId = String.format(U_ID_LIVEPHOTO, bank.toLowerCase());
            } else {
                continue;
            }
            HashMap<String, Object> map = Maps.newHashMap();
            map.put("fileName", entry.getValue() + ".jpg");
            map.put("idNo", lendTransBo.getDataJson().getString("idCardNo") != null
                    ? lendTransBo.getDataJson().getString("idCardNo")
                    : obtainUserInfoService.getUserInfo(lendTransBo.getUid()).getIdentificationNo());
            map.put("execDt", DateUtils.dateToString(date, DateStyle.YYYYMMDD));
            map.put("cashDate", DateUtils.dateToString(cashDate, DateStyle.YYYYMMDD));
            map.put("applyNo", lendTransBo.getLendApplyNo());
            fileTransferNode = FileTransferNode.builder()
                    .bizSerial(UUID.randomUUID().toString().replaceAll("-", ""))
                    .interfaceId(interfaceId)
                    .fileName(entry.getValue())
                    .ext(map)
                    .next(fileTransferNode)
                    .build();
        }
        fileTransferBo.setFirst(fileTransferNode);
        return fileTransferBo;
    }

    /**
     * 活体重新取数配置开关key
     */
    private static String SPECIAL_LIVE_PHOTO_TYPE = "livePhoto";

    /**
     * 活体在取数返回JSON中的key
     */
    private static String LIVE_PHOTO_KEY = "livePhotos";

    private void resetObtainData(Map<String, Object> params, JSONObject dataInfo) {

        try {

            // 从现在的取数结果里面，取出输入项的值
            Map<String, Object> inputParams = Optional.ofNullable(params).filter(p -> p.containsKey(UID_KEY)).orElseThrow(CjjClientException::new);

            // 重新调用活体
            ImageDataFacePhotoBo lastFacePhoto = obtainImageInfoService.getLastFacePhoto(inputParams.get(UID_KEY).toString());
//            log.info("通过业务流取影像件活体返回空，重新获取新的活体, uid {}", inputParams.get(UID_KEY).toString());
            JSONArray livePhotos = new JSONArray();
            Optional.ofNullable(lastFacePhoto).filter(v ->
                            !(StringUtils.isBlank(v.getS3BucketName()) || StringUtils.isBlank(v.getFolderName()) || StringUtils.isBlank(v.getPhoto1()))
                    )
                    .ifPresent(facePhoto -> {
                        livePhotos.add(String.join("/", facePhoto.getFolderName(), facePhoto.getPhoto1()));
                        dataInfo.put(LIVE_PHOTO_KEY, livePhotos);
                        //获取上传的截图
                        convertLivePhotos(lastFacePhoto, dataInfo);
//                        log.info("resetObtainData is {}", JSON.toJSONString(dataInfo));
                    });


            //重新调用证件输入项
            ImageInfoResp imageInfo = obtainImageInfoService.getImageInfo(inputParams.get(UID_KEY).toString());
            if (imageInfo != null) {
//                log.info("通过业务流取影像信息返回空，重新获取新的影像信息, uid {}", inputParams.get(UID_KEY).toString());
                dataInfo.put("idCardFont", imageInfo.getIdCardBo().getIdCardFont());
                dataInfo.put("idCardBack", imageInfo.getIdCardBo().getIdCardBack());
                dataInfo.put("bucketName", imageInfo.getBucketName());
            }

        } catch (Exception e) {
            log.warn("魔方输入项特殊取值异常", e);
        }
    }


    /***
     * 动态获取图片
     * @param facePhotoResp
     * @param dataObj
     */
    private void convertLivePhotos(ImageDataFacePhotoBo facePhotoResp, JSONObject dataObj) {
        List<String> fileNameKeys = Lists.newArrayList("livePhotos2", "livePhotos3", "livePhotos4");
        fileNameKeys.stream().forEach(fileName -> {
            String num = fileName.replaceAll("livePhotos", "");
            JSONArray livePhotos = new JSONArray();
            Optional.ofNullable(facePhotoResp).ifPresent(facePhoto -> {
                String photoFieldName = "photo" + num;
                boolean existsField = Arrays.stream(facePhoto.getClass().getDeclaredFields()).filter(e -> e.getName().equals(photoFieldName)).count() > 0;
                if (existsField) {
                    String photo = ReflectUtil.getField(facePhoto, photoFieldName);
                    if (StringUtils.isNotBlank(photo)) {
                        livePhotos.add(String.join("/", facePhoto.getFolderName(), photo));
                    }
                }
            });
            if (!CollectionUtils.isEmpty(livePhotos)) {
                dataObj.put(fileName, livePhotos);
            }
        });
    }

    /**
     * 如果JSON返回为空，或者返回里面的livePhoto为空
     *
     * @param dataObj
     * @return boolean
     */
    private boolean isReGetParams(JSONObject dataObj, String dataJsonKey) {
        if (dataObj == null || dataObj.size() == 0) {
            return true;
        }
        boolean dataJsonArrayEmptyFlag = false;
        try {
            dataJsonArrayEmptyFlag = dataObj.containsKey(dataJsonKey) && dataObj.getJSONArray(dataJsonKey) != null && dataObj.getJSONArray(dataJsonKey).size() == 0;
        } catch (Exception e) {
            log.warn("get json array error.");
        }
        if (!dataObj.containsKey(dataJsonKey) || dataObj.get(dataJsonKey) == null || dataJsonArrayEmptyFlag) {
            return true;
        }

        return false;
    }
}
