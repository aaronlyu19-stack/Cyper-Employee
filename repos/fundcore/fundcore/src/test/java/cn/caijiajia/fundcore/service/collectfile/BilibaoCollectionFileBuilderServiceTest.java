package cn.caijiajia.fundcore.service.collectfile;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.service.gateway.obtaindata.image.ObtainImageInfoService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.image.resp.ImageInfoResp;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Arrays;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

public class BilibaoCollectionFileBuilderServiceTest extends BaseMockTest {

    @InjectMocks
    BilibaoCollectionFileBuilderService service;

    @Mock
    private ObtainImageInfoService obtainImageInfoService;


    @Test
    public void builder() {
        ImageInfoResp imageInfoResp = new ImageInfoResp();
        imageInfoResp.setIdCardBo(ImageInfoResp.IdCardInfo.builder().build());
        imageInfoResp.setLivePhotos(Arrays.asList("11"));
        when(obtainImageInfoService.getImageInfo(anyString())).thenReturn(imageInfoResp);

        LendTransBo lendTransBo = new LendTransBo();
        LendForm lendForm = new LendForm();
        lendForm.setUid("1111");
        lendTransBo.setLendForm(lendForm);

        service.builder(lendTransBo,new JSONObject());
    }
}