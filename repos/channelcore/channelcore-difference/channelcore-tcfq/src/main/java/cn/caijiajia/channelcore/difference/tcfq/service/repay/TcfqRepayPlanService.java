package cn.caijiajia.channelcore.difference.tcfq.service.repay;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.difference.tcfq.constants.ActiveCode;
import cn.caijiajia.channelcore.difference.tcfq.constants.loan.LoanStatusEnum;
import cn.caijiajia.channelcore.difference.tcfq.entity.notify.TcfqLoanStatusNotify;
import cn.caijiajia.channelcore.difference.tcfq.service.web.TcfqNotifyService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


/**
 * @author wuxiaoxing
 * @date 2022/11/8 10:07
 */
@Slf4j
@Service
public class TcfqRepayPlanService {

    @Autowired
    private TcfqNotifyService tcfqNotifyService;


    public void convertLoanStatusNotify(LendOrder lendOrder) {
        TcfqLoanStatusNotify loanStatusNotify = TcfqLoanStatusNotify.builder()
                .userId(lendOrder.getCuid())
                .thirdOrderNo(lendOrder.getSerial())
                .orderStatus(LoanStatusEnum.PAY_OFF.name())
                .build();
//        tcfqNotifyService.notify("loanStatusNotify", loanStatusNotify, null, ActiveCode.LOAN_STATUS_NOTIFY.getCode());
    }

    public void convertLoanExceedNotify(LendOrder lendOrder) {
        TcfqLoanStatusNotify loanStatusNotify = TcfqLoanStatusNotify.builder()
                .userId(lendOrder.getCuid())
                .thirdOrderNo(lendOrder.getSerial())
                .orderStatus(LoanStatusEnum.EXCEED.name())
                .build();
//        tcfqNotifyService.notify("loanStatusNotify", loanStatusNotify, null, ActiveCode.LOAN_STATUS_NOTIFY.getCode());
    }

    public void convertLoanCloseNotify(LendOrder lendOrder) {
        TcfqLoanStatusNotify loanStatusNotify = TcfqLoanStatusNotify.builder()
                .userId(lendOrder.getCuid())
                .thirdOrderNo(lendOrder.getSerial())
                .orderStatus(LoanStatusEnum.CLOSE.name())
                .build();
//        tcfqNotifyService.notify("loanStatusNotify", loanStatusNotify, null, ActiveCode.LOAN_STATUS_NOTIFY.getCode());
    }

}
