package cn.caijiajia.channelcore.difference.zhongan.controller;

import cn.caijiajia.channelcore.difference.zhongan.processor.job.ZhonganFilePushJob;
import cn.caijiajia.schedulerplus.client.JobResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/test/zhongan")
public class ZhonganTestController {


    @Autowired
    private ZhonganFilePushJob zhonganFilePushJob;


    @GetMapping(value = "/testJob")
    @ResponseBody
    public JobResult testJob() {
        return zhonganFilePushJob.execute("");
    }



}
