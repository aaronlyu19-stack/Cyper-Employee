package cn.caijiajia.accountingoperation.consumer;

import cn.caijiajia.accountingoperation.BaseTest;
import cn.caijiajia.accountingoperation.constant.ChargeSubTypeEnum;
import cn.caijiajia.accountingoperation.constant.ChargeTypeEnum;
import cn.caijiajia.accountingoperation.constant.ChargeUpStatusEnum;
import cn.caijiajia.accountingoperation.domain.OverFlowPayment;
import cn.caijiajia.accountingoperation.job.GetBankFlowToChargeUpJob;
import cn.caijiajia.accountingoperation.job.ManualFixOfflineRepayJob;
import cn.caijiajia.accountingoperation.job.OfflineRepayAbnormalWorkOrderSupplementDataJob;
import cn.caijiajia.accountingoperation.job.RetryRepayReverseJob;
import cn.caijiajia.accountingoperation.job.standingbook.ChargeUpOutTableJob;
import cn.caijiajia.accountingoperation.job.standingbook.PushChargeTransJob;
import cn.caijiajia.accountingoperation.service.standingbook.ChargeTransManger;
import org.apache.commons.lang3.StringUtils;
import org.junit.Ignore;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;

/**
 * <pre>
 *
 * </pre>
 * Created by maxinyu on 2022-03-20.
 */
@Ignore
public class AccountingoperationConsumerTest extends BaseTest {

    @Autowired
    private AccountingoperationConsumer accountingoperationConsumer;

    @Autowired
    private RetryRepayReverseJob retryRepayReverseJob;

    @Autowired
    private GetBankFlowToChargeUpJob getBankFlowToChargeUpJob;

    @Autowired
    private ManualFixOfflineRepayJob manualFixOfflineRepayJob;

    @Autowired
    private OfflineRepayAbnormalWorkOrderSupplementDataJob offlineRepayJob;

    @Autowired
    private ChargeUpOutTableJob chargeUpOutTableJob;

    @Autowired
    private PushChargeTransJob pushChargeTransJob;

    @Autowired
    private ChargeTransManger chargeTransManger;

    public void test_REFUND() {
        String str = "{\"orderType\":\"REFUND\",\"startUid\":\"a1a814c4-d3e4-4f3c-8fb3-c2658fb9fea5\",\"orderNo\":\"FQTK-202203090001\",\"issue\":\"【56a0c785-5134-46e7-b201-01e564ca81fe】OFFLINE_REPAY_20220222_0008\",\"enterprise\":\"shuhe\",\"dataMap\":\"{\\\"WORKORDERNO\\\":\\\"OFFLINE_REPAY_20220222_0008\\\",\\\"AUDITORURL\\\":\\\"/accountingui/#/examination-approval-detail?status=STATUS_APPROVING&amp;role=auditor\\\",\\\"NEEDSUPERVISORAPPROVE\\\":\\\"no\\\",\\\"OPERATORURL\\\":\\\"/accountingui/#/examination-approval-detail?role=operator\\\"}\",\"operator\":\"罗刚\",\"startName\":\"罗刚\",\"status\":\"STATUS_APPROVED\"}";
        accountingoperationConsumer.receiveFlowplusMessage(str);
    }

    public void test_REPAY_REVERSE() {
        String str = "{\"orderType\":\"REPAY_REVERSE\",\"startUid\":\"a1a814c4-d3e4-4f3c-8fb3-c2658fb9fea5\",\"orderNo\":\"56a0c785-5134-46e7-b201-01e564ca81fe\",\"issue\":\"【56a0c785-5134-46e7-b201-01e564ca81fe】OFFLINE_REPAY_20220222_0008\",\"enterprise\":\"shuhe\",\"dataMap\":\"{\\\"WORKORDERNO\\\":\\\"OFFLINE_REPAY_20220222_0008\\\",\\\"AUDITORURL\\\":\\\"/accountingui/#/examination-approval-detail?status=STATUS_APPROVING&amp;role=auditor\\\",\\\"NEEDSUPERVISORAPPROVE\\\":\\\"no\\\",\\\"OPERATORURL\\\":\\\"/accountingui/#/examination-approval-detail?role=operator\\\"}\",\"operator\":\"罗刚\",\"startName\":\"罗刚\",\"status\":\"STATUS_APPROVED\"}";
        accountingoperationConsumer.receiveFlowplusMessage(str);
    }

    public void test_CHARGE_UP() {
        String str = "{\"orderType\":\"CHARGE_UP\",\"startUid\":\"a1a814c4-d3e4-4f3c-8fb3-c2658fb9fea5\",\"orderNo\":\"56a0c785-5134-46e7-b201-01e564ca81fe\",\"issue\":\"【56a0c785-5134-46e7-b201-01e564ca81fe】OFFLINE_REPAY_20220222_0008\",\"enterprise\":\"shuhe\",\"dataMap\":\"{\\\"WORKORDERNO\\\":\\\"OFFLINE_REPAY_20220222_0008\\\",\\\"AUDITORURL\\\":\\\"/accountingui/#/examination-approval-detail?status=STATUS_APPROVING&amp;role=auditor\\\",\\\"NEEDSUPERVISORAPPROVE\\\":\\\"no\\\",\\\"OPERATORURL\\\":\\\"/accountingui/#/examination-approval-detail?role=operator\\\"}\",\"operator\":\"罗刚\",\"startName\":\"罗刚\",\"status\":\"STATUS_APPROVED\"}";
        accountingoperationConsumer.receiveFlowplusMessage(str);
    }

    public void test_CHARGE_OFF() {
        String str = "{\"orderType\":\"CHARGE_OFF\",\"startUid\":\"a1a814c4-d3e4-4f3c-8fb3-c2658fb9fea5\",\"orderNo\":\"56a0c785-5134-46e7-b201-01e564ca81fe\",\"issue\":\"【56a0c785-5134-46e7-b201-01e564ca81fe】OFFLINE_REPAY_20220222_0008\",\"enterprise\":\"shuhe\",\"dataMap\":\"{\\\"WORKORDERNO\\\":\\\"OFFLINE_REPAY_20220222_0008\\\",\\\"AUDITORURL\\\":\\\"/accountingui/#/examination-approval-detail?status=STATUS_APPROVING&amp;role=auditor\\\",\\\"NEEDSUPERVISORAPPROVE\\\":\\\"no\\\",\\\"OPERATORURL\\\":\\\"/accountingui/#/examination-approval-detail?role=operator\\\"}\",\"operator\":\"罗刚\",\"startName\":\"罗刚\",\"status\":\"STATUS_APPROVED\"}";
        accountingoperationConsumer.receiveFlowplusMessage(str);
    }

    public void test_retryRepayReverseJob() {
        String workOrderNos = "";
        retryRepayReverseJob.execute(workOrderNos);
    }

    public void test_getBankFlowToChargeUpJob() {
        String externalData = "";
        getBankFlowToChargeUpJob.execute(externalData);
    }

    public void test_manualFixOfflineRepayJob() {
        String workNos = "";
        manualFixOfflineRepayJob.execute(workNos);
    }

    public void test_offlineRepayJob() {
        String externalData = "";
        offlineRepayJob.execute(externalData);
    }

    /** 转收入 */
    @Test
    public void test_chargeUpOutTableJob() {
        chargeUpOutTableJob.execute("");
    }

    /** 推送台帐挂销账纪录job */
    @Test
    public void test_pushChargeTransJob() {
        pushChargeTransJob.execute("");
    }

    @Test
    public void test_insert() {
        OverFlowPayment newRecord = new OverFlowPayment();
        newRecord.setStatus(ChargeUpStatusEnum.CHARGING_UP.name());
        newRecord.setWorkNo("OFFLINE_REPAY_20220215_0002");
        newRecord.setEnterAmount(50000);
        newRecord.setOverFlowAmount(50000);
        newRecord.setChargeOffDate(new Date());
        newRecord.setChargeOffId(StringUtils.EMPTY);
        newRecord.setChannel("");
        newRecord.setReincomeFlag(true);
        newRecord.setReincomeAmount(5000000);
        newRecord.setTransAmount(5000000);
        newRecord.setBankSerial("K202003050015");
        newRecord.setPaymentAccount("6214852118831111");
        newRecord.setPaymentName("李四");
        String chargeType = ChargeTypeEnum.CHARGE_UP.name();
        String chargeSubType = ChargeSubTypeEnum.MANUAL_CHARGE_OFF_WORK.name();
        Integer reIncomeFlag = 0;
        Integer chargeAmt = 100;
        chargeTransManger.buildChargeTransLog(newRecord,chargeType,chargeSubType,reIncomeFlag,chargeAmt);
    }
}
