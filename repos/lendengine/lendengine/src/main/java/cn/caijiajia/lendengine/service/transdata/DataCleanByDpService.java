package cn.caijiajia.lendengine.service.transdata;

import cn.caijiajia.aliyun.service.core.auth.AliyunVaultContext;
import cn.caijiajia.cloud.service.oss.api.OssService;
import cn.caijiajia.cloud.service.oss.api.model.OSSObjectSummary;
import cn.caijiajia.cloud.service.oss.api.model.ObjectListing;
import cn.caijiajia.framework.global.AppInfo;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.configuration.DataCleanConfig;
import cn.caijiajia.lendengine.constant.DataCleanType;
import cn.caijiajia.lendengine.service.transdata.dataclean.DataCleanByDpInterface;
import cn.caijiajia.redis.client.DistributedLock;
import cn.caijiajia.redis.client.RedisClient;
import cn.caijiajia.riskaccountengine.common.util.CSVUtils;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.*;
import java.util.concurrent.Semaphore;
import java.util.stream.Collectors;

/**
 * 数据清洗处理类
 *
 * @author 张能华
 * @date 2025/8/7 17:09
 */
@Service
@Slf4j
public class DataCleanByDpService {

    @Autowired
    private Configs configs;

    @Autowired
    private DistributedLock distributedLock;

    @Resource(name = "lendengineRedisClient")
    private RedisClient redisClient;

    @Autowired
    @Setter
    private OssService ossService;

    @Autowired
    private AppInfo appInfo;

    @Autowired
    @Qualifier("asyncThreadPoolTaskExecutor")
    private ThreadPoolTaskExecutor threadPoolTaskExecutor;

    @Autowired
    private List<DataCleanByDpInterface> dataCleanByDpInterfaces;

    /**
     * 数据清洗处理
     *
     * @param ds dp分区信息
     * @param dataCleanType 数据清理类型
     */
    public void executeDataCleanByDp(String ds, DataCleanType dataCleanType) {
        try {
            //只找到数据处理实现方法
            DataCleanByDpInterface dataCleanByDpInterface = dataCleanByDpInterfaces.stream()
                    .filter(interfaceData -> interfaceData.dataType().name().equals(dataCleanType.name()))
                    .findFirst()
                    .orElse(null);
            if (null == dataCleanByDpInterface){
                log.warn("数据实现不存在：{}", dataCleanType.name());
                return;
            }
            log.info("开始执行数据迁移{},分区{}", dataCleanType.name(), ds);

            AliyunVaultContext.setAccount("bigdata");

            //数据清洗配置
            DataCleanConfig conf = configs.getCleanConfigMap().get(dataCleanType.name());
            if (null == conf){
                log.warn("数据清理配置不存在：{}", dataCleanType.name());
                return;
            }
            Semaphore semaphore = new Semaphore(conf.getThreadCount());
            for (int i = 0; i < conf.getLoadCount(); i++) {
                //是否暂停
                if (1 == conf.getStopSwitch()){
                    log.info("数据清理暂停：{}", dataCleanType.name());
                    break;
                }
                ObjectListing objectLines = this.listObjects(
                        conf.getBucketName(),
                        conf.getFileName()+ds,//文件+分区
                        conf.getPageCount()
                );

                if (Objects.isNull(objectLines) || CollectionUtils.isEmpty(objectLines.getObjectSummaries())) {
                    log.warn("objectSummary is null：{}", dataCleanType.name());
                    break;
                }

                List<OSSObjectSummary> objectSummaries = objectLines.getObjectSummaries();
                log.info("本轮处理的文件列表：{}",
                        objectSummaries.stream().map(OSSObjectSummary::getKey).collect(Collectors.toList()));

                for (OSSObjectSummary objectSummary : objectSummaries) {
                    InputStream fileStream = ossService.downloadFile(objectSummary.getBucketName(),
                            objectSummary.getKey());
                    processReadLines(fileStream, dataCleanByDpInterface, semaphore,conf,dataCleanType);
                }
            }

        } catch (Exception ex) {
            log.error("readOss error", ex);
        } finally {
            AliyunVaultContext.removeAccount();
        }

    }

    /**
     * 处理数据
     *
     * @param fileStream  数据
     * @param conf 配置
     * @param dataCleanByDpInterface 接口
     * @param semaphore 线程锁
     * @param dataCleanType 数据处理类型
     */
    public void processReadLines(InputStream fileStream, DataCleanByDpInterface dataCleanByDpInterface, Semaphore semaphore
            , DataCleanConfig conf,DataCleanType dataCleanType) {
        List<Object> items = Lists.newArrayList();
        try {
            if (fileStream == null) {
                log.info("readLines file is null");
                return;
            }
            BufferedReader reader = new BufferedReader(new InputStreamReader(fileStream));
            Map<String, Integer> fieldMap= conf.getColumnIndex();
            if (fieldMap == null) {
                log.error(dataCleanType.name() + "未配置信息映射");
                return;
            }
            for (String line = reader.readLine(); line != null; line = reader.readLine()) {
                if (!StringUtils.isEmpty(line)) {
                    String[] item = line.split(conf.getDelimiter());
                    Map<String, String> dataMap = Maps.newHashMap();
                    fieldMap.forEach((key, value) -> dataMap.put(key, CSVUtils.placeholderAsNull(item[value])));
                    items.add(dataCleanByDpInterface.convert(dataMap));
                    dateBatchExec(items, conf, dataCleanByDpInterface, semaphore, false);
                }
            }
            dateBatchExec(items, conf, dataCleanByDpInterface, semaphore, true);
        } catch (Exception ex) {
            log.error("initData error", ex);
        } finally {
            closeFile(fileStream);
        }
    }

    private void dateBatchExec(List<Object> items, DataCleanConfig conf, DataCleanByDpInterface dataCleanByDpInterface, Semaphore semaphore, boolean isEnd) {
        if (CollectionUtils.isEmpty(items)) {
            return;
        }
        if (isEnd || conf.getBatchSaveSize() == items.size()) {
            try {
                semaphore.acquire();
                List<Object> dataList = new ArrayList<>(items);
                threadPoolTaskExecutor.execute(() -> {
                    try {
                        dataCleanByDpInterface.dataProcess(dataList);
                    } catch (Exception e) {
                        log.warn("dateBatchExec ", e);
                    } finally {
                        semaphore.release();
                    }
                });
            } catch (Exception exception) {
                log.error("dateBatchExec  ", exception);
            }
            log.info("dateBatchExec  dataSize={} uid={}", items.size(), items.get(0));
            items.clear();
        }
    }


    /**
     * 关闭文件
     *
     * @param fileStream 文件流
     */
    private void closeFile(InputStream fileStream) {
        try {
            if (fileStream != null) {
                fileStream.close();
            }
        } catch (Exception ex) {
            log.error("dateClean close file error", ex);
        }
    }


    /**
     * 使用 redis 锁锁住读取 OSS 获取的最小文件 key，查询到的文件按字典序都大于此值
     *
     * @param bucketName 桶名
     * @param folderName 文件夹名
     * @param count      读取文件个数
     * @return 读取 OSS 获取的当前页的文件列表
     */
    public ObjectListing listObjects(String bucketName, String folderName, Integer count) {
        String lockKey = appInfo.getAppName() + "::ossList:" + bucketName + "/" + folderName;
        String ossEndKey = appInfo.getAppName() + "::ossList:END";
        try {
            distributedLock.lock(lockKey);//1天

            String startObjKey = redisClient.get(lockKey);
            log.info("查询 redis key：{} 获取到的当前值为：{}", lockKey, startObjKey);

            if (ossEndKey.equals(startObjKey)) {
                return new ObjectListing();
            }

            ObjectListing objectListing = ossService.listObjects(bucketName, folderName, startObjKey, null, count);
            List<OSSObjectSummary> objectSummaries = objectListing.getObjectSummaries();

            // 无文件则标记结束
            if (objectSummaries.isEmpty()) {
                redisClient.set(lockKey, ossEndKey);
                return objectListing;
            }

            // 设置最大文件 key 到 redis
            String maxKey = objectSummaries.parallelStream()
                    .map(OSSObjectSummary::getKey)
                    .max(Comparator.comparing(String::toString))
                    .orElse(ossEndKey);
            redisClient.set(lockKey, maxKey);

            return objectListing;

        } catch (Exception e) {
            log.info("oss数据列表异常", e);
            throw e;
        } finally {
            distributedLock.unlock(lockKey);
        }
    }
}
