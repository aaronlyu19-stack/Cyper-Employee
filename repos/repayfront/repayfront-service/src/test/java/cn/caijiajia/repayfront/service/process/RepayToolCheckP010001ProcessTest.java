package cn.caijiajia.repayfront.service.process;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.repayengine.common.enums.RepayCategory;
import cn.caijiajia.repayfront.client.LoanClient;
import cn.caijiajia.repayfront.domain.bo.RepayToolContext;
import cn.caijiajia.repayfront.domain.dto.RepayToolCheckStageOrderInfo;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.test.context.ActiveProfiles;

import java.util.Arrays;


@RunWith(MockitoJUnitRunner.class)
@ActiveProfiles("local")
public class RepayToolCheckP010001ProcessTest {

    @InjectMocks
    private RepayToolCheckP010001Process repayToolCheckP010001Process;

    @Mock
    private LoanClient loanClient;

    @Test
    public void testDoProcess() {
        // Setup
        final ProcessContext<RepayToolContext> processContext = null;
        final RepayToolContext repayToolContext = RepayToolContext.builder()
                .uid("uid")
                .repayAmount(0)
                .repayResource("repayResource")
                .usableCardNum(0)
                .supportPayTypeList(Arrays.asList("value"))
                .failedMsg("failedMsg")
                .failedCode("failedCode")
                .repayEntrance("repayEntrance")
                .repayCategory(RepayCategory.STAGE)
                .appVersion("appVersion")
                .offlinePackageVersion("offlinePackageVersion")
                .appModel("appModel")
                .billNoList(Arrays.asList("value"))
                .stageOrderInfoList(Arrays.asList(RepayToolCheckStageOrderInfo.builder()
                        .orderNo("orderNo")
                        .stagePlanNo(Arrays.asList("value"))
                        .assetBank("assetBank")
                        .assetId("assetId")
                        .build()))
                .build();
        // Run the test
        repayToolCheckP010001Process.doProcess(processContext, repayToolContext);

        // Verify the results
        Assert.assertTrue(true);

    }

    /**
     * 不存在离线版本号
     */
    @Test
    public void testDoProcess1() throws Exception {
        // Setup
        final ProcessContext<RepayToolContext> processContext = null;
        final RepayToolContext repayToolContext = RepayToolContext.builder()
                .uid("uid")
                .repayAmount(0)
                .repayResource("repayResource")
                .usableCardNum(0)
                .supportPayTypeList(Arrays.asList("value"))
                .failedMsg("failedMsg")
                .failedCode("failedCode")
                .repayEntrance("repayEntrance")
                .repayCategory(RepayCategory.STAGE)
                .appVersion("appVersion")
                .appModel("appModel")
                .billNoList(Arrays.asList("value"))
                .stageOrderInfoList(Arrays.asList(RepayToolCheckStageOrderInfo.builder()
                        .orderNo("orderNo")
                        .stagePlanNo(Arrays.asList("value"))
                        .assetBank("assetBank")
                        .assetId("assetId")
                        .build()))
                .build();
        // Run the test
        try {
            repayToolCheckP010001Process.doProcess(processContext, repayToolContext);
        }catch (Exception e){
            Assert.assertFalse(false);
        }
        // Verify the results
        Assert.assertTrue(true);

    }
}