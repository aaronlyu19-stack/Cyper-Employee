package cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.buyback;

import cn.caijiajia.fundcore.annotation.FileGenType;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.FileGenTypeEnum;
import cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.FileGenAndTransferFlowService;
import cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.buyback.resolve.DefaultBuyBackFileResolveService;
import cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.buyback.resolve.IBuyBackFileResolveService;
import cn.caijiajia.fundcore.util.ServiceSupportUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

import static java.util.stream.Collectors.toList;

/**
 * 回购文件
 * Created by huangshimin on 2020-02-17.
 */
@Slf4j
@Service
@FileGenType(value = FileGenTypeEnum.BUYBACKFILE)
public class BuyBackFileFenAndTransferService extends FileGenAndTransferFlowService {


    @Autowired
    private DefaultBuyBackFileResolveService defaultBuyBackFileResolveService;

    @Autowired
    private List<IBuyBackFileResolveService> buyBackFileResolveServices;

    @Override
    public List<String> getGenInfos(String bank, Date execDt) {
        IBuyBackFileResolveService service = ServiceSupportUtils.getAnalysisService(buyBackFileResolveServices, BankEnum.valueOf(bank), defaultBuyBackFileResolveService);

        return service.getBuyBackPlans(bank, execDt);
    }
}
