package cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.custinfo;

import cn.caijiajia.fundcore.annotation.FileGenType;
import cn.caijiajia.fundcore.enums.FileGenTypeEnum;
import cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.FileGenAndTransferFlowService;
import cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.custinfo.resolve.DefaultCustInfoFileResolveService;
import cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.custinfo.resolve.ICustInfoFileResolveService;
import cn.caijiajia.fundcore.util.ServiceSupportUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * 客户信息文件
 *
 * Created by huangshimin on 2019-11-21.
 */
@Slf4j
@Service
@FileGenType(value = FileGenTypeEnum.CUSTINFO)
public class CustInfoFileGenAndTransferService extends FileGenAndTransferFlowService {

    @Autowired
    private DefaultCustInfoFileResolveService defaultService;
    @Autowired
    private List<ICustInfoFileResolveService> services;

    @Override
    public List<String> getGenInfos(String bank, Date execDt) {
        return ServiceSupportUtils.getAnalysisService(services, BankEnum.valueOf(bank), defaultService).getCustInfoData(execDt);
    }

    @Override
    public List<String> getGenInfosByAssetId(String bank, Date execDt,String assetId) {
        return ServiceSupportUtils.getAnalysisService(services, BankEnum.valueOf(bank), defaultService).getCustInfoDataByAssetId(execDt,assetId);
    }
}
