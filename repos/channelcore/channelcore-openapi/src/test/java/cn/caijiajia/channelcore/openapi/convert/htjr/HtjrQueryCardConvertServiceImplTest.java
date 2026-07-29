package cn.caijiajia.channelcore.openapi.convert.htjr;

import cn.caijiajia.channelcore.entity.webvo.defaults.card.QueryCardRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.QueryCardResponse;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.MockitoAnnotations;

import static org.junit.Assert.*;

/**
 * @author wuxiaoxing
 * @date 2024/12/23 14:02
 */
public class HtjrQueryCardConvertServiceImplTest {

    @InjectMocks
    private HtjrQueryCardConvertServiceImpl htjrQueryCardConvertService;

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void convertToDto() {
        String resp = "{\"bankCardList\":[{\"assetBank\":\"DYBANK\",\"bankName\":\"工商银行\",\"bankNo\":\"ICBC\",\"cardId\":\"98da017f-db48-4917-95cd-f735a4ce8dbd\",\"cardNo\":\"6222023605477761772\",\"cardType\":\"DEBIT\",\"idNo\":\"420101197208238475\",\"isDefaultCard\":1,\"mobile\":\"15678908979\",\"serial\":\"390fcd4189cc4806960dcabe75b73822\",\"signStatus\":1,\"updatedAt\":1734927029000,\"userName\":\"岑嘉乐\"},{\"assetBank\":\"HTBANK\",\"bankName\":\"工商银行\",\"bankNo\":\"ICBC\",\"cardId\":\"98da017f-db48-4917-95cd-f735a4ce8dbd\",\"cardNo\":\"6222023605477761772\",\"cardType\":\"DEBIT\",\"idNo\":\"420101197208238475\",\"isDefaultCard\":1,\"mobile\":\"15678908979\",\"serial\":\"04b3345df85642e5891bdd0068d1d73f\",\"signStatus\":1,\"updatedAt\":1735013793000,\"userName\":\"岑嘉乐\"},{\"assetBank\":\"PAYMENT\",\"bankName\":\"工商银行\",\"bankNo\":\"ICBC\",\"cardId\":\"98da017f-db48-4917-95cd-f735a4ce8dbd\",\"cardNo\":\"6222023605477761772\",\"cardType\":\"DEBIT\",\"idNo\":\"420101197208238475\",\"isDefaultCard\":1,\"mobile\":\"15678908979\",\"serial\":\"7f370f72f9be4cf09d7eabee71198ae2\",\"signStatus\":1,\"updatedAt\":1734926908000,\"userName\":\"岑嘉乐\"},{\"assetBank\":\"HTBANK\",\"bankName\":\"工商银行\",\"bankNo\":\"ICBC\",\"cardId\":\"fd71aac0-1085-485d-a4fe-01ec418cf2b0\",\"cardNo\":\"6222023605477761773\",\"cardType\":\"DEBIT\",\"idNo\":\"420101197208238475\",\"isDefaultCard\":0,\"mobile\":\"15678908979\",\"serial\":\"dd26a1b8a4144c228f59054dfe01830b\",\"signStatus\":1,\"updatedAt\":1721371046000,\"userName\":\"岑嘉乐\"},{\"assetBank\":\"PAYMENT\",\"bankName\":\"工商银行\",\"bankNo\":\"ICBC\",\"cardId\":\"fd71aac0-1085-485d-a4fe-01ec418cf2b0\",\"cardNo\":\"6222023605477761773\",\"cardType\":\"DEBIT\",\"idNo\":\"420101197208238475\",\"isDefaultCard\":0,\"mobile\":\"15678908979\",\"serial\":\"5772a9bcac83400a832d4c8932280f49\",\"signStatus\":1,\"updatedAt\":1721370905000,\"userName\":\"岑嘉乐\"},{\"assetBank\":\"HTBANK\",\"bankName\":\"工商银行\",\"bankNo\":\"ICBC\",\"cardId\":\"a0882ffb-d78c-474d-92a4-afde02dc282d\",\"cardNo\":\"6222023605477761774\",\"cardType\":\"DEBIT\",\"idNo\":\"420101197208238475\",\"isDefaultCard\":0,\"mobile\":\"15678908979\",\"serial\":\"064c0ef1ff904ab08038f9c4ac9671d7\",\"signStatus\":1,\"updatedAt\":1721628415000,\"userName\":\"岑嘉乐\"},{\"assetBank\":\"PAYMENT\",\"bankName\":\"工商银行\",\"bankNo\":\"ICBC\",\"cardId\":\"a0882ffb-d78c-474d-92a4-afde02dc282d\",\"cardNo\":\"6222023605477761774\",\"cardType\":\"DEBIT\",\"idNo\":\"420101197208238475\",\"isDefaultCard\":0,\"mobile\":\"15678908979\",\"serial\":\"ec3fdc89536342538c2a2ca6c670d2cb\",\"signStatus\":1,\"updatedAt\":1734925078000,\"userName\":\"岑嘉乐\"},{\"assetBank\":\"HTBANK\",\"bankName\":\"工商银行\",\"bankNo\":\"ICBC\",\"cardId\":\"4c98bf25-d34b-4751-a5f5-44e345f2c194\",\"cardNo\":\"6222023605477761775\",\"cardType\":\"DEBIT\",\"idNo\":\"420101197208238475\",\"isDefaultCard\":0,\"mobile\":\"15678908979\",\"serial\":\"6be10dd7f9464332b5aa3540a6f3c689\",\"signStatus\":1,\"updatedAt\":1724133576000,\"userName\":\"岑嘉乐\"},{\"assetBank\":\"PAYMENT\",\"bankName\":\"工商银行\",\"bankNo\":\"ICBC\",\"cardId\":\"4c98bf25-d34b-4751-a5f5-44e345f2c194\",\"cardNo\":\"6222023605477761775\",\"cardType\":\"DEBIT\",\"idNo\":\"420101197208238475\",\"isDefaultCard\":0,\"mobile\":\"15678908979\",\"serial\":\"2aae5ecc378c4bd381a78bf6b56e75ab\",\"signStatus\":1,\"updatedAt\":1724133407000,\"userName\":\"岑嘉乐\"}],\"result\":\"S\",\"userId\":\"htjr1721288963\"}";
        htjrQueryCardConvertService.convertToDto(JSON.parseObject(resp, QueryCardResponse.class),new JSONObject(),new QueryCardRequest());
    }

    @Test
    public void convertorToRequest(){
        htjrQueryCardConvertService.convertorToRequest(new JSONObject(),new QueryCardRequest());
    }
}