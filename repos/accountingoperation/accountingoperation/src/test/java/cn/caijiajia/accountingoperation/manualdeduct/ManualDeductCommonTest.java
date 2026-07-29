package cn.caijiajia.accountingoperation.manualdeduct;

import cn.caijiajia.accountingoperation.BaseTestMock;
import cn.caijiajia.accountingoperation.bizflow.manualdeduct.enjoy.EnjoyManualDeductContext;
import cn.caijiajia.accountingoperation.bo.manualdeduct.ManualDeductConfigBo;
import cn.caijiajia.accountingoperation.common.bo.CommonGraySwitchConfigBo;
import cn.caijiajia.accountingoperation.common.req.manualdeduction.ManualDeductionAresSubmitReq;
import cn.caijiajia.accountingoperation.configuration.Configs;
import cn.caijiajia.accountingoperation.service.manualdeduct.ManualDeductCommonService;
import cn.hutool.core.util.ReflectUtil;
import lombok.extern.slf4j.Slf4j;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.Spy;

/**
 * @Author: Xia Yu
 * @Description:
 * @Date:Create: in 2024/4/15 18:42
 */
@Slf4j
public class ManualDeductCommonTest  extends BaseTestMock {

    @Spy
    private ManualDeductCommonService manualDeductCommonService;

    @Mock
    private Configs configs;
    public static final String PATH = "manualDeduct";

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        configs = Mockito.mock(Configs.class);
        ReflectUtil.setFieldValue(manualDeductCommonService, "configs", configs);
    }



        /**
         * 订单、账单多卡轮询
         */
    @Test
    public void  saveAOFailManualDeductSubmitInfoTestTrue() {
        try {
            CommonGraySwitchConfigBo writeFailDataGraySwitchConfigBo = loadTestObj(PATH, "writeFailDataGraySwitchConfigBo.json", CommonGraySwitchConfigBo.class);
            CommonGraySwitchConfigBo writeFailDescribeGraySwitchConfigBo = loadTestObj(PATH, "writeFailDescribeGraySwitchConfigBo.json", CommonGraySwitchConfigBo.class);

            Mockito.when(configs.getWriteFailDataGraySwitchConfigBo()).thenReturn(writeFailDataGraySwitchConfigBo);
            Mockito.when(configs.getWriteFailDescribeGraySwitchConfigBo()).thenReturn(writeFailDescribeGraySwitchConfigBo);

            ManualDeductionAresSubmitReq manualDeductionAresSubmitReq = loadTestObj(PATH, "manualdeduct_task_order_stmt.json", ManualDeductionAresSubmitReq.class);
            manualDeductCommonService.saveAOFailManualDeductSubmitInfo(new EnjoyManualDeductContext(), "123");
        } catch (Exception e) {
            log.info("出现异常", e);
        }
    }


    /**
     * 订单、账单多卡轮询
     */
    @Test
    public void  saveAOFailManualDeductSubmitInfoTestFalseTest() {
        try {
            CommonGraySwitchConfigBo writeFailDataGraySwitchConfigBo = loadTestObj(PATH, "writeFailDataGraySwitchConfigBoFalse.json", CommonGraySwitchConfigBo.class);
            CommonGraySwitchConfigBo writeFailDescribeGraySwitchConfigBo = loadTestObj(PATH, "writeFailDescribeGraySwitchConfigBoFalse.json", CommonGraySwitchConfigBo.class);

            Mockito.when(configs.getWriteFailDataGraySwitchConfigBo()).thenReturn(writeFailDataGraySwitchConfigBo);
            Mockito.when(configs.getWriteFailDescribeGraySwitchConfigBo()).thenReturn(writeFailDescribeGraySwitchConfigBo);

            ManualDeductionAresSubmitReq manualDeductionAresSubmitReq = loadTestObj(PATH, "manualdeduct_task_order_stmt.json", ManualDeductionAresSubmitReq.class);
            manualDeductCommonService.saveAOFailManualDeductSubmitInfo(new EnjoyManualDeductContext(), "123");
        } catch (Exception e) {
            log.info("出现异常", e);
        }
    }

    /**
     * 过长错误信息返回
     */
    @Test
    public void standardErrorMsgTest() {
        String originalErrorMsg = "你123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345";
        String errorMsg = ManualDeductCommonService.standardErrorMsg(originalErrorMsg);
        ManualDeductConfigBo manualDeductConfigBo = loadTestObj(PATH, "manualDeductConfigBo.json", ManualDeductConfigBo.class);
        Mockito.when(configs.getManualDeductConfigBo()).thenReturn(manualDeductConfigBo);
        String shortMessage = manualDeductCommonService.getShortMessage(errorMsg);
        log.info("originalMsg[{}], originalLength[{}], Msg[{}], Length[{}],shortMessage[{}], shortMessageLength[{}] ",originalErrorMsg, originalErrorMsg.length(), errorMsg,errorMsg.length(), shortMessage, shortMessage.length());
        Assert.assertEquals(100, shortMessage.length());
    }




}
