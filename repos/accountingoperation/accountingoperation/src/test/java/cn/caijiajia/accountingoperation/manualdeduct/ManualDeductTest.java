package cn.caijiajia.accountingoperation.manualdeduct;

import cn.caijiajia.accountingoperation.BaseTest;
import cn.caijiajia.accountingoperation.common.constants.manualdeduct.ManualDeductTaskStatus;
import cn.caijiajia.accountingoperation.common.req.manualdeduction.ManualDeductionAresSubmitReq;
import cn.caijiajia.accountingoperation.repository.ManualDeductTaskRepository;
import cn.caijiajia.accountingoperation.service.manualdeduct.ManualDeductCommonService;
import lombok.extern.slf4j.Slf4j;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static cn.caijiajia.accountingoperation.service.manualdeduct.ManualDeductCommonService.standardErrorMsg;

/**
 * @Author: Xia Yu
 * @Description:
 * @Date:Create: in 2024/4/15 18:42
 */
@Slf4j
public class ManualDeductTest extends BaseTest {

    @Autowired
    private ManualDeductCommonService manualDeductCommonService;


    @Autowired
    private ManualDeductTaskRepository manualDeductTaskRepository;

    public static final String PATH = "manualDeduct";

    /**
     * 订单、账单多卡轮询
     */
    @Test
    public void  manualDeductAresSubmitTest() {
        try {
            ManualDeductionAresSubmitReq manualDeductionAresSubmitReq = loadTestObj(PATH, "manualdeduct_task_order_stmt.json", ManualDeductionAresSubmitReq.class);
            manualDeductCommonService.manualDeductAresSubmit(manualDeductionAresSubmitReq);
        } catch (Exception e) {
            log.info("出现异常", e);
        }
    }

    /**
     * 订单、账单多卡轮询，结清
     */
    @Test
    public void  manualDeductAresSubmitATest() {
        try {
            ManualDeductionAresSubmitReq manualDeductionAresSubmitReq = loadTestObj(PATH, "manualdeduct_task_order_stmtA.json", ManualDeductionAresSubmitReq.class);
            manualDeductCommonService.manualDeductAresSubmit(manualDeductionAresSubmitReq);
        } catch (Exception e) {
            log.info("出现异常", e);
        }
    }


    /**
     * 单订单多卡轮询
     */
    @Test
    public void  manualDeductAresSubmitTest2() {
        ManualDeductionAresSubmitReq manualDeductionAresSubmitReq = loadTestObj(PATH, "manualdeduct_task_order_stmt2A.json", ManualDeductionAresSubmitReq.class);
        try {
            manualDeductCommonService.manualDeductAresSubmit(manualDeductionAresSubmitReq);
        } catch (Exception e) {
            log.info("出现异常", e);
        }
    }

    /**
     * 单订单多卡轮询,结清
     */
    @Test
    public void  manualDeductAresSubmitTestA2() {
        ManualDeductionAresSubmitReq manualDeductionAresSubmitReq = loadTestObj(PATH, "manualdeduct_task_order_stmt2.json", ManualDeductionAresSubmitReq.class);
        try {
            manualDeductCommonService.manualDeductAresSubmit(manualDeductionAresSubmitReq);
        } catch (Exception e) {
            log.info("出现异常", e);
        }
    }


    /**
     * 错误信息
     */
    @Test
    public void  manualDeductErrorMsgTest() {

        try {
            String a = "业务流执行process用户主动设置状态为ERROR，原因：{\"requestId\":\"0380c057-e6f5-4fe9-8a83-83b9ea961e67.1.2\",\"httpOutUrl\":\"http://10.2.101.254:8080/standingbook/assetLabel/queryAssetLabelList\",\"message\":\"Http client call error:No route to host (Host unreachable) .uri:http://10.2.101.254:8080/standingbook/assetLabel/queryAssetLabelList?r_a=119.136.18.1";
            String errorInfo = standardErrorMsg(a);
            manualDeductTaskRepository.updateManualDeductTaskStatus("e0e25ae1-2839-4382-860a-5fdce6ea3e5d", "432d87f7-29d9-48b9-9816-79ebefe02445", ManualDeductTaskStatus.FAILURE,null, errorInfo);

        } catch (Exception e) {
            log.info("出现异常", e);
        }
    }

}
