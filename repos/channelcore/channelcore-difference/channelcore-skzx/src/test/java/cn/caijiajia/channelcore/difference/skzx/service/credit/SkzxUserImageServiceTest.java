package cn.caijiajia.channelcore.difference.skzx.service.credit;

import cn.caijiajia.channelcore.difference.skzx.PowerMockBaseTest;
import cn.caijiajia.channelcore.difference.skzx.entity.vo.CompanyInfoSync;
import cn.caijiajia.channelcore.difference.skzx.entity.vo.UserInfoSync;
import cn.caijiajia.channelcore.service.common.FileService;
import cn.caijiajia.channelcore.service.common.file.IFileTransferService;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import static org.junit.Assert.*;

/**
 * <pre>
 *
 * </pre>
 * Created by wangtaotao on 2022/12/29.
 */
public class SkzxUserImageServiceTest extends PowerMockBaseTest {

    @InjectMocks
    private SkzxUserImageService service;
    @Mock
    private IFileTransferService fileTransferService;
    @Mock
    private FileService fileService;

    @Test
    public void test() throws Exception {
        service.getUserImages("111", "SKZX");
        service.getUserImagesForOcr("111", "SKZX");
    }
}