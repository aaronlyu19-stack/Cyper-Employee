package cn.caijiajia.fundcore.service.collectfile;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.bo.common.CreditApplyResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.service.gateway.obtaindata.image.ObtainImageInfoService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.image.resp.ImageInfoResp;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.Arrays;
import java.util.Date;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

public class HbxjbankCollectionFileBuilderServiceTest extends BaseMockTest {

    @InjectMocks
    HbxjbankCollectionFileBuilderService service;

    @Mock
    private ObtainImageInfoService obtainImageInfoService;

    @Test
    public void builder() {
        ImageInfoResp infoResp = new ImageInfoResp();
        infoResp.setBizDate(new Date());
        infoResp.setLivePhotos(Arrays.asList("11111"));
        infoResp.setIdCardBo(ImageInfoResp.IdCardInfo.builder().build());
        when(obtainImageInfoService.getImageInfo(anyString())).thenReturn(infoResp);

        ImageInfoResp imageInfoResp = new ImageInfoResp();
        imageInfoResp.setIdCardBo(ImageInfoResp.IdCardInfo.builder().build());
        imageInfoResp.setLivePhotos(Arrays.asList("11"));
        LendTransBo lendTransBo = new LendTransBo();
        LendForm lendForm = new LendForm();
        lendForm.setUid("1111");
        lendTransBo.setLendForm(lendForm);
        LendProcessParam lendProcessParam = new LendProcessParam();
        CreditApplyResult creditResult = new CreditApplyResult();
        creditResult.setApplyNo("CH1111");
        lendProcessParam.setCreditResult(creditResult);
        lendTransBo.setLendProcess(lendProcessParam);

        service.builder(lendTransBo,new JSONObject());

    }
}