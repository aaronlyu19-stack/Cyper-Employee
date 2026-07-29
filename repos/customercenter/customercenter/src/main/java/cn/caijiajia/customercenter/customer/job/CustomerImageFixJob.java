package cn.caijiajia.customercenter.customer.job;

import cn.caijiajia.customercenter.base.service.RedisOperationHelper;
import cn.caijiajia.customercenter.customer.bo.ImageQueryConfig;
import cn.caijiajia.customercenter.customer.configuration.CustomerConfigs;
import cn.caijiajia.customercenter.customer.po.CustomerMainInfo;
import cn.caijiajia.customercenter.customer.repository.CustomerMainInfoRepo;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.imagedata.common.req.GeneralQueryImgInfo;
import cn.caijiajia.imagedata.common.resp.QueryImageInfoResp;
import cn.caijiajia.imagedata.feignclient.ImagedataFeignClient;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 功能: 客户中心刷新影像信息
 *
 * @author 刘豪
 * @date 2025/9/17
 */
@JobInfo
@Slf4j
public class CustomerImageFixJob extends JobExecutor {

    public static final String DELIMITER = ",";
    public static final String IMG_TYPE_SPLIT = "_";
    public static final String FACE = "face";
    public static final String IDCARD = "idcard";

    @Resource
    private CustomerConfigs customerConfigs;

    @Autowired
    private CustomerMainInfoRepo customerMainInfoRepo;

    @Autowired
    private ImagedataFeignClient imagedataFeignClient;


    @Resource
    private RedisOperationHelper redisOperationHelper;

    /**
     * 影像人脸
     */
    private static final List<String> faceImgType = Lists.newArrayList("FACE01", "FACE02", "FACE03", "FACE04");

    /**
     * 影像证件正面照
     */
    private static final String IDCARD_FRONT = "IDCARD_FRONT";

    /**
     * 影像证件反面照
     */
    private static final String IDCARD_BACK = "IDCARD_BACK";


    public static final String CUSTOMER_INFO_IMAGE_MIN_ID = "customerInfoImageFix::minId";

    /**
     * 执行任务
     *
     * @param externalData 外部数据,
     *                     格式：{"maxId":5000,"minId":1000,"dataNum":50}
     * @return {@link JobResult}
     */
    @Override
    public JobResult execute(String externalData) {
        // 1. 解析外部数据
        ImageQueryConfig customerImageConfig = customerConfigs.getCustomerImageConfig();
        if(StringUtils.isBlank(externalData)){
            externalData = "{}";
        }
        JSONObject jsonObject = JSON.parseObject(externalData);
        Integer maxId = jsonObject.getInteger("maxId");
        Integer minId = jsonObject.getInteger("minId");
        if (maxId != null) {
            customerImageConfig.setMaxId(maxId);
        }
        if (minId != null) {
            customerImageConfig.setMinId(minId);
        }
        if (customerImageConfig.isJobClose()) {
            return JobResult.success();
        }
        String lastIdStr =redisOperationHelper.get(CUSTOMER_INFO_IMAGE_MIN_ID);
        if (StringUtils.isNotBlank(lastIdStr)) {
            customerImageConfig.setMinId(Integer.parseInt(lastIdStr));
        }

        // 2. 执行数据迁移
        List<CustomerMainInfo> customerMainInfos = customerMainInfoRepo.findCustomerByImageQueryConfig(customerImageConfig);
        log.info("待处理客户数：{} ", customerMainInfos.size());
        if (!customerMainInfos.isEmpty()) {
            log.info("第一个要处理的用户是{},DB id是{}", customerMainInfos.get(0).getUid(), customerMainInfos.get(0).getId());
            redisOperationHelper.set(CUSTOMER_INFO_IMAGE_MIN_ID,
                    String.valueOf(customerMainInfos.get(customerMainInfos.size() - 1).getId()), customerImageConfig.getRedisTimeOut(), TimeUnit.MINUTES);
        }
        for (CustomerMainInfo customerMainInfo : customerMainInfos) {
            handleMigrationCustomer(customerMainInfo, customerImageConfig);
        }
        return JobResult.success();
    }

    /**
     * 处理客户迁移时的影像信息更新逻辑。
     * 根据配置决定是否跳过处理，若不跳过，则查询客户的影像信息，并根据影像类型（身份证或人脸）更新客户主信息表中的相关字段。
     *
     * @param customerMainInfo 客户主要信息对象，包含待更新的影像ID等字段
     * @param customerImageConfig 影像查询配置对象，用于控制是否跳过处理及指定影像类型
     */
    public void handleMigrationCustomer(CustomerMainInfo customerMainInfo, ImageQueryConfig customerImageConfig) {
        // 参数校验
        if (customerMainInfo == null || customerImageConfig == null) {
            log.warn("客户主信息或影像配置为空，跳过处理");
            return;
        }

        // 检查是否需要跳过影像ID处理
        if (shouldSkipImageIdProcessing(customerMainInfo, customerImageConfig)) {
            return;
        }

        // 获取影像信息
        GeneralQueryImgInfo queryImgInfo = new GeneralQueryImgInfo();
        queryImgInfo.setUid(customerMainInfo.getUid());
        queryImgInfo.setQueryLatestPhoto(true);
        queryImgInfo.setBizImgType(customerImageConfig.getImageType());
        List<QueryImageInfoResp> queryImageInfoResps = imagedataFeignClient.generalQueryImgInfo(queryImgInfo);
        // 更新数据
        try {
            if(queryImageInfoResps == null || queryImageInfoResps.isEmpty()){
                log.info("影像信息不存在,uid:{}", customerMainInfo.getUid());
                return;
            }
            updateCustomerImageId(customerMainInfo, customerImageConfig, queryImageInfoResps);
        } catch (Exception e) {
            log.error("更新影像信息失败，uid:{}", customerMainInfo.getUid(), e);
        }

    }

    /**
     * 判断是否需要跳过影像ID处理。
     * 根据配置和客户现有影像ID信息，判断是否需要跳过本次处理。
     *
     * @param customerMainInfo 客户主要信息对象
     * @param customerImageConfig 影像查询配置对象
     * @return true-需要跳过处理；false-需要继续处理
     */
    private boolean shouldSkipImageIdProcessing(CustomerMainInfo customerMainInfo, ImageQueryConfig customerImageConfig) {
        // 如果配置为不跳过，则继续处理
        if (!customerImageConfig.isSkipImgId()) {
            return false;
        }

        String imageType = customerImageConfig.getImageType();
        if (imageType == null) {
            return false;
        }

        // 判断人脸影像是否已存在
        if (imageType.equalsIgnoreCase(FACE)) {
            return customerMainInfo.getFaceIds() != null
                    && customerMainInfo.getFaceIds().contains(IMG_TYPE_SPLIT);
        }

        // 判断身份证影像是否已存在
        if (imageType.equalsIgnoreCase(IDCARD)) {
            return customerMainInfo.getCertificateFrontId() != null
                    && customerMainInfo.getCertificateFrontId().contains(IMG_TYPE_SPLIT);
        }

        return false;
    }

    /**
     * 更新客户主信息中的影像ID字段。
     * 根据配置的影像类型（身份证或人脸），从查询结果中提取对应的影像ID，并更新到客户信息中。
     * 同时根据客户信息的UID、ID和更新时间进行条件更新，确保数据一致性。
     *
     * @param customerMainInfo   客户主信息对象，用于获取客户标识并设置影像ID
     * @param customerImageConfig 影像查询配置，指定需要处理的影像类型（如身份证、人脸等）
     * @param queryImageInfoResps 查询到的影像信息列表，包含影像类型和影像ID等信息
     */
    private void updateCustomerImageId(CustomerMainInfo customerMainInfo, ImageQueryConfig customerImageConfig, List<QueryImageInfoResp> queryImageInfoResps) {
        // 处理身份证类型的影像信息：分别获取正面和反面照片的ID
        if (customerImageConfig.getImageType().equals(IDCARD)) {
            String certificateFrontId = queryImageInfoResps.stream().filter(queryImageInfoResp -> queryImageInfoResp.getImgType().equals(IDCARD_FRONT)).findFirst().map(QueryImageInfoResp::getImgId).orElse(null);
            String certificateBackId = queryImageInfoResps.stream().filter(queryImageInfoResp -> queryImageInfoResp.getImgType().equals(IDCARD_BACK)).findFirst().map(QueryImageInfoResp::getImgId).orElse(null);
            if (certificateFrontId == null || certificateBackId == null) {
                log.error("身份证影像信息不存在,uid:{}", customerMainInfo.getUid());
                return;
            }
            customerMainInfo.setCertificateFrontId(certificateFrontId);
            customerMainInfo.setCertificateBackId(certificateBackId);
        }

        // 处理人脸类型的影像信息：将所有匹配的人脸影像ID用逗号连接成字符串
        if (customerImageConfig.getImageType().equals(FACE)) {
            String faceIds = queryImageInfoResps.stream().filter(queryImageInfoResp -> faceImgType.contains(queryImageInfoResp.getImgType())).map(QueryImageInfoResp::getFileId).collect(Collectors.joining(DELIMITER));
            // 修复空值判断
            if (faceIds.isEmpty()) {
                log.error("人脸影像信息不存在,uid:{}", customerMainInfo.getUid());
                return;
            }
            customerMainInfo.setFaceIds(faceIds);
        }

        // 构造更新条件，确保只更新指定版本的数据，防止并发更新问题
        Condition<CustomerMainInfo> condition = new Condition<>(CustomerMainInfo.class);
        condition.and().andEqual(CustomerMainInfo::getUid, customerMainInfo.getUid())
                .andEqual(CustomerMainInfo::getId, customerMainInfo.getId())
                .andEqual(CustomerMainInfo::getUpdatedAt, customerMainInfo.getUpdatedAt());
        customerMainInfoRepo.update(customerMainInfo, condition);
    }


}
