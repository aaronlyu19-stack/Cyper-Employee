package cn.caijiajia.customercenter.migration.compareservice;

import cn.caijiajia.customercenter.migration.personas.po.UserApplyInfo;
import cn.caijiajia.customercenter.migration.synservice.HandleCharacterService;
import cn.caijiajia.personas.common.resp.UserApplyInfoResp;
import org.apache.commons.lang3.StringUtils;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

/**
 * 测试
 *
 * @author 付晓飞
 * @date 2024/10/8 上午11:08
 */
public class PersonasUserApplyInfoServiceTest {

    @InjectMocks
    private PersonasUserApplyInfoService personasUserApplyInfoService;

    @Mock
    private HandleCharacterService handleCharacterService;

    @Before
    public void init() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void getLatestUserApplyInfo() {
        UserApplyInfo data = new UserApplyInfo();
        data.setUid("123");
        data.setMobile("123456789");
        UserApplyInfoResp infoResp;
        data.setCardValidDate("2024.3.3-2044.3.3");
        infoResp = personasUserApplyInfoService.getLatestUserApplyInfo(data);
        assert (StringUtils.equals(infoResp.getCardValidDate(), "2024.03.03-2044.03.03"));
        data.setCardValidDate("2024.3.3-");
        infoResp = personasUserApplyInfoService.getLatestUserApplyInfo(data);
        assert (StringUtils.equals(infoResp.getCardValidDate(), "2024.3.3-"));
        data.setCardValidDate("2017.01.97-2027.04.07");
        infoResp = personasUserApplyInfoService.getLatestUserApplyInfo(data);
        assert (StringUtils.equals(infoResp.getCardValidDate(), "2017.04.07-2027.04.07"));
        data.setCardValidDate("20100000-20100000");
        infoResp = personasUserApplyInfoService.getLatestUserApplyInfo(data);
        assert (StringUtils.equals(infoResp.getCardValidDate(), "2009.11.30-2009.11.30"));
        data.setCardValidDate("༢༠༡༤.༠༡.༢༣-༢༠༢༤.༠༡.༢༣");
        infoResp = personasUserApplyInfoService.getLatestUserApplyInfo(data);
        assert (StringUtils.equals(infoResp.getCardValidDate(), "2014.01.23-2024.01.23"));
        data.setCardValidDate("201906623290514");
        infoResp = personasUserApplyInfoService.getLatestUserApplyInfo(data);
        assert (StringUtils.equals(infoResp.getCardValidDate(), "201906623290514"));

    }
}