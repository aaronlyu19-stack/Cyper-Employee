package cn.sunline.cls.own.batch.datamigrate.delegator;

import cn.caijiajia.feign.client.HttpClientServiceTemplate;
import cn.caijiajia.feign.constant.HttpMediaTypeConstant;
import cn.sunline.cls.own.batch.datamigrate.delegator.req.HiveToOssReq;
import cn.sunline.cls.own.batch.datamigrate.bo.ExtractHiveToS3Job;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.Map;

/**
 * <pre>
 * ETL管理工具相关接口
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/1/4
 */
@Component
public class EwireDelegator {
    public Logger log = LoggerFactory.getLogger(getClass());

    private static final String APPNAME = "ewire";
    private static final String OSS_FILE_LIST = "list";
    private static final String GET_HIVE_TO_S3_JOB = "/ewire/hive-2-s3/page";
    private static final String CREATE_JOB_URL = "/ewire/hive-2-s3";
    private static final String EXE_JOB_ID = "/ewire/exe/{type}/{jobId}";
    private static final String JOB_DETAIL_URL = "/ewire/hive-2-s3/{id}";

    @Autowired
    private HttpClientServiceTemplate httpClientServiceTemplate;

    /**
     * 根据hive表查询hive2oss任务信息
     * @param hive2OssReq
     * @return
     */
    public ExtractHiveToS3Job getHiveToS3JobsPaging(HiveToOssReq hive2OssReq) {
        try {
            Map<String, String> extractHiveToS3Job = Maps.newHashMap();
            extractHiveToS3Job.put("hiveDatabaseName", hive2OssReq.getHiveDatabaseName());
            extractHiveToS3Job.put("bucketName", hive2OssReq.getBucketName());
            extractHiveToS3Job.put("hiveInstance", hive2OssReq.getHiveInstance());
            extractHiveToS3Job.put("hiveFullName", hive2OssReq.getHiveFullName());
            extractHiveToS3Job.put("regionName", hive2OssReq.getRegionName());
            log.info("getHiveToS3JobsPaging,{}", extractHiveToS3Job);
            String result = httpClientServiceTemplate.doGet(APPNAME, GET_HIVE_TO_S3_JOB, extractHiveToS3Job, null, HttpMediaTypeConstant.MEDIA_TYPE_JSON);
            if (StringUtils.isNotEmpty(result)) {
                JSONObject jsonObject = JSONObject.parseObject(result);
                List<ExtractHiveToS3Job> extractHiveToS3JobList = JSONObject.parseArray(jsonObject.getString(OSS_FILE_LIST), ExtractHiveToS3Job.class);
                return !CollectionUtils.isEmpty(extractHiveToS3JobList) ? extractHiveToS3JobList.get(0) : null;
            }
        } catch (Exception var6) {
            log.error("getHiveToS3JobsPaging error,{}", hive2OssReq);
        }
        return null;
    }

    /**
     * 创建hive2oss任务
     * @param extractHiveToS3Job
     * @return
     */
    public String createHive2S3Job(ExtractHiveToS3Job extractHiveToS3Job) {
        String statusResult = httpClientServiceTemplate.doPostJson(APPNAME, CREATE_JOB_URL, JSONObject.toJSONString(extractHiveToS3Job), null, HttpMediaTypeConstant.MEDIA_TYPE_JSON);

        log.info("createHive2S3Job,{},{}", extractHiveToS3Job.getHiveDatabaseName(), extractHiveToS3Job.getHiveFullName());
        if (StringUtils.isNotEmpty(statusResult)) {
            ExtractHiveToS3Job queryStatusResult = JSONObject.parseObject(statusResult, ExtractHiveToS3Job.class);
            return queryStatusResult.getId();
        }
        return null;
    }

    /**
     * 执行一次hive2oss 任务
     * @param jobId
     */
    public void exeHive2S3Task(String jobId) {
        String url = EXE_JOB_ID.replace("{jobId}", jobId).replace("{type}", "3");
        this.httpClientServiceTemplate.doPostJson(APPNAME, url, "", null, HttpMediaTypeConstant.MEDIA_TYPE_JSON);
    }

    /**
     * 根据任务id获取hive2oss任务执行结果
     * @param jobId
     * @return
     */
    public ExtractHiveToS3Job getHiveFileByJobId(String jobId) {
        String result = httpClientServiceTemplate.doGet(APPNAME, JOB_DETAIL_URL.replace("{id}", jobId), null, null, HttpMediaTypeConstant.MEDIA_TYPE_JSON);
        return JSONObject.parseObject(result, ExtractHiveToS3Job.class);
    }

}
