package cn.caijiajia.fundcore.service.pipeline.uniterisk;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.enums.ObtainTypeEnum;
import cn.caijiajia.fundcore.service.fundcore.obtaindata.impl.ObtainDataFlowService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/**
 * 授信体系取数
 *
 * @Author wangjingyuan
 * @Date 2019-06-06 16:42
 * @Version 1.0
 **/
@Slf4j
@Service
public class UniteRiskObtainDataProcess extends AutoNameProcess<LendTransBo> {


    @Autowired
    private ObtainDataFlowService obtainDataFlowService;

    /**
     * 授信体系化取数
     *
     * @param context
     * @param lendTransBo
     * @return
     */
    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> context, LendTransBo lendTransBo) {
        try {
            LendForm lendForm = lendTransBo.getLendForm();
            Map<String, Object> params = new HashMap<>();
            params.put("uid", lendForm.getUid());
            JSONObject dataJson = obtainDataFlowService.obtainData(lendForm.getBank(), ObtainTypeEnum.UNITE_RISK_CONTROL, params);

            if (dataJson == null) {
                return createPausedProcessResult("联合风控体系化取数失败");
            }
            if (lendTransBo.getDataJson() != null) {
                lendTransBo.getDataJson().putAll(dataJson);
            } else {
                lendTransBo.setDataJson(dataJson);
            }

            return createSuccessProcessResult();
        } catch (Exception e) {
            log.warn("{}联合风控体系化取数失败", lendTransBo.getBank(), e);
            return createPausedProcessResult("联合风控体系化取数失败");
        }
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
