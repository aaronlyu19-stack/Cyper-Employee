package cn.caijiajia.fundcore.service.fundcore.repay.check.channel;

import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

import static cn.caijiajia.fundcore.constant.ErrorResponse.REPAY_ERROR_CODE;
import static cn.caijiajia.fundcore.constant.ErrorResponse.REPAY_ERROR_MSG;

/**
 * 兴业消金提前结清试算
 */
@Slf4j
@Service
@SupportBank(value = BankEnum.XYXJ)
public class XyxjRepayTrialService extends CommonRepayTrialService {

    @Autowired
    private StageOrderService stageOrderService;

    /**
     * 获取还款金额
     *
     * @param stageOrderNo
     * @return
     */
    @Override
    public Integer getRepayTrial(String stageOrderNo) {
        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(stageOrderNo);
        if (null == stageOrder) {
            log.info("试算根据订单号，未找到订单信息{}", stageOrderNo);
            return null;
        }
        if(getTrialAmount(stageOrder) == null){
            throw new CjjClientException(REPAY_ERROR_CODE, REPAY_ERROR_MSG);
        }
        return new BigDecimal(getTrialAmount(stageOrder)).divide(new BigDecimal(100)).intValue();
    }

    @Override
    public BankEnum getBank() {
        return BankEnum.XYXJ;
    }
}
