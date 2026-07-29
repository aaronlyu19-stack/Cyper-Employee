package cn.caijiajia.channelcore.difference.defaults.handle.card;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendTrailLogWrapMapper;
import cn.caijiajia.channelcore.entity.config.BankConfig;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.QueryBankRequest;
import cn.caijiajia.channelcore.integration.http.feign.paymentengine.BankDataFeignDelegator;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.paymentengine.common.response.BankInfoQueryResp;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

import java.util.Map;

/**
 * @author wuxiaoxing
 * @date 2025/1/2 17:28
 */
public class QueryBankHandlerServiceTest {

    @InjectMocks
    private QueryBankHandlerService handlerService;

    @Mock
    private ConfigsUtil configsUtil;

    @Mock
    private BankDataFeignDelegator bankDataFeignDelegator;

    @Mock
    private LendTrailLogWrapMapper lendTrailLogWrapMapper;

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);

        Mockito.when(configsUtil.getChannelParam(Mockito.anyString()))
                .thenAnswer(invocationOnMock -> {
                    new JSONObject().put("productId", "1111");
                    return new JSONObject();
                });

        Mockito.when(configsUtil.fetchBankConfig())
                .thenAnswer(invocationOnMock -> {
                    String result = "{\"BOS\":\"上海银行\",\"CITIC\":\"中信银行\",\"BOC\":\"中国银行\",\"BOCOM\":\"交通银行\",\"CEB\":\"光大银行\",\"CIB\":\"兴业银行\",\"ABC\":\"农业银行\",\"HXB\":\"华夏银行\",\"ICBC\":\"工商银行\",\"PINGAN\":\"平安银行\",\"GDB\":\"广发银行\",\"CCB\":\"建设银行\",\"CMB\":\"招商银行\",\"CMBC\":\"民生银行\",\"BCCB\":\"北京银行\",\"SPDB\":\"浦发银行\",\"PSBC\":\"邮储银行\"}";
                    BankConfig bankConfig = new BankConfig();
                    bankConfig.setBanks(JSON.parseObject(result, Map.class));
                    return bankConfig;
                });
    }

    @Test
    public void handle() {
        Mockito.when(configsUtil.commonInGray(Mockito.any(), Mockito.any(), Mockito.any())).thenReturn(false);
        handlerService.handle(new QueryBankRequest());

        Mockito.when(configsUtil.commonInGray(Mockito.any(), Mockito.any(), Mockito.any())).thenReturn(true);
        Mockito.when(bankDataFeignDelegator.getBankList(Mockito.any(),Mockito.any()))
                        .thenAnswer(invocationOnMock -> {
                            String result = "[{\"bankIconUrl\":\"https://lattehtml.lattebank.com/cms/imageUrl/yrbxmacrj8n.png\",\"bankId\":\"SH_10000013\",\"bankName\":\"上海银行\",\"bankPhone\":\"95594\",\"bankShortCode\":\"BOS\",\"bankShortName\":\"上海银行\"},{\"bankIconUrl\":\"https://lattehtml.lattebank.com/cms/imageUrl/wvx7zinwfzs.png\",\"bankId\":\"SH_10000010\",\"bankName\":\"中信银行\",\"bankPhone\":\"95558\",\"bankShortCode\":\"CNCB\",\"bankShortName\":\"中信银行\"},{\"bankIconUrl\":\"https://lattehtml.lattebank.com/cms/imageUrl/jxuam7de58.png\",\"bankId\":\"SH_10000009\",\"bankName\":\"中国交通银行\",\"bankPhone\":\"95559\",\"bankShortCode\":\"BCM\",\"bankShortName\":\"交通银行\"},{\"bankIconUrl\":\"https://lattehtml.lattebank.com/cms/imageUrl/tsq977nti5c.png\",\"bankId\":\"SH_10000011\",\"bankName\":\"中国光大银行\",\"bankPhone\":\"95595\",\"bankShortCode\":\"CEB\",\"bankShortName\":\"光大银行\"},{\"bankIconUrl\":\"https://lattehtml.lattebank.com/cms/imageUrl/1s9kakrdo4w.png\",\"bankId\":\"SH_10000002\",\"bankName\":\"中国农业银行\",\"bankPhone\":\"95599\",\"bankShortCode\":\"ABC\",\"bankShortName\":\"农业银行\"},{\"bankIconUrl\":\"https://lattehtml.lattebank.com/cms/imageUrl/blv0ejpm10m.png\",\"bankId\":\"SH_10000000\",\"bankName\":\"中国工商银行\",\"bankPhone\":\"95588\",\"bankShortCode\":\"ICBC\",\"bankShortName\":\"工商银行\"},{\"bankIconUrl\":\"https://lattehtml.lattebank.com/cms/imageUrl/nof384aai3.png\",\"bankId\":\"SH_10000004\",\"bankName\":\"中国建设银行\",\"bankPhone\":\"95533\",\"bankShortCode\":\"CCB\",\"bankShortName\":\"建设银行\"},{\"bankIconUrl\":\"https://lattehtml.lattebank.com/cms/imageUrl/vw43l7zknd.png\",\"bankId\":\"SH_10000007\",\"bankName\":\"中国民生银行\",\"bankPhone\":\"95568\",\"bankShortCode\":\"CMBC\",\"bankShortName\":\"民生银行\"},{\"bankIconUrl\":\"https://lattehtml.lattebank.com/cms/imageUrl/rpry41hzfxs.png\",\"bankId\":\"SH_10000006\",\"bankName\":\"中国邮政储蓄银行\",\"bankPhone\":\"95580\",\"bankShortCode\":\"PSBC\",\"bankShortName\":\"邮政储蓄银行\"},{\"bankIconUrl\":\"https://lattehtml.lattebank.com/cms/imageUrl/e34dr1ymsj.png\",\"bankId\":\"SH_10000003\",\"bankName\":\"中国银行\",\"bankPhone\":\"95566\",\"bankShortCode\":\"BOC\",\"bankShortName\":\"中国银行\"},{\"bankIconUrl\":\"http://lattestatic.lattebank.com/icon_xingye@3x.png\",\"bankId\":\"SH_10000015\",\"bankName\":\"兴业银行\",\"bankPhone\":\"95561\",\"bankShortCode\":\"IB\",\"bankShortName\":\"兴业银行\"},{\"bankIconUrl\":\"https://lattehtml.lattebank.com/cms/imageUrl/v3puksp7d8.png\",\"bankId\":\"SH_10000014\",\"bankName\":\"北京银行\",\"bankPhone\":\"95526\",\"bankShortCode\":\"PAB\",\"bankShortName\":\"北京银行\"},{\"bankIconUrl\":\"http://lattestatic.lattebank.com/icon_huaxia@3x.png\",\"bankId\":\"SH_10000016\",\"bankName\":\"华夏银行\",\"bankPhone\":\"95577\",\"bankShortCode\":\"HB\",\"bankShortName\":\"华夏银行\"},{\"bankIconUrl\":\"https://lattehtml.lattebank.com/cms/imageUrl/ceztp2ghxac.png\",\"bankId\":\"SH_10000008\",\"bankName\":\"平安银行\",\"bankPhone\":\"95511\",\"bankShortCode\":\"PAB\",\"bankShortName\":\"平安银行\"},{\"bankIconUrl\":\"https://lattehtml.lattebank.com/cms/imageUrl/dvfdnafxx6i.png\",\"bankId\":\"SH_10000012\",\"bankName\":\"广东发展银行\",\"bankPhone\":\"95508\",\"bankShortCode\":\"CGB\",\"bankShortName\":\"广发银行\"},{\"bankIconUrl\":\"https://lattehtml.lattebank.com/cms/imageUrl/i1rsrrgzd9h.png\",\"bankId\":\"SH_10000005\",\"bankName\":\"测试招商银行\",\"bankPhone\":\"95555\",\"bankShortCode\":\"CMB\",\"bankShortName\":\"招商银行\"}]";
                            return JSON.parseArray(result,BankInfoQueryResp.class);
                        });
        Mockito.when(configsUtil.getBankCode(Mockito.any()))
                        .thenAnswer(invocationOnMock -> {
                            return "111";
                        });
        handlerService.handle(new QueryBankRequest());

    }
}