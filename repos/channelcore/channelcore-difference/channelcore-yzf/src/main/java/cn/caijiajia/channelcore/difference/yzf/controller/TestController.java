package cn.caijiajia.channelcore.difference.yzf.controller;

import cn.caijiajia.channelcore.difference.yzf.processor.job.YzfFilePushJobTrigger;
import cn.caijiajia.channelcore.difference.yzf.service.LendFileUploadService;
import cn.caijiajia.schedulerplus.client.JobResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/test")
public class TestController {
    @Autowired
    private LendFileUploadService lendFileUploadService;

    @RequestMapping(value = "/testLendFilePushSftp",method = RequestMethod.GET)

    public Object testAccess( @RequestParam("batchNo") String batchNo,@RequestParam("fileName") String fileName,
                              @RequestParam("fileType") String fileType,  @RequestParam("channel") String channel){
        lendFileUploadService.lendFilePushSftp(batchNo,fileName,fileType,channel);
        return "ok";
    }


    @Autowired
    private YzfFilePushJobTrigger yzfFilePushJobTrigger;

    @GetMapping(value = "/yzf/testJob")
    @ResponseBody
    public JobResult testJob() {
        return yzfFilePushJobTrigger.execute("");
    }
   }
