package cn.caijiajia.fundcore.service.pipeline.v2.file;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.ContractNotifyResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.YesNoEnum;
import cn.caijiajia.fundcore.service.fundcore.contract.notify.ContractNotifyServiceFactory;
import cn.caijiajia.fundcore.service.fundcore.contract.notify.IContractNotifyService;
import cn.caijiajia.fundcore.service.fundcore.contract.transit.ContractTransitService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Optional;

/**
 * 影像文件通知接口
 *
 * @Author wangjingyuan
 * @Date 2020/11/27 6:11 下午
 * @Version 1.0
 **/
@Slf4j
public class FileTransferNotifyProcess extends AutoNameProcess<LendTransBo> {

    @Autowired
    private ContractNotifyServiceFactory contractNotifyServiceFactory;
    @Autowired
    private ContractTransitService contractTransitService;

    /**
     * 执行影像文件通知
     *
     * @param processContext
     * @param lendTransBo
     * @return
     */
    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        try {
            String bank = lendTransBo.getLendForm().getBank();
            IContractNotifyService contractNotifyService = contractNotifyServiceFactory.findConcreteService(bank);
            ContractNotifyResult notifyResult = contractNotifyService.notify(lendTransBo, lendTransBo.getContractNames());
            if (BankEnum.CITICCFC.name().equals(lendTransBo.getBank())) {
                String requestNo = Optional.ofNullable(notifyResult).map(ContractNotifyResult::getRequestNo).orElse("");
                if(StringUtils.isNotBlank(requestNo)){//中信放款阶段协议通知资方transCodeEnum = CONTRACT_NOTIFY，不返回requestNo
                    lendTransBo.getLendProcess().setCreditApplyNo(requestNo);
                }
            }
            StatusEnum statusEnum = Optional.ofNullable(notifyResult).map(ContractNotifyResult::getStatus).orElse(StatusEnum.FAIL);
            if (statusEnum == StatusEnum.FAIL) {
                return pause("文件通知失败");
            }
            //是否需要文件传输通知查询
            if(contractTransitService.needFileTransferNotifyQuery(bank)){
                processContext.addFact(DecisionInputConstant.FACT_NEED_FILE_TRANSFER_NOTIFY_QUERY, YesNoEnum.YES);
            }
            return next();
        } catch (Exception e) {
            log.warn("文件通知异常", e);
            return pause("文件通知异常");
        }
    }
}
