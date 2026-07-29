package cn.caijiajia.fundcore.service.pipeline.v2.lend;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.service.fundcore.lend.quotapost.DefaultQuotaPostHandleServiceImpl;
import cn.caijiajia.fundcore.service.fundcore.lend.quotapost.QuotaPostHandleService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.fundcore.util.ServiceSupportUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 支用接口调用成功后处理
 **/
@Slf4j
@Component
public class LendQuotaSuccessPostProcess extends AutoNameProcess<LendTransBo> {

    @Autowired
    private List<QuotaPostHandleService> postHandleServices;
    @Autowired
    private DefaultQuotaPostHandleServiceImpl defaultQuotaPostHandleService;


    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> context,
                                      LendTransBo lendTransBo) {
        QuotaPostHandleService service = ServiceSupportUtils.getAnalysisService(postHandleServices, BankEnum.valueOf(lendTransBo.getLendForm().getBank()), defaultQuotaPostHandleService);
        return service.handle(lendTransBo);
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
