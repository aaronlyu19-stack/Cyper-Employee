package cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.repaydetail.resolve.xztrust;

import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.domain.RepayDetailLog;
import cn.caijiajia.fundcore.service.fundcore.common.RepayDetailLogService;
import cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.repaydetail.resolve.IRepayDetailResolveService;
import cn.caijiajia.loanutil.enums.BankEnum;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

import static java.util.stream.Collectors.toList;

/**
 * 西藏还款流水文件数据
 * Created by huangshimin on 2020-12-23.
 */
@Service
@SupportBank(value = BankEnum.XZTRUSTV2)
public class XzTrustRepayDetailResolveService implements IRepayDetailResolveService {

    @Autowired
    private RepayDetailLogService repayDetailLogService;


    @Override
    public List<String> getStagePlans(Date execDt) {
        List<RepayDetailLog> repayDetailLogs = repayDetailLogService.queryRepayDetailByCreatedAt(execDt);
        return repayDetailLogs.stream().map(log ->
                new StringBuilder(log.getIncomeSerial()).append("#").append(log.getStageNo()).toString())
                .collect(toList());
    }
}
