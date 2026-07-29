package cn.caijiajia.fundcore.service.standard.credit.check;

import cn.caijiajia.awsservice.S3Service;
import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.fundcore.bo.common.CreditApplyResult;
import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.bo.log.LogPayLoad;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.gateway.obtaindata.device.ObtainDeviceService;
import cn.caijiajia.fundcore.service.standard.BizFlowFactsConstants;
import cn.caijiajia.fundcore.service.standard.bo.CreditBeforeCheckResult;
import cn.caijiajia.imagedata.common.bo.ImageInfoBO;
import cn.caijiajia.imagedata.common.resp.BusinessLicenseOcrInfoResp;
import com.google.common.collect.Maps;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import static cn.caijiajia.fundcore.constant.decision.DecisionInputConstant.FACT_CREDIT_CHECK_STATUS;


/**
 * @author wuhw
 */
@Slf4j
@Data
@Service
public class LicenseImageCheckServiceImpl extends AbstractCreditBeforeCheckService {

    private static final String CHECK_ITEM = "licenseImage";

    @Autowired
    private ObtainDeviceService obtainDeviceService;

    @Autowired
    private S3Service s3Service;

    @Override
    public CreditBeforeCheckResult check(LendTransBo lendTransBo) {
        LendForm lendForm = lendTransBo.getLendForm();
        Map<String, Object> params = Maps.newHashMap();
        BusinessLicenseOcrInfoResp ocrInfoResp = obtainDeviceService.getLicenseImage(lendForm.getUid());
        Pair<String, String> creditCheckStatus = Pair.of(FACT_CREDIT_CHECK_STATUS, StatusEnum.FAIL.name());
        if (ocrInfoResp == null){
            // 放款失败
            lendTransBo.getLendProcess().setLendResult(QuotaHandleResult.builder()
                    .status(StatusEnum.FAIL)
                    .retMsg("输入项未返回营业执照信息:" + lendForm.getUid())
                    .orderNo(lendForm.getStageOrderNo())
                    .useAmt(lendForm.getAmount())
                    .retCode(String.valueOf(ErrorResponse.FILE_GET_ERR_CODE))
                    .build());
            // 授信失败
            lendTransBo.getLendProcess().setCreditResult(CreditApplyResult.builder()
                    .status(StatusEnum.FAIL)
                    .reason("输入项未返回营业执照信息:" + lendForm.getUid())
                    .retCode(String.valueOf(ErrorResponse.FILE_GET_ERR_CODE))
                    .build());
            lendTransBo.setInsideReject(true);
            return buildCreditBeforeCheckResult(lendTransBo, getBizFlowStatus(), creditCheckStatus, "输入项未返回营业执照信息");
        }
        ImageInfoBO licenseImage = ocrInfoResp.getLicenseImageInfoBO();
        if (licenseImage == null){
            // 放款失败
            lendTransBo.getLendProcess().setLendResult(QuotaHandleResult.builder()
                    .status(StatusEnum.FAIL)
                    .retMsg("输入项未返回营业执照信息:" + lendForm.getUid())
                    .orderNo(lendForm.getStageOrderNo())
                    .useAmt(lendForm.getAmount())
                    .retCode(String.valueOf(ErrorResponse.FILE_GET_ERR_CODE))
                    .build());
            // 授信失败
            lendTransBo.getLendProcess().setCreditResult(CreditApplyResult.builder()
                    .status(StatusEnum.FAIL)
                    .reason("输入项未返回营业执照信息:" + lendForm.getUid())
                    .retCode(String.valueOf(ErrorResponse.FILE_GET_ERR_CODE))
                    .build());
            lendTransBo.setInsideReject(true);
            return buildCreditBeforeCheckResult(lendTransBo, getBizFlowStatus(), creditCheckStatus, "输入项未返回营业执照信息");
        }
        try {
            if (!licenseImageExist(licenseImage)) {
                log.warn("营业执照信息影像不存在,uid={}", lendForm.getUid());
                // 放款失败
                lendTransBo.getLendProcess().setLendResult(QuotaHandleResult.builder()
                        .status(StatusEnum.FAIL)
                        .retMsg("营业执照信息影像不存在:" + lendForm.getUid())
                        .orderNo(lendForm.getStageOrderNo())
                        .useAmt(lendForm.getAmount())
                        .retCode(String.valueOf(ErrorResponse.FILE_GET_ERR_CODE))
                        .build());
                // 授信失败
                lendTransBo.getLendProcess().setCreditResult(CreditApplyResult.builder()
                        .status(StatusEnum.FAIL)
                        .reason("营业执照信息影像不存在:" + lendForm.getUid())
                        .retCode(String.valueOf(ErrorResponse.FILE_GET_ERR_CODE))
                        .build());
                lendTransBo.setInsideReject(true);
                // 根据策略，输出流程下一步状态
                return buildCreditBeforeCheckResult(lendTransBo, getBizFlowStatus(), creditCheckStatus, "营业执照信息影像不存在");
            }
        } catch (Exception e) {
            log.warn("获取影像资料异常,uid={}", lendForm.getUid(), e);
            return buildCreditBeforeCheckResult(lendTransBo, BizFlowFactsConstants.BIZ_FLOW_PAUSE_STATUS, creditCheckStatus, lendForm.getUid() + "通过S3获取营业执照信息影像数据异常");
        }
        //成功后，将名称和路径保存到上下文
        Map<String, String> imagesFile = new HashMap<>(2);
        imagesFile.put("licenseBucketName", licenseImage.getBucketName());
        imagesFile.put("licenseFile", String.join("/" ,licenseImage.getPath(),licenseImage.getFileName()));
        Map<String, String> fileMap = lendTransBo.getImagesFile();
        if (fileMap != null){
            fileMap.putAll(imagesFile);
        }
        lendTransBo.setImagesFile(fileMap);
        return buildCreditBeforeCheckResult(lendTransBo, BizFlowFactsConstants.BIZ_FLOW_SUCCESS_STATUS, null, null);
    }

    private boolean licenseImageExist(ImageInfoBO licenseFileResp) {
        boolean flag = false;
        if (s3Service.doesObjectExist(licenseFileResp.getBucketName(), String.join("/" ,
                licenseFileResp.getPath(),licenseFileResp.getFileName()))){
            flag = true;
        }
        return flag;
    }

    @Override
    public String getCheckItemName() {
        return CHECK_ITEM;
    }


}
