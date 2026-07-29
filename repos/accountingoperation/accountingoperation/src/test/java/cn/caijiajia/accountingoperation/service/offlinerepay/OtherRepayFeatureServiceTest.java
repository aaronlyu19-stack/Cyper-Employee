package cn.caijiajia.accountingoperation.service.offlinerepay;

import cn.caijiajia.accountingoperation.bo.OtherRepayFeatureConfig;
import cn.caijiajia.accountingoperation.bo.ReserveRepayControlConfigBo;
import cn.caijiajia.accountingoperation.common.constants.ReserveStatusEnum;
import cn.caijiajia.accountingoperation.configuration.Configs;
import cn.caijiajia.accountingoperation.domain.OfflineRepayReserveProcess;
import cn.caijiajia.accountingoperation.mapper.OfflineOtherRepayFeatureMapper;
import cn.hutool.core.util.ReflectUtil;
import com.alibaba.fastjson.JSONObject;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

/**
 * desc:
 *
 * @author 1+7
 * @date 2024/9/12 1:34 PM
 */
public class OtherRepayFeatureServiceTest {

    @InjectMocks
    private OtherRepayFeatureService otherRepayFeatureService;

    @Mock
    private OfflineOtherRepayFeatureMapper offlineOtherRepayFeatureMapper;

    @Mock
    private Configs configs;

    @Before
    public void init() {
        MockitoAnnotations.initMocks(this);
        initData();
    }

    private void initData() {
        ReflectUtil.setFieldValue(otherRepayFeatureService, "configs", configs);
        ReflectUtil.setFieldValue(otherRepayFeatureService, "offlineOtherRepayFeatureMapper", offlineOtherRepayFeatureMapper);
        Mockito.when(configs.getReserveRepayControlConfig()).thenAnswer(invocation -> {
            ReserveRepayControlConfigBo configBo = new ReserveRepayControlConfigBo();
            configBo.setOtherRepayFeatureConfig(OtherRepayFeatureConfig.builder()
                    .orderLendDate(1000)
                    .orderSettleDate(1000)
                    .transDays(1000)
                    .build());
            return configBo;
        });
        Mockito.when(offlineOtherRepayFeatureMapper.insertSelective(Mockito.any())).thenAnswer(invocation -> {
            System.out.println(JSONObject.toJSONString(invocation.getArgument(0)));
            return 1;
        });
    }
    @Test
    public void testSaveOtherRepayFeature() {
        OfflineRepayReserveProcess reserveProcess = new OfflineRepayReserveProcess();
        reserveProcess.setReserveStatus(ReserveStatusEnum.SUCCESS.name());
        reserveProcess.setReserveNo("HKYY2024091200307");
        reserveProcess.setExtend("{\"custSatus\":\"O\",\"repayOrderLists\":[{\"loanStatus\":\"S\",\"orderNo\":\"CH202310261116022\",\"paidOutDate\":1726070400000,\"withDrowDate\":1698249600000},{\"loanStatus\":\"S\",\"orderNo\":\"CH202402131184248\",\"paidOutDate\":1726070400000,\"withDrowDate\":1707753600000},{\"loanStatus\":\"S\",\"orderNo\":\"CH202404241079704\",\"paidOutDate\":1726070400000,\"withDrowDate\":1713888000000},{\"loanStatus\":\"S\",\"orderNo\":\"CH202404281092762\",\"paidOutDate\":1726070400000,\"withDrowDate\":1714233600000}]}");
        reserveProcess.setMatchBankSerialInfo("[{\"bankSerial\":\"C0946YL000LJBUZ\",\"channel\":\"SHUHE_CMB_0217\",\"paymentName\":\"王利云\",\"paymentNo\":\"6223201497143182\",\"repayAmount\":495326,\"repayName\":\"巩家宇\",\"selfPay\":false,\"transDate\":1726119591000}]");
        otherRepayFeatureService.saveOtherRepayFeature(reserveProcess);
    }



}