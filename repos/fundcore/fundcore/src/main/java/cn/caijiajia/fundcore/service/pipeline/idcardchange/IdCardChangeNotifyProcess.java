package cn.caijiajia.fundcore.service.pipeline.idcardchange;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.bo.idcardchange.IdCardChangeResult;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.CommonService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.fundcore.util.SequenceUtil;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

import static cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant.FILE_PATH;
import static cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant.TOKEN;
import static cn.caijiajia.fundcore.enums.BizSupportEnum.ID_CARD_CHANGE_NOTIFY;

/**
 * 用户证件变更通知process组件
 *
 * @author huangshimin
 */
@Slf4j
@Component
public class IdCardChangeNotifyProcess extends AutoNameProcess<LendTransBo> {

    @Autowired
    private Configs configs;
    @Autowired
    private CommonService commonService;
    @Autowired
    private SequenceUtil sequenceUtil;
    private static final List<StatusEnum> DONE_STATUS = Lists.newArrayList(StatusEnum.SUCCESS, StatusEnum.FAIL);


    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> context, LendTransBo lendTransBo) {
        try {
            //增加配置，如果配置的资方不走更新通知
            if (configs.getBankAssetidList().containsKey("updateImageNotNotify") && configs.getBankAssetidList().get("updateImageNotNotify").contains(lendTransBo.getBank())) {
                IdCardChangeResult changeResult = new IdCardChangeResult();
                changeResult.setStatus(StatusEnum.SUCCESS);
                lendTransBo.setIdCardChangeResult(changeResult);
                return next();
            }
            String bank = lendTransBo.getLendForm().getBank();
            if (configs.getGetBankTokenInfo().containsKey(bank)) {
                String accessToken = commonService.getAccessToken(bank);
                if (StringUtils.isNotBlank(accessToken)) {
                    lendTransBo.getDataJson().put(TOKEN, accessToken);
                } else {
                    return createPausedProcessResult("Token not obtained");
                }
            }

            if (StringUtils.isNotEmpty(lendTransBo.getCollectionFilePath())) {
                lendTransBo.getDataJson().put(FILE_PATH, lendTransBo.getCollectionFilePath());
            }
            String stageOrderNo = Optional.ofNullable(lendTransBo.getLendForm())
                    .map(LendForm::getStageOrderNo)
                    .orElse(Optional.ofNullable(lendTransBo.getLendProcess())
                            .map(LendProcessParam::getStageOrder)
                            .orElse(""));
            JSONObject requestJson = new JSONObject();
            requestJson.putAll(lendTransBo.getDataJson());
            requestJson.put("contractNotifyApplyNo", sequenceUtil.getSeqNo(lendTransBo.getBank(), ID_CARD_CHANGE_NOTIFY));
            requestJson.put("stageOrderNo", stageOrderNo);
            requestJson.put("bizSupport", lendTransBo.getBizSupport());
            requestJson.put("lendProcess", lendTransBo.getLendProcess());
            requestJson.put("contractNames", lendTransBo.getContractNames());
            IdCardChangeResult changeResult = fundGatewayAdaptor.sendMsg(lendTransBo.getBank(), TransCodeEnum.ID_CARD_CHANGE_NOTIFY, requestJson.toJSONString(), IdCardChangeResult.class);
            if (changeResult == null || !DONE_STATUS.contains(changeResult.getStatus())) {
                return pause("用户证件变更通知失败，稍后重试");
            }

            lendTransBo.setIdCardChangeResult(changeResult);
            return next();
        } catch (Exception ex) {
            log.warn("用户证件变更结果处理发生异常，稍后重试", ex);
            return pause();
        }
    }
}
