package cn.caijiajia.accountingoperation.bizflow.offlinerepay;


import cn.caijiajia.accountingoperation.bizflow.BaseMyBizFlowProcess;
import cn.caijiajia.accountingoperation.bizflow.OfflineRepayReserveContext;
import cn.caijiajia.accountingoperation.service.repayreserve.SendRepaySmsMsgService;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


/**
 * <pre>
 * 发送还款短信
 * 需要带场景码
 * </pre>
 *
 * @author wangtaotao
 * @date 2021/6/30
 */
@Service("offlineRepaySmsMsgProcess")
@Slf4j
public class OfflineRepaySmsMsgProcess extends BaseMyBizFlowProcess<OfflineRepayReserveContext> {

    @Autowired
    private SendRepaySmsMsgService sendRepaySmsMsgService;

    @Override
    protected ProcessResult process(ProcessContext<OfflineRepayReserveContext> processContext,
                                    OfflineRepayReserveContext context) {
        log.info("offlineRepaySmsMsgProcess start {} ",context.getReserveNo());
        try {
            sendRepaySmsMsgService.process(context);
        } catch (Exception e) {
            e.printStackTrace();
            log.warn("预约单:{},发送短信异常 = {}", context.getReserveNo(), e.getMessage());
        }
        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return "发送还款短信";
    }


}
