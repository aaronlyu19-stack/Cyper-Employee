package cn.caijiajia.channelcore.difference.defaults.handle.contract;

import cn.caijiajia.channelcore.entity.config.*;
import cn.caijiajia.channelcore.entity.webvo.defaults.ContractUrlRequest;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.bo.account.UserTradBusineTypeOutBo;
import cn.caijiajia.channelcore.service.common.account.impl.AccountServiceImpl;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import org.junit.Ignore;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.Map;

/**
 * @author wuxiaoxing
 * @date 2024/4/8 14:51
 */
@Ignore
@RunWith(PowerMockRunner.class)
public class ContractUrlHandlerServiceTest {

    @InjectMocks
    private ContractUrlHandlerService contractUrlHandlerService;

    @Mock
    private ConfigsUtil configsUtil;

    @Mock
    private AccountServiceImpl accountServiceImpl;

    @Test
    public void handle() {
        HttpReqContextLocal.creation();
        Mockito.when(accountServiceImpl.routeTradBusType(Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    String request = "{\"busineType\":\"API_ASSET\",\"creditLimit\":10000000,\"leafNodebusType\":\"API_ASSET_VIVO\",\"productCd\":\"API_ASSET_SELF\"}";
                    return JSON.parseObject(request, UserTradBusineTypeOutBo.class);
                });

        Mockito.when(configsUtil.fetchChannelConfigGray(Mockito.any())).thenAnswer(invocationOnMock -> {
            ChannelConfig channelConfig = new ChannelConfig();
            AccessConfig accessConfig = new AccessConfig();
            accessConfig.setAccessStrategy(true);
            channelConfig.setAccessConfig(accessConfig);
            CreditConfig creditConfig = new CreditConfig();
            creditConfig.setNewContract(true);
            channelConfig.setCreditConfig(creditConfig);
            ContractConfig contractConfig = JSON.parseObject("{\"bindCard\":\"BINDCARD_STEP\",\"contractMap\":{\"BIND_CARD\":\"BINDCARD_STEP\",\"CREDIT_APPLY\":\"APPLY_STEP\",\"FILTER_CREDIT_APPLY_CODE\":\"\",\"LEND\":\"LOAN_STEP\",\"FILTER_LEND_CODE\":\"\",\"FILTER_BIND_CARD_CODE\":\"\"},\"contractMergeConfigMap\":{\"VIVO\":{\"CREDIT_APPLY\":{\"contractListGroupMap\":{\"API-CREDITAGREE\":[\"bh_grzxsqs\",\"hxjdzqmwtxys\",\"hxjyhrlxxsysqs\",\"shuhe_cnh\",\"hb_yhzcfwxy_zhx\",\"hb_yhgrxxbhzc_zhx\",\"hb_yhgrxxgxsqs_zhx\"]},\"contractMergeInfoMap\":{\"API-CREDITAGREE\":{\"contractCode\":\"API-CREDITAGREE\",\"contractName\":\"还呗授信相关协议\"}},\"excludeCodeList\":[\"API-CREDITAGREE\"],\"merge\":true,\"mergeType\":\"CUSTOM\"},\"LEND\":{\"contractListGroupMap\":{},\"contractMergeInfoMap\":{\"ZXBANK\":{\"contractCode\":\"zxbank.popup\",\"contractName\":\"振兴银行借款及相关协议\"},\"TCLFUND\":{\"contractCode\":\"TCLFUND.popup\",\"contractName\":\"TCL小贷借款及相关协议\"},\"HTBANK\":{\"contractCode\":\"htyh.apixyzs\",\"contractName\":\"华通银行借款及相关协议\"},\"QINNOBANK\":{\"contractCode\":\"qinnobank.apixyzs\",\"contractName\":\"秦农银行借款及相关协议\"},\"XYXJ\":{\"contractCode\":\"xyxjzzc_popup\",\"contractName\":\"兴业消金借款及相关协议\"},\"LANHAIBANK\":{\"contractCode\":\"LANHAIBANK.apixyzs\",\"contractName\":\"借款及相关协议\"},\"SNBANK\":{\"contractCode\":\"SNBANK.apixyzs\",\"contractName\":\"苏宁银行借款及相关协议\"},\"ZJRCBANK\":{\"contractCode\":\"ZJRCBANK.apixyzs\",\"contractName\":\"紫金农商借款及相关协议\"},\"MEIZHOUBANK\":{\"contractCode\":\"meizhou.popup\",\"contractName\":\"梅州客商借款及相关协议\"},\"DYBANK\":{\"contractCode\":\"DYBANK.apixyzs\",\"contractName\":\"东营银行借款及相关协议\"}},\"excludeCodeList\":[\"meizhou.popup\",\"xyxjzzc_popup\",\"TCLFUND.popup\",\"ZJRCBANK.apixyzs\",\"zxbank.popup\",\"DYBANK.apixyzs\",\"qinnobank.apixyzs\",\"htyh.apixyzs\",\"LANHAIBANK.apixyzs\",\"SNBANK.apixyzs\"],\"merge\":true,\"mergeType\":\"ASSET_BANK\"}}},\"contractUrl\":\"https://c.sit.lattebank.com/channelcore\",\"creditApply\":\"APPLY_STEP\",\"filterBindCardCode\":\"\",\"filterCreditApplyCode\":\"\",\"filterLendCode\":\"\",\"forcePopupContractList\":[\"people_credit\",\"zhx_zxsqs\",\"htyh_grxfdkht\",\"htyh_grwtdbht\",\"htyh.wtdbhtzqllb\",\"htyh_wtdbhtzsph\",\"htyh_gezxsqs\",\"htyh_cns\",\"htyh_grxxcxsysqs\",\"ncbank.grjkht\",\"ncbankwtdbxyynrs12\",\"ncbankwtdbxyynrs24\",\"ncbank.wtdbht12\",\"ncbank.wtdbht24\",\"ncbank.grzxcxsqs\",\"ncbank.kkxy\",\"ncbank.zhwtkksqs\",\"xyxjzzc_dkht\",\"xyxjzzc_wtdbht_ylc12\",\"xyxjzzc_wtdbht_ylc24\",\"xyxjzzc_grwtdbht12\",\"xyxjzzc_grwtdbht24\",\"xyxjzzc_grzxsqsbh\",\"xyxjzzc_dzqmsq\",\"xyxjzzc_wtsq\",\"xyxjzzc_grzxsqs\",\"xyxjzzc_yhxxsq\",\"MEIZHOUBANK.grjkht\",\"MEIZHOUBANK.grjkedht\",\"MEIZHOUBANK.grwtdbht24\",\"MEIZHOUBANK.grwtdbht12\",\"MEIZHOUBANK.grzxsqs\",\"MEIZHOUBANK.pdgrxxsqs\",\"MEIZHOUBANK.bhzxgrxxsqs\",\"MEIZHOUBANK.grxxcxjsysqs\",\"MEIZHOUBANK.wtkksqs\"],\"lend\":\"LOAN_STEP\",\"sceneCodes\":[\"APPLY_STEP\",\"LOAN_STEP\",\"BINDCARD_STEP\"],\"signUrlPrefix\":\"https://c.sit.lattebank.com\"}", ContractConfig.class);

            String contractMergeConfigStr = "{\"CREDIT_APPLY\":{\"contractListGroupMap\":{\"API-CREDITAGREE\":[\"bh_grzxsqs\",\"hxjdzqmwtxys\",\"hxjyhrlxxsysqs\",\"shuhe_cnh\",\"hb_yhzcfwxy_zhx\",\"hb_yhgrxxbhzc_zhx\",\"hb_yhgrxxgxsqs_zhx\"]},\"contractMergeInfoMap\":{\"API-CREDITAGREE\":{\"contractCode\":\"API-CREDITAGREE\",\"contractName\":\"还呗授信相关协议\"}},\"excludeCodeList\":[\"API-CREDITAGREE\"],\"merge\":true,\"mergeType\":\"CUSTOM\"},\"LEND\":{\"contractListGroupMap\":{},\"contractMergeInfoMap\":{\"BQDBANK\":{\"contractCode\":\"BQDBANK.apixyzs\",\"contractName\":\"青岛银行借款及相关协议\"},\"ZXBANK\":{\"contractCode\":\"zxbank.popup\",\"contractName\":\"振兴银行借款及相关协议\"},\"TCLFUND\":{\"contractCode\":\"TCLFUND.popup\",\"contractName\":\"TCL小贷借款及相关协议\"},\"HTBANK\":{\"contractCode\":\"htyh.apixyzs\",\"contractName\":\"华通银行借款及相关协议\"},\"QINNOBANK\":{\"contractCode\":\"qinnobank.apixyzs\",\"contractName\":\"秦农银行借款及相关协议\"},\"XYXJ\":{\"contractCode\":\"xyxjzzc_popup\",\"contractName\":\"兴业消金借款及相关协议\"},\"LANHAIBANK\":{\"contractCode\":\"LANHAIBANK.apixyzs\",\"contractName\":\"借款及相关协议\"},\"SNBANK\":{\"contractCode\":\"SNBANK.apixyzs\",\"contractName\":\"苏宁银行借款及相关协议\"},\"ZJRCBANK\":{\"contractCode\":\"ZJRCBANK.apixyzs\",\"contractName\":\"紫金农商借款及相关协议\"},\"MEIZHOUBANK\":{\"contractCode\":\"meizhou.popup\",\"contractName\":\"梅州客商借款及相关协议\"},\"DYBANK\":{\"contractCode\":\"DYBANK.apixyzs\",\"contractName\":\"东营银行借款及相关协议\"}},\"excludeCodeList\":[\"meizhou.popup\",\"xyxjzzc_popup\",\"TCLFUND.popup\",\"ZJRCBANK.apixyzs\",\"zxbank.popup\",\"DYBANK.apixyzs\",\"qinnobank.apixyzs\",\"htyh.apixyzs\",\"LANHAIBANK.apixyzs\",\"SNBANK.apixyzs\"],\"merge\":true,\"mergeType\":\"ASSET_BANK\"}}";

            Map<String, String> map = JSON.parseObject(contractMergeConfigStr, Map.class);
            Map<String, ContractMergeConfig> contractMergeConfigMap = Maps.newHashMap();
            for (Map.Entry<String, String> stringStringEntry : map.entrySet()) {
                contractMergeConfigMap.put(stringStringEntry.getKey(), JSON.parseObject(JSON.toJSONString(stringStringEntry.getValue()), ContractMergeConfig.class));
            }
            contractConfig.setContractMergeConfigMap(contractMergeConfigMap);
            channelConfig.setContractConfig(contractConfig);
            return channelConfig;
        });

        String request = "{\"contractPage\":2,\"uid\":\"950d1fec-dade-4f8a-8a45-eeadc2677239\",\"userId\":\"1001015022139424941189120\"}";
        contractUrlHandlerService.handle(JSON.parseObject(request, ContractUrlRequest.class));

    }
}