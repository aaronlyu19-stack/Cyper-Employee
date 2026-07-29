package cn.caijiajia.accountingoperation.job.repayreverse;

import cn.caijiajia.accountingoperation.base.BaseUnitTest;
import cn.caijiajia.accountingoperation.common.bo.repayreserve.OfflineRepayReserveInfoItem;
import cn.caijiajia.accountingoperation.common.resp.reserve.OfflineReserveRepayQueryResp;
import cn.caijiajia.accountingoperation.domain.OfflineRepayReserveProcess;
import cn.caijiajia.accountingoperation.domain.OfflineRepayReserveProcessExample;
import cn.caijiajia.accountingoperation.integration.OfflineReserveRepayClientProxy;
import cn.caijiajia.accountingoperation.integration.RangeType;
import cn.caijiajia.accountingoperation.integration.TnqBillClientProxy;
import cn.caijiajia.accountingoperation.mapper.OfflineRepayReserveProcessMapper;
import cn.caijiajia.accountingoperation.service.repayreserve.SendRepaySmsMsgService;
import cn.caijiajia.accountingoperation.util.DateUtil;
import cn.sunline.feignclient.model.tnq.TNQBillRespFeign;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import org.junit.Ignore;
import org.junit.Test;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

import static org.mockito.Matchers.any;
import static org.mockito.Matchers.anyList;
import static org.mockito.Mockito.doReturn;

/**
 * @description:
 * @author: xiajiyun
 * @createDate: 2021-07-06 4:42 下午
 */
@Ignore
public class SmsOfflineReserveRepayInfoJobTest extends BaseUnitTest {

    @Autowired
    public SmsOfflineReserveRepayInfoJob smsNoticeCoreOfflineReserveRepayInfoJob;

    @Autowired
    private SendRepaySmsMsgService sendRepaySmsMsgService;

    @Mock
    private OfflineReserveRepayClientProxy offlineReserveRepayClientProxy;

    @Autowired
    private OfflineRepayReserveProcessMapper offlineRepayReserveProcessMapper;

    @Mock
    private TnqBillClientProxy tnqBillClientProxy;


    private void mock(){
        OfflineReserveRepayQueryResp.ReserveRepayDetail offlineRepayReserveInfoItem = new OfflineReserveRepayQueryResp.ReserveRepayDetail();
        OfflineRepayReserveInfoItem offlineRepayReserveInfoItem1 = new OfflineRepayReserveInfoItem();
        offlineRepayReserveInfoItem.setReserveNo("HKYY2021070200001");
        offlineRepayReserveInfoItem.setOfflineRepayReserveInfoItem(offlineRepayReserveInfoItem1);
        offlineRepayReserveInfoItem.setOfflineRepayReserveDetailItems(Lists.newArrayList());


        offlineRepayReserveInfoItem1.setUid("1111");
        offlineRepayReserveInfoItem1.setName("222");
        offlineRepayReserveInfoItem1.setMobile("333");
        offlineRepayReserveInfoItem1.setReserveNo("HKYY2021071400018");
        offlineRepayReserveInfoItem1.setReserveChannel("444");
        offlineRepayReserveInfoItem1.setReserveDate(DateUtil.convert2Date("2021-07-05 13:00:00", DateUtil.PATTERN_ALL));
        offlineRepayReserveInfoItem1.setReserveStatus("SYNC");
        offlineRepayReserveInfoItem1.setAmount(100);
        offlineRepayReserveInfoItem1.setRepayAmount(100);
        doReturn(offlineRepayReserveInfoItem).when(offlineReserveRepayClientProxy).queryOfflineRepayReserveInfo(any(String.class));
        doReturn(null).when(offlineReserveRepayClientProxy).saveOfflineRepayReserveInfo(any(), any());
        smsNoticeCoreOfflineReserveRepayInfoJob.setOfflineReserveRepayClientProxy(offlineReserveRepayClientProxy);
    }

    public void mock2(){
        String str = "{\"loanList\":[{\"assetId\":\"JDJR\",\"bank\":\"JDJR\",\"bankCardId\":\"3eba79da-903b-4b59-bcf9-654bdde5948e\",\"billNo\":\"BT202108021000066\",\"businessType\":\"BALANCE_TRANSFER\",\"calculatorVersion\":\"ALL_IRR\",\"channel\":\"\",\"createdAt\":1627901225000,\"currBal\":33522,\"cusOrderNo\":\"316159568818266346\",\"depositBal\":0,\"exBizOrderId\":\"c8c481dd-0620-4725-8d8e-a0f3e5b15517\",\"exceedStatus\":\"M0\",\"expireDate\":1633017600000,\"fundCostIntRate\":0.09000000,\"guaranteeFee\":1848,\"interestAprRate\":0.121336129122228,\"interestRate\":0.18110000,\"interestRatePeriod\":\"Y\",\"lastPaidDate\":1622563200000,\"lendStatus\":\"LENDING\",\"loanPrin\":100000,\"loanStatus\":\"N\",\"loanTerm\":3,\"nextCycleDate\":1630425600000,\"overDueAmt\":0,\"overDueGuranteeFee\":0,\"overDueInt\":0,\"overDueLateFee\":0,\"overDueMulctFee\":0,\"overDuePen\":0,\"overDuePrin\":0,\"overDueServFee\":0,\"overDueTerm\":0,\"overDueTxnFee\":0,\"penRate\":0.00098600,\"productCd\":\"BALANCE_TRANSFER\",\"productGroupCd\":\"BT_GROUP\",\"productName\":\"余额代偿分期\",\"productSubCd\":\"BALANCE_TRANSFER_3\",\"refund\":false,\"repayMethod\":\"AI\",\"returnAmt\":0,\"returnCnt\":0,\"riskIntRate\":0.18110000,\"settleConfigs\":{\"couponEffectiveType\":\"\"},\"termList\":[{\"ageCd\":\"0\",\"bnpList\":[{\"adjAmt\":0,\"bnpName\":\"本金\",\"bnpType\":\"PRINCIPAL\",\"leftRebateAmt\":0,\"overDueAmt\":0,\"paidAmt\":33145,\"rebatedAmt\":0,\"refundAmt\":0,\"schdAmt\":33145,\"schdTotAmt\":33145,\"schdTotRebateAmt\":0,\"unpaidAmt\":0,\"wavAmt\":0},{\"adjAmt\":0,\"bnpName\":\"利息\",\"bnpType\":\"INTEREST\",\"leftRebateAmt\":0,\"overDueAmt\":0,\"paidAmt\":567,\"rebatedAmt\":0,\"refundAmt\":0,\"schdAmt\":567,\"schdTotAmt\":567,\"schdTotRebateAmt\":0,\"unpaidAmt\":0,\"wavAmt\":0},{\"adjAmt\":0,\"bnpName\":\"罚息\",\"bnpType\":\"PENALTY\",\"leftRebateAmt\":0,\"overDueAmt\":0,\"paidAmt\":0,\"rebatedAmt\":0,\"refundAmt\":0,\"schdAmt\":0,\"schdTotAmt\":0,\"schdTotRebateAmt\":0,\"unpaidAmt\":0,\"wavAmt\":0},{\"adjAmt\":0,\"bnpName\":\"复利\",\"bnpType\":\"COMPOUND\",\"leftRebateAmt\":0,\"overDueAmt\":0,\"paidAmt\":0,\"rebatedAmt\":0,\"refundAmt\":0,\"schdAmt\":0,\"schdTotAmt\":0,\"schdTotRebateAmt\":0,\"unpaidAmt\":0,\"wavAmt\":0},{\"adjAmt\":0,\"bnpName\":\"滞纳金\",\"bnpType\":\"LATE_FEE\",\"leftRebateAmt\":0,\"overDueAmt\":0,\"paidAmt\":0,\"rebatedAmt\":0,\"refundAmt\":0,\"schdAmt\":0,\"schdTotAmt\":0,\"schdTotRebateAmt\":0,\"unpaidAmt\":0,\"wavAmt\":0},{\"adjAmt\":50,\"bnpName\":\"担保费\",\"bnpType\":\"GUARANTEE_FEE\",\"leftRebateAmt\":0,\"overDueAmt\":0,\"paidAmt\":582,\"rebatedAmt\":0,\"refundAmt\":0,\"schdAmt\":582,\"schdTotAmt\":582,\"schdTotRebateAmt\":0,\"unpaidAmt\":0,\"wavAmt\":0},{\"adjAmt\":0,\"bnpName\":\"提前结清手续费\",\"bnpType\":\"ADV_SETTLE_FEE\",\"leftRebateAmt\":0,\"overDueAmt\":0,\"paidAmt\":0,\"rebatedAmt\":0,\"refundAmt\":0,\"schdAmt\":0,\"schdTotAmt\":0,\"schdTotRebateAmt\":0,\"unpaidAmt\":0,\"wavAmt\":0}],\"coupGuarFee\":0,\"coupInt\":0,\"createdAt\":1627901225000,\"deductType\":\"OFFLINE_REPAY\",\"exceedStatus\":\"M0\",\"leftRebateAmt\":0,\"overDueAmt\":0,\"paidAmt\":34294,\"paidOutDate\":1622563200000,\"paidOutTime\":1622625609000,\"payFlag\":\"N\",\"pmtDueDate\":1630425600000,\"rebatedAmt\":0,\"returnDepositBal\":0,\"schdAmt\":34294,\"schdTotRebateAmt\":0,\"termId\":\"BT2021080210000660300\",\"termNo\":\"1\",\"termStatus\":\"S\",\"updatedAt\":1627982413000,\"wavAmt\":0},{\"ageCd\":\"0\",\"bnpList\":[{\"adjAmt\":0,\"bnpName\":\"本金\",\"bnpType\":\"PRINCIPAL\",\"leftRebateAmt\":0,\"overDueAmt\":0,\"paidAmt\":33333,\"rebatedAmt\":0,\"refundAmt\":0,\"schdAmt\":33333,\"schdTotAmt\":33333,\"schdTotRebateAmt\":0,\"unpaidAmt\":0,\"wavAmt\":0},{\"adjAmt\":0,\"bnpName\":\"利息\",\"bnpType\":\"INTEREST\",\"leftRebateAmt\":0,\"overDueAmt\":0,\"paidAmt\":379,\"rebatedAmt\":0,\"refundAmt\":0,\"schdAmt\":379,\"schdTotAmt\":379,\"schdTotRebateAmt\":0,\"unpaidAmt\":0,\"wavAmt\":0},{\"adjAmt\":0,\"bnpName\":\"罚息\",\"bnpType\":\"PENALTY\",\"leftRebateAmt\":0,\"overDueAmt\":0,\"paidAmt\":0,\"rebatedAmt\":0,\"refundAmt\":0,\"schdAmt\":0,\"schdTotAmt\":0,\"schdTotRebateAmt\":0,\"unpaidAmt\":0,\"wavAmt\":0},{\"adjAmt\":0,\"bnpName\":\"复利\",\"bnpType\":\"COMPOUND\",\"leftRebateAmt\":0,\"overDueAmt\":0,\"paidAmt\":0,\"rebatedAmt\":0,\"refundAmt\":0,\"schdAmt\":0,\"schdTotAmt\":0,\"schdTotRebateAmt\":0,\"unpaidAmt\":0,\"wavAmt\":0},{\"adjAmt\":0,\"bnpName\":\"滞纳金\",\"bnpType\":\"LATE_FEE\",\"leftRebateAmt\":0,\"overDueAmt\":0,\"paidAmt\":0,\"rebatedAmt\":0,\"refundAmt\":0,\"schdAmt\":0,\"schdTotAmt\":0,\"schdTotRebateAmt\":0,\"unpaidAmt\":0,\"wavAmt\":0},{\"adjAmt\":0,\"bnpName\":\"担保费\",\"bnpType\":\"GUARANTEE_FEE\",\"leftRebateAmt\":0,\"overDueAmt\":0,\"paidAmt\":632,\"rebatedAmt\":0,\"refundAmt\":0,\"schdAmt\":632,\"schdTotAmt\":632,\"schdTotRebateAmt\":0,\"unpaidAmt\":0,\"wavAmt\":0},{\"adjAmt\":0,\"bnpName\":\"提前结清手续费\",\"bnpType\":\"ADV_SETTLE_FEE\",\"leftRebateAmt\":0,\"overDueAmt\":0,\"paidAmt\":0,\"rebatedAmt\":0,\"refundAmt\":0,\"schdAmt\":0,\"schdTotAmt\":0,\"schdTotRebateAmt\":0,\"unpaidAmt\":0,\"wavAmt\":0}],\"coupGuarFee\":0,\"coupInt\":0,\"createdAt\":1627901225000,\"deductType\":\"OFFLINE_REPAY\",\"exceedStatus\":\"M0\",\"leftRebateAmt\":0,\"overDueAmt\":0,\"paidAmt\":34344,\"paidOutDate\":1622563200000,\"paidOutTime\":1622629444000,\"payFlag\":\"N\",\"pmtDueDate\":1627747200000,\"rebatedAmt\":0,\"returnDepositBal\":0,\"schdAmt\":34344,\"schdTotRebateAmt\":0,\"termId\":\"BT2021080210000660301\",\"termNo\":\"2\",\"termStatus\":\"S\",\"updatedAt\":1627986248000,\"wavAmt\":0},{\"ageCd\":\"0\",\"bnpList\":[{\"adjAmt\":0,\"bnpName\":\"本金\",\"bnpType\":\"PRINCIPAL\",\"leftRebateAmt\":0,\"overDueAmt\":0,\"paidAmt\":0,\"rebatedAmt\":0,\"refundAmt\":0,\"schdAmt\":33522,\"schdTotAmt\":33522,\"schdTotRebateAmt\":0,\"unpaidAmt\":33522,\"wavAmt\":0},{\"adjAmt\":0,\"bnpName\":\"利息\",\"bnpType\":\"INTEREST\",\"leftRebateAmt\":0,\"overDueAmt\":0,\"paidAmt\":0,\"rebatedAmt\":0,\"refundAmt\":0,\"schdAmt\":190,\"schdTotAmt\":190,\"schdTotRebateAmt\":0,\"unpaidAmt\":190,\"wavAmt\":0},{\"adjAmt\":0,\"bnpName\":\"罚息\",\"bnpType\":\"PENALTY\",\"leftRebateAmt\":0,\"overDueAmt\":0,\"paidAmt\":0,\"rebatedAmt\":0,\"refundAmt\":0,\"schdAmt\":0,\"schdTotAmt\":0,\"schdTotRebateAmt\":0,\"unpaidAmt\":0,\"wavAmt\":0},{\"adjAmt\":0,\"bnpName\":\"复利\",\"bnpType\":\"COMPOUND\",\"leftRebateAmt\":0,\"overDueAmt\":0,\"paidAmt\":0,\"rebatedAmt\":0,\"refundAmt\":0,\"schdAmt\":0,\"schdTotAmt\":0,\"schdTotRebateAmt\":0,\"unpaidAmt\":0,\"wavAmt\":0},{\"adjAmt\":0,\"bnpName\":\"滞纳金\",\"bnpType\":\"LATE_FEE\",\"leftRebateAmt\":0,\"overDueAmt\":0,\"paidAmt\":0,\"rebatedAmt\":0,\"refundAmt\":0,\"schdAmt\":0,\"schdTotAmt\":0,\"schdTotRebateAmt\":0,\"unpaidAmt\":0,\"wavAmt\":0},{\"adjAmt\":0,\"bnpName\":\"担保费\",\"bnpType\":\"GUARANTEE_FEE\",\"leftRebateAmt\":0,\"overDueAmt\":0,\"paidAmt\":0,\"rebatedAmt\":0,\"refundAmt\":0,\"schdAmt\":634,\"schdTotAmt\":634,\"schdTotRebateAmt\":0,\"unpaidAmt\":634,\"wavAmt\":0},{\"adjAmt\":0,\"bnpName\":\"提前结清手续费\",\"bnpType\":\"ADV_SETTLE_FEE\",\"leftRebateAmt\":0,\"overDueAmt\":0,\"paidAmt\":0,\"rebatedAmt\":0,\"refundAmt\":0,\"schdAmt\":0,\"schdTotAmt\":0,\"schdTotRebateAmt\":0,\"unpaidAmt\":0,\"wavAmt\":0}],\"coupGuarFee\":0,\"coupInt\":0,\"createdAt\":1627901225000,\"exceedStatus\":\"M0\",\"leftRebateAmt\":0,\"overDueAmt\":0,\"paidAmt\":0,\"payFlag\":\"N\",\"pmtDueDate\":1633017600000,\"rebatedAmt\":0,\"returnDepositBal\":0,\"schdAmt\":34346.00,\"schdTotRebateAmt\":0,\"termId\":\"BT2021080210000660302\",\"termNo\":\"3\",\"termStatus\":\"U\",\"updatedAt\":1627901225000,\"wavAmt\":0}],\"termNo\":1,\"uid\":\"5f2c5d77-5ef7-4222-95a7-c12ce1d4b030\",\"unpaidAmt\":34346,\"upaidGuarnteeFee\":634,\"updatedAt\":1627986245000,\"withdrawAmt\":100000,\"withdrawDate\":1627833600000,\"xfrOutPrin\":33522}],\"respCode\":\"S_000\"}";
        TNQBillRespFeign tnqBillRespFeign = JSONObject.parseObject(str, TNQBillRespFeign.class);
//        doReturn(null).when(offlineReserveRepayClientProxy).saveOfflineRepayReserveInfo(any());
//        when(tnqBillClientProxy.findByUid(any(String.class), anyList(), any(RangeType.class))).thenReturn(tnqBillRespFeign);
        doReturn(tnqBillRespFeign.getLoanList()).when(tnqBillClientProxy).findByBill(anyList(), any(RangeType.class));
        sendRepaySmsMsgService.setTnqBillClientProxy(tnqBillClientProxy);
    }

    @Ignore
    @Test
    public void process() {
        mock2();
        OfflineRepayReserveInfoItem offlineRepayReserveInfoItem = new OfflineRepayReserveInfoItem();
        offlineRepayReserveInfoItem.setRepayAmount(539);
//        List<OfflineRepayReserveProcess> offlineRepayReserveProcesses = smsNoticeCoreOfflineReserveRepayInfoJob.queryNeedHandleData(null, null, 10);
        OfflineRepayReserveProcessExample example = new OfflineRepayReserveProcessExample();
        example.createCriteria().andReserveNoEqualTo("HKYY2021080300008");
        List<OfflineRepayReserveProcess> offlineRepayReserveProcesses = offlineRepayReserveProcessMapper.selectByExample(example);
        sendRepaySmsMsgService.sendSms(offlineRepayReserveProcesses.get(0), offlineRepayReserveInfoItem);
    }
}
