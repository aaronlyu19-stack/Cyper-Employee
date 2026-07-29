package cn.caijiajia.channelcore.difference.liantong.controller;

import cn.caijiajia.channelcore.difference.liantong.processor.job.LiantongFilePushJob;
import cn.caijiajia.schedulerplus.client.JobResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.FileInputStream;
import java.io.OutputStream;

@RestController
@RequestMapping("/test/liantong")
public class LiantongTestController {


    @Autowired
    private LiantongFilePushJob liantongFilePushJob;


    @GetMapping(value = "/testJob")
    @ResponseBody
    public JobResult testJob() {
        return liantongFilePushJob.execute("");
    }



}
