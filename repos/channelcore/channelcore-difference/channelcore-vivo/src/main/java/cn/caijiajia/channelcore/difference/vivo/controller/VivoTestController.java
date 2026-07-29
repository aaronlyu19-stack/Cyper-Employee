package cn.caijiajia.channelcore.difference.vivo.controller;

import cn.caijiajia.channelcore.difference.vivo.processor.job.VivoFilePushJob;
import cn.caijiajia.channelcore.difference.vivo.service.VivoLendFileUploadService;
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
@RequestMapping("/test/vivo")
public class VivoTestController {

    @Autowired
    private VivoLendFileUploadService vivoLendFileUploadService;

    @Autowired
    private VivoFilePushJob vivoFilePushJob;

    @GetMapping("/testlendFileHandle")
    public void testFileUpload(String batchNo ){
        vivoLendFileUploadService.lendFileHandle(batchNo);
    }


    @GetMapping("/testPdf")
    public void testPdf(HttpServletRequest request, HttpServletResponse response,
                        String applyId,
                        String optType) throws Exception{

        request.setCharacterEncoding("UTF-8");
//        String ctxPath = request.getSession().getServletContext().getRealPath("");
        String downLoadPath = "/Users/xiongyongquan/Desktop/渠道拓展/API/vivo-api/2021072020120002.pdf";
        response.setContentType("application/pdf");
        FileInputStream in = new FileInputStream(new File(downLoadPath));
        OutputStream out = response.getOutputStream();
        byte[] b = new byte[1024];
        while ((in.read(b))!=-1) {
            out.write(b);
        }
        out.flush();
        in.close();
        out.close();
    }

    @GetMapping(value = "/testJob")
    @ResponseBody
    public JobResult testJob() {
        return vivoFilePushJob.execute("");
    }



}
