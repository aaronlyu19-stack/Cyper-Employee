package cn.caijiajia.channelcore.service.common.access.impl;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.SensitiveCusMobWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.SensitiveCusMob;
import cn.caijiajia.channelcore.service.common.access.SensitiveCusMobService;
import cn.caijiajia.cloud.service.oss.api.OssService;
import cn.caijiajia.cloud.service.oss.api.model.OSSObjectSummary;
import cn.caijiajia.cloud.service.oss.api.model.ObjectListing;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections4.ListUtils;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * @author wuxiaoxing
 * @date 2023/7/6 14:46
 */
@Slf4j
@Service
public class SensitiveCusMobServiceImpl implements SensitiveCusMobService {

    @Autowired
    private SensitiveCusMobWrapMapper sensitiveCusMobWrapMapper;

    @Autowired
    private OssService ossService;

    @Override
    public void loadSensitiveCusMob(String bucketName, String ossAddress, Integer size) {
        ObjectListing listing = ossService.listObjects(bucketName, ossAddress);
        if (listing.getObjectSummaries().isEmpty()) {
            log.warn("loadSensitiveCusMob 检测到 {},{} 内容为空!", bucketName, ossAddress);
            return;
        }
        List<OSSObjectSummary> ossObjectSummaries = new ArrayList<>();
        for (OSSObjectSummary ossObjectSummary : listing.getObjectSummaries()) {
            if (ossAddress.equals(ossObjectSummary.getKey())) {
                continue;
            }
            ossObjectSummaries.add(ossObjectSummary);
        }
        if (CollectionUtils.isEmpty(ossObjectSummaries)) {
            log.warn("loadSensitiveCusMob 检测到 {},{} 内容为空!", bucketName, ossAddress);
            return;
        }
        ossObjectSummaries.forEach(ossObjectSummary -> {
            InputStream inputStream = null;
            Reader reader = null;
            List<SensitiveCusMob> sensitiveCusMobList = Lists.newArrayList();
            try {
                inputStream = ossService.downloadFile(bucketName, ossObjectSummary.getKey());
                reader = new InputStreamReader(inputStream, "UTF-8");
                @SuppressWarnings("resource")
                CSVParser csvParser = new CSVParser(reader, CSVFormat.DEFAULT);
                for (CSVRecord csvRecord : csvParser) {
                    Iterator<String> lineStr = csvRecord.iterator();
                    List<String> lineList = this.transList(lineStr);
                    SensitiveCusMob sensitiveCusMob = new SensitiveCusMob();
                    sensitiveCusMob.setUid(lineList.get(0));
                    sensitiveCusMob.setContactName(lineList.get(1));
                    sensitiveCusMob.setMobMd5(lineList.get(2));
                    sensitiveCusMob.setMobSha(lineList.get(3));
                    sensitiveCusMob.setKeyWord(lineList.get(6));
                    sensitiveCusMobList.add(sensitiveCusMob);
                }
                reader.close();
                inputStream.close();
            } catch (Exception e) {
                e.printStackTrace();
            } finally {
                try {
                    if (null != reader) {
                        reader.close();
                    }
                    if (null != inputStream) {
                        inputStream.close();
                    }
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
            if (CollectionUtils.isNotEmpty(sensitiveCusMobList)) {
                if (sensitiveCusMobList.size() > size) {
                    List<List<SensitiveCusMob>> partition = ListUtils.partition(sensitiveCusMobList, size);
                    partition.forEach(e -> {
                        sensitiveCusMobWrapMapper.batchInsert(e);
                    });
                } else {
                    sensitiveCusMobWrapMapper.batchInsert(sensitiveCusMobList);
                }
            }
        });
    }

    private List<String> transList(Iterator<String> lineStr) {
        List<String> list = new ArrayList<>();
        while (lineStr.hasNext()) {
            list.add(lineStr.next());
        }
        return list;
    }

}
