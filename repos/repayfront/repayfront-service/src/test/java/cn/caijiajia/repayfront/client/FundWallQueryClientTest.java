package cn.caijiajia.repayfront.client;

import cn.caijiajia.accountbalance.common.constant.AccountTypeEnum;
import cn.caijiajia.fundwall.common.bo.FundWorkShopPartnerBo;
import cn.caijiajia.fundwall.feignclient.FundWallFeignClient;
import com.google.common.collect.Lists;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.test.context.ActiveProfiles;

/**
 * 单测
 *
 * @author: wuqingwu
 * @create: 2025/01/07 10:00
 */
@RunWith(MockitoJUnitRunner.class)
@ActiveProfiles("local")
public class FundWallQueryClientTest {

    @InjectMocks
    private FundWallQueryClient fundWallQueryClient;
    @Mock
    private FundWallFeignClient fundWallFeignClient;

    @Test
    public void jTest() {

        //返回为空的场景
        Mockito.when(fundWallFeignClient.getFundWorkshopPartnerInfo(Mockito.any())).thenReturn(null);
        fundWallQueryClient.checkFundOffline("HTBANK","HTBANK");


        //正常返回数据场景
        FundWorkShopPartnerBo fundWorkShopPartnerBo = new FundWorkShopPartnerBo();
        fundWorkShopPartnerBo.setAssetAttribute("light");
        fundWorkShopPartnerBo.setIsOffLine(false);
        fundWorkShopPartnerBo.setTotalSwitch(false);
        Mockito.when(fundWallFeignClient.getFundWorkshopPartnerInfo(Mockito.any())).thenReturn(Lists.newArrayList(fundWorkShopPartnerBo));
        fundWallQueryClient.checkFundOffline("HTBANK","HTBANK");

    }
}

