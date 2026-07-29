package cn.caijiajia.fundcore.service.workorder;

import cn.caijiajia.fundcore.bo.workorder.HandleResultReq;
import cn.caijiajia.fundcore.bo.workorder.UploadFileGwResp;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.workorder.impl.UploadFileByTokenUrlServiceImpl;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * UploadFileByTokenUrlServiceImpl 单元测试
 * 验证为每个附件生成一次性 token + 下载链接并写入 extMap，以及未配置 URL/空文件的分支
 *
 * @Author fuxiaofei
 * @Date 2026-05-29
 */
@RunWith(MockitoJUnitRunner.Silent.class)
public class UploadFileByTokenUrlServiceTest {

    @InjectMocks
    private UploadFileByTokenUrlServiceImpl uploadFileService;

    @Mock
    private Configs configs;

    private static final String CHANNEL = "ZYCFCV6";
    private static final String CHANNEL_WORK_ORDER_NO = "SERNO-001";
    private static final String BASE_URL = "https://egress-sit.shuhe.com/re_byte/workOrderDownload";

    /**
     * 每个文件生成独立 token 与 url，写入 extMap
     */
    @Test
    public void testUpload_generatesTokenAndUrlPerFile() {
        Map<String, String> urlMap = new HashMap<>();
        urlMap.put(CHANNEL, BASE_URL);
        when(configs.getWorkOrderFileDownloadUrlMap()).thenReturn(urlMap);

        HandleResultReq.FileInfo f1 = buildFile("a.jpg");
        HandleResultReq.FileInfo f2 = buildFile("b.jpg");
        UploadFileGwResp resp = uploadFileService.uploadFile(CHANNEL, CHANNEL_WORK_ORDER_NO,
                java.util.Arrays.asList(f1, f2));

        assertEquals(StatusEnum.SUCCESS, resp.getStatus());
        assertEquals(2, resp.getFileList().size());

        String token1 = (String) f1.getExtMap().get("token");
        String token2 = (String) f2.getExtMap().get("token");
        assertNotNull(token1);
        assertNotNull(token2);
        assertNotEquals("每个文件 token 应不同", token1, token2);

        String url1 = (String) f1.getExtMap().get("url");
        assertTrue(url1.startsWith(BASE_URL + "?token=" + token1));
        assertTrue(url1.contains("channelWorkOrderNo=" + CHANNEL_WORK_ORDER_NO));
    }

    /**
     * 未配置下载 URL 时返回 FAIL
     */
    @Test
    public void testUpload_missingConfigReturnsFail() {
        when(configs.getWorkOrderFileDownloadUrlMap()).thenReturn(new HashMap<>());

        UploadFileGwResp resp = uploadFileService.uploadFile(CHANNEL, CHANNEL_WORK_ORDER_NO,
                Collections.singletonList(buildFile("a.jpg")));

        assertEquals(StatusEnum.FAIL, resp.getStatus());
    }

    /**
     * 空文件列表直接返回 SUCCESS 且不读取配置
     */
    @Test
    public void testUpload_emptyFiles() {
        UploadFileGwResp resp = uploadFileService.uploadFile(CHANNEL, CHANNEL_WORK_ORDER_NO, Collections.emptyList());

        assertEquals(StatusEnum.SUCCESS, resp.getStatus());
        assertTrue(resp.getFileList().isEmpty());
        verify(configs, never()).getWorkOrderFileDownloadUrlMap();
    }

    private HandleResultReq.FileInfo buildFile(String fileName) {
        HandleResultReq.FileInfo file = new HandleResultReq.FileInfo();
        file.setBucketName("bank-gateway");
        file.setFolderName("WORK_ORDER_ZYCFCV6/" + CHANNEL_WORK_ORDER_NO);
        file.setFileName(fileName);
        file.setOriginalFileName(fileName);
        return file;
    }
}
