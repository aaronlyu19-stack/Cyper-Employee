package cn.caijiajia.fundcore.service.pipeline.v2.bindcard;

import cn.caijiajia.bankgateway.common.bo.ConfirmBindCardReq;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.BindCardBo;
import cn.caijiajia.fundcore.bo.common.ConfirmBindCardResult;
import cn.caijiajia.fundcore.domain.ValidationLog;
import cn.caijiajia.fundcore.service.fundcore.bindcard.BindCardService;
import cn.caijiajia.fundcore.service.fundcore.common.ValidationLogService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 绑卡结果保存
 *
 * @Author wangjingyuan
 * @Date 2019-10-26 17:24
 * @Version 1.0
 **/
@Slf4j
@Service
public class BindCardResultStoreProcess extends AutoNameProcess<BindCardBo> {

    @Autowired
    private ValidationLogService validationLogService;
    @Autowired
    private BindCardService bindCardService;

    @Override
    protected ProcessResult doProcess(ProcessContext<BindCardBo> processContext, BindCardBo bindCardBo) {
        try {
            ConfirmBindCardReq confirmBindCardReq = bindCardBo.getConfirmBindCardReq();
            ValidationLog vLog = validationLogService.queryValidationLog(confirmBindCardReq.getUid(), confirmBindCardReq.getCardNo());
            ConfirmBindCardResult result = bindCardBo.getConfirmBindCardResult();
            bindCardBo.setConfirmBindCardResp(bindCardService.buildConfirmBindCardResp(processContext.getBizSerial(), result, vLog));
            return next();
        } catch (Exception e) {
            log.warn("更新绑卡结果失败", e);
            return pause("更新绑卡结果失败");
        }
    }
}
