package cn.caijiajia.fundcore.job.sync;

import cn.caijiajia.awsservice.S3Service;
import cn.caijiajia.fundcore.bo.job.CommonBatchCustomerInfoUpdateBo;
import cn.caijiajia.fundcore.bo.req.CommFundWallReq;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.FundWallMessageService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 常用批量客户信息更新job
 *
 * @author huchen
 * @date 2024/10/25
 */
@Slf4j
@JobInfo(jobName = "commonBatchCustomerInfoUpdateJob")
public class CommonBatchCustomerInfoUpdateJob extends JobExecutor {


    @Autowired
    private FundWallMessageService fundWallMessageService;
    @Autowired
    private S3Service s3Service;
    @Value("${aws.s3.bucketName.bankgateway}")
    private String bucketName;
    @Autowired
    private ObtainUserInfoService userInfoService;
    private static final String ID_CARD_IMAGE = "ID_CARD_IMAGE";
    private static final String CUSTOMER_INFO = "CUSTOMER_INFO";

    @Override
    public JobResult execute(String json) {
        try {
            CommonBatchCustomerInfoUpdateBo bo = JSONObject.parseObject(json, CommonBatchCustomerInfoUpdateBo.class);
            List<String> updateColumns = bo.getUpdateColumns();
            List<String> uidList = bo.getUidList();
            String bank = bo.getBank();
            String bucket = bo.getBucket();
            List<String> typeList = bo.getTypeList();
            DbKeyThreadlocalStore.setBankThreadLocal(bank);
            // 批量执行 读oss获取UID
            if (StringUtils.isNotBlank(bo.getOssPath())) {
                uidList = readOssFile(bo.getOssPath(),bucket);
            }
            uidList.forEach(u -> {
                try {
                    if (typeList.contains(CUSTOMER_INFO)) {
                        executeCustInfo(u, bank, updateColumns);
                    }
                    if (typeList.contains(ID_CARD_IMAGE)) {
                        executeImageData(u, bank);
                    }
                } catch (Exception e) {
                    log.warn("信息同步异常，异常uid为：{}，异常信息为：{}", u, e.getMessage());
                }
            });
            return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
        } catch (Exception e) {
            log.warn("信息同步异常-{}", e.getMessage());
            return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, JobCodeMessages.FAIL_MESSAGE);
        } finally {
            DbKeyThreadlocalStore.clearBankThreadLocal();
        }
    }

    /**
     * 读取oss文件
     *
     * @param ossPath oss路径
     * @return {@link List }<{@link String }>
     */
    private List<String> readOssFile(String ossPath, String originBucketName) {
        String name = StringUtils.isNotBlank(originBucketName) ? originBucketName : bucketName;
        boolean isExist = s3Service.doesObjectExist(name, ossPath);
        log.info("读取文件是否存在，文件{}, {}", ossPath, isExist);
        List<String> uidList = new ArrayList<>();
        if (isExist) {
            try (InputStream inputStream = s3Service.downloadFile(bucketName, ossPath);
                 BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    uidList.add(line);
                }
                log.info("本次客户信息同步uid数量为：{}条", uidList.size());
                return uidList;
            } catch (IOException e) {
                log.warn("CommonBatchCustomerInfoUpdateJob.通过桶下载解析文件异常", e);
            }
        }
        // 文件不存在或读取失败时返回空列表
        return new ArrayList<>();
    }


    /**
     * 执行补传客户信息
     *
     * @param uid uid
     * @param bank 银行
     * @param updateColumns 更新列
     */
    private void executeCustInfo(String uid, String bank, List<String> updateColumns) {
        UserApplyInfoResp userInfo = userInfoService.getUserInfo(uid);
        Map<Object, Object> userInfoMap = JSONObject.parseObject(JSONObject.toJSONString(userInfo),
                new TypeReference<Map<Object, Object>>() {
                });
        Map<String, Object> content = new HashMap<>();
        content.put("uid", uid);
        for (String column : updateColumns) {
            content.put(column, userInfoMap.get(column));
        }
        CommFundWallReq req = CommFundWallReq.builder()
                .bank(bank)
                .content(JSONObject.toJSONString(content))
                .build();
        fundWallMessageService.receiveCustomerInfoChange(req);
    }

    /**
     * 执行补传影像件
     *
     * @param uid uid
     * @param bank 银行
     */
    private void executeImageData(String uid, String bank) {
        UserApplyInfoResp userInfo = userInfoService.getUserInfo(uid);
        Map<String, Object> content = new HashMap<>();
        content.put("uid", uid);
        content.put("idCardBack", userInfo.getIdCardBack());
        content.put("idCardFront", userInfo.getIdCardFront());
        content.put("idNo", userInfo.getIdentificationNo());
        CommFundWallReq req = CommFundWallReq.builder()
                .bank(bank)
                .content(JSONObject.toJSONString(content))
                .build();
        fundWallMessageService.receiveIdCardPhotoChange(req);
    }
}
