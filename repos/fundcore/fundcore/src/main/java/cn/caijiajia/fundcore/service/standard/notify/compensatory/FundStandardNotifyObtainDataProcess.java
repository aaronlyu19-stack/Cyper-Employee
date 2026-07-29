package cn.caijiajia.fundcore.service.standard.notify.compensatory;

import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.bo.log.LogPayLoad;
import cn.caijiajia.fundcore.enums.ObtainTypeEnum;
import cn.caijiajia.fundcore.service.fundcore.obtaindata.IObtainDataService;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;

import java.util.*;

/**
 * 贷后通知取数
 */
@Slf4j
@Service
public class FundStandardNotifyObtainDataProcess extends AbstractStandardBizFlowProcess<RepayTransBo> {

    @Autowired
    private IObtainDataService obtainDataService;

    @Override
    protected ProcessResult doProcessAction(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo) {
        try {
            String bank = repayTransBo.getBank();
            JSONObject selfDataJson = obtainDataService.obtainDate(bank, ObtainTypeEnum.COMPENSATORY_NOTIFY, repayTransBo);

            Optional.ofNullable(selfDataJson).ifPresent(json -> {
                if (repayTransBo.getDataJson() != null) {
                    repayTransBo.getDataJson().putAll(json);
                } else {
                    repayTransBo.setDataJson(json);
                }
            });
            return createSuccessProcessResult();
        } catch (Exception e) {
            log.warn("贷后通知体系化取数异常,bizSerial={}", repayTransBo.getBizSerial(), e);
            return createPausedProcessResult("贷后通知体系化取数异常");
        }
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
