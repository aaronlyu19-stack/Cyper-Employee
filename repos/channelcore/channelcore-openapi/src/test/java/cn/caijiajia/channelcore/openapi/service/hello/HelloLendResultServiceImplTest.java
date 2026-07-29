package cn.caijiajia.channelcore.openapi.service.hello;

import cn.caijiajia.channelcore.config.service.notify.ConfigNotifyService;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.difference.defaults.handle.lend.LendQueryV2HandlerService;
import cn.caijiajia.channelcore.entity.config.AccessConfig;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.config.CreditConfig;
import cn.caijiajia.channelcore.entity.config.LendConfig;
import cn.caijiajia.channelcore.entity.mqdto.LendResultRabbitMqRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.ResultHandleJobParams;
import cn.caijiajia.channelcore.enums.LendOrderStatusEnum;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import com.alibaba.fastjson.JSON;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

/**
 * @author wuxiaoxing
 * @date 2024/10/17 14:17
 */
public class HelloLendResultServiceImplTest {

    @InjectMocks
    private HelloLendResultServiceImpl helloLendResultService;
    @Mock
    private ConfigsUtil configsUtil;
    @Mock
    private LendQueryV2HandlerService lendQueryV2HandlerService;
    @Mock
    private ConfigNotifyService configNotifyService;
    @Mock
    private ILendBasicService lendBasicService;

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);

        Mockito.when(lendBasicService.dealLendResult(Mockito.any()))
                .thenAnswer(e->{
                    LendOrder lendOrder = new LendOrder();
                    lendOrder.setLoanStatus(LendOrderStatusEnum.LEND_SUCCESS.name());
                    return lendOrder;
                });

        Mockito.when(lendBasicService.queryBySerialAndChannel(Mockito.any(),Mockito.any()))
                .thenAnswer(e->{
                    LendOrder lendOrder = new LendOrder();
                    lendOrder.setLoanStatus(LendOrderStatusEnum.LEND_SUCCESS.name());
                    return lendOrder;
                });

        ChannelConfig channelConfig = new ChannelConfig();
        AccessConfig accessConfig = new AccessConfig();
        accessConfig.setAccessStrategy(true);
        channelConfig.setAccessConfig(accessConfig);
        CreditConfig creditConfig = new CreditConfig();
        channelConfig.setCreditConfig(creditConfig);
        LendConfig lendConfig = new LendConfig();
        channelConfig.setLendConfig(lendConfig);
        Mockito.when(configsUtil.fetchChannelConfigGray(Mockito.anyString())).thenReturn(channelConfig);
    }

    @Test
    public void dealLendResult() {
        String request = "{\"applyTime\":1729136082094,\"assetBank\":\"HTBANK\",\"assetBankName\":\"华通银行\",\"assetProductId\":\"HTBANK\",\"assetType\":\"HEAVY_ASSET\",\"auditedOvertime\":false,\"availableLimit\":9750000,\"bizSerial\":\"d4aacf8f-f9c1-449a-a270-bccad6807edd\",\"bizType\":\"API_ASSET\",\"customerIRR\":35.99000000,\"dlLend\":false,\"extField\":{\"routeVersion\":\"V3\",\"leFlowBizSerial\":\"d4aacf8f-f9c1-449a-a270-bccad6807edd\",\"api_appen_audit_bryc_pid\":\"\",\"leFlowIdentifier\":\"LE_BF_LEND_APPLY-HEAVY_ASSET\",\"lendAuditExtendInfo\":{\"off_usr_wt_num_yy\":\"D#999\",\"AF_actionCode\":\"0\",\"risk_int_rate\":\"35.99\",\"clc_usr_iso_inn_ver\":\"D#999\",\"r_directmarketing_r_isDirectMarketingUser\":\"0\",\"compare_rate_flg\":\"\",\"antifraud_fstlon_test_flag\":\"\",\"fl_audit_result\":\"13.FL_04\",\"r_riskaccountengine_r_heavyAssetFirstCreditTime\":\"2023-02-24 11:08:52\",\"fenrun_random_flg\":\"ZY10013\",\"pricesenseLevel\":\"8\",\"hl_flg\":\"0\",\"prop_cat\":\"6\",\"rdriskScore\":\"473\",\"r_riskbizcore_r_acquisition_md5_API\":\"d7c70fa321b8d47e3f9cd3a0a564d8e9\",\"man_flg\":\"\",\"debtLevel\":\"1\",\"r_riskbizcore_r_trading_md5_API\":\"a5980ccd41de165c80c76be60c0b0f59\",\"quality_cus_level\":\"S2\",\"AF_dz_block_code\":\"\",\"cus_lab\":\"\",\"prop_cat_v2\":\"8\",\"riskLevel\":\"13\",\"antifraud_fstloan_hl_approve_flag\":\"0\",\"compare_rate_flg_blk\":\"\",\"clc_usr_adt_stg\":\"D#999\",\"customerCode\":\"\",\"zx_cus_tag\":\"\",\"r_listhub_r_rt_uid_if_dcp_re_crt\":\"0\",\"off_usr_fenrun_cus_tye\":\"\",\"r_auditcore_r_bankchannel_lv2Channel\":\"外部渠道\",\"r_mirrorexecute_r_os_typ\":\"D#999\",\"r_auditcore_r_bankchannel_lv1Channel\":\"精准营销\",\"fl_customer_label_2\":\"firstloan_1_30days\",\"fl_customer_label_1\":\"firstloan\",\"hl_as_level\":\"\",\"r_auditcore_r_bankchannel_lv3Channel\":\"数据营销_yins-p24-xcx\",\"orderLevel\":\"2\",\"fl_ast_lvl\":\"D\",\"ah_m_code\":\"0\",\"fl_stra_path_main\":\"fl_v6_path\",\"ah_g_code\":\"0\",\"lv2PreAvailableLimit\":\"180000\",\"lendBank\":\"QINNOBANK\",\"amount\":\"180000\",\"off_usr_blk_num_yy\":\"D#999\",\"fl_cmp_grp\":\"normal\",\"AF_customer_group\":\"1\",\"benifitLevel\":\"1\",\"r_listhub_r_G202110181_value\":\"D#999\",\"paybilityLevel\":\"1\",\"bl_ast_lvl\":\"\",\"ah_d_code\":\"0\",\"if_high_quality\":\"0\",\"ast_lvl\":\"D\",\"incomeLevel\":\"1\",\"hl_compare_flg\":\"0\",\"hsCode\":\"\",\"r_auditcore_r_hasPreLoanRecords\":\"false\",\"businessType\":\"CASH\",\"fl_stra_path_sub\":\"fl_c1_v6_path\"},\"applyTime\":\"2024-10-17 11:34:42\",\"lendRecordBizSerial\":\"d4aacf8f-f9c1-449a-a270-bccad6807edd\",\"discountedFeeRate\":1.7123754704402000},\"firstOrderNo\":\"AS202410171000011\",\"innerSerial\":\"3dfa243c-b891-489b-b5bb-6ae67eb09694\",\"lendAmount\":130000,\"lendAmountByYuan\":\"1300.00\",\"lendCardBankName\":\"建设银行\",\"lendCardId\":\"878c30eb-8e49-400b-905a-a8dd58fcce72\",\"lendCardTailNo\":\"2495\",\"lendFeeRate\":35.99000000,\"lendOrders\":2,\"lendResultTime\":1729136105376,\"lendSource\":\"API_HELLO\",\"lendStatus\":\"lent\",\"lendTime\":1729136082094,\"lendTransId\":\"cc52f3c5-73aa-4f0c-99b2-a3a508dffecf\",\"mq_request_id\":\"66b28f29-41ff-468d-9044-d3ec6f675e73\",\"orderNo\":\"AS202410171000011\",\"orderType\":\"NORMAL\",\"repayAmount\":\"13059\",\"repayAmountByYuan\":\"130.59\",\"repayCardId\":\"878c30eb-8e49-400b-905a-a8dd58fcce72\",\"repayCardTailNo\":\"2495\",\"repayDate\":\"2024-11-16\",\"stage\":12,\"uid\":\"1d379d3b-31aa-4557-86b5-761b993ef501\"}";
        LendResultRabbitMqRequest lendResultRabbitMqRequest = JSON.parseObject(request,LendResultRabbitMqRequest.class);
        helloLendResultService.dealLendResult(lendResultRabbitMqRequest);
    }

    @Test
    public void lendAuditResultNotify() {
        helloLendResultService.lendAuditResultNotify("","");
    }

    @Test
    public void getAndDealLendResult() {
        helloLendResultService.getAndDealLendResult(new ResultHandleJobParams());
    }
}