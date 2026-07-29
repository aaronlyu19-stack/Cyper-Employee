package cn.caijiajia.fundcore.service.standard.repay;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.CommonResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.bo.log.LogPayLoad;
import cn.caijiajia.fundcore.service.fundcore.repay.pay.impl.CommonRepayService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import cn.caijiajia.fundcore.service.standard.repay.repaysync.IRepaySynService;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

import static cn.caijiajia.fundcore.enums.StatusEnum.SUCCESS;
import static cn.caijiajia.fundcore.enums.TransCodeEnum.REPAY_SYNC;

/**
 * 还款数据同步资方
 *
 * @author huchen
 * @date 2025/11/10
 */
@Slf4j
@Service
public class FundStandardOutRepaySyncProcess  extends AbstractStandardBizFlowProcess<RepayTransBo> {

    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;
    @Autowired
    private CommonRepayService commonRepayService;
    @Autowired
    private List<IRepaySynService> repaySynServices;

    @Override
    protected ProcessResult doProcessAction(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo) {
        try {
            // 1. 查找资方个性化处理service
            IRepaySynService repaySynService = repaySynServices.stream()
                    .filter(service -> Objects.equals(service.getBank(), repayTransBo.getBank()))
                    .findFirst()
                    .orElse(null);
            // 2. 资方个性化预处理（
            if (repaySynService != null && repaySynService.preCheck(repayTransBo).isPresent()) {
                return repaySynService.preCheck(repayTransBo).get();
            }
            // 3. 通用处理逻辑
            commonRepayService.putStagePlansIfAbsent(repayTransBo);
            CommonResult repayAuditResult = fundGatewayAdaptor.sendMsg(repayTransBo.getBank(),
                    REPAY_SYNC, JSON.toJSONString(repayTransBo), CommonResult.class);
            if (repayAuditResult != null && Objects.equals(repayAuditResult.getStatus(), SUCCESS)) {
                return createSuccessProcessResult();
            }
            return createPausedProcessResult("还款数据同步未成功，等待重试");
        } catch (Exception e) {
            log.warn("还款数据同步异常，bank={},bizSerial={}", repayTransBo.getBank(), repayTransBo.getBizSerial(), e);
            return createPausedProcessResult("还款数据同步异常");
        }
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
