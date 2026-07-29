package cn.caijiajia.fundcore.service.pipeline.v2.file;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.ContractNotifyResult;
import cn.caijiajia.fundcore.bo.trans.IFileNotifyTransBo;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.common.BfFlowService;
import cn.caijiajia.fundcore.service.fundcore.contract.notify.IContractNotifyService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 文件通知Process
 *
 * @Author wangjingyuan
 * @Date 2019-07-18 16:02
 * @Version 1.0
 **/
@Slf4j
public class SyncFileNotifyProcess extends AutoNameProcess<IFileNotifyTransBo> {

    @Autowired
    private IContractNotifyService contractNotifyService;

    @Autowired
    private BfFlowService bfFlowService;

    /**
     * 文件通知
     *
     * @param context
     * @param transBo
     * @return
     */
    @Override
    protected ProcessResult doProcess(ProcessContext<IFileNotifyTransBo> context, IFileNotifyTransBo transBo) {
        try {
            String transferSeq = transBo.getFlowSerial();
            // 判断流传输是否结束
            if (bfFlowService.isFlowSuccess(transferSeq)) {
                ContractNotifyResult result = contractNotifyService.notify(transBo);
                log.info("文件通知结果：{}", JSONObject.toJSONString(result));
                if (result != null && result.getStatus() == StatusEnum.SUCCESS) {
                    return next();
                }
                return pause("文件通知失败");
            } else {
                return pause("等待文件传输完成");
            }
        } catch (Exception e) {
            log.warn("文件通知失败", e);
            return pause("文件通知失败");
        }
    }
}
