package cn.caijiajia.fundcore.service.standard.credit.check;

import cn.caijiajia.awsservice.S3Service;
import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.fundcore.bo.common.CreditApplyResult;
import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import cn.caijiajia.fundcore.bo.common.UserRegisterResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.bo.idcardchange.IdCardChangeResult;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.enums.ObtainTypeEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.feign.imagedata.bo.ImageDataFacePhotoBo;
import cn.caijiajia.fundcore.service.fundcore.obtaindata.impl.ObtainDataFlowService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.image.ObtainImageInfoService;
import cn.caijiajia.fundcore.service.standard.BizFlowFactsConstants;
import cn.caijiajia.fundcore.service.standard.bo.CreditBeforeCheckResult;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Strings;
import com.google.common.collect.Maps;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static cn.caijiajia.fundcore.constant.CommonConstant.FUND_CORE;
import static cn.caijiajia.fundcore.constant.decision.DecisionInputConstant.FACT_CREDIT_CHECK_STATUS;


/**
 * @author zengxiaojie
 */
@Slf4j
@Data
@Service
public class IdImageFacePhotoCheckServiceImpl extends AbstractCreditBeforeCheckService {

    private static final String CHECK_ITEM = "idImageFacePhoto";

    @Autowired
    private ObtainDataFlowService obtainDataFlowService;

    @Autowired
    private S3Service s3Service;

    @Autowired
    private ObtainImageInfoService obtainImageInfoService;

    @Override
    public CreditBeforeCheckResult check(LendTransBo lendTransBo) {
        LendForm lendForm = lendTransBo.getLendForm();
        Map<String, Object> params = Maps.newHashMap();
        params.put("uid", lendForm.getUid());
        JSONObject jsonObject = obtainDataFlowService.obtainData(lendForm.getBank(), ObtainTypeEnum.UPDATE, params);
        if (Strings.isNullOrEmpty(JSONObject.toJSONString(jsonObject))) {
            return buildCreditBeforeCheckResult(lendTransBo, getBizFlowStatus(), null, "输入项未返回影像活体信息");
        }
        try {
            if (!photoFileExist(jsonObject)) {
                log.warn("用户身份证照片不存在,uid={}", lendForm.getUid());
                Pair<String, String> creditCheckStatus = Pair.of(FACT_CREDIT_CHECK_STATUS, StatusEnum.FAIL.name());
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
                // 根据策略，输出流程下一步状态
                return buildCreditBeforeCheckResult(lendTransBo, getBizFlowStatus(), creditCheckStatus, "身份证照片不存在");
            }
            if (CollectionUtils.isEmpty(jsonObject.getJSONArray("livePhotos")) && !facePhotoFileExists(lendForm.getUid())) {
                log.warn("活体照片不存在,uid={}", lendForm.getUid());
                Pair<String, String> creditCheckStatus = Pair.of(FACT_CREDIT_CHECK_STATUS, StatusEnum.FAIL.name());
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
                // 根据策略，输出流程下一步状态
                return buildCreditBeforeCheckResult(lendTransBo, getBizFlowStatus(), creditCheckStatus, "活体照片不存在");
            }
        } catch (Exception e) {
            log.warn("获取影像资料异常,uid={}", lendForm.getUid(), e);
            return buildCreditBeforeCheckResult(lendTransBo, BizFlowFactsConstants.BIZ_FLOW_PAUSE_STATUS, null, lendForm.getUid() + "通过S3获取影像和活体数据异常");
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
        return buildCreditBeforeCheckResult(lendTransBo, BizFlowFactsConstants.BIZ_FLOW_SUCCESS_STATUS, null, null);
    }

    private boolean photoFileExist(JSONObject jsonObject) {
        boolean flag = false;
        if (s3Service.doesObjectExist(jsonObject.getString("bucketName"), jsonObject.getString("idCardFont")) && s3Service.doesObjectExist(jsonObject.getString("bucketName"), jsonObject.getString("idCardBack"))) {
            flag = true;
        }
        return flag;
    }

    private boolean facePhotoFileExists(String uid) {
        try {
            ImageDataFacePhotoBo lastFacePhoto = obtainImageInfoService.getLastFacePhoto(uid);
            return Optional.ofNullable(lastFacePhoto).map(ImageDataFacePhotoBo::getPhoto1).isPresent();
        } catch (Exception e) {
            log.warn("用户活体照片不存在" + uid, e);
            return false;
        }
    }

    @Override
    public String getCheckItemName() {
        return CHECK_ITEM;
    }


}
