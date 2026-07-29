package cn.caijiajia.customercenter.customer.job;

import cn.caijiajia.customercenter.base.enums.PhoneTypeEnum;
import cn.caijiajia.customercenter.customer.po.CustomerContactCollectionFix;
import cn.caijiajia.customercenter.customer.repository.CustomerContactCollectionFixRepo;
import cn.caijiajia.customercenter.customer.service.datafix.CustomerOnceFixService;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;

import javax.annotation.Resource;
import java.util.List;

/**
 * 客户中心号码服务修复任务
 *
 * @author 付晓飞
 * @date 2025/2/21 13:50
 */
@Slf4j
@JobInfo
public class CustomerContactCollectionFixJob extends JobExecutor {

    private final Integer defaultDataNum = 500;

    @Resource
    private CustomerOnceFixService customerOnceFixService;

    @Resource
    private CustomerContactCollectionFixRepo customerContactCollectionFixRepo;

    /**
     * 执行任务
     *
     * @param externalData 外部数据,
     *                     格式：{"phoneType":"PHONE_TYPE_CONTACTS_1","dataNum":500}
     * @return {@link JobResult}
     */
    @Override
    public JobResult execute(String externalData) {
        // 1. 解析外部数据
        JSONObject jsonObject = JSON.parseObject(externalData);
        String phoneType = jsonObject.getString("phoneType");
        Integer dataNum = jsonObject.getInteger("dataNum");
        // 2. 校验数据
        if (!PhoneTypeEnum.checkIsExist(phoneType)) {
            // 若 phoneType 不存在，则返回失败
            return JobResult.fail("不存在该phoneType：" + phoneType);
        }
        PhoneTypeEnum phoneTypeEnum = PhoneTypeEnum.of(phoneType);
        if (dataNum == null) {
            // 一次执行的数据量填充默认值
            dataNum = defaultDataNum;
        }
        // 3. 获取待修复数据
        List<CustomerContactCollectionFix> collectionFixes = customerContactCollectionFixRepo.findToFix(phoneTypeEnum, dataNum);
        if (CollectionUtils.isEmpty(collectionFixes)) {
            return JobResult.success();
        }
        log.info("待修复数据：{} 条", collectionFixes.size());
        // 4. 执行修复
        for (CustomerContactCollectionFix collectionFix : collectionFixes) {
            try {
                customerOnceFixService.contactCollectionStatusFix(collectionFix.getUid(), phoneTypeEnum);
                log.info("数据修复完成，{}", JSON.toJSONString(collectionFix));
            } catch (Exception e) {
                log.error("数据修复失败，{}", JSON.toJSONString(collectionFix), e);
            }
        }
        return JobResult.success();
    }
}
