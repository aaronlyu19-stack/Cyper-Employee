package cn.caijiajia.channelcore.difference.skzx.controller;

import cn.caijiajia.channelcore.difference.skzx.processor.job.SkzxFilePushJob;
import cn.caijiajia.channelcore.difference.skzx.processor.job.SkzxLendResultPushJob;
import cn.caijiajia.channelcore.module.remoting.rpc.job.pipeline.trigger.PipelineJobTrigger;
import cn.caijiajia.schedulerplus.client.JobResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

/**
 * @author wuxiaoxing
 * @date 2022/11/30 18:56
 */
@Controller
@RequestMapping(value = "/skzx/test")
public class SkzxTestController {

    @Autowired
    private SkzxFilePushJob skzxFilePushJob;

    @PostMapping(value = "/testJob")
    @ResponseBody
    public JobResult testJob(@RequestBody String data) {
        return skzxFilePushJob.execute(data);
    }


    @Autowired
    private PipelineJobTrigger pipelineJobTrigger;

    @GetMapping(value = "/pipelineJob")
    @ResponseBody
    public JobResult pipelineJob() {
        return pipelineJobTrigger.execute("");
    }


    @Autowired
    private SkzxLendResultPushJob skzxLendResultPushJob;

    @PostMapping(value = "/skzxLendResultPushJob")
    @ResponseBody
    public JobResult skzxLendResultPushJob(@RequestBody String data) {
        return skzxLendResultPushJob.execute(data);
    }
}
