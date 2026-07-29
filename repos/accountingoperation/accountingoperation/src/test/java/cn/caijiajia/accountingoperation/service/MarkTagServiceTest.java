package cn.caijiajia.accountingoperation.service;

import cn.caijiajia.accountingoperation.BaseTest;
import cn.caijiajia.accountingoperation.common.resp.UploadAndSaveFileResp;
import cn.caijiajia.accountingoperation.service.impl.tagbatch.MarkTagService;
import cn.caijiajia.accountingoperation.service.tagbatch.TagBatchService;
import org.junit.Ignore;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;

@Ignore
public class MarkTagServiceTest extends BaseTest {


    @Autowired
    private MarkTagService markTagService;

    @Autowired
    private TagBatchService tagBatchService;

    @Test
    public void test1() throws IOException {
        FileInputStream fileInputStream = new FileInputStream(new File("/Users/hongkuan/Desktop/处置标0526.xlsx"));
        MultipartFile multipartFile = new MockMultipartFile("处置标0526.xlsx","处置标0526.xlsx","application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", fileInputStream);
        UploadAndSaveFileResp uploadAndSaveFileResp = markTagService.uploadAndSaveFile(multipartFile, "HANDLE", null);
        System.out.println("");
    }

    @Test
    public void test2() {

        tagBatchService.tagBatchPush("");
        System.out.println("");
    }


}
