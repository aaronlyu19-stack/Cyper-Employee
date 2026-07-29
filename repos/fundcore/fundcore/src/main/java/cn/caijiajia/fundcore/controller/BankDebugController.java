package cn.caijiajia.fundcore.controller;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.StagePlanExample;
import cn.caijiajia.fundcore.infrustracture.mq.producer.OrderPayOffProducer;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.zybank.ZyBankRepayReconService;
import cn.caijiajia.fundcore.util.DateUtils;
import com.alibaba.fastjson.JSONObject;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.text.ParseException;
import java.util.Date;
import java.util.List;

/**
 * 调试控制器
 *
 * @author Zack
 * @since 2020-07-24
 */
@Api(tags = "debug controller")
@RequestMapping("/v1/debug")
@RestController
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
public class BankDebugController {

    private final OrderPayOffProducer orderPayOffProducer;
    // TODO
    private final StagePlanService stagePlanService;
    private final ZyBankRepayReconService zyBankRepayReconService;
    private final StageOrderService stageOrderService;

    /**
     * 调试发送订单结清消息
     *
     * @param orderNo
     */
    @ApiOperation("调试发送订单结清消息")
    @PostMapping("/order/payoff")
    public void orderPayOff(@RequestHeader("bank") String bank, @RequestParam("orderNo") String orderNo) {
        DbKeyThreadlocalStore.setBankThreadLocal(bank);
        StageOrder stageOrder = new StageOrder();
        stageOrder.setHbStatus(StagePlanStatusEnum.PAY_OFF.toString());
        stageOrder.setFundStatus(StagePlanStatusEnum.PAY_OFF.toString());
        stageOrderService.updateOrderByOrderNo(stageOrder, orderNo);

        StagePlanExample stagePlanExample = new StagePlanExample();
        stagePlanExample.createCriteria().andStageOrderNoEqualTo(orderNo).andFundEqualTo(bank);
        StagePlan stagePlan = new StagePlan();
        stagePlan.setHbStatus(StagePlanStatusEnum.PAY_OFF.toString());
        stagePlan.setHbRepaidTime(new Date());
        stagePlan.setFundStatus(StagePlanStatusEnum.PAY_OFF.toString());
        stagePlan.setFundRepaidTime(new Date());
        stagePlanService.updateByExampleSelective(stagePlan, stagePlanExample);
        orderPayOffProducer.sendOrderPayOffMessage(orderNo);
    }

    /**
     * 调试[中原银行]还款对账文件
     *
     * @param bank
     * @param orderDate
     * @param list
     */
    @ApiOperation("调试[中原银行]还款对账文件")
    @PostMapping("/zybank/recon/repay")
    public void zybankReconRepay(@RequestHeader("bank") String bank, @RequestHeader("orderDate") String orderDate,
                                 @RequestBody List<JSONObject> list) throws ParseException {
        DbKeyThreadlocalStore.setBankThreadLocal(bank);
        zyBankRepayReconService.reconciliation(list, DateUtils.parseDate(orderDate));
    }
}
