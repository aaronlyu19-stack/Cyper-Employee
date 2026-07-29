package cn.caijiajia.fundcore.job.credit.access;

import cn.caijiajia.apicenter.model.utils.Md5Util;
import cn.caijiajia.cloud.service.oss.api.OssService;
import cn.caijiajia.fundcore.bo.common.CreditAccessResult;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSON;
import com.google.common.base.Splitter;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.List;
import java.util.UUID;

/**
 * 轻资产撞库投毒计划job
 * 线上程序禁用！！！
 *
 * @author huchen
 * @date 2025/05/27
 */
@JobInfo
@Slf4j
public class FundStandCreditAccessPoisonedJob extends JobExecutor {

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    static class CreditAccessPoisonedBO {
        private String name;
        private String phoneNo;
        private String phoneNoMd5;
        private String idCardNo;
        private String idCardNoMd5;
        private String uid;
        private String bank;
    }

    @Autowired
    private OssService ossService;
    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;
    @Value("${aws.s3.bucketName.bankgateway}")
    private String bucketName;

    @Override
    public JobResult execute(String externalData) {
        try {
            if (ossService.doesObjectExist(bucketName, externalData)) {
                log.info("开始读取文件");
                readOssAndExecuteTask(externalData);
            }
        } catch (Exception e) {
            log.info("读取oss文件失败", e);
        }
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }


    /**
     * 读取oss并执行任务
     *
     * @param ossPath oss路径
     */
    private void readOssAndExecuteTask(String ossPath) {
        try (InputStream inputStream = ossService.downloadFile(bucketName, ossPath);
             BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream))) {
            String line;
            while ((line = reader.readLine()) != null) {
                List<String> strings = Splitter.on(",").splitToList(line);
                CreditAccessPoisonedBO creditAccessPoisonedBO = CreditAccessPoisonedBO.builder()
                        .name(strings.get(0))
                        .phoneNoMd5(Md5Util.md5(strings.get(1)))
                        .phoneNo(strings.get(1))
                        .idCardNo(strings.get(2))
                        .bank(strings.get(3))
                        .idCardNoMd5(Md5Util.md5(strings.get(2)))
                        .uid(UUID.randomUUID().toString())
                        .build();
                // 用老的bank枚举 发起撞库申请
                CreditAccessResult creditAccessResult = fundGatewayAdaptor.sendMsg(BankEnum.BOSC.name(), TransCodeEnum.CREDIT_ACCESS,
                        JSON.toJSONString(creditAccessPoisonedBO), CreditAccessResult.class);
                if (creditAccessResult == null) {
                    log.info("撞库失败！姓名-{}", creditAccessPoisonedBO.getName());
                }
            }
        } catch (Exception e) {
            log.warn("撞库异常！", e);
        }
    }
}
