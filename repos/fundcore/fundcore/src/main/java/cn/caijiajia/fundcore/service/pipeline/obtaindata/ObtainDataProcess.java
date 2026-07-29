package cn.caijiajia.fundcore.service.pipeline.obtaindata;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundcore.bo.obtaindata.ObtainDataBo;
import cn.caijiajia.fundcore.bo.obtaindata.TemplateAndParamKey;
import cn.caijiajia.fundcore.configuration.CommonConfigs;
import cn.caijiajia.fundcore.constant.feature.FeatureKeyConstant;
import cn.caijiajia.fundcore.enums.StandardBusinessTypeEnum;
import cn.caijiajia.fundcore.feign.customercenter.FundCoreCustomerCardService;
import cn.caijiajia.fundcore.feign.customercenter.bo.CustomerCardInfoBo;
import cn.caijiajia.fundcore.feign.deviceInfo.bo.DeviceInfoDetailBo;
import cn.caijiajia.fundcore.feign.imagedata.bo.ImageDataFacePhotoBo;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.feign.riskaccountengine.FundCorerRiskAccountengineService;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.credit.check.StandardGrayChecker;
import cn.caijiajia.fundcore.service.gateway.obtaindata.base.ObtainDataAdaptor;
import cn.caijiajia.fundcore.service.gateway.obtaindata.device.DistrictCodeService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.device.ObtainDeviceService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.image.ObtainImageInfoService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.image.resp.ImageInfoResp;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.tools.ant.util.ReflectUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 体系化取数process
 *
 * @Author wangjingyuan
 * @Date 2019-05-13 11:52
 * @Version 1.0
 **/
@Slf4j
@Component
public class ObtainDataProcess extends AutoNameProcess<ObtainDataBo> {

    @Autowired
    private ObtainDataAdaptor obtainDataAdaptor;

    @Autowired
    private CommonConfigs commonConfigs;

    @Autowired
    private ObtainImageInfoService obtainImageInfoService;

    @Autowired
    private StandardGrayChecker standardGrayChecker;

    @Autowired
    private ObtainDeviceService obtainDeviceService;

    @Autowired
    private ObtainUserInfoService obtainUserInfoService;

    @Autowired
    private FundCoreCustomerCardService fundCoreCustomerCardService;

    @Autowired
    private DistrictCodeService districtCodeService;

    @Autowired
    private FundCorerRiskAccountengineService fundCorerRiskAccountengineService;
    /**
     * 活体重新取数配置开关key
     */
    private static String SPECIAL_LIVE_PHOTO_TYPE = "livePhoto";
    /**
     * 身份证重新取数配置开关key
     */
    private static String SPECIAL_ID_IMAGE_TYPE = "idImage";
    /**
     * 活体供应商重新取数配置开关key
     */
    private static String SPECIAL_FACE_SUPPLIER_TYPE = "faceSupplier";
    /**
     * 身份证供应商重新取数配置开关key
     */
    private static String SPECIAL_ID_IMAGE_SUPPLIER_TYPE = "idImageSupplier";
    /**
     * 人脸比对分重新取数配置开关key
     */
    private static String SPECIAL_FACE_SCORE_TYPE = "faceScore";
    /**
     * 人脸比对时间重新取数配置开关key
     */
    private static String SPECIAL_FACE_VERIFY_DATE_TYPE = "faceVerifyDate";

    /**
     * 活体在取数返回JSON中的key
     */
    private static String LIVE_PHOTO_KEY = "livePhotos";
    /**
     * 身份证正面在取数返回JSON中的key
     */
    private static String ID_CARD_FRONT_KEY = "idCardFont";

    /**
     * 身份证反面在取数返回JSON中的key
     */
    private static String ID_CARD_BACK_KEY = "idCardBack";

    private static String UID_KEY = "uid";


    /**
     * 根据当前的体系取数模板获取参数值
     *
     * @param context
     * @param obtainDataBo
     * @return
     */
    @Override
    protected ProcessResult doProcess(ProcessContext<ObtainDataBo> context, ObtainDataBo obtainDataBo) {
        log.info("体系取数流程，参数值：{}", JSONObject.toJSONString(obtainDataBo));
        TemplateAndParamKey tmplAndParams = obtainDataBo.getCurTmpl();
        Map<String, Object> params = obtainDataBo.getParams();
        JSONObject json = obtainDataBo.getData();

        try {
            // 获取体系取数的模板参数，优先使用params中的值
            Map<String, Object> newParams = Maps.newHashMap();
            tmplAndParams.getParamKeys().stream().forEach(
                    paramKey -> {
                        if (params.get(paramKey) == null) {
                            newParams.put(paramKey, json == null ? null : json.get(paramKey));
                        } else {
                            newParams.put(paramKey, params.get(paramKey));
                        }
                    }
            );


            // 调用体系取数服务获取数据
            JSONObject dataInfo = Optional.ofNullable(obtainDataAdaptor.obtainData(tmplAndParams.getTmplKey(), newParams))
                    .map(data -> (JSONObject) data)
                    .orElseGet(JSONObject::new);
            // 特殊输入项，重新取值
            resetObtainData(tmplAndParams.getTmplKey(), newParams, dataInfo);

            // 合并体系取数的结果
            JSONObject olderDataInfo = Optional.ofNullable(obtainDataBo.getData()).orElse(new JSONObject());

            // 设置通用参数
            setCommObtainData(newParams, olderDataInfo);

            Object object = dataInfo.get(tmplAndParams.getTmplKey());
            if (object instanceof JSONObject) {
                JSONObject dataObj = (JSONObject) object;
                if (dataObj != null && dataObj.size() > 0) {
                    dataObj.keySet().forEach(key -> olderDataInfo.put(key, dataObj.get(key)));
                }
            } else {
                olderDataInfo.put(tmplAndParams.getTmplKey(), object);
            }

            obtainDataBo.setData(olderDataInfo);
            return ProcessResult.builder().processExecStatus(BizFlowStatus.SUCCESS).build();
        } catch (Exception e) {
            log.warn("取数异常", e);
            return ProcessResult.builder().processExecStatus(BizFlowStatus.PAUSED).build();
        }
    }

    /**
     * 设置通用参数
     *
     * @param params   当前取数参数
     * @param dataInfo json参数
     */
    private void setCommObtainData(Map<String, Object> params, JSONObject dataInfo) {
        Map<String, Object> inputParams = Optional.ofNullable(params).filter(p -> p.containsKey(UID_KEY)).orElseThrow(CjjClientException::new);
        String uid = inputParams.get(UID_KEY).toString();
        //获取用户基本信息
        UserApplyInfoResp userApplyInfo = dataInfo.getObject("userApplyInfoResp", UserApplyInfoResp.class);
        if (userApplyInfo == null) {
            userApplyInfo = obtainUserInfoService.getUserInfo(uid);
        }
        // 获取地区信息 并设置到上下文 json 数据中
        JSONObject divisionInfo = districtCodeService.getDivisionInfoByObtain(userApplyInfo, dataInfo);
        if (divisionInfo != null) {
            dataInfo.putAll(divisionInfo);
        }
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }


    private void resetObtainData(String tmplKey, Map<String, Object> params, JSONObject dataInfo) {
        if (CollectionUtils.isEmpty(commonConfigs.getObtainSpecialSceneAndMagicKey())) {
            return;
        }
        try {
            List<Map.Entry<String, List<String>>> filterMagicKeyList = commonConfigs.getObtainSpecialSceneAndMagicKey().entrySet().stream()
                    .filter(entry -> entry.getValue().contains(tmplKey)).collect(Collectors.toList());
            if (CollectionUtils.isEmpty(filterMagicKeyList)) {
                return;
            }
            JSONObject dataObj = Optional.ofNullable(dataInfo).map(originDataInfo -> (JSONObject) originDataInfo.get(tmplKey)).orElseGet(JSONObject::new);
            filterMagicKeyList.stream()
                    .forEach(entry -> {
                        // 从现在的取数结果里面，取出输入项的值
                        Map<String, Object> inputParams = Optional.ofNullable(params).filter(p -> p.containsKey(UID_KEY)).orElseThrow(CjjClientException::new);
                        String uid = inputParams.get(UID_KEY).toString();

                        // 新客户中心切换读接口，补充ip参数
                        if (standardGrayChecker.support(StandardBusinessTypeEnum.CUSTOMER_CENTER.name(),
                                DbKeyThreadlocalStore.getBankThreadLocal(), uid, null)
                                && "switchGrayTmplKey".equals(entry.getKey()) && entry.getValue().contains(tmplKey)) {
                            DeviceInfoDetailBo userLatestDeviceInfo = obtainDeviceService.getUserLatestDeviceInfo(uid);
                            if (userLatestDeviceInfo != null) {
                                dataObj.put("ip", userLatestDeviceInfo.getClientIp());
                            }
                        }

                        // 替代r_fundcore_r_lend_common_params、r_fundcore_r_apply_citiccfc_personas_card
                        if (standardGrayChecker.support(StandardBusinessTypeEnum.USER_INFO_FROM_CUSTOMER_CENTER.name(),
                                DbKeyThreadlocalStore.getBankThreadLocal(), uid, null)
                                && "switchGrayTmplKey".equals(entry.getKey()) && entry.getValue().contains(tmplKey)) {
                            String cardNo = Objects.toString(inputParams.get("cardNo"), "");
                            Map<String, Object> userInfoFromCustomer = buildLendCommonParamFromCustomer(uid, cardNo);
                            log.info("通过老输入项获取的信息是{},通过客户中心获取的用户信息和卡信息是{}", dataObj, JSON.toJSONString(userInfoFromCustomer));
                            Optional.ofNullable(userInfoFromCustomer).ifPresent(dataObj::putAll);
                        }

                        if (SPECIAL_LIVE_PHOTO_TYPE.equals(entry.getKey()) && entry.getValue().contains(tmplKey)) {
                            // 如果JSON返回为空，或者返回里面的livePhoto为空
                            // 重新调用活体
                            livePhotoHandler(uid, dataObj);

                        } else if (SPECIAL_ID_IMAGE_TYPE.equals(entry.getKey()) && entry.getValue().contains(tmplKey)) {
                            // 如果JSON返回为空，或者返回里面的idCardFont , idCardBack为空
                            //重新调用证件输入项
                            idImageHandler(uid, dataObj);

                        } else if (SPECIAL_FACE_SUPPLIER_TYPE.equals(entry.getKey()) && entry.getValue().contains(tmplKey) && isReGetParams(dataObj, "supplier")) {
                            //重新获取活体供应商
                            liveSupplierHandler(uid, dataObj);

                        } else if (SPECIAL_FACE_SCORE_TYPE.equals(entry.getKey()) && entry.getValue().contains(tmplKey) && isReGetParams(dataObj, "verifyScore")) {
                            //重新获取人脸比对分
                            faceScoreHandler(uid, dataObj);

                        } else if (SPECIAL_FACE_VERIFY_DATE_TYPE.equals(entry.getKey()) && entry.getValue().contains(tmplKey) && isReGetParams(dataObj, "verifyDate")) {
                            //重新活体比对时间r_creditcore_r_lastest_face_created_at
                            faceVerifyDateHandler(uid, dataObj);
                        }
                    });
            dataInfo.put(tmplKey, dataObj);
        } catch (Exception e) {
            log.warn("魔方输入项特殊取值异常", e);
        }
    }


    /**
     * 最新活体比对时间
     *
     * @param uid
     * @param dataObj
     */
    private void faceVerifyDateHandler(String uid, JSONObject dataObj) {
        Map magicQueryParam = new HashMap(4);
        magicQueryParam.put("uid", uid);
        JSONObject verifyFaceDateJson = (JSONObject) obtainDataAdaptor.obtainData(FeatureKeyConstant.CREDIT_CORE_FACE_CREATED_AT_KEY, magicQueryParam);
        log.info("通过业务流取最新活体比对时间返回空，重新获取新的活体比对时间, uid {}, 新的比对时间{}", uid, JSON.toJSONString(verifyFaceDateJson));
        Optional.ofNullable(verifyFaceDateJson).ifPresent(jsonObject -> {
            try {
                dataObj.put("verifyDate", jsonObject.getDate(FeatureKeyConstant.CREDIT_CORE_FACE_CREATED_AT_KEY));
            } catch (Exception e) {
            }
        });
    }

    /**
     * 人脸比对分
     *
     * @param uid
     * @param dataObj
     */
    private void faceScoreHandler(String uid, JSONObject dataObj) {
        Map magicQuery = new HashMap(4);
        magicQuery.put("uid", uid);
        JSONObject verifyScoreJson = (JSONObject) obtainDataAdaptor.obtainData(FeatureKeyConstant.R_CREDITCORE_R_LASTEST_FACESCORE, magicQuery);
        log.info("通过业务流取人脸比对分返回空，重新获取新的人脸比对分, uid {}, 新的影像{}", uid, JSON.toJSONString(verifyScoreJson));
        Optional.ofNullable(verifyScoreJson).ifPresent(jsonObject -> {
            try {
                BigDecimal score = new BigDecimal(verifyScoreJson.getString(FeatureKeyConstant.R_CREDITCORE_R_LASTEST_FACESCORE));
                // 不同供应商，返回值不同，有些供应商是0-1之间，有些是1-100，所以大于1的，除以100
                if (score.compareTo(new BigDecimal("1")) > 0) {
                    dataObj.put("verifyScore", score.divide(new BigDecimal(100), 2, BigDecimal.ROUND_HALF_DOWN).toString());
                } else {
                    dataObj.put("verifyScore", score.toString());
                }
            } catch (Exception e) {
            }
        });
    }

    /**
     * 获取活体供应商
     *
     * @param uid
     * @param dataObj
     */
    private void liveSupplierHandler(String uid, JSONObject dataObj) {
        ImageDataFacePhotoBo facePhotoBo = obtainImageInfoService.getLastFacePhoto(uid);
        dataObj.put("supplier", facePhotoBo.getSupplier());
    }

    /**
     * 如果JSON返回为空，或者返回里面的idCardFont , idCardBack为空 重新调用获取证件影像
     *
     * @param uid
     * @param dataObj
     */
    private void idImageHandler(String uid, JSONObject dataObj) {
        ImageInfoResp imageInfo = obtainImageInfoService.getImageInfo(uid);
        if (imageInfo != null && imageInfo.getIdCardBo() != null) {
//            log.info("通过业务流取影像信息返回空，重新获取新的影像信息, uid {}", uid);
            dataObj.put("idCardFont", imageInfo.getIdCardBo().getIdCardFont());
            dataObj.put("idCardBack", imageInfo.getIdCardBo().getIdCardBack());
            dataObj.put("bucketName", imageInfo.getBucketName());
        }
    }

    /**
     * 如果JSON返回为空，或者返回里面的livePhoto为空 重新调用活体
     *
     * @param uid
     * @param dataObj
     */
    private void livePhotoHandler(String uid, JSONObject dataObj) {
        ImageDataFacePhotoBo facePhotoBo = obtainImageInfoService.getLastFacePhoto(uid);
        Optional.ofNullable(facePhotoBo).filter(v ->
                        !(StringUtils.isBlank(v.getS3BucketName()) || StringUtils.isBlank(v.getFolderName()) || StringUtils.isBlank(v.getPhoto1()))
                )
                .ifPresent(facePhoto -> {
                    JSONArray livePhotos = new JSONArray();
                    livePhotos.add(String.join("/", facePhoto.getFolderName(), facePhoto.getPhoto1()));
                    dataObj.put(LIVE_PHOTO_KEY, livePhotos);
                    if (!dataObj.containsKey("bucketName")) {
                        dataObj.put("bucketName", facePhoto.getS3BucketName());
                    }

                    //获取上传的截图
                    convertLivePhotos(facePhotoBo, dataObj);
                    log.info("resetObtainData is {}", JSON.toJSONString(dataObj));
                });
    }

    /***
     * 动态获取图片
     * @param facePhotoBo
     * @param dataObj
     */
    private void convertLivePhotos(ImageDataFacePhotoBo facePhotoBo, JSONObject dataObj) {
        List<String> fileNameKeys = Lists.newArrayList("livePhotos2", "livePhotos3", "livePhotos4");
        fileNameKeys.stream().forEach(fileName -> {
            String num = fileName.replaceAll("livePhotos", "");
            JSONArray livePhotos = new JSONArray();
            Optional.ofNullable(facePhotoBo).ifPresent(facePhoto -> {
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

    private Map<String, Object> buildLendCommonParamFromCustomer(String uid, String cardNo) {
        UserApplyInfoResp userInfo = obtainUserInfoService.getUserInfo(uid);

        CustomerCardInfoBo cardByCardNo = fundCoreCustomerCardService.getCardByCardNo(uid, cardNo);

        if (userInfo == null && cardByCardNo == null) {
            log.error("query_user_info_from_customer_center data is null {}", uid);
            return null;
        }
        Map<String, Object> userInfoMap = new HashMap<>(64);
        userInfoMap.put("custName", userInfo.getName());
        userInfoMap.put("address", userInfo.getAddress());
        userInfoMap.put("userMobile", userInfo.getMobile());
        userInfoMap.put("companyName", userInfo.getCompanyName());
        userInfoMap.put("sex", userInfo.getSex());
        userInfoMap.put("academic", userInfo.getAcademic());
        userInfoMap.put("idAddress", userInfo.getIdentAddress());
        userInfoMap.put("province", userInfo.getProvince());
        userInfoMap.put("city", userInfo.getCity());
        userInfoMap.put("area", userInfo.getCountryTown());
        userInfoMap.put("marriage", userInfo.getMarriage());
        userInfoMap.put("idCardNo", userInfo.getIdentificationNo());
        userInfoMap.put("cardValidDate", userInfo.getCardValidDate());
        userInfoMap.put("cardValidDateEnd", userInfo.getCardValidDateEnd());
        userInfoMap.put("cardValidDateBegin", userInfo.getCardValidDateBegin());
        userInfoMap.put("idCardOrgan", userInfo.getIssueGroup());
        userInfoMap.put("birthday", userInfo.getBirthday());
        userInfoMap.put("closeName", userInfo.getCloseName());
        userInfoMap.put("closeMobile", userInfo.getCloseMobile());
        userInfoMap.put("commonName", userInfo.getCommonName());
        userInfoMap.put("commonMobile", userInfo.getCommonMobile());
        userInfoMap.put("meridian", userInfo.getMeridian());
        userInfoMap.put("parallel", userInfo.getParallel());
        userInfoMap.put("nation", userInfo.getNation());
        userInfoMap.put("bizType", userInfo.getBizType());
        userInfoMap.put("income", userInfo.getIncome());
        userInfoMap.put("idNo", userInfo.getIdentificationNo());
        userInfoMap.put("name", userInfo.getName());
        userInfoMap.put("email", userInfo.getEmail());
        if (cardByCardNo != null) {
            userInfoMap.put("debitCardNo", cardByCardNo.getCardNo());
            userInfoMap.put("bankPhone", cardByCardNo.getMobile());
            userInfoMap.put("bankName", cardByCardNo.getBankName());
            userInfoMap.put("cardNo", cardByCardNo.getCardNo());
            userInfoMap.put("cardUserName", cardByCardNo.getUname());
            userInfoMap.put("cardType", cardByCardNo.getCardType().name());
            userInfoMap.put("supernetBankNo", cardByCardNo.getSupernetBankNo());
        }


        return userInfoMap;
    }
}
