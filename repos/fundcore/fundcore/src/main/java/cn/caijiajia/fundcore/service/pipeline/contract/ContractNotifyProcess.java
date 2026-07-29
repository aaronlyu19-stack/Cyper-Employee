package cn.caijiajia.fundcore.service.pipeline.contract;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.ContractNotifyResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.contract.notify.IContractNotifyService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 合同上传完成通知process
 *
 * @Author wangjingyuan
 * @Date 2019-06-10 12:00
 * @Version 1.0
 **/
@Slf4j
@Service
public class ContractNotifyProcess extends AutoNameProcess<LendTransBo> {

    @Autowired
    private IContractNotifyService contractNotifyService;

    /**
     * 合同通知
     *
     * @param context
     * @param lendTransBo
     * @return
     */
    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> context, LendTransBo lendTransBo) {
        try {
            List<String> contractNames = lendTransBo.getContractNames();
            if (CollectionUtils.isNotEmpty(contractNames)) {

                ContractNotifyResult result = contractNotifyService.notify(lendTransBo, contractNames.get(0));

                if (result != null && result.getStatus() == StatusEnum.SUCCESS) {
                    return createSuccessProcessResult();
                }
                return createPausedProcessResult("合同通知失败");
            } else {
                log.info("无上传合同通知");
                return createSuccessProcessResult();
            }
        } catch (
                Exception e) {
            log.warn("合同通知失败", e);
            return createPausedProcessResult("合同通知失败");
        }
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
