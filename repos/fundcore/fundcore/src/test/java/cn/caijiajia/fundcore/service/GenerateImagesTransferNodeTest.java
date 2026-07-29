package cn.caijiajia.fundcore.service;

import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.bo.common.FileTransferNode;
import cn.caijiajia.fundcore.service.fundcore.common.impl.GenerateImagesTransferNode;
import cn.caijiajia.fundcore.service.gateway.obtaindata.image.ObtainImageInfoService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.image.resp.ImageInfoResp;
import com.google.common.collect.Maps;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Arrays;
import java.util.Date;
import java.util.Map;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

public class GenerateImagesTransferNodeTest extends BaseMockTest {

    @InjectMocks
    private GenerateImagesTransferNode generateImagesTransferNode;
    @Mock
    private ObtainImageInfoService obtainImageInfoService;


    @Test
    public void test() {

        ImageInfoResp infoResp = new ImageInfoResp();
        infoResp.setBizDate(new Date());
        infoResp.setLivePhotos(Arrays.asList("11111"));
        infoResp.setIdCardBo(ImageInfoResp.IdCardInfo.builder().build());
        when(obtainImageInfoService.getImageInfo(anyString())).thenReturn(infoResp);
        Map<String,Object> map = Maps.newHashMap();
        map.put("hrbbcfApplyNo","abcd");

        FileTransferNode fileTransferNode = generateImagesTransferNode.generateImages("HRBBCF", "025492af-2f99-4118-945f-6ed34a5267d6", true, map);
        Assert.assertNotNull(fileTransferNode);
        Assert.assertNotNull(fileTransferNode.getInterfaceId());
        Assert.assertNotNull(fileTransferNode.getNext());
        Assert.assertEquals(fileTransferNode.getExt().get("hrbbcfApplyNo"),"abcd");

        FileTransferNode fileTransferNode1 = generateImagesTransferNode.generateImages("HRBBCF", "025492af-2f99-4118-945f-6ed34a5267d6", false, map);
        Assert.assertNotNull(fileTransferNode1);
        Assert.assertNotNull(fileTransferNode1.getInterfaceId());
        Assert.assertNotNull(fileTransferNode1.getNext());
        Assert.assertNull(fileTransferNode1.getNext().getNext());

    }

}
