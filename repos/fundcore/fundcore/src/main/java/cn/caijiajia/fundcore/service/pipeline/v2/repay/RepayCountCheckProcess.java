package cn.caijiajia.fundcore.service.pipeline.v2.repay;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.process.domain.BfProcessInfo;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.service.fundcore.common.BfFlowService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 还款申请的次数大于设定的次数，就暂停，修复了再跑，默认超出限制是50次
 * <p>
 * Created by huangshimin on 2019-08-12.
 */
@Slf4j
@Component
public class RepayCountCheckProcess extends AutoNameProcess<RepayTransBo> {

    @Autowired
    private BfFlowService bfFlowService;
    @Autowired
    private Configs configs;

    @Override
    protected ProcessResult doProcess(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo) {

        BfProcessInfo bfProcessInfo = bfFlowService.queryRepayLastBfProcess(repayTransBo.getBizSerial(), getName());
        List<String> orderNoList = configs.getFundcoreRepayCountByOrderNo().get(repayTransBo.getBank());

        if (null != bfProcessInfo
                && CollectionUtils.isNotEmpty(orderNoList)
                && orderNoList.contains(repayTransBo.getRepayReq().getOrderNo())
                && bfProcessInfo.getOrderNumber() > 50) {
            log.warn("重复发起还款超出限制:{}", JSONObject.toJSONString(repayTransBo));
            return createPausedProcessResult("Too many times of repayment, suspended processing");
        }
        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
