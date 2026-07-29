package cn.caijiajia.fundcore.service.pipeline.v2.file;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.ContractNotifyResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.common.BfFlowService;
import cn.caijiajia.fundcore.service.fundcore.common.RedisSerivce;
import cn.caijiajia.fundcore.service.fundcore.contract.notify.ContractNotifyServiceFactory;
import cn.caijiajia.fundcore.service.fundcore.contract.notify.IContractNotifyService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Optional;

/**
 * 影像维护结果查询接口
 *
 * @Author wangjingyuan
 * @Date 2020/11/27 6:11 下午
 * @Version 1.0
 **/
@Slf4j
public class FileTransferNotifyQueryProcess extends AutoNameProcess<LendTransBo> {

    @Autowired
    private BfFlowService bfFlowService;
    @Autowired
    private ContractNotifyServiceFactory contractNotifyServiceFactory;
    @Autowired
    protected RedisSerivce redisSerivce;

    /**
     * @param processContext
     * @param lendTransBo
     * @return
     */
    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        try {
            String bank = lendTransBo.getLendForm().getBank();
            IContractNotifyService contractNotifyService = contractNotifyServiceFactory.findConcreteService(bank);
            ContractNotifyResult contractNotifyResult = contractNotifyService.notifyQuery(lendTransBo);
            StatusEnum queryStatus = Optional.ofNullable(contractNotifyResult).map(ContractNotifyResult::getStatus).orElse(StatusEnum.FAIL);
            if (queryStatus == StatusEnum.PROCESS) {
                return pause("影像文件维护结果查询未明，待重试");
            } else if (queryStatus == StatusEnum.FAIL) {
                return pause("影像文件维护结果查询失败但未超限定时间，待重试");
            }
            processContext.addFact(DecisionInputConstant.FACT_CONTRACT_NOTIFY, queryStatus);
            return next();
        } catch (Exception e) {
            log.warn("影像文件维护结果查询异常", e);
            return pause();
        }
    }
}
