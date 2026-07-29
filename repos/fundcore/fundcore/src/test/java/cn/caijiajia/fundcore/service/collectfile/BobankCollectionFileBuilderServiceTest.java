package cn.caijiajia.fundcore.service.collectfile;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.mockito.InjectMocks;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class BobankCollectionFileBuilderServiceTest extends BaseMockTest {

    @InjectMocks
    private BobankCollectionFileBuilderService bobankCollectionFileBuilderService;
    @Test
    public void builderCredit() {

        LendTransBo lendTransBo = new LendTransBo();
        LendForm lendForm = new LendForm();
        lendForm.setUid("1111");
        lendTransBo.setLendForm(lendForm);
        lendTransBo.setBizSupport(BizSupportEnum.CREDIT);
        Map<String, String> imagefile = new HashMap<>();
        imagefile.put("bobank_rhzxsqxy", "{}");
        imagefile.put("bobank_sxht", "{}");
        imagefile.put("bobank_sfzxsqxy", "{}");
        imagefile.put("idCardFont", "{}");
        imagefile.put("idCardBack", "{}");
        imagefile.put("livePhoto1", "{}");
        lendTransBo.setImagesFile(imagefile);
        bobankCollectionFileBuilderService.builder(lendTransBo,new JSONObject());

    }

    @Test
    public void builderLend() {

        LendTransBo lendTransBo = new LendTransBo();
        LendForm lendForm = new LendForm();
        lendForm.setUid("1111");
        lendTransBo.setLendForm(lendForm);
        lendTransBo.setBizSupport(BizSupportEnum.LEND);
        Map<String, String> imagefile = new HashMap<>();
        imagefile.put("bobank_jkht", "{}");
        imagefile.put("bobank_wtdksqs", "{}");
        imagefile.put("bobank_sfzxsqxy", "{}");
        lendTransBo.setImagesFile(imagefile);
        bobankCollectionFileBuilderService.builder(lendTransBo,new JSONObject());


    }
}