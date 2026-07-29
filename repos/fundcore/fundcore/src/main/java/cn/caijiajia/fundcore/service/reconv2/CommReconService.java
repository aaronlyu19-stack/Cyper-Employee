package cn.caijiajia.fundcore.service.reconv2;

import cn.caijiajia.framework.exceptions.RepayReconBizException;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.SubLoanReceipt;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.jointloan.SubLoanReceiptService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @desc ：通用对账 服务类
 * @auth ：majc
 * @date ：2023/11/13
 **/
@Slf4j
@Service
public class CommReconService {

    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private SubLoanReceiptService subLoanReceiptService;

    /**
     * 根据借据号匹配对应的订单号
     *
     * @param transNo
     * @return
     */
    public StageOrder getStageOrder(String transNo) {
        StageOrder stageOrder = null;
        List<StageOrder> stageOrderList = stageOrderService.listByLoanReceiptNo(transNo);
        if (CollectionUtils.isEmpty(stageOrderList)) {
            stageOrderList = stageOrderService.listByTransSerial(transNo);
        }
        if (CollectionUtils.isNotEmpty(stageOrderList) && stageOrderList.size() == 1) {
            return stageOrderList.get(0);
        }
        if (CollectionUtils.isNotEmpty(stageOrderList) && stageOrderList.size() > 1) {
            List<StageOrder> filterOrder = stageOrderList.stream().filter(v -> v.getTransSerial().equals(transNo) || v.getLoanReceiptNo().equals(transNo)).collect(Collectors.toList());
            if (filterOrder.size() > 1) {
                log.warn("标准化对账，借据号关联了多笔订单,transNo:{}", transNo);
                throw new RuntimeException("标准化对账，借据号关联了多笔订单");
            }
            stageOrder = filterOrder.get(0);
        }
        if (stageOrder == null) {
            stageOrder = stageOrderService.getStageOrderByStageOrderNo(transNo);
        }

        if (stageOrder == null) {
            throw new RepayReconBizException("标准化还款对账，无对应订单数据");
        }

        return stageOrder;
    }

    /**
     * 根据子资方和子借据号获取对应的子借据订单
     * @param subAssetId     子资金包
     * @param loanReceiptNo  子借据号
     * @return SubLoanReceipt
     */
    public SubLoanReceipt  getSubLoanReceipt(String subAssetId, String loanReceiptNo) {
        SubLoanReceipt subLoanReceipt = subLoanReceiptService.querySubLoanReceiptByReceiptNo(subAssetId, loanReceiptNo);
        if (subLoanReceipt == null) {
            throw new RepayReconBizException("标准化联合贷还款对账，无对应订单数据" + loanReceiptNo);
        }

        return subLoanReceipt;
    }


}
