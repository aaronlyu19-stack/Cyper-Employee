package cn.caijiajia.fundcore.job.fix;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.fundcore.bo.common.*;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.impl.GenerateImagesTransferNode;
import cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.FileTransferService;
import cn.caijiajia.fundcore.service.fundcore.upload.impl.UploadDataService;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.schedulerplus.client.JobInfo;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * version-1：适用于通过报文网关，影像资料重新上传
 *
 */
@Slf4j
@JobInfo(jobName = "commonImageReuploadHttpJob")
public class CommonImageReuploadHttpJob extends FundcoreJobExecutor {

    @Autowired
    private CreditInfoService creditInfoService;

    @Autowired
    private UploadDataService uploadDataService;

    @Override
    protected void executeInternal(String externalData) {
        if (StringUtils.isBlank(externalData)) {
            throw new CjjServerException(ErrorResponse.JOB_EXECUTE_EXCEPTION_CODE,ErrorResponse.JOB_EXECUTE_EXCEPTION_MSG);
        }
        List<String> params = Arrays.asList(externalData.split(","));

        params.stream().forEach(uid->{
            try {
                log.info("commonImageReuploadHttpJob-影像上传开始,{}",uid);
                CreditInfo creditInfo = this.creditInfoService.queryCreditInfoByUid(uid);
                if (null == creditInfo) {
                    log.warn("*影像资料补传:未查询到该笔订单，{}",uid);
                    return;
                }
                LendForm lendForm = new LendForm();
                lendForm.setUid(uid);
                lendForm.setBank(DbKeyThreadlocalStore.getBankThreadLocal());
                JSONObject dataJson = new JSONObject();
                UploadFaceImageInfoBo uploadFaceImageInfoBo = UploadFaceImageInfoBo.builder()
                        .applyNo(creditInfo.getRsv1())
                        .bank(lendForm.getBank())
                        .dataJson(dataJson)
                        .build();
                CreditApplyResult result = uploadDataService.uploadData(lendForm, uploadFaceImageInfoBo);
                if (null == result) {
                    log.warn("commonImageReuploadHttpJob-影像上传失败,{}",uid);
                    return;
                }
                if (StatusEnum.SUCCESS.equals(result.getStatus())) {
                    log.info("commonImageReuploadHttpJob-影像上传成功,{}",uid);
                }else{
                    log.warn("commonImageReuploadHttpJob-影像上传失败*,{},{}",uid,JSONObject.toJSONString(result));
                }
            } catch (Exception e) {
                log.warn("commonImageReuploadHttpJob-影像资料补传异常,{}",uid,e);
            }
        });
    }
}
