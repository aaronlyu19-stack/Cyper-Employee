package cn.caijiajia.fundcore.service.standard.repay;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.constant.CommonConstant;
import cn.caijiajia.fundcore.service.fundcore.common.RedisSerivce;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 *
 * @author: 黄昊
 * @date: 2026/3/12 15:39
 * @description: 动码hold单节点
 */
@Service
public class FundStandardRepayVcodeHoldProcess extends AbstractStandardBizFlowProcess<RepayTransBo> {

    @Autowired
    private RedisSerivce redisSerivce;

    @Override
    protected ProcessResult doProcessAction(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo) {

        // 查询缓存的vcode hold单标识是否存在，如果还存在，则先不放行
        String holdKey = String.format(CommonConstant.REPAY_VCODE_HOLD_KEY, repayTransBo.getBank(), repayTransBo.getBizSerial());
        String result = redisSerivce.get(holdKey);
        if (StringUtils.isNotBlank(result)) {
            return createPausedProcessResult("动码hold单中");
        }
        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
