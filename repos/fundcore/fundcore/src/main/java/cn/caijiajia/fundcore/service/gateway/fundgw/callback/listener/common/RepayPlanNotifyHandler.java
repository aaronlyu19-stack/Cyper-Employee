package cn.caijiajia.fundcore.service.gateway.fundgw.callback.listener.common;

import cn.caijiajia.fundcore.annotation.SupportBizEnum;
import cn.caijiajia.fundcore.bo.common.RepayPlanNotifyBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.order.impl.CommonOrderQueryService;
import cn.caijiajia.fundcore.service.gateway.fundgw.callback.event.FundGwCallbackEvent;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * RepayPlanNotifyHandler
 * 还款计划回调
 * @author admin
 * @since 2025/12/11
 */
@Slf4j
@Service
@SupportBizEnum(supportBiz = BizSupportEnum.REPAY_PLAN_NOTIFY)
public class RepayPlanNotifyHandler extends DefaultFundgwCallbackHandler<RepayPlanNotifyBo> {

    @Autowired
    private CommonOrderQueryService commonOrderQueryService;

    @Autowired
    private StageOrderService stageOrderService;

    @Override
    protected String getBizSerial(FundGwCallbackEvent event, RepayPlanNotifyBo result) {
        if (Objects.isNull(result) || StringUtils.isBlank(result.getLoanReceiptNo())) {
            log.info("RepayPlanNotifyHandler.getBizSerial 回调参数为空");
            return null;
        }
        StageOrder stageOrder = stageOrderService.getStageOrderWithBLOBByLoanReceiptNo(result.getLoanReceiptNo());
        if (Objects.isNull(stageOrder)) {
            log.info("RepayPlanNotifyHandler.getBizSerial 查询订单失败 loanReceiptNo={}",  result.getLoanReceiptNo());
            return null;
        }
        commonOrderQueryService.syncBankStageOrderBo(stageOrder);
        return null;
    }

    @Override
    public JSONObject buildBody(RepayPlanNotifyBo result) {
        return null;
    }
}
