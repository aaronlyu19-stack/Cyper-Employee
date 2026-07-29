package cn.caijiajia.channelcore.openapi.mq.hello;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendOrderExtWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrderExt;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.entity.mqdto.LendResultRabbitMqRequest;
import cn.caijiajia.channelcore.service.common.bizflow.BizFlowExeService;
import cn.caijiajia.channelcore.service.common.user.IUserService;
import com.alibaba.fastjson.JSON;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

/**
 * @author wuxiaoxing
 * @date 2024/9/2 18:35
 */
public class HelloLendResultRabbitMqHandlerTest {

    @InjectMocks
    private HelloLendResultRabbitMqHandler handler;

    @Mock
    private IUserService userService;
    @Mock
    private BizFlowExeService bizFlowExeService;
    @Mock
    private LendOrderExtWrapMapper lendOrderExtWrapMapper;

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void verifyParameter() {
        Mockito.when(userService.queryByUid(Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    return new UserInfo();
                });
        String str = "{\"orderType\":\"NORMAL\",\"riskTeFlag\":\"0\",\"fundCostIntRate\":null,\"startMonth\":null,\"lenderAuthorizedAgent\":null,\"idNo\":\"420***15\",\"repayDay\":\"30\",\"assetBank\":\"HTBANK\",\"couponAmount\":0,\"cardBank\":null,\"reducePrincipal\":null,\"registerAddr\":null,\"applyTime\":1725269227476,\"heavyToLight\":\"0\",\"newContractTemplateFlag\":null,\"lendStatus\":\"lent\",\"repayCardNo\":null,\"flashPayTailNumber\":null,\"loanStartDate\":null,\"totalWarrantyFee\":\"314.37\",\"dlLend\":false,\"assetType\":\"HEAVY_ASSET\",\"auditedOvertime\":false,\"insuFeeRate\":null,\"failedReason\":null,\"interestAprRate\":null,\"lendFeeRate\":35.99000000,\"submitBizSerial\":\"f7045f09-0cb3-4364-b9cd-c34a3b00b4a5\",\"lendOrders\":1,\"msgSender\":\"lendengine\",\"repayAmount\":\"20091\",\"lendSource\":\"API_HELLO\",\"uid\":\"6d56a230-6d50-4de2-a64e-bb45f02be592\",\"_EVENT_TRACK_ID\":\"db945e2e-b152-43e5-9a6e-c1b8a5ad7d4f\",\"contactAddr\":\"江苏省宿迁市***花园南33\",\"userEmail\":null,\"focusLoanFeeRate\":null,\"cardAfterFour\":null,\"interestRate\":null,\"product\":null,\"insuName\":null,\"warrantyStage\":12,\"trigger\":null,\"lendTime\":1725269227476,\"loanAmount\":null,\"lendResultTime\":1725272223094,\"stage\":12,\"nextRepayAmount\":null,\"loanEndDate\":null,\"lendTransId\":\"02ad0682-d68b-46bc-bfb2-1cc629b2b6da\",\"focusLoanExceedFeeRate\":\"0.10%\",\"repayCardId\":\"71622265-0fad-4316-be6e-cac8358b7486\",\"firstOrderNo\":\"AS202409021000022\",\"cardNo\":null,\"orderFeeRate\":null,\"nextRepayDateStr\":null,\"lendCardBankName\":\"交通银行\",\"lendCardId\":\"71622265-0fad-4316-be6e-cac8358b7486\",\"lendCardTailNo\":\"6379\",\"extField\":{\"routeVersion\":\"V3\",\"leFlowBizSerial\":\"f7045f09-0cb3-4364-b9cd-c34a3b00b4a5\",\"api_appen_audit_bryc_pid\":\"\",\"leFlowIdentifier\":\"LE_BF_LEND_APPLY-HEAVY_ASSET\",\"lendAuditExtendInfo\":{\"off_usr_wt_num_yy\":\"D#999\",\"AF_actionCode\":\"0\",\"risk_int_rate\":\"35.99\",\"clc_usr_iso_inn_ver\":\"D#999\",\"r_directmarketing_r_isDirectMarketingUser\":\"0\",\"compare_rate_flg\":\"\",\"antifraud_fstlon_test_flag\":\"\",\"fl_audit_result\":\"13.FL_04\",\"r_riskaccountengine_r_heavyAssetFirstCreditTime\":\"2023-02-24 11:08:52\",\"fenrun_random_flg\":\"ZY10013\",\"pricesenseLevel\":\"8\",\"hl_flg\":\"0\",\"prop_cat\":\"6\",\"rdriskScore\":\"473\",\"r_riskbizcore_r_acquisition_md5_API\":\"d7c70fa321b8d47e3f9cd3a0a564d8e9\",\"man_flg\":\"\",\"debtLevel\":\"1\",\"r_riskbizcore_r_trading_md5_API\":\"a5980ccd41de165c80c76be60c0b0f59\",\"quality_cus_level\":\"S2\",\"AF_dz_block_code\":\"\",\"cus_lab\":\"\",\"prop_cat_v2\":\"8\",\"riskLevel\":\"13\",\"antifraud_fstloan_hl_approve_flag\":\"0\",\"compare_rate_flg_blk\":\"\",\"clc_usr_adt_stg\":\"D#999\",\"customerCode\":\"\",\"zx_cus_tag\":\"\",\"r_listhub_r_rt_uid_if_dcp_re_crt\":\"0\",\"off_usr_fenrun_cus_tye\":\"\",\"r_auditcore_r_bankchannel_lv2Channel\":\"外部渠道\",\"r_mirrorexecute_r_os_typ\":\"D#999\",\"r_auditcore_r_bankchannel_lv1Channel\":\"精准营销\",\"fl_customer_label_2\":\"firstloan_1_30days\",\"fl_customer_label_1\":\"firstloan\",\"hl_as_level\":\"\",\"r_auditcore_r_bankchannel_lv3Channel\":\"数据营销_yins-p24-xcx\",\"orderLevel\":\"2\",\"fl_ast_lvl\":\"D\",\"ah_m_code\":\"0\",\"fl_stra_path_main\":\"fl_v6_path\",\"ah_g_code\":\"0\",\"lv2PreAvailableLimit\":\"180000\",\"lendBank\":\"QINNOBANK\",\"amount\":\"180000\",\"off_usr_blk_num_yy\":\"D#999\",\"fl_cmp_grp\":\"normal\",\"AF_customer_group\":\"1\",\"benifitLevel\":\"1\",\"r_listhub_r_G202110181_value\":\"D#999\",\"paybilityLevel\":\"1\",\"bl_ast_lvl\":\"\",\"ah_d_code\":\"0\",\"if_high_quality\":\"0\",\"ast_lvl\":\"D\",\"incomeLevel\":\"1\",\"hl_compare_flg\":\"0\",\"hsCode\":\"\",\"r_auditcore_r_hasPreLoanRecords\":\"false\",\"businessType\":\"CASH\",\"fl_stra_path_sub\":\"fl_c1_v6_path\"},\"applyTime\":\"2024-09-02 17:27:07\",\"lendRecordBizSerial\":\"f7045f09-0cb3-4364-b9cd-c34a3b00b4a5\",\"discountedFeeRate\":1.7123754704402000},\"newGenerateFlag\":false,\"creditAvailableLimit\":null,\"orderNo\":\"AS202409021000022\",\"userAuthorizedAgent\":null,\"repayAmountByYuan\":\"200.91\",\"startDay\":null,\"fixedMonthlyRate\":null,\"startYear\":null,\"eachPeriodPayable\":null,\"assetProductId\":\"HTBANK\",\"flashPayMerchantName\":null,\"bizTypeTag\":null,\"serviceCall\":null,\"lenderLegalRepresentative\":null,\"repayDate\":\"2024-09-30\",\"couponEffectiveType\":\"\",\"bizType\":\"API_ASSET\",\"assetBankName\":\"华通银行\",\"customerIRR\":35.99000000,\"lastLendRecordBizSerial\":\"f7045f09-0cb3-4364-b9cd-c34a3b00b4a5\",\"couponType\":null,\"applyPrincipal\":null,\"coopName\":null,\"rewardAmount\":null,\"repayCardBank\":null,\"useStep\":null,\"flashPayGoodsName\":null,\"mobile\":\"186***43\",\"signDay\":null,\"lendAmount\":200000,\"userName\":\"史翔\",\"availableLimit\":9800000,\"lendAmountByYuan\":\"2000.00\",\"flashPayTradeTime\":null,\"flashPayBankName\":null,\"lenderName\":null,\"lendType\":\"LOAN\",\"repayCardTailNo\":\"6379\"}";
        handler.verifyParameter(JSON.parseObject(str, LendResultRabbitMqRequest.class));
    }

    @Test
    public void handle() {

        Mockito.when(lendOrderExtWrapMapper.queryExtByInnerSerial(Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    LendOrderExt lendOrderExt = new LendOrderExt();
                    return lendOrderExt;
                });

        Mockito.when(lendOrderExtWrapMapper.queryExtByOrderNo(Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    LendOrderExt lendOrderExt = new LendOrderExt();
                    return lendOrderExt;
                });

        String str = "{\"orderType\":\"NORMAL\",\"riskTeFlag\":\"0\",\"fundCostIntRate\":null,\"startMonth\":null,\"lenderAuthorizedAgent\":null,\"idNo\":\"420***15\",\"repayDay\":\"30\",\"assetBank\":\"HTBANK\",\"couponAmount\":0,\"cardBank\":null,\"reducePrincipal\":null,\"registerAddr\":null,\"applyTime\":1725269227476,\"heavyToLight\":\"0\",\"newContractTemplateFlag\":null,\"lendStatus\":\"lent\",\"repayCardNo\":null,\"flashPayTailNumber\":null,\"loanStartDate\":null,\"totalWarrantyFee\":\"314.37\",\"dlLend\":false,\"assetType\":\"HEAVY_ASSET\",\"auditedOvertime\":false,\"insuFeeRate\":null,\"failedReason\":null,\"interestAprRate\":null,\"lendFeeRate\":35.99000000,\"submitBizSerial\":\"f7045f09-0cb3-4364-b9cd-c34a3b00b4a5\",\"lendOrders\":1,\"msgSender\":\"lendengine\",\"repayAmount\":\"20091\",\"lendSource\":\"API_HELLO\",\"uid\":\"6d56a230-6d50-4de2-a64e-bb45f02be592\",\"_EVENT_TRACK_ID\":\"db945e2e-b152-43e5-9a6e-c1b8a5ad7d4f\",\"contactAddr\":\"江苏省宿迁市***花园南33\",\"userEmail\":null,\"focusLoanFeeRate\":null,\"cardAfterFour\":null,\"interestRate\":null,\"product\":null,\"insuName\":null,\"warrantyStage\":12,\"trigger\":null,\"lendTime\":1725269227476,\"loanAmount\":null,\"lendResultTime\":1725272223094,\"stage\":12,\"nextRepayAmount\":null,\"loanEndDate\":null,\"lendTransId\":\"02ad0682-d68b-46bc-bfb2-1cc629b2b6da\",\"focusLoanExceedFeeRate\":\"0.10%\",\"repayCardId\":\"71622265-0fad-4316-be6e-cac8358b7486\",\"firstOrderNo\":\"AS202409021000022\",\"cardNo\":null,\"orderFeeRate\":null,\"nextRepayDateStr\":null,\"lendCardBankName\":\"交通银行\",\"lendCardId\":\"71622265-0fad-4316-be6e-cac8358b7486\",\"lendCardTailNo\":\"6379\",\"extField\":{\"routeVersion\":\"V3\",\"leFlowBizSerial\":\"f7045f09-0cb3-4364-b9cd-c34a3b00b4a5\",\"api_appen_audit_bryc_pid\":\"\",\"leFlowIdentifier\":\"LE_BF_LEND_APPLY-HEAVY_ASSET\",\"lendAuditExtendInfo\":{\"off_usr_wt_num_yy\":\"D#999\",\"AF_actionCode\":\"0\",\"risk_int_rate\":\"35.99\",\"clc_usr_iso_inn_ver\":\"D#999\",\"r_directmarketing_r_isDirectMarketingUser\":\"0\",\"compare_rate_flg\":\"\",\"antifraud_fstlon_test_flag\":\"\",\"fl_audit_result\":\"13.FL_04\",\"r_riskaccountengine_r_heavyAssetFirstCreditTime\":\"2023-02-24 11:08:52\",\"fenrun_random_flg\":\"ZY10013\",\"pricesenseLevel\":\"8\",\"hl_flg\":\"0\",\"prop_cat\":\"6\",\"rdriskScore\":\"473\",\"r_riskbizcore_r_acquisition_md5_API\":\"d7c70fa321b8d47e3f9cd3a0a564d8e9\",\"man_flg\":\"\",\"debtLevel\":\"1\",\"r_riskbizcore_r_trading_md5_API\":\"a5980ccd41de165c80c76be60c0b0f59\",\"quality_cus_level\":\"S2\",\"AF_dz_block_code\":\"\",\"cus_lab\":\"\",\"prop_cat_v2\":\"8\",\"riskLevel\":\"13\",\"antifraud_fstloan_hl_approve_flag\":\"0\",\"compare_rate_flg_blk\":\"\",\"clc_usr_adt_stg\":\"D#999\",\"customerCode\":\"\",\"zx_cus_tag\":\"\",\"r_listhub_r_rt_uid_if_dcp_re_crt\":\"0\",\"off_usr_fenrun_cus_tye\":\"\",\"r_auditcore_r_bankchannel_lv2Channel\":\"外部渠道\",\"r_mirrorexecute_r_os_typ\":\"D#999\",\"r_auditcore_r_bankchannel_lv1Channel\":\"精准营销\",\"fl_customer_label_2\":\"firstloan_1_30days\",\"fl_customer_label_1\":\"firstloan\",\"hl_as_level\":\"\",\"r_auditcore_r_bankchannel_lv3Channel\":\"数据营销_yins-p24-xcx\",\"orderLevel\":\"2\",\"fl_ast_lvl\":\"D\",\"ah_m_code\":\"0\",\"fl_stra_path_main\":\"fl_v6_path\",\"ah_g_code\":\"0\",\"lv2PreAvailableLimit\":\"180000\",\"lendBank\":\"QINNOBANK\",\"amount\":\"180000\",\"off_usr_blk_num_yy\":\"D#999\",\"fl_cmp_grp\":\"normal\",\"AF_customer_group\":\"1\",\"benifitLevel\":\"1\",\"r_listhub_r_G202110181_value\":\"D#999\",\"paybilityLevel\":\"1\",\"bl_ast_lvl\":\"\",\"ah_d_code\":\"0\",\"if_high_quality\":\"0\",\"ast_lvl\":\"D\",\"incomeLevel\":\"1\",\"hl_compare_flg\":\"0\",\"hsCode\":\"\",\"r_auditcore_r_hasPreLoanRecords\":\"false\",\"businessType\":\"CASH\",\"fl_stra_path_sub\":\"fl_c1_v6_path\"},\"applyTime\":\"2024-09-02 17:27:07\",\"lendRecordBizSerial\":\"f7045f09-0cb3-4364-b9cd-c34a3b00b4a5\",\"discountedFeeRate\":1.7123754704402000},\"newGenerateFlag\":false,\"creditAvailableLimit\":null,\"orderNo\":\"AS202409021000022\",\"userAuthorizedAgent\":null,\"repayAmountByYuan\":\"200.91\",\"startDay\":null,\"fixedMonthlyRate\":null,\"startYear\":null,\"eachPeriodPayable\":null,\"assetProductId\":\"HTBANK\",\"flashPayMerchantName\":null,\"bizTypeTag\":null,\"serviceCall\":null,\"lenderLegalRepresentative\":null,\"repayDate\":\"2024-09-30\",\"couponEffectiveType\":\"\",\"bizType\":\"API_ASSET\",\"assetBankName\":\"华通银行\",\"customerIRR\":35.99000000,\"lastLendRecordBizSerial\":\"f7045f09-0cb3-4364-b9cd-c34a3b00b4a5\",\"couponType\":null,\"applyPrincipal\":null,\"coopName\":null,\"rewardAmount\":null,\"repayCardBank\":null,\"useStep\":null,\"flashPayGoodsName\":null,\"mobile\":\"186***43\",\"signDay\":null,\"lendAmount\":200000,\"userName\":\"史翔\",\"availableLimit\":9800000,\"lendAmountByYuan\":\"2000.00\",\"flashPayTradeTime\":null,\"flashPayBankName\":null,\"lenderName\":null,\"lendType\":\"LOAN\",\"repayCardTailNo\":\"6379\"}";
        handler.handle(JSON.parseObject(str, LendResultRabbitMqRequest.class));
    }
}