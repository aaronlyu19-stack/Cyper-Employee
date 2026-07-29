package cn.caijiajia.accountingoperation.service;

import cn.caijiajia.accountingoperation.common.dto.StagePlanDto;
import cn.caijiajia.loan.common.req.order.OrderInfo;
import cn.caijiajia.loanutil.enums.BankEnum;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Date:2019/1/15
 * Time:下午3:36
 *
 * @author:lilongsheng
 */
@Service
public class RepaymentService {
    /**
     * 部分还款限制
     *
     * @param ordersInfo
     * @param stagePlanNos
     */



    /**
     * 提前还款限制
     *
     * @param bank
     * @param stagePlanList
     */
    public void checkPlansAheadRepay(String bank, List<StagePlanDto> stagePlanList) {
        // Nothing
    }
}
