package cn.caijiajia.fundcore.service.standard.repay;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.bo.log.LogPayLoad;
import cn.caijiajia.fundcore.service.fundcore.repay.pay.IRepayService;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * 还款取数
 *
 * @author liuchenglong
 * @date 2021/12/30 上午11:38
 */
@Slf4j
@Service
public class FundStandardRepayObtainDataProcess extends AbstractStandardBizFlowProcess<RepayTransBo> {

    @Autowired
    private IRepayService repayService;


    @Override
    protected ProcessResult doProcessAction(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo) {
        try {
            JSONObject dataJson = repayService.obtainDataByStrategy(repayTransBo);
            if (dataJson == null || dataJson.isEmpty()) {
                return createPausedProcessResult("还款体系化取数失败");
            }
            if (Objects.isNull(repayTransBo.getDataJson())) {
                repayTransBo.setDataJson(dataJson);
            } else {
                repayTransBo.getDataJson().putAll(dataJson);
            }
            return createSuccessProcessResult();
        } catch (Exception e) {
            log.warn("还款体系化取数异常,bizSerial={}", repayTransBo.getBizSerial(), e);
            return createPausedProcessResult("还款体系化取数异常");
        }
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
