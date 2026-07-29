package cn.caijiajia.fundcore.service.pipeline.upload;

import cn.caijiajia.awsservice.S3Service;
import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.CreditApplyResult;
import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import cn.caijiajia.fundcore.bo.common.UserRegisterResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.bo.idcardchange.IdCardChangeResult;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.enums.ObtainTypeEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.obtaindata.impl.ObtainDataFlowService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.fundcore.util.LogMonitorUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Strings;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

import static cn.caijiajia.fundcore.constant.CommonConstant.FUND_CORE;

/**
 * 前置影像资料检查，成功将key和路径保存在lendTransBo
 * Created by huangshimin on 2019-05-21.
 */
@Slf4j
@Component
public class CreditCheckImagesProcess extends AutoNameProcess<LendTransBo> {

    @Autowired
    private ObtainDataFlowService obtainDataFlowService;
    @Autowired
    private S3Service s3Service;

    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        LendForm lendForm = lendTransBo.getLendForm();
        Map<String, Object> params = Maps.newHashMap();
        params.put("uid", lendForm.getUid());
        JSONObject jsonObject = obtainDataFlowService.obtainData(lendForm.getBank(), ObtainTypeEnum.UPDATE, params);
        if (Strings.isNullOrEmpty(JSONObject.toJSONString(jsonObject))) {
            return createPausedProcessResult("未获取到影像信息");
        }
        try {
            if (!photoFileExist(jsonObject)) {
                log.warn("身份证照片不存在:" + lendForm.getUid());
                processContext.addFact(DecisionInputConstant.FACT_CHECK_UPLOAD_DATA_RESULT, StatusEnum.FAIL);
                processContext.addFact(DecisionInputConstant.FACT_CHECK_USER_REGISTER_DATA_RESULT, StatusEnum.FAIL);
                // 放款失败
                lendTransBo.getLendProcess().setLendResult(QuotaHandleResult.builder()
                        .status(StatusEnum.FAIL)
                        .retMsg("身份证照片不存在:" + lendForm.getUid())
                        .orderNo(lendForm.getStageOrderNo())
                        .useAmt(lendForm.getAmount())
                        .retCode(String.valueOf(ErrorResponse.FILE_GET_ERR_CODE))
                        .build());
                // 授信失败
                lendTransBo.getLendProcess().setCreditResult(CreditApplyResult.builder()
                        .status(StatusEnum.FAIL)
                        .reason("身份证照片不存在:" + lendForm.getUid())
                        .retCode(String.valueOf(ErrorResponse.FILE_GET_ERR_CODE))
                        .build());
                // 人行失败
                lendTransBo.getLendProcess().setUserRegisterResult(UserRegisterResult.builder()
                        .retMsg("身份证照片不存在:" + lendForm.getUid())
                        .status(StatusEnum.FAIL)
                        .refuseSource(FUND_CORE)
                        .retCode(String.valueOf(ErrorResponse.FILE_GET_ERR_CODE))
                        .build());
                // 身份证更新通知失败
                lendTransBo.setIdCardChangeResult(IdCardChangeResult.builder()
                        .retMsg("身份证照片不存在:" + lendForm.getUid())
                        .status(StatusEnum.FAIL)
                        .retCode(String.valueOf(ErrorResponse.FILE_GET_ERR_CODE))
                        .build());
                lendTransBo.setInsideReject(true);
                addLogMonitor(LogMonitorUtil.MONITOR_TYPE_ID_CARD, lendForm,jsonObject);
                return createSuccessProcessResult();
            }
            if (CollectionUtils.isEmpty(jsonObject.getJSONArray("livePhotos"))) {
                log.warn("活体照片不存在:" + lendForm.getUid());
                processContext.addFact(DecisionInputConstant.FACT_CHECK_UPLOAD_DATA_RESULT, StatusEnum.FAIL);
                processContext.addFact(DecisionInputConstant.FACT_CHECK_USER_REGISTER_DATA_RESULT, StatusEnum.FAIL);
                // 放款失败
                lendTransBo.getLendProcess().setLendResult(QuotaHandleResult.builder()
                        .status(StatusEnum.FAIL)
                        .retMsg("活体照片不存在:" + lendForm.getUid())
                        .orderNo(lendForm.getStageOrderNo())
                        .useAmt(lendForm.getAmount())
                        .retCode(String.valueOf(ErrorResponse.FILE_GET_ERR_CODE))
                        .build());
                // 授信失败
                lendTransBo.getLendProcess().setCreditResult(CreditApplyResult.builder()
                        .status(StatusEnum.FAIL)
                        .reason("活体照片不存在:" + lendForm.getUid())
                        .retCode(String.valueOf(ErrorResponse.FILE_GET_ERR_CODE))
                        .build());
                // 人行失败
                lendTransBo.getLendProcess().setUserRegisterResult(UserRegisterResult.builder()
                        .retMsg("活体照片不存在:" + lendForm.getUid())
                        .status(StatusEnum.FAIL)
                        .refuseSource(FUND_CORE)
                        .retCode(String.valueOf(ErrorResponse.FILE_GET_ERR_CODE))
                        .build());
                // 身份证更新通知失败
                lendTransBo.setIdCardChangeResult(IdCardChangeResult.builder()
                        .retMsg("活体照片不存在:" + lendForm.getUid())
                        .status(StatusEnum.FAIL)
                        .retCode(String.valueOf(ErrorResponse.FILE_GET_ERR_CODE))
                        .build());
                lendTransBo.setInsideReject(true);
                addLogMonitor(LogMonitorUtil.MONITOR_TYPE_LIVE_PHOTO, lendForm,jsonObject);
                return createSuccessProcessResult();
            }
        } catch (Exception e) {
            log.warn("获取影像资料异常 uid={}", lendForm.getUid(), e);
            return createPausedProcessResult(lendForm.getUid() + "查询S3异常");
        }
        //成功后，将名称和路径保存到上下文
        Map<String, String> imagesFile = new HashMap<>(jsonObject.size());
        imagesFile.put("bucketName", jsonObject.getString("bucketName"));
        imagesFile.put("idCardFont", jsonObject.getString("idCardFont"));
        imagesFile.put("idCardBack", jsonObject.getString("idCardBack"));
        JSONArray livePhotos = jsonObject.getJSONArray("livePhotos");
        int count = 1;
        for (int i = 0; i < livePhotos.size(); i++) {
            imagesFile.put("livePhoto" + count++, livePhotos.get(i).toString());
        }
        lendTransBo.setImageBucket(jsonObject.getString("bucketName"));
        lendTransBo.setImagesFile(imagesFile);
        processContext.addFact(DecisionInputConstant.FACT_CHECK_UPLOAD_DATA_RESULT, StatusEnum.SUCCESS);
        return createSuccessProcessResult();
    }

    private boolean photoFileExist(JSONObject jsonObject) {
        boolean flag = false;
        if (s3Service.doesObjectExist(jsonObject.getString("bucketName"), jsonObject.getString("idCardFont")) && s3Service.doesObjectExist(jsonObject.getString("bucketName"), jsonObject.getString("idCardBack"))) {
            flag = true;
        }
        return flag;
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }

    private void addLogMonitor(String type,LendForm lendForm,JSONObject jsonObject) {
        try {
            String bizKey = LogMonitorUtil.BIZ_KEY_MAP.get(type);
            if (Strings.isNullOrEmpty(bizKey)) {
                return;
            }

            LogMonitorUtil.log(bizKey, () -> {
                Map<String, Object> jsonMap = new HashMap<>(8);
                jsonMap.put(LogMonitorUtil.MONITOR_KEY_UID, lendForm.getUid());
                jsonMap.put(LogMonitorUtil.MONITOR_KEY_BANK, lendForm.getBank());
                if (LogMonitorUtil.MONITOR_TYPE_ID_CARD.equals(type)) {
                    jsonMap.put(LogMonitorUtil.MONITOR_KEY_FILE_PATH, jsonObject.getString("idCardFont"));
                }

                jsonMap.put(LogMonitorUtil.MONITOR_KEY_TIMES, 1);
                return jsonMap;
            });
        } catch (Exception e) {
            log.warn("credit check image add log error.", e);
        }
    }
}
