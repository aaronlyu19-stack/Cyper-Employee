package cn.caijiajia.fundcore.service.fundcore.repay.check.channel;

import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 获取新网银行提前结清金额
 *
 * @Author wangjingyuan
 * @Date 2019-12-02 16:53
 * @Version 1.0
 **/
@Slf4j
@Service
@SupportBank(value = BankEnum.XWYH)
public class XwyhRepayTrialService extends CommonRepayTrialService {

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
            return null;
        }
        return getTrialAmount(stageOrder);
    }

    @Override
    public BankEnum getBank() {
        return BankEnum.XWYH;
    }
}
