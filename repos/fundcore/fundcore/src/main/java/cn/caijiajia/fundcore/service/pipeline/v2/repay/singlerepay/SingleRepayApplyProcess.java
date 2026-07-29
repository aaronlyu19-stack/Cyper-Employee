package cn.caijiajia.fundcore.service.pipeline.v2.repay.singlerepay;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 单期还款申请，用去针对资方单期还款和结清是不同接口的情况
 *
 * Created by huangshimin on 2020-08-17.
 */
@Slf4j
@Service
public class SingleRepayApplyProcess extends AutoNameProcess<RepayTransBo> {
    @Override
    protected ProcessResult doProcess(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo) {

        if (repayTransBo.getDataJson() == null) {
            repayTransBo.setDataJson(new JSONObject());
        }

        String reqStr = JSONObject.toJSONString(repayTransBo);

        // 一般申请过后直接去查询结果
        RepayResult repayResult = fundGatewayAdaptor.sendMsg(repayTransBo.getBank(), TransCodeEnum.SINGLE_REPAY_APPLY, reqStr, RepayResult.class);
        return createSuccessProcessResult();
    }
}
