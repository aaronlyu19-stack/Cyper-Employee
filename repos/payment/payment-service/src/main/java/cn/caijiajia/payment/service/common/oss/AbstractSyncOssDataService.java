package cn.caijiajia.payment.service.common.oss;

import cn.caijiajia.cloud.service.oss.api.OssService;
import cn.caijiajia.cloud.service.oss.api.model.OSSObjectSummary;
import cn.caijiajia.cloud.service.oss.api.model.ObjectListing;
import lombok.Cleanup;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.compress.utils.Lists;
import org.springframework.beans.factory.annotation.Autowired;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * 根据oss 文件刷新协议签约信息服务
 *
 * @param <T> 文件行内容 bo
 */
@Slf4j
public abstract class AbstractSyncOssDataService<T> {

    @Autowired
    protected OssService ossService;

    /**
     * 处理文件数据
     *
     * @param fileOssBuketName 桶
     * @param filePath         文件路径
     */
    public void handleFileData(String fileOssBuketName, String filePath) {
        List<OSSObjectSummary> ossObjectSummaries = getOssObjectSummaries(fileOssBuketName, filePath);

        if (CollectionUtils.isEmpty(ossObjectSummaries)) {
            log.warn(">>>检测到 {},{} 内容为空!", fileOssBuketName, filePath);
            return;
        }

        long startTimeHandle = System.currentTimeMillis();
        for (OSSObjectSummary ossObjectSummary : ossObjectSummaries) {
            InputStream inputStream;
            long startTime = System.currentTimeMillis();
            String key = ossObjectSummary.getKey();
            try {
                inputStream = ossService.downloadFile(fileOssBuketName, key);


                @Cleanup InputStreamReader inputStreamReader = new InputStreamReader(inputStream);
                @Cleanup Scanner sc = new Scanner(inputStreamReader);
                while (sc.hasNextLine()) {
                    String lineStr = sc.nextLine();

                    try {
                        // 1.解析文件内容
                        T t = parseLineData(lineStr);

                        // 2.执行业务逻辑
                        handle(t);
                    } catch (Exception e) {
                        log.error("解析文件异常, lineStr={}", lineStr, e);
                    }
                }
            } catch (Exception e) {
                log.error("解析文件异常", e);
            } finally {
                long endTime = System.currentTimeMillis();
                log.info("handleFileData one interval path={}, time={}", key, endTime - startTime);
            }
        }
        long endTimeHandle = System.currentTimeMillis();
        log.info("handleFileData end interval time={}", endTimeHandle - startTimeHandle);
    }

    /**
     * 解析文件
     *
     * @param lineStr
     * @return
     */
    abstract T parseLineData(String lineStr);

    /**
     * 执行处理逻辑
     *
     * @param t
     */
    abstract void handle(T t);

    /**
     * 获取文件列表
     *
     * @param fileOssBuketName 桶
     * @param filePath         文件路径
     * @return 文件列表
     */
    private List<OSSObjectSummary> getOssObjectSummaries(String fileOssBuketName, String filePath) {
        // 1.查询目标路径oss文件信息
        ObjectListing listing = ossService.listObjects(fileOssBuketName, filePath);
        if (listing.getObjectSummaries().isEmpty()) {
            log.warn("目标文件路径下文件不存在,目标桶={},目标路径={}", fileOssBuketName, filePath);
            return Lists.newArrayList();
        }

        List<OSSObjectSummary> ossObjectSummaries = new ArrayList<>();
        for (OSSObjectSummary ossObjectSummary : listing.getObjectSummaries()) {
            if (filePath.equals(ossObjectSummary.getKey())) {
                continue;
            }
            ossObjectSummaries.add(ossObjectSummary);
        }

        return ossObjectSummaries;
    }
}
