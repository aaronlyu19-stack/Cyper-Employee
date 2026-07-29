package cn.caijiajia.fundcore.service.standard.lend.focusloan;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.CreditPortrait;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.CreditPortraitService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.Optional;

/**
 * @author 黄士民
 * @date 2024/10/11 15:44
 */
@Slf4j
@Service
public class FundStandardXdSaveOrderNoProcess extends AbstractStandardBizFlowProcess<LendTransBo> {

    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private CreditPortraitService creditPortraitService;

    @Autowired
    private CreditInfoService creditInfoService;


    @Override
    protected ProcessResult doProcessAction(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        String orderNo = lendTransBo.getStageOrderNo();
        QuotaHandleResult lendResult = lendTransBo.getLendProcess().getLendResult();

        // 这边是根据流水号 + bank，查询订单
        StageOrder localOrder = stageOrderService.getStageOrderByOrderAndFund(orderNo, BankEnum.FOCUS_PETTY_LOAN.name());

        if (localOrder == null || StringUtils.isBlank(lendResult.getLoanNo())) {
            return createPausedProcessResult("更新本地小贷订单号失败");
        }

        // 更新小贷订单号
        updateXdLoanNo(localOrder, lendTransBo);

        return createSuccessProcessResult();
    }


    /**
     * 将FBP订单置为终态
     *
     * @param localOrder
     * @param lendTransBo
     */
    private void updateXdLoanNo(StageOrder localOrder, LendTransBo lendTransBo) {
        QuotaHandleResult lendResult = lendTransBo.getLendProcess().getLendResult();
        StageOrder order = new StageOrder();
        order.setId(localOrder.getId());
        order.setLoanReceiptNo(lendResult.getLoanNo());
        // 贷中优先取授信表的数据，授信表数据为空，再从提审表中获取
        CreditInfo creditInfo = creditInfoService.queryCreditInfo(lendTransBo.getCreditInfoCondition());
        if (creditInfo == null) {
            // 如果贷中已有授信，本次可能没有审核记录，直接拿最近一条即可
            CreditPortrait creditPortrait = creditPortraitService.queryCreditPortraitByUid(localOrder.getUid());
            Optional.ofNullable(creditPortrait).ifPresent(cp -> order.setCreditApplyNo(cp.getApplyNo()));
        } else {
            order.setCreditApplyNo(creditInfo.getRsv1());
        }

        order.setRespInfo(JSONObject.toJSONString(lendTransBo.getLendProcess()));
        stageOrderService.updateByPrimaryKeySelective(order);

    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
