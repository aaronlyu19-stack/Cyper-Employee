package cn.caijiajia.customercenter.customer.service.datafix;

import cn.caijiajia.cloud.service.oss.api.model.OSSObjectSummary;
import cn.caijiajia.customercenter.base.enums.CodeEnum;
import cn.caijiajia.customercenter.base.enums.PhoneTypeEnum;
import cn.caijiajia.customercenter.base.util.ExceptionUtil;
import cn.caijiajia.customercenter.base.util.LogUtil;
import cn.caijiajia.customercenter.common.dataphin.anotations.DPTable;
import cn.caijiajia.customercenter.common.dataphin.service.DPDataImportService;
import cn.caijiajia.customercenter.common.oss.S3FileTransferService;
import cn.caijiajia.customercenter.customer.po.CustomerContactCollectionFix;
import cn.caijiajia.customercenter.customer.repository.CustomerContactCollectionFixRepo;
import cn.caijiajia.customercenter.customer.repository.CustomerContactCollectionRepo;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.redis.client.RedisClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.lang.annotation.Annotation;
import java.util.*;
import java.util.function.Predicate;
import java.util.function.UnaryOperator;

/**
 * 客户数据一次性修复服务
 *    类中方法定时清理
 *
 * @author 付晓飞
 * @date 2025/2/21 14:28
 */
@Slf4j
@Service
public class CustomerOnceFixService {

    @Resource
    private CustomerContactCollectionRepo customerContactCollectionRepo;

    @Resource
    private CustomerContactCollectionFixRepo customerContactCollectionFixRepo;

    @Resource(name = "customercenterRedisClient")
    private RedisClient redisClient;

    @Resource
    private S3FileTransferService s3FileTransferService;

    @Resource
    private DPDataImportService dpDataImportService;

    /**
     * 导入待修复的号码服务数据
     */
    @Transactional(transactionManager = "transactionManager0", rollbackFor = Exception.class)
    public void importContactCollectionFix() {
        // 1. 解析待导入的数据类注解
        Class<AdsAppWienerCustomerContactCollectionFix> dataCls = AdsAppWienerCustomerContactCollectionFix.class;
        Annotation annotation = dataCls.getAnnotation(DPTable.class);
        if (annotation == null) {
            ExceptionUtil.throwExceptionAndPrintLog(CodeEnum.DP_TABLE_EMPTY, "DPExport", dataCls.getName());
        }
        DPTable dpTable = (DPTable) annotation;
        String filePath = getDPFilePath().apply(dpTable.table());
        // 2. 获取已经导入过的数据文件列表
        Set<String> importFileList = redisClient.getRedisOps().opsForSet().members(dpTable.table());
        // 3. 获取待导入数据列表
        List<String> fileListByPredicate = s3FileTransferService.getFileListByPredicate(filePath,
                filterDpFilePath(Optional.ofNullable(importFileList).orElse(new HashSet<>())));
        if (CollectionUtils.isEmpty(fileListByPredicate)) {
            // 没有数据时返回
            LogUtil.warn("没有待导入数据", "importContactCollectionFix", dataCls.getName());
            return;
        }
        // 4. 获取第一个文件，进行数据导出
        String fileName = fileListByPredicate.get(0);
        List<AdsAppWienerCustomerContactCollectionFix> exportData = dpDataImportService.export(dataCls, fileName);
        if (CollectionUtils.isEmpty(exportData)) {
            // 没有数据时返回
            LogUtil.warn("没有待导入数据", "importContactCollectionFix", dataCls.getName());
            return;
        }
        // 5. 导入数据
        log.info("导入数据条数：{}", exportData.size());
        List<CustomerContactCollectionFix> saveBatch = new ArrayList<>(1000);
        for (AdsAppWienerCustomerContactCollectionFix adsAppWienerCustomerContactCollectionFix : exportData) {
            // 构建代保存数据
            CustomerContactCollectionFix customerContactCollectionFix = new CustomerContactCollectionFix();
            customerContactCollectionFix.setUid(adsAppWienerCustomerContactCollectionFix.getUid());
            customerContactCollectionFix.setPhoneType(adsAppWienerCustomerContactCollectionFix.getPhoneType());
            saveBatch.add(customerContactCollectionFix);
            // 每1000条数据进行保存
            if (saveBatch.size() == 1000) {
                customerContactCollectionFixRepo.saveAllByHints(saveBatch, new Hints<CustomerContactCollectionFix>().ignoreNullValue(true));
                saveBatch.clear();
            }
        }
        if (!saveBatch.isEmpty()) {
            // 剩余数据保存
            customerContactCollectionFixRepo.saveAllByHints(saveBatch, new Hints<CustomerContactCollectionFix>().ignoreNullValue(true));
            saveBatch.clear();
        }
        // 6. 添加导入文件到redis
        redisClient.getRedisOps().opsForSet().add(dpTable.table(), fileName);
    }



    /**
     * 过滤带.开头的dp文件
     *
     * @return 断言
     */
    public Predicate<OSSObjectSummary> filterDpFilePath(Set<String> importFileList) {
        return item -> !item.getKey().startsWith(".") && !importFileList.contains(item.getKey());
    }

    /**
     * 构建dp文件路径
     *
     * @return 路径
     */
    public UnaryOperator<String> getDPFilePath() {
        return item -> "dp_ads_app_wiener.db/" + item;
    }

    /**
     * 号码服务状态修复（2025-02-21）：
     *      因为代码原因导致一些用户的某个号码类型的 phoneTypeLatest 状态都为非1，导致部分用户查询不到数据，
     *      对此问题进行号码修复，将该用户的该号码类型下的最新创建时间的号码的 phoneTypeLatest 状态修复为1
     *
     * @param uid               用户uid
     * @param phoneTypeEnum     号码类型
     */
    @Transactional(transactionManager = "transactionManager0", rollbackFor = Exception.class)
    public void contactCollectionStatusFix(String uid, PhoneTypeEnum phoneTypeEnum) {
        // 1. 执行号码服务 phoneTypeLatest 状态修复
        customerContactCollectionRepo.phoneTypeLatestFix(uid, phoneTypeEnum);
        // 2. 将 customer_contact_collection_fix 表中该 uid 的该 phoneTypeEnum 类型的修复数据修复状态置为修复成功
        customerContactCollectionFixRepo.success(uid, phoneTypeEnum);
    }

}
