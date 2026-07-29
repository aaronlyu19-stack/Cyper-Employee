package cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.claim;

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
 * Created by wangzhiwei on 2019/11/13.
 */
@Slf4j
@Service
@FileGenType(value = FileGenTypeEnum.CLAIM)
public class ClaimFileGenAndTransferService extends FileGenAndTransferFlowService {

    @Autowired
    private List<IClaimFileResolveService> iClaimFileResolveServices;
    @Autowired
    private DefaultClaimFileResolveService defaultClaimFileResolveService;


    @Override
    public List<String> getGenInfos(String bank, Date execDt) {
        IClaimFileResolveService analysisService = ServiceSupportUtils.getAnalysisService(iClaimFileResolveServices, BankEnum.valueOf(bank), defaultClaimFileResolveService);

        return analysisService.getClaimFilePlan(bank, execDt);
    }
}
