package cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.repaydetail;

import cn.caijiajia.fundcore.annotation.FileGenType;
import cn.caijiajia.fundcore.enums.FileGenTypeEnum;
import cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.FileGenAndTransferFlowService;
import cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.repaydetail.resolve.DefaultRepayDetailResolveService;
import cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.repaydetail.resolve.IRepayDetailResolveService;
import cn.caijiajia.fundcore.util.ServiceSupportUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * 还款明细文件
 * <p>
 * Created by huangshimin on 2019-07-19.
 */
@Slf4j
@Service
@FileGenType(value = FileGenTypeEnum.REPAYDETAIL)
public class RepayDetailGenAndTransferService extends FileGenAndTransferFlowService {

    @Autowired
    private DefaultRepayDetailResolveService defaultService;
    @Autowired
    private List<IRepayDetailResolveService> services;

    /**
     * 查询需要生成的还款计划，只能包含到期还款的和提前结清的
     *
     * @param bank
     * @param execDt
     * @return
     */
    @Override
    public List<String> getGenInfos(String bank, Date execDt) {
        return ServiceSupportUtils.getAnalysisService(services, BankEnum.valueOf(bank), defaultService).getStagePlans(execDt);
    }

}
