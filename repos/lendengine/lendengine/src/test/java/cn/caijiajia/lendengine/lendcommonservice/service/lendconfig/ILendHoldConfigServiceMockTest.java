package cn.caijiajia.lendengine.lendcommonservice.service.lendconfig;

import cn.caijiajia.lendengine.base.BaseMockTest;
import cn.caijiajia.lendengine.base.ModelMapperConfig;
import cn.caijiajia.lendengine.common.req.HoldAndFuseBaseReq;
import cn.caijiajia.lendengine.common.req.LendHoldConfigBaseReq;
import cn.caijiajia.lendengine.common.req.LendHoldConfigReq;
import cn.caijiajia.lendengine.lendcommonservice.domain.TLendHoldConfig;
import cn.caijiajia.lendengine.lendcommonservice.mapper.TLendCommandcenterLogMapper;
import cn.caijiajia.lendengine.lendcommonservice.mapper.TLendHoldConfigMapper;
import cn.caijiajia.lendengine.lendcommonservice.mapper.TLendHoldLogMapper;
import cn.caijiajia.lendengine.lendcommonservice.service.cache.NewCacheService;
import cn.caijiajia.lendengine.lendcommonservice.service.lendconfig.TLendHoldConfigService;
import cn.caijiajia.loanutil.enums.BankEnum;
import org.apache.commons.compress.utils.Lists;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;

import java.lang.reflect.Field;
import java.util.Date;
import java.util.List;

public class ILendHoldConfigServiceMockTest extends BaseMockTest {

    @InjectMocks
    private TLendHoldConfigService lendHoldConfigService;

    @Mock
    private TLendHoldConfigMapper lendHoldConfigMapper;

    private ModelMapper modelMapper;

    @Mock
    private NewCacheService newCacheService;

    @Mock
    private TLendHoldLogMapper tLendHoldLogMapper;

    @Mock
    private TLendCommandcenterLogMapper tLendCommandcenterLogMapper;


    @Test
    public void test() {
        LendHoldConfigBaseReq lendHoldConfigBaseReq = new LendHoldConfigBaseReq();
        lendHoldConfigBaseReq.setHoldStatus("lending");
        lendHoldConfigBaseReq.setHoleType("posh_hold");
        lendHoldConfigBaseReq.setPage(1);
        lendHoldConfigBaseReq.setSource("hanhanhan");
        lendHoldConfigBaseReq.setAssetProductId(BankEnum.FOCUS_LOAN_CORE.name());

        List<TLendHoldConfig> list = Lists.newArrayList();
        for (int i = 0; i < 10; i++) {
            TLendHoldConfig config = new TLendHoldConfig();
            config.setAssetProductId(BankEnum.FOCUS_LOAN_CORE.name());
            config.setHoldStatus("1111");
            config.setBatchNumber("1");
            config.setId(i);
            config.setAssetBankName(BankEnum.FOCUS_LOAN.name());
            config.setCreatedAt(new Date());
            config.setFreezeTime(1);
            config.setReleaseLimitTotal("1");
            config.setUpdatedAt(new Date());
            config.setCreatedBy("高富帅");
            config.setUpdatedBy("白富美");
            list.add(config);
        }
        Mockito.when(lendHoldConfigMapper.selectByExample(Mockito.any())).thenReturn(list);
        lendHoldConfigService.queryHoldConfigs(lendHoldConfigBaseReq);


        LendHoldConfigReq lendHoldConfigReq = new LendHoldConfigReq();
        TLendHoldConfig config = new TLendHoldConfig();
        lendHoldConfigReq.setAssetProductId(BankEnum.FOCUS_LOAN_CORE.name());
        lendHoldConfigReq.setHoldStatus("1111");
//        lendHoldConfigReq.setBatchNumber("1");
//        lendHoldConfigReq.setId(i);
        lendHoldConfigReq.setAssetBankName(BankEnum.FOCUS_LOAN.name());
//        lendHoldConfigReq.setCreatedAt(new Date());
        lendHoldConfigReq.setFreezeTime(1);
//        lendHoldConfigReq.setReleaseLimitTotal("1");
        config.setUpdatedAt(new Date());
        lendHoldConfigReq.setCreatedBy("高富帅");
        lendHoldConfigReq.setUpdatedBy("白富美");

        ModelMapperConfig modelMapperConfig = new ModelMapperConfig();

        modelMapper = modelMapperConfig.getModelMapper();
        Field field = null;
        try {
            field = lendHoldConfigService.getClass().getDeclaredField("modelMapper");
            field.setAccessible(true);
            field.set(lendHoldConfigService, modelMapper);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Mockito.when(lendHoldConfigMapper.insertSelective(Mockito.any())).thenReturn(1);
        lendHoldConfigService.createHoldConfig(lendHoldConfigReq);


        TLendHoldConfig configOne = new TLendHoldConfig();
        configOne.setAssetProductId(BankEnum.FOCUS_LOAN_CORE.name());
        configOne.setHoldStatus("1111");
        configOne.setBatchNumber("1");
        configOne.setId(1);
        configOne.setAssetBankName(BankEnum.FOCUS_LOAN.name());
        configOne.setCreatedAt(new Date());
        configOne.setFreezeTime(1);
        configOne.setReleaseLimitTotal("1");
        configOne.setUpdatedAt(new Date());
        configOne.setCreatedBy("高富帅");
        configOne.setUpdatedBy("白富美");
        configOne.setVersion(1);
        configOne.setHoldStatus("same");


        Mockito.when(lendHoldConfigMapper.updateByExampleSelective(Mockito.any(), Mockito.any())).thenReturn(1);
        Mockito.when(lendHoldConfigMapper.selectByPrimaryKey(Mockito.any())).thenReturn(configOne);
        lendHoldConfigReq.setId(1);
        for (int i = 0; i < 2; i++) {
            if (i == 0) {
                lendHoldConfigReq.setUpdateType("PART_LEND");
            }
            lendHoldConfigService.updateHoldConfig(lendHoldConfigReq);
        }


        HoldAndFuseBaseReq baseReq = new HoldAndFuseBaseReq();
        baseReq.setStatus("same");
        baseReq.setAssetId(BankEnum.FOCUS_LOAN_CORE.name());
        Mockito.when(tLendHoldLogMapper.insertSelective(Mockito.any())).thenReturn(1);
        lendHoldConfigService.holdByAssetId(baseReq);

        lendHoldConfigService.isFreezePeriod(BankEnum.FOCUS_LOAN_CORE.name(), "test");

//        lendHoldConfigService.isAllOrderHold();
    }

}
