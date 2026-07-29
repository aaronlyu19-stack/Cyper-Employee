package cn.caijiajia.channelcore.difference.skzx.service.credit;

import cn.caijiajia.channelcore.difference.skzx.PowerMockBaseTest;
import cn.caijiajia.channelcore.difference.skzx.entity.vo.CompanyInfoSync;
import cn.caijiajia.channelcore.difference.skzx.entity.vo.UserInfoSync;
import cn.caijiajia.channelcore.service.common.CommonService;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;


/**
 * <pre>
 *
 * </pre>
 * Created by wangtaotao on 2022/12/29.
 */
public class SkzxCreditSyncServiceTest extends PowerMockBaseTest {

    @InjectMocks
    private SkzxCreditSyncService service;
    @Mock
    private CommonService commonService;

    @Test
    public void test() throws Exception {
        service.creditInfoSync("111", "d22d", new UserInfoSync(), new CompanyInfoSync());
    }
}