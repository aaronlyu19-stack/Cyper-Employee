package cn.caijiajia.fundcore.service.pipeline.upload;

import cn.caijiajia.awsservice.S3Service;
import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.CreditApplyResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.CommonService;
import cn.caijiajia.fundcore.service.fundcore.upload.impl.UploadDataService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.utils.crypto.Base64Utils;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.Cleanup;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.IOUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

/**
 * 只针对中信的影像上传
 *
 * Created by huangshimin on 2019-06-04.
 */
@Slf4j
@Component
public class UploadDataNowProcess extends AutoNameProcess<LendTransBo> {
    private static final List<String> CITICCFC_CONTRACT = Lists.newArrayList("citiccfc_grjkht", "citiccfc_xxsysqs", "citiccfc_grzxsqs", "citiccfc_wtdbht",
            "citiccfch5_grjkht", "citiccfch5_zxsqs", "citiccfch5_grxxsysqs", "citiccfch5_wtdbht");

    @Autowired
    private UploadDataService uploadDataService;
    @Autowired
    private CommonService commonService;
    @Autowired
    private S3Service s3Service;
    @Value("${aws.s3.bucketName.contract}")
    private String contractBucket;


    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> context, LendTransBo lendTransBo) {
        LendForm lendForm = lendTransBo.getLendForm();
        if (commonService.isDarkness(lendForm.getBank())) {
            return createPausedProcessResult(lendForm.getBank() + "资方黑暗期，暂停业务");
        }
        CreditApplyResult creditResult = lendTransBo.getLendProcess().getCreditResult();

        Map<String, String> imagesFile;
        String keyName;
        String keyPath;
        JSONObject uploadData;
        CreditApplyResult result;
        try {
            imagesFile = lendTransBo.getImagesFile();
            Iterator<String> iterator = imagesFile.keySet().iterator();
            while (iterator.hasNext()) {
                keyName = iterator.next();
                if (keyName.equals("bucketName")) {
                    iterator.remove();
                    continue;
                }
                keyPath = imagesFile.get(keyName);
                uploadData = new JSONObject();
                if (CITICCFC_CONTRACT.contains(keyName)) {
                    uploadData.put(keyName, getFileToString(contractBucket, keyPath));
                } else {
                    uploadData.put(keyName, getFileToString(lendTransBo.getImageBucket(), keyPath));
                }
                result = uploadDataService.uploadData(lendForm, uploadData, creditResult);

                if (null == result || !StatusEnum.SUCCESS.equals(result.getStatus())) {
                    return createPausedProcessResult("上传失败，重新上传影像");
                }
                if (StatusEnum.SUCCESS.equals(result.getStatus())) {
                    iterator.remove();
                }
            }
            return createSuccessProcessResult();
        } catch (Exception e) {
            log.warn("获取影像资料异常", e);
        }
        return createPausedProcessResult("上传影像异常");
    }

    public String getFileToString(String bucketName, String s3FilePath) throws IOException {
        @Cleanup InputStream inputStream = s3Service.downloadFile(bucketName, s3FilePath);
        return Base64Utils.encodeBase64String(IOUtils.toByteArray(inputStream));
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
