package cn.caijiajia.channelcore.openapi.filedhandle.xykd;

import cn.caijiajia.channelcore.config.service.handle.item.QueryCardFieldHandleVo;
import com.alibaba.fastjson.JSON;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.MockitoAnnotations;

import static org.junit.Assert.*;

/**
 * @author wuxiaoxing
 * @date 2024/9/26 15:32
 */
public class QueryCardFieldHandleServiceImplTest {

    @InjectMocks
    private QueryCardFieldHandleServiceImpl queryCardFieldHandleService;

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void bankCardListConvert() {
        String handleVo = "{\"bankCardList\":[{\"assetBank\":\"HTBANK\",\"bankName\":\"招商银行\",\"bankNo\":\"CMB\",\"cardId\":\"5981bd3c-e97e-49b5-9f51-f1b8f8a58b7c\",\"cardNo\":\"6217905300003495501\",\"cardType\":\"DEBIT\",\"idNo\":\"110104200002171800\",\"isDefaultCard\":1,\"mobile\":\"18738525487\",\"serial\":\"9a61d4e8828b4aec8cc69590f75dd258\",\"signStatus\":1,\"updatedAt\":1723451237000,\"userName\":\"张腿新\"},{\"assetBank\":\"HTBANK\",\"bankName\":\"工商银行\",\"bankNo\":\"ICBC\",\"cardId\":\"30618ad3-5f3a-4639-b655-812ac2b1674a\",\"cardNo\":\"6222023605477761776\",\"cardType\":\"DEBIT\",\"idNo\":\"110104200002171800\",\"isDefaultCard\":0,\"mobile\":\"18738525487\",\"serial\":\"7e488895309543dab7d42e6c0da84028\",\"signStatus\":1,\"updatedAt\":1687746472000,\"userName\":\"张腿新\"},{\"assetBank\":\"PAYMENT\",\"bankNo\":\"SZPAB\",\"cardId\":\"30618ad3-5f3a-4639-b655-812ac2b1674a\",\"cardNo\":\"6222023605477761776\",\"cardType\":\"DEBIT\",\"idNo\":\"110104200002171800\",\"isDefaultCard\":0,\"mobile\":\"18738525487\",\"serial\":\"d518e36430b94931905cba38baa2096d\",\"signStatus\":1,\"updatedAt\":1727335674000,\"userName\":\"张腿新\"}]}";
        QueryCardFieldHandleVo queryCardFieldHandleVo = JSON.parseObject(handleVo,QueryCardFieldHandleVo.class);
        queryCardFieldHandleService.bankCardListConvert(queryCardFieldHandleVo);
    }
}