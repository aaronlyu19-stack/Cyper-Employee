package cn.caijiajia.channelcore.service.common.repay;

import cn.caijiajia.channelcore.dal.mybatis.model.RepayOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyLog;
import cn.caijiajia.channelcore.entity.mqdto.RepayApplyResultMsg;
import cn.caijiajia.channelcore.service.common.repay.impl.RepayBasicServiceImpl;
import cn.caijiajia.channelcore.service.common.repay.impl.RepayNoticeServiceImpl;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.test.PowerMockBaseTest;
import cn.caijiajia.repayengine.common.resp.RepayApplyResultResp;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;


public class RepaySuccessNoticeServiceImplTest extends PowerMockBaseTest {

    @InjectMocks
    private RepayNoticeServiceImpl repaySuccessNoticeService;
    @Mock
    private RepayBasicServiceImpl repayBasicService;
    @Mock
    private ConfigsUtil configsUtil;
    @Test
    public void rebackNotice() {
        Mockito.when(repayBasicService.queryByInnerSerial(Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    RepayOrder repayOrder = new RepayOrder();
                    return repayOrder;
                });
        Mockito.when(configsUtil.getChannelParam(Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    JSONObject jsonObject = new JSONObject();
                    jsonObject.put("stageList","[3,6,12]");
                    return jsonObject;
                });

        Mockito.when(configsUtil.commonInGray(Mockito.any(), Mockito.any(), Mockito.any()))
                .thenAnswer(invocationOnMock -> true);
//        RepayApplyResultResp repayApplyResultResp = JSON.parseObject("{\"bizSerial\":\"2697ea9f-c61b-4c39-9f29-a1d3acce31c5\",\"createAt\":1730205531000,\"extInfoMap\":{\"repayDeductedAmount\":\"6912\",\"assetType\":\"heavyAsset\"},\"failureAmount\":0,\"lockSerial\":\"2697ea9f-c61b-4c39-9f29-a1d3acce31c5\",\"rebackAmount\":100,\"rebackCardNo\":\"9558802022090403023\",\"rebackChannel\":\"DEBIT_CARD\",\"reduceAmount\":6912,\"repayAmount\":100200,\"repayApplyNo\":\"2697ea9f-c61b-4c39-9f29-a1d3acce31c5\",\"repayApplySplit\":false,\"repayDetailList\":[{\"deductDesc\":\"入账成功\",\"deductStatus\":\"RECORD_SUCCESS\",\"earlySettleFee\":0,\"fee\":0,\"interest\":0,\"lateFee\":0,\"orderNo\":\"AS202410281000026\",\"payChannel\":\"PAYMENT\",\"payType\":\"DEBIT_CARD\",\"principle\":16935,\"repayAmount\":16935,\"repayChannel\":\"ALLINPAY\",\"stagePlanNo\":\"AS2024102810000260605\",\"warrantyFee\":0},{\"deductDesc\":\"入账成功\",\"deductStatus\":\"RECORD_SUCCESS\",\"earlySettleFee\":0,\"fee\":0,\"interest\":0,\"lateFee\":0,\"orderNo\":\"AS202410281000026\",\"payChannel\":\"PAYMENT\",\"payType\":\"DEBIT_CARD\",\"principle\":16826,\"repayAmount\":16826,\"repayChannel\":\"ALLINPAY\",\"stagePlanNo\":\"AS2024102810000260604\",\"warrantyFee\":0},{\"deductDesc\":\"入账成功\",\"deductStatus\":\"RECORD_SUCCESS\",\"earlySettleFee\":0,\"fee\":0,\"interest\":0,\"lateFee\":0,\"orderNo\":\"AS202410281000026\",\"payChannel\":\"PAYMENT\",\"payType\":\"DEBIT_CARD\",\"principle\":16507,\"repayAmount\":16507,\"repayChannel\":\"ALLINPAY\",\"stagePlanNo\":\"AS2024102810000260601\",\"warrantyFee\":0},{\"deductDesc\":\"入账成功\",\"deductStatus\":\"RECORD_SUCCESS\",\"earlySettleFee\":67,\"fee\":43,\"interest\":0,\"lateFee\":0,\"orderNo\":\"AS202410281000026\",\"payChannel\":\"PAYMENT\",\"payType\":\"DEBIT_CARD\",\"principle\":16401,\"repayAmount\":16601,\"repayChannel\":\"ALLINPAY\",\"stagePlanNo\":\"AS2024102810000260600\",\"warrantyFee\":90},{\"deductDesc\":\"入账成功\",\"deductStatus\":\"RECORD_SUCCESS\",\"earlySettleFee\":0,\"fee\":0,\"interest\":0,\"lateFee\":0,\"orderNo\":\"AS202410281000026\",\"payChannel\":\"PAYMENT\",\"payType\":\"DEBIT_CARD\",\"principle\":16719,\"repayAmount\":16719,\"repayChannel\":\"ALLINPAY\",\"stagePlanNo\":\"AS2024102810000260603\",\"warrantyFee\":0},{\"deductDesc\":\"入账成功\",\"deductStatus\":\"RECORD_SUCCESS\",\"earlySettleFee\":0,\"fee\":0,\"interest\":0,\"lateFee\":0,\"orderNo\":\"AS202410281000026\",\"payChannel\":\"PAYMENT\",\"payType\":\"DEBIT_CARD\",\"principle\":16612,\"repayAmount\":16612,\"repayChannel\":\"ALLINPAY\",\"stagePlanNo\":\"AS2024102810000260602\",\"warrantyFee\":0}],\"repayTag\":\"\",\"repayType\":\"BY_STAGE_PLAN\",\"repayWay\":\"MANUAL_REPAY\",\"requestSource\":\"JDJQ\",\"stageOrderNoList\":[\"AS202410281000026\"],\"stagePlanItemList\":[{\"amount\":16601,\"stageOrderNo\":\"AS202410281000026\",\"stagePlanNo\":\"AS2024102810000260600\"},{\"amount\":16507,\"stageOrderNo\":\"AS202410281000026\",\"stagePlanNo\":\"AS2024102810000260601\"},{\"amount\":16612,\"stageOrderNo\":\"AS202410281000026\",\"stagePlanNo\":\"AS2024102810000260602\"},{\"amount\":16719,\"stageOrderNo\":\"AS202410281000026\",\"stagePlanNo\":\"AS2024102810000260603\"},{\"amount\":16826,\"stageOrderNo\":\"AS202410281000026\",\"stagePlanNo\":\"AS2024102810000260604\"},{\"amount\":16935,\"stageOrderNo\":\"AS202410281000026\",\"stagePlanNo\":\"AS2024102810000260605\"}],\"stagePlanNoList\":[\"AS2024102810000260600\",\"AS2024102810000260601\",\"AS2024102810000260602\",\"AS2024102810000260603\",\"AS2024102810000260604\",\"AS2024102810000260605\"],\"standardCodeList\":[],\"status\":\"SUCCESS\",\"successAmount\":100200,\"uid\":\"0da45649-e38e-496c-a12e-aa9b7ecbc3bb\",\"updateAt\":1730205610000}", RepayApplyResultResp.class);
        RepayApplyResultMsg result = JSON.parseObject("{\"bizSerial\":\"2697ea9f-c61b-4c39-9f29-a1d3acce31c5\",\"createAt\":1730205531000,\"extInfoMap\":{\"repayDeductedAmount\":\"6912\",\"assetType\":\"heavyAsset\"},\"failureAmount\":0,\"lockSerial\":\"2697ea9f-c61b-4c39-9f29-a1d3acce31c5\",\"rebackAmount\":100,\"rebackCardNo\":\"9558802022090403023\",\"rebackChannel\":\"DEBIT_CARD\",\"reduceAmount\":6912,\"repayAmount\":100200,\"repayApplyNo\":\"2697ea9f-c61b-4c39-9f29-a1d3acce31c5\",\"repayApplySplit\":false,\"repayDetailList\":[{\"deductDesc\":\"入账成功\",\"deductStatus\":\"RECORD_SUCCESS\",\"earlySettleFee\":0,\"fee\":0,\"interest\":0,\"lateFee\":0,\"orderNo\":\"AS202410281000026\",\"payChannel\":\"PAYMENT\",\"payType\":\"DEBIT_CARD\",\"principle\":16935,\"repayAmount\":16935,\"repayChannel\":\"ALLINPAY\",\"stagePlanNo\":\"AS2024102810000260605\",\"warrantyFee\":0},{\"deductDesc\":\"入账成功\",\"deductStatus\":\"RECORD_SUCCESS\",\"earlySettleFee\":0,\"fee\":0,\"interest\":0,\"lateFee\":0,\"orderNo\":\"AS202410281000026\",\"payChannel\":\"PAYMENT\",\"payType\":\"DEBIT_CARD\",\"principle\":16826,\"repayAmount\":16826,\"repayChannel\":\"ALLINPAY\",\"stagePlanNo\":\"AS2024102810000260604\",\"warrantyFee\":0},{\"deductDesc\":\"入账成功\",\"deductStatus\":\"RECORD_SUCCESS\",\"earlySettleFee\":0,\"fee\":0,\"interest\":0,\"lateFee\":0,\"orderNo\":\"AS202410281000026\",\"payChannel\":\"PAYMENT\",\"payType\":\"DEBIT_CARD\",\"principle\":16507,\"repayAmount\":16507,\"repayChannel\":\"ALLINPAY\",\"stagePlanNo\":\"AS2024102810000260601\",\"warrantyFee\":0},{\"deductDesc\":\"入账成功\",\"deductStatus\":\"RECORD_SUCCESS\",\"earlySettleFee\":67,\"fee\":43,\"interest\":0,\"lateFee\":0,\"orderNo\":\"AS202410281000026\",\"payChannel\":\"PAYMENT\",\"payType\":\"DEBIT_CARD\",\"principle\":16401,\"repayAmount\":16601,\"repayChannel\":\"ALLINPAY\",\"stagePlanNo\":\"AS2024102810000260600\",\"warrantyFee\":90},{\"deductDesc\":\"入账成功\",\"deductStatus\":\"RECORD_SUCCESS\",\"earlySettleFee\":0,\"fee\":0,\"interest\":0,\"lateFee\":0,\"orderNo\":\"AS202410281000026\",\"payChannel\":\"PAYMENT\",\"payType\":\"DEBIT_CARD\",\"principle\":16719,\"repayAmount\":16719,\"repayChannel\":\"ALLINPAY\",\"stagePlanNo\":\"AS2024102810000260603\",\"warrantyFee\":0},{\"deductDesc\":\"入账成功\",\"deductStatus\":\"RECORD_SUCCESS\",\"earlySettleFee\":0,\"fee\":0,\"interest\":0,\"lateFee\":0,\"orderNo\":\"AS202410281000026\",\"payChannel\":\"PAYMENT\",\"payType\":\"DEBIT_CARD\",\"principle\":16612,\"repayAmount\":16612,\"repayChannel\":\"ALLINPAY\",\"stagePlanNo\":\"AS2024102810000260602\",\"warrantyFee\":0}],\"repayTag\":\"\",\"repayType\":\"BY_STAGE_PLAN\",\"repayWay\":\"MANUAL_REPAY\",\"requestSource\":\"JDJQ\",\"stageOrderNoList\":[\"AS202410281000026\"],\"stagePlanItemList\":[{\"amount\":16601,\"stageOrderNo\":\"AS202410281000026\",\"stagePlanNo\":\"AS2024102810000260600\"},{\"amount\":16507,\"stageOrderNo\":\"AS202410281000026\",\"stagePlanNo\":\"AS2024102810000260601\"},{\"amount\":16612,\"stageOrderNo\":\"AS202410281000026\",\"stagePlanNo\":\"AS2024102810000260602\"},{\"amount\":16719,\"stageOrderNo\":\"AS202410281000026\",\"stagePlanNo\":\"AS2024102810000260603\"},{\"amount\":16826,\"stageOrderNo\":\"AS202410281000026\",\"stagePlanNo\":\"AS2024102810000260604\"},{\"amount\":16935,\"stageOrderNo\":\"AS202410281000026\",\"stagePlanNo\":\"AS2024102810000260605\"}],\"stagePlanNoList\":[\"AS2024102810000260600\",\"AS2024102810000260601\",\"AS2024102810000260602\",\"AS2024102810000260603\",\"AS2024102810000260604\",\"AS2024102810000260605\"],\"standardCodeList\":[],\"status\":\"SUCCESS\",\"successAmount\":100200,\"uid\":\"0da45649-e38e-496c-a12e-aa9b7ecbc3bb\",\"updateAt\":1730205610000}",RepayApplyResultMsg.class);
        repaySuccessNoticeService.rebackNotice(result);
    }
}
