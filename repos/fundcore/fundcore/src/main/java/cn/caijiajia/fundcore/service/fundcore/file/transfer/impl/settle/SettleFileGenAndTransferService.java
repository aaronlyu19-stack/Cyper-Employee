package cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.settle;

import cn.caijiajia.fundcore.annotation.FileGenType;
import cn.caijiajia.fundcore.enums.FileGenTypeEnum;
import cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.FileGenAndTransferFlowService;
import cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.settle.resolve.DefaultSettleFileResolveService;
import cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.settle.resolve.ISettleFileResolveService;
import cn.caijiajia.fundcore.util.ServiceSupportUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * Created by huangshimin on 2021-06-04.
 */
@Slf4j
@Service
@FileGenType(value = FileGenTypeEnum.SETTLE)
public class SettleFileGenAndTransferService extends FileGenAndTransferFlowService {

    @Autowired
    private DefaultSettleFileResolveService defaultSettleFileResolveService;

    @Autowired
    private List<ISettleFileResolveService> settleFileResolveServices;


    @Override
    public List<String> getGenInfos(String bank, Date execDt) {
        return ServiceSupportUtils.getAnalysisService(settleFileResolveServices, BankEnum.valueOf(bank), defaultSettleFileResolveService).getStageOrder(execDt);
    }
}
