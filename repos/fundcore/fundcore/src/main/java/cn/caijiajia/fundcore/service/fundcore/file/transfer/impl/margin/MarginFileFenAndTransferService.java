package cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.margin;

import cn.caijiajia.fundcore.annotation.FileGenType;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.FileGenTypeEnum;
import cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.FileGenAndTransferFlowService;
import cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.margin.resolve.DefaultMarginFileResolveService;
import cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.margin.resolve.IMarginFileResolveService;
import cn.caijiajia.fundcore.util.ServiceSupportUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

import static java.util.stream.Collectors.toList;

/**
 * 代偿文件
 * Created by huangshimin on 2020-02-17.
 */
@Slf4j
@Service
@FileGenType(value = FileGenTypeEnum.MARGINFILE)
public class MarginFileFenAndTransferService extends FileGenAndTransferFlowService {

    private static final String SPLIT_SYMBOL = "#";

    @Autowired
    private DefaultMarginFileResolveService defaultMarginFileResolveService;

    @Autowired
    private List<IMarginFileResolveService> marginFileResolveServices;

    @Override
    public List<String> getGenInfos(String bank, Date execDt) {
        IMarginFileResolveService service = ServiceSupportUtils.getAnalysisService(marginFileResolveServices, BankEnum.valueOf(bank), defaultMarginFileResolveService);

        List<StagePlan> marginPlans = service.getMarginPlans(bank, execDt);
        return marginPlans.stream().map(stagePlan ->
                stagePlan.getStageOrderNo() + SPLIT_SYMBOL + stagePlan.getStageNo())
                .collect(toList());
    }
}
