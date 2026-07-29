package cn.caijiajia.fundcore.service.standard.repay.multiple_orders;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayListTransBo;
import cn.caijiajia.fundcore.bo.log.LogPayLoad;
import cn.caijiajia.fundcore.service.fundcore.repay.pay.IRepayService;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * @author huchen
 */
@Slf4j
@Service
public class FundStandardRepayListObtainDataProcess extends AbstractStandardBizFlowProcess<RepayListTransBo> {

    @Autowired
    private IRepayService repayService;
    @Override
    protected ProcessResult doProcessAction(ProcessContext<RepayListTransBo> processContext, RepayListTransBo repayListTransBo) {
        try {
            repayListTransBo.getRepayTransBoList().forEach(repayTransBo -> {
                JSONObject obtainData = repayService.obtainDataByStrategy(repayTransBo);
                if (obtainData == null || obtainData.isEmpty()) {
                    throw new CjjClientException();
                }
                repayTransBo.setDataJson(obtainData);
            });
            // repayListTransBo 也需要存一下取数的数据
            JSONObject dataJson = repayService.obtainDataByStrategy(repayListTransBo.getRepayTransBoList().get(0));
            if (dataJson == null || dataJson.isEmpty()) {
                return createPausedProcessResult("还款体系化取数失败");
            }
            if (Objects.isNull(repayListTransBo.getDataJson())) {
                repayListTransBo.setDataJson(dataJson);
            } else {
                repayListTransBo.getDataJson().putAll(dataJson);
            }
            return createSuccessProcessResult();
        } catch (Exception e) {
            log.warn("还款体系化取数异常,bizSerial={}", repayListTransBo.getBizSerial(), e);
            return createPausedProcessResult("还款体系化取数异常");
        }
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
