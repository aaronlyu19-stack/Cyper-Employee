//package cn.caijiajia.fundcore.service.fundcore.sync;
//
//import cn.caijiajia.aliyun.service.core.auth.AliyunVaultContext;
//import cn.caijiajia.cloud.service.oss.api.OssService;
//import cn.caijiajia.cloud.service.oss.api.model.OSSObjectSummary;
//import cn.caijiajia.cloud.service.oss.api.model.ObjectListing;
//import cn.caijiajia.cloud.service.oss.api.model.ObjectMetadata;
//import lombok.extern.slf4j.Slf4j;
//import org.apache.commons.csv.CSVFormat;
//import org.apache.commons.csv.CSVParser;
//import org.apache.commons.csv.CSVRecord;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Component;
//
//import java.io.InputStream;
//import java.io.InputStreamReader;
//import java.io.Reader;
//import java.util.ArrayList;
//import java.util.Iterator;
//import java.util.List;
//
//
///**
// * 同步对客还款计划给资方
// */
//@Slf4j
////@Component
//public class SyncHbRepayPlanService {
//
//    @Autowired
//    private OssService ossService;
//
//    public void readRemoteFile(String bucketName, String ossPath, String batchNo) {
//        if (bucketName.contains("bigdata")) {
//            AliyunVaultContext.setAccount("bigdata");
//        }
//        log.info("开始解析对客还款计划batchNo:{}, bucketName:{}, ossPath:{}, ", batchNo, bucketName, ossPath);
//
//        ObjectListing listing = ossService.listObjects(bucketName, ossPath);
//        if (listing.getObjectSummaries().isEmpty()) {
//            log.info("对客还款计划目录文件为空，bucketName {},ossPatch {} ", bucketName, ossPath);
//            return;
//        }
//        InputStream inputStream;
//        Reader reader;
//        // 可能会存在多个文件
//        for (OSSObjectSummary ossObjectSummary : listing.getObjectSummaries()) {
//            ObjectMetadata metadata = ossService.getObjectMetadata(ossObjectSummary.getBucketName(), ossObjectSummary.getKey());
//            try {
//                log.info("开始下载OSS桶,bucketName:{},key:{}", ossObjectSummary.getBucketName(), ossObjectSummary.getKey());
//                inputStream = ossService.downloadFile(bucketName, ossObjectSummary.getKey());
//                reader = new InputStreamReader(inputStream, "UTF-8");
//                CSVParser csvParser = new CSVParser(reader, CSVFormat.DEFAULT);
//
//                // 判断批次号 是否是所需要的
//                int batchNoIndex = -1;
//                for (CSVRecord currentRecord : csvParser) {
//                    List<String> lineData = new ArrayList<>();
//                    Iterator<String> recordIterator = currentRecord.iterator();
//                    int line_index = 0;
//
//                    // 循环遍历每列数据
//                    while (recordIterator.hasNext()) {
//                        String columnData = recordIterator.next();
//                        // 批次号坐标
//                        batchNoIndex = currentRecord.size() - 1;
//                        if (batchNoIndex != -1 && line_index == batchNoIndex && !batchNo.equals(columnData)) {
//                            log.warn("文件内容批次号{}与当天批次号{}不相等", columnData, batchNo);
//                            break;
//                        }
//                        lineData.add(columnData);
//
//                        line_index++;
//                    }
//                }
//            } catch (Exception e) {
//                log.warn("");
//            }
//        }
//
//    }
//}
