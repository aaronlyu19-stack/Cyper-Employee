package cn.caijiajia.fundcore.service.pipeline.idcardchange;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.bo.idcardchange.IdCardChangeResult;
import cn.caijiajia.fundcore.configuration.CommonConfigs;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Optional;

/**
 * 用户证件变更结果查询process组件
 */
@Slf4j
@Component
public class IdCardChangeQueryProcess extends AutoNameProcess<LendTransBo> {

    @Autowired
    private CommonConfigs commonConfigs;

    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> context, LendTransBo lendTransBo) {
        try {
            if(commonConfigs.getFundCoreSkipIdCardChangeQueryBanks().contains(lendTransBo.getBank())){
                return next();
            }
            IdCardChangeResult changeResult = fundGatewayAdaptor.sendMsg(lendTransBo.getBank(), TransCodeEnum.ID_CARD_CHANGE_QUERY, JSON.toJSONString(lendTransBo.getDataJson()), IdCardChangeResult.class);
            if (changeResult == null || StatusEnum.PROCESS.equals(changeResult.getStatus())) {
                return pause("用户证件变更结果查询，稍后重试");
            }
            if (StatusEnum.SUCCESS.equals(changeResult.getStatus()) || StatusEnum.FAIL.equals(changeResult.getStatus())) {
                lendTransBo.setIdCardChangeResult(changeResult);
                return next();
            }
            return pause();
        } catch (Exception ex) {
            log.warn("用户证件变更结果查询发生异常，稍后重试", ex);
            return pause();
        }
    }
}
