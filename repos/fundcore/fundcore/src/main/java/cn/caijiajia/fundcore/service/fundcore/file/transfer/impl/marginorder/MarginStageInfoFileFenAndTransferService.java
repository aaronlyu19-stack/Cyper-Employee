package cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.marginorder;

import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.annotation.FileGenType;
import cn.caijiajia.fundcore.constant.ErrorResponse;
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
 * 代偿后还款借据变更文件【订单维度】
 */
@Slf4j
@Service
@FileGenType(value = FileGenTypeEnum.MARGINORDERDETAIL)
public class MarginStageInfoFileFenAndTransferService extends FileGenAndTransferFlowService {

    @Autowired
    private List<IMarginOrderFileResolveService> marginFileResolveServices;

    @Override
    public List<String> getGenInfos(String bank, Date execDt) {
        IMarginOrderFileResolveService service = ServiceSupportUtils.getAnalysisService(marginFileResolveServices, BankEnum.valueOf(bank), null);
        if (service == null){
            throw new CjjServerException(ErrorResponse.SYSTEM_ERROR_CODE, "无相关资方实现类，请确认是否存在");
        }
        return service.getMarginOrders(execDt);
    }
}
