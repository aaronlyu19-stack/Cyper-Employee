package cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.totalaccount;

import cn.caijiajia.fundcore.annotation.FileGenType;
import cn.caijiajia.fundcore.enums.FileGenTypeEnum;
import cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.FileGenAndTransferFlowService;
import cn.caijiajia.fundcore.util.ServiceSupportUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * 总账文件
 */

@Slf4j
@Service
@FileGenType(value = FileGenTypeEnum.TOTALACCOUNT)
public class TotalAccountFileGenAndTransferService extends FileGenAndTransferFlowService {

    @Autowired
    private DefaultTotalAccountFileGenAndTransferService defaultTotalAccountFileGenAndTransferService;

    @Autowired
    private List<ITotalAccountResolveService> totalAccountResolveServices;
    @Override
    public List<String> getGenInfos(String bank, Date execDt) {
        ITotalAccountResolveService service = ServiceSupportUtils.getAnalysisService(totalAccountResolveServices, BankEnum.valueOf(bank), defaultTotalAccountFileGenAndTransferService);
        return service.getTotalAccountItem(bank,execDt);
    }
}
