package cn.caijiajia.fundcore.service.pipeline.v2.repay;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.enums.ObtainTypeEnum;
import cn.caijiajia.fundcore.service.fundcore.obtaindata.IObtainDataService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 还款体系化取数
 *
 * @Author wangjingyuan
 * @Date 2019-06-06 11:56
 * @Version 1.0
 **/
@Slf4j
@Service
public class RepayObtainDataV2Process extends AutoNameProcess<RepayTransBo> {

    @Autowired
    private IObtainDataService obtainDataService;

    /**
     * 获取还款体系化取数
     *
     * @param processContext
     * @param repayTransBo
     * @return
     */
    @Override
    protected ProcessResult doProcess(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo) {
        try {
            String bank = repayTransBo.getBank();
            List<Integer> stageNoList = repayTransBo.getStageNoList();
            Map<String, Object> params = new HashMap<>();
            params.put("uid", repayTransBo.getRepayReq().getUid());
            params.put("cardNo", repayTransBo.getRepayReq().getCardNo());
            params.put("orderNo", repayTransBo.getOrderNo());
            params.put("stageNos", stageNoList);

            JSONObject dataJson = obtainDataService.obtainData(bank, ObtainTypeEnum.REPAY, params);
            if (dataJson == null) {
                return createPausedProcessResult("还款体系化取数失败");
            }
            if (repayTransBo.getDataJson() != null) {
                repayTransBo.getDataJson().putAll(dataJson);
            } else {
                repayTransBo.setDataJson(dataJson);
            }
            JSONObject selfDataJson = obtainDataService.obtainDate(bank, ObtainTypeEnum.REPAY, params);
            if (selfDataJson != null) {
                repayTransBo.getDataJson().putAll(selfDataJson);
            }
            return createSuccessProcessResult();
        } catch (Exception e) {
            log.warn("还款体系化取数异常", e);
            return createPausedProcessResult("还款体系化取数异常");
        }
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
