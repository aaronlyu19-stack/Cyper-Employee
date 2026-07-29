package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.fmbank;

import cn.caijiajia.bankgateway.common.constant.ReconConstants;
import cn.caijiajia.bankgateway.common.constant.StageOrderStatus;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.LendReconService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.Map;

@Slf4j
@Service
public class FmBankLendReconService extends LendReconService {
    /**
     * 更新订单的对账状态
     *
     * @param map
     */
    @Override
    public void updateReconStatus(Map<String, Object> map) {
        // 如果订单不存在则不更新
        if (map.get(ReconConstants.STAGE_ORDER) == null) {
            return;
        }
        // 更新对账状态
        JSONObject bankData = (JSONObject) map.get(ReconConstants.BANK_DATA);
        StageOrder stageOrder = (StageOrder) map.get(ReconConstants.STAGE_ORDER);
        String loanDate = null;
        if (bankData != null && bankData.containsKey(ReconConstants.TRANS_DATE) && bankData.get(ReconConstants.TRANS_DATE) != null) {
            loanDate = bankData.getString(ReconConstants.TRANS_DATE);
        }
        StageOrder newStageOrder = new StageOrder();
        newStageOrder.setId(stageOrder.getId());
        newStageOrder.setReconState(map.get(ReconConstants.RECON_STATUS).toString());
        if (StringUtils.isNotBlank(loanDate)) {
            log.info("FmBankLendReconService stageOrderNo:{}, loanDate:{}", stageOrder.getStageOrderNo(), loanDate);
            newStageOrder.setBizDate(DateUtils.stringToDate(loanDate, DateStyle.YYYYMMDD));
        }
        // 如果订单的支付状态为未知
        if (isStageOrderStatusUnknown(stageOrder, bankData)) {
            // 如果对账文件的状态为成功，则更新状态支付状态为成功
            if (TransResultStatus.SUCCESS.name().equals(bankData.get(ReconConstants.TRANS_STATUS))) {
                newStageOrder.setHbStatus(StageOrderStatus.LENDING.toString());
                newStageOrder.setFundStatus(StageOrderStatus.LENDING.toString());
            }

            // 如果对账文件的状态为失败，则更新支付状态为失败
            if (TransResultStatus.FAILED.name().equals(bankData.get(ReconConstants.TRANS_STATUS))) {
                newStageOrder.setHbStatus(StageOrderStatus.FAILED.toString());
                newStageOrder.setFundStatus(StageOrderStatus.FAILED.toString());
            }
        }

        // 更新订单的对账状态
        stageOrderMapper.updateByPrimaryKeySelective(newStageOrder);
    }
}
