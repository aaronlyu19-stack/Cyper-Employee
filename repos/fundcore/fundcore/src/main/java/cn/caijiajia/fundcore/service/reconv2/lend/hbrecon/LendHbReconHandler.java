package cn.caijiajia.fundcore.service.reconv2.lend.hbrecon;

import cn.caijiajia.bankgateway.common.constant.ReconResultStatus;
import cn.caijiajia.fundcore.bo.reconv2.StageOrderReconCondition;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundrecon.bo.reconv2.HbReconSummaryBo;
import cn.caijiajia.fundrecon.domain.fundrecon.FundReconciliationDifLog;
import cn.caijiajia.fundrecon.mapper.fundrecon.FundReconciliationDifLogMapper;
import cn.caijiajia.fundrecon.service.reconv2.hbrecon.AbstractLendHbReconHandler;
import cn.caijiajia.fundrecon.service.reconv2.listener.LendSecondReconBo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

import static cn.caijiajia.fundcore.enums.ReconDiffEnum.BANK_SINGLE_OUT;
import static cn.caijiajia.fundcore.enums.TransType.LEND;
import static cn.caijiajia.fundcore.service.fundcore.common.StageOrderService.SUCCESS_STATUS_LIST;
import static cn.caijiajia.fundcore.util.DateStyle.YYYY_MM_DD;

@Service
public class LendHbReconHandler extends AbstractLendHbReconHandler {

    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private FundReconciliationDifLogMapper difLogMapper;


    @Override
    public HbReconSummaryBo contrast(LendSecondReconBo lendSecondReconBo) {
        List<StageOrder> singleOutCountBankOrders = getSingleOutCountBank(lendSecondReconBo);
        if (!singleOutCountBankOrders.isEmpty()) {
            batchDifLog(singleOutCountBankOrders, lendSecondReconBo.getSummaryId());
        }
        return HbReconSummaryBo.builder()
                .summaryId(lendSecondReconBo.getSummaryId())
                .singleOutCountBank(singleOutCountBankOrders.size())
                .orderSumCountHb(getOrderSumCountHb(lendSecondReconBo))
                .amountHb(getAmountHb(lendSecondReconBo))
                .build();
    }

    /**
     * 将资方掉单的相关数据记录到dif_log表
     *
     * @param singleOutCountBankOrders 资方掉单数据
     * @param summaryId                summaryId
     */
    private void batchDifLog(List<StageOrder> singleOutCountBankOrders, Long summaryId) {
        for (StageOrder stageOrder : singleOutCountBankOrders) {
            FundReconciliationDifLog fundReconciliationDifLog = new FundReconciliationDifLog();
            fundReconciliationDifLog.setSummaryId(summaryId);
            fundReconciliationDifLog.setTradeType(LEND.name());
            fundReconciliationDifLog.setReconDate(new Date());
            fundReconciliationDifLog.setOrderDate(stageOrder.getBizDate());
            fundReconciliationDifLog.setChannel(stageOrder.getFund());
            fundReconciliationDifLog.setLoanReceiptNo(stageOrder.getLoanReceiptNo());
            fundReconciliationDifLog.setHbStageOrderNo(stageOrder.getStageOrderNo());
            fundReconciliationDifLog.setHbStageNo(null);
            fundReconciliationDifLog.setType(BANK_SINGLE_OUT.name());
            fundReconciliationDifLog.setAmountDifType(null);
            fundReconciliationDifLog.setReconDifAmount(null);
            fundReconciliationDifLog.setHbOriginalData(null);
            fundReconciliationDifLog.setBankOriginalData(null);
            fundReconciliationDifLog.setDifferentData(null);
            difLogMapper.insertSelective(fundReconciliationDifLog);
        }
    }

    private Long getAmountHb(LendSecondReconBo lendSecondReconBo) {
        return stageOrderService.sumByCondition(StageOrderReconCondition.builder()
                .bank(lendSecondReconBo.getBank())
                .reconDate(lendSecondReconBo.getReconOrderDate())
                .build());
    }

    /**
     * 获取数禾总条数
     *
     * @param lendSecondReconBo
     * @return
     */
    private Integer getOrderSumCountHb(LendSecondReconBo lendSecondReconBo) {
        return stageOrderService.getCountByCondition(StageOrderReconCondition.builder()
                .bank(lendSecondReconBo.getBank())
                .reconDate(lendSecondReconBo.getReconOrderDate())
                .build());
    }

    /**
     * 获取资方掉单数
     *
     * @param lendSecondReconBo
     * @return
     */
    private List<StageOrder> getSingleOutCountBank(LendSecondReconBo lendSecondReconBo) {
        return stageOrderService.getStageOrderByCondition(StageOrderReconCondition.builder()
                .bank(lendSecondReconBo.getBank())
                .reconDate(lendSecondReconBo.getReconOrderDate())
                .reconResultStatus(ReconResultStatus.UNRECON)
                .hbStatusList(SUCCESS_STATUS_LIST)
                .build());
    }

    @Override
    public boolean support(LendSecondReconBo lendSecondReconBo) {
        return true;
    }
}
