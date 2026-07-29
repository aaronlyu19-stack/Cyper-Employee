package cn.caijiajia.fundcore.service.pipeline.v2.repay.trial;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.enums.ObtainTypeEnum;
import cn.caijiajia.fundcore.service.fundcore.obtaindata.impl.ObtainDataFlowService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * Created by zhanghao on 2019/7/1.
 */
@Slf4j
@Component
public class RepayTrialObtainDataProcess extends AutoNameProcess<RepayTransBo> {

    @Autowired
    protected ObtainDataFlowService obtainDataFlowService;

    @Override
    protected ProcessResult doProcess(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo) {
        try {
            if (StringUtils.isBlank(repayTransBo.getOrderNo())) {
                repayTransBo.setOrderNo(repayTransBo.getRepayReq().getStagePlans().get(0).getStageOrderNo());
            }
            JSONObject data = obtainDataFlowService.obtainDate(repayTransBo.getBank(), ObtainTypeEnum.REPAY_TRAIL, repayTransBo);
            if (repayTransBo.getDataJson() != null) {
                Optional.ofNullable(data).ifPresent(dataJson -> repayTransBo.getDataJson().putAll(dataJson));
            } else {
                repayTransBo.setDataJson(data);
            }
            return createSuccessProcessResult();
        } catch (Exception e) {
            log.warn("还款试算取数异常 stageOrderNo={}", repayTransBo.getRepayReq().getOrderNo(), e);
            return createPausedProcessResult("还款试算取数异常");
        }
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
