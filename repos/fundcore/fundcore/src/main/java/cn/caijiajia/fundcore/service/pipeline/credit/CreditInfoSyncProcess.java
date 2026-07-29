package cn.caijiajia.fundcore.service.pipeline.credit;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.fundcore.bo.common.CreditAccountResult;
import cn.caijiajia.fundcore.bo.common.CreditRealAccountResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @Auhtor wuhongwei
 * @Date 2021/11/8
 */
@Slf4j
@Component
public class CreditInfoSyncProcess extends AutoNameProcess<LendTransBo> {
    @Autowired
    private CreditInfoService creditInfoService;

    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        log.info("授信信息同步Process同步额度信息：{}", JSONObject.toJSONString(lendTransBo));
        JSONObject jsonObject = lendTransBo.getDataJson();
        CreditRealAccountResult result = JSONObject.parseObject(JSON.toJSONString(jsonObject), CreditRealAccountResult.class);
        if (result != null && StatusEnum.SUCCESS == result.getStatus()){
            creditInfoService.insertOrUpdateCreditInfoRecordAndNotifyChange(lendTransBo,result);
        }
        return ProcessResult.builder().processExecStatus(BizFlowStatus.SUCCESS).build();
    }
}
