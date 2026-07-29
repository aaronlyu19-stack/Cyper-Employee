package cn.caijiajia.channelcore.difference.didi.controller;

import cn.caijiajia.aliyun.service.core.auth.AliyunVaultContext;
import cn.caijiajia.channelcore.difference.didi.processor.job.DidiFilePushJob;
import cn.caijiajia.cloud.service.oss.api.OssService;
import cn.caijiajia.cloud.service.oss.api.model.OSSObjectSummary;
import cn.caijiajia.cloud.service.oss.api.model.ObjectListing;
import cn.caijiajia.cloud.service.oss.api.model.ObjectMetadata;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.io.*;
import java.util.*;

/**
 * @author wuxiaoxing
 * @date 2022/11/30 18:56
 */
@Controller
@RequestMapping(value = "/ddjr/test")
public class DidiTestController {

    @Autowired
    private DidiFilePushJob didiFilePushJob;

    @Autowired
    private OssService ossService;

    @GetMapping(value = "/testJob")
    @ResponseBody
    public JobResult testJob() {
        return didiFilePushJob.execute("");
    }

    protected Logger logger = LoggerFactory.getLogger(this.getClass());

    @PostMapping(value = "/testOss")
    @ResponseBody
    public Map<String,Object> testOss(@RequestBody String data) throws IOException {
        InputStream inputStream = null;
        Reader reader = null;
        try {
            Map<String,Object> resultMap = Maps.newHashMap();
            AliyunVaultContext.setAccount("bigdata");
            JSONObject jsonObject = JSON.parseObject(data);
            ObjectListing listing = ossService.listObjects(jsonObject.getString("fileOssBuketName"), jsonObject.getString("ossAddress"));
            OSSObjectSummary ossObjectSummary = listing.getObjectSummaries().get(0);
            ObjectMetadata objectMetadata = ossService.getObjectMetadata(ossObjectSummary.getBucketName(), ossObjectSummary.getKey());
            inputStream = ossService.downloadFile(jsonObject.getString("fileOssBuketName"), ossObjectSummary.getKey());
            reader = new InputStreamReader(inputStream, "UTF-8");
            @SuppressWarnings("resource")
            CSVParser csvParser = new CSVParser(reader, CSVFormat.DEFAULT);
            List<List<String>> lineStrList = Lists.newArrayList();
            for (CSVRecord csvRecord : csvParser) {
                Iterator<String> lineStr = csvRecord.iterator();
                List<String> list=new ArrayList<>();
                while (lineStr.hasNext()) {
                    list.add(lineStr.next());
                }
                lineStrList.add(list);
            }
            resultMap.put("lineStrList",lineStrList);
            resultMap.put("objectMetadata",objectMetadata);
            return resultMap;
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            if(Objects.nonNull(reader)){
                reader.close();
            }
            if(Objects.nonNull(inputStream)){
                inputStream.close();
            }

            AliyunVaultContext.removeAccount();
        }
        return null;
    }
}
