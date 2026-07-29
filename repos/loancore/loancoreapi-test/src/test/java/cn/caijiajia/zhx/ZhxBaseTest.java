package cn.caijiajia.zhx;


import cn.caijiajia.PrepareDataUtil;
import cn.caijiajia.loancore.component.config.Configs;
import cn.caijiajia.loancore.component.config.ConfigsProxy;
import lombok.extern.slf4j.Slf4j;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit4.SpringRunner;

@RunWith(SpringRunner.class)
@SpringBootTest(classes = {ZhxApplicationTest.class}, webEnvironment = SpringBootTest.WebEnvironment.NONE)
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
@Slf4j
@ActiveProfiles("local")
@TestPropertySource(
        locations = {
                "classpath:zhx.properties",
                "classpath:config-processor-zhx.properties",
                "classpath:config-product.properties"
        },
        properties = {
                "processor.config=config-processor-zhx.properties"
        })
public abstract class ZhxBaseTest {
    @MockBean
    protected Configs configs;
    @Autowired
    protected PrepareDataUtil prepareDataUtil;
    @Autowired
    private ZhxDaoTestExtService daoTestExtService;
    @Autowired
    private ConfigsProxy configsProxy;


    protected void initAndClean(String uid, String assetId, String channel, String productCd) {
        mock();
        //初始化系统配置和账户
        prepareDataUtil.initSystemStatus();
        prepareDataUtil.initGuaranteeBankInfo();
        prepareDataUtil.initAccountConfig();
        prepareDataUtil.openAccount(uid, assetId, channel, productCd);
        //初始化config plus
        prepareDataUtil.initLoanCodeConfig(configs);
        configsProxy.setConfigs(configs);
        //清理数据
        this.cleanLoanData(uid);
    }

    protected void cleanLoanData(String uid){
        daoTestExtService.cleanLoanData(uid);
        daoTestExtService.clearFundLoanData(uid);
    }


    protected  abstract void mock();

}
