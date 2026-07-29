package cn.caijiajia.channelcore.service.img;

import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyFile;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.config.CreditConfig;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.ImageInfoReq;
import cn.caijiajia.channelcore.integration.http.feign.creditcore.CreditCoreDelegator;
import cn.caijiajia.channelcore.integration.http.feign.creditcore.IdCardOcrResp;
import cn.caijiajia.channelcore.service.common.FileService;
import cn.caijiajia.channelcore.service.common.delegator.ApplyCenterDelegator;
import cn.caijiajia.channelcore.service.common.file.impl.FileTransferServiceImpl;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.imagedata.common.resp.QueryImageInfoResp;
import com.google.common.collect.Lists;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

import java.io.IOException;
import java.util.Date;
import java.util.List;

/**
 * @author wuxiaoxing
 * @date 2023/12/6 15:03
 */
public class ApplyImageServiceTest {

    @Mock
    private FileTransferServiceImpl fileTransferService;

    @Mock
    private FileService fileService;

    @InjectMocks
    private ApplyImageService applyImageService;

    @Mock
    private ImageDataService imageDataService;

    @Mock
    private ConfigsUtil configsUtil;

    @Mock
    private CreditCoreDelegator creditCoreDelegator;

    @Mock
    private ApplyCenterDelegator applyCenterDelegator;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void ocrIdentificationAddress() throws IOException {
        // Arrange
        UserApplyFile idFrontFile = new UserApplyFile();
        idFrontFile.setType("idCardFront");
        idFrontFile.setUpdatedAt(new Date());
        idFrontFile.setExtInfo("{\"address\":\"testAddress\"}");

        ImageInfoReq imgInfo = new ImageInfoReq();

        Mockito.when(fileService.downOssFile(imgInfo)).thenReturn(this.getClass().getClassLoader().getResourceAsStream("testImage.png"));
        Mockito.when(fileTransferService.findBySerialAndChannel(Mockito.anyString(), Mockito.anyString())).thenReturn(Lists.newArrayList(idFrontFile));

        applyImageService.ocrIdentificationAddress(Mockito.anyString(), Mockito.anyString(), Mockito.anyString(), Mockito.anyString());

    }

    @Test
    public void fixIdentificationAddress() {
        Mockito.when(imageDataService.queryIdCardImageInfo(Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    List<QueryImageInfoResp> queryImageInfoResps = Lists.newArrayList();

                    QueryImageInfoResp queryImageInfoResp = new QueryImageInfoResp();
                    queryImageInfoResp.setImgType("IDCARD_FRONT");

                    queryImageInfoResps.add(queryImageInfoResp);
                    return queryImageInfoResps;
                });

        Mockito.when(configsUtil.fetchChannelConfig(Mockito.any(), Mockito.any(), Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    ChannelConfig channelConfig = new ChannelConfig();
                    CreditConfig creditConfig = new CreditConfig();

                    channelConfig.setCreditConfig(creditConfig);
                    return channelConfig;
                });

        Mockito.when(creditCoreDelegator.idCardFrontOcr(Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any()))
                        .thenAnswer(invocationOnMock -> {
                            IdCardOcrResp idCardOcrResp = new IdCardOcrResp();
                            idCardOcrResp.setAddress("123456789");
                            return idCardOcrResp;
                        });

        applyImageService.fixIdentificationAddress("uid", "channel", "applyNo");
    }
}