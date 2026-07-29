package cn.caijiajia.fundcore.service.pipeline.bindcard;

import cn.caijiajia.bankgateway.common.constant.ValidationLogStatus;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.domain.Bank2Account;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.Bank2AcctService;
import cn.caijiajia.fundcore.service.fundcore.common.ValidationLogService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import org.springframework.beans.factory.annotation.Autowired;

public class UpdateValidationLogStatusByAcct extends AutoNameProcess<LendTransBo>{
    @Autowired
    private ValidationLogService validationLogService;
    @Autowired
    private Bank2AcctService bank2AcctService;
    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> context, LendTransBo requestParam) {
        Bank2Account bank2AccountByUid = bank2AcctService.getBank2AccountByUid(requestParam.getLendForm().getUid());
        if(bank2AccountByUid!=null){
            ValidationLogStatus convert = convert(bank2AccountByUid);
            if(convert!=null){
                validationLogService.updateValidationLogStatus(bank2AccountByUid.getUid(),bank2AccountByUid.getMessage(),convert);
            }
        }
        return next();
    }

    private ValidationLogStatus convert(Bank2Account bank2AccountByUid){
        StatusEnum statusEnum = StatusEnum.valueOf(bank2AccountByUid.getStatus());
        switch (statusEnum){
            case SUCCESS:
                return ValidationLogStatus.SUCCESS;
            case FAIL:
                return ValidationLogStatus.FAILED;
            default:
                return null;
        }
    }
}
