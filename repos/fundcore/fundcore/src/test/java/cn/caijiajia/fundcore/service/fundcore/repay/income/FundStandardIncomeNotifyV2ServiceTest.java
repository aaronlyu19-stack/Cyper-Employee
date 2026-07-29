package cn.caijiajia.fundcore.service.fundcore.repay.income;

import cn.caijiajia.bankgateway.common.bo.IncomeNotify;
import cn.caijiajia.fundcore.BaseTest;
import com.alibaba.fastjson.JSONObject;
import org.junit.Ignore;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

@Ignore
public class FundStandardIncomeNotifyV2ServiceTest extends BaseTest {

    @Autowired
    private FundStandardIncomeNotifyV2Service fundStandardIncomeNotifyV2Service;


    @Test
    public void testIncomeNotify() {

        String json = "{\n" +
                "    \"bank\": \"NCBANK\",\n" +
                "    \"bankAmount\": 0,\n" +
                "    \"bizSerial\": \"bcc7e152-1285-11ef-a48e-00163e343e79\",\n" +
                "    \"cardNo\": \"6225803400463359\",\n" +
                "    \"deductChannel\": \"ALLINPAY\",\n" +
                "    \"ext\": {\n" +
                "      \"multiShare\": false,\n" +
                "      \"online\": true,\n" +
                "      \"payFinishTime\": \"2024-05-15 06:38:27\",\n" +
                "      \"settle\": false,\n" +
                "      \"settlementSerial\": \"82064589305520739425480065330302\"\n" +
                "    },\n" +
                "    \"notifyPlans\": [\n" +
                "      {\n" +
                "        \"fee\": 0,\n" +
                "        \"feeFree\": 320,\n" +
                "        \"interest\": 0,\n" +
                "        \"interestFree\": 0,\n" +
                "        \"lateFee\": 0,\n" +
                "        \"leftAmount\": 0,\n" +
                "        \"leftFee\": 0,\n" +
                "        \"leftPrinciple\": 0,\n" +
                "        \"merchantFee\": 0,\n" +
                "        \"prepaymentFee\": 0,\n" +
                "        \"principle\": 19894,\n" +
                "        \"realRepayAmount\": 19894,\n" +
                "        \"schdFee\": 320,\n" +
                "        \"schdPrinciple\": 19894,\n" +
                "        \"schdTotalAmount\": 20214,\n" +
                "        \"schdWarrantyFee\": 0,\n" +
                "        \"stageNo\": 1,\n" +
                "        \"stageOrderNo\": \"CH202405081000012\",\n" +
                "        \"status\": \"PAY_OFF\",\n" +
                "        \"totalAmount\": 19894,\n" +
                "        \"warrantyFee\": 0\n" +
                "      }\n" +
                "    ],\n" +
                "    \"repaymentDate\": 1715755107894,\n" +
                "    \"shuheAmount\": 0,\n" +
                "    \"stageOrderNo\": \"CH202405081000012\",\n" +
                "    \"thidPartSerial\": \"354313205196610563840491\",\n" +
                "    \"uid\": \"186ec953-1da3-48ac-8f90-77e32cfbf2d1\"\n" +
                "  }";
        fundStandardIncomeNotifyV2Service.incomeNotify(JSONObject.toJavaObject(JSONObject.parseObject(json), IncomeNotify.class));


    }
}
