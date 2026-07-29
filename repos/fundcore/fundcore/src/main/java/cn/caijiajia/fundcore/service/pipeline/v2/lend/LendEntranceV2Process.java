package cn.caijiajia.fundcore.service.pipeline.v2.lend;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.service.fundcore.lend.lendentrance.LendEntranceService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.fundcore.util.ServiceSupportUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 放款业务入口(主要用于放款前的一些处理)
 **/
@Slf4j
@Component
public class LendEntranceV2Process extends AutoNameProcess<LendTransBo> {

    @Autowired
    private List<LendEntranceService> lendEntranceServices;

    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> context,
                                      LendTransBo lendTransBo) {
        List<LendEntranceService> services = ServiceSupportUtils.getServices(lendEntranceServices, BankEnum.valueOf(lendTransBo.getLendForm().getBank()));
        services.forEach(service -> service.handle(lendTransBo));
        return ProcessResult.builder()
                .processExecStatus(BizFlowStatus.SUCCESS).build();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
