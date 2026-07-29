package cn.caijiajia.fundcore.service.gateway.fundgw.callback.listener.common;

import cn.caijiajia.fundcore.annotation.SupportBizEnum;
import cn.caijiajia.fundcore.bo.common.LimitChangesResult;
import cn.caijiajia.fundcore.bo.condition.CreditInfoCondition;
import cn.caijiajia.fundcore.bo.operationlog.OperationLogDto;
import cn.caijiajia.fundcore.configuration.CommonConfigs;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.OperationLogBizTypeEnum;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.OperationLogService;
import cn.caijiajia.fundcore.service.gateway.fundgw.callback.event.FundGwCallbackEvent;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@SupportBizEnum(supportBiz = {BizSupportEnum.LIMIT_CHANGES_NOTIFY})
public class LimitChangesNotifyHandler extends DefaultFundgwCallbackHandler<LimitChangesResult> {
    @Autowired
    protected CreditInfoService creditInfoService;
    @Autowired
    protected CommonConfigs commonConfigs;
    @Autowired
    private OperationLogService operationLogService;

    @Override
    protected String getBizSerial(FundGwCallbackEvent event, LimitChangesResult result) {
        String applyNo = result.getApplyNo();
        String retCode = result.getRetCode();
        if (StringUtils.isNotBlank(applyNo)&&commonConfigs.getCreditLimitAdjustConfig().containsKey(event.getBank().name())) {
            OperationLogDto operationLogDto=operationLogService.getOperationLogByBizSerial(applyNo, OperationLogBizTypeEnum.CREDIT_LIMIT_ADJUST.name());
            if(operationLogDto!=null&&"01".equals(operationLogDto.getDealType())){
                if("0".equals(retCode)&&"SUCCESS".equals(result.getStatus().name())){
                    operationLogDto.setDealType("02");
                    CreditInfo creditInfo =creditInfoService.queryCreditInfo(CreditInfoCondition.builder()
                            .uid(operationLogDto.getUid()).bank(operationLogDto.getFund())
                            .assetId(operationLogDto.getAssetId()).build());
                    if(creditInfo!=null&&Integer.valueOf(operationLogDto.getValue())>creditInfo.getCreditLimit()){
                         Integer creditAvailableLimit = creditInfo.getCreditAvailableLimit()+Integer.valueOf(operationLogDto.getValue())-creditInfo.getCreditLimit();
                        creditInfoService.updateLimitByAccountant(creditInfo, Integer.valueOf(operationLogDto.getValue()), creditAvailableLimit);
                        log.info("LimitChangesNotifyHandler adjustCreditLimit applyNo:{}提额成功,creditAvailableLimit= {}",applyNo,creditAvailableLimit);
                        operationLogService.updateOperationLogByBizSerial(operationLogDto);
                    }
                }else{
                    operationLogDto.setDealType("03");
                    log.info("LimitChangesNotifyHandler adjustCreditLimit applyNo:{}提额资方拒绝,retmsg= {}",applyNo,result.getRetMsg());
                    operationLogService.updateOperationLogByBizSerial(operationLogDto);
                }
                return null;
            }
            log.info("LimitChangesNotifyHandler  operationLogDto不存在或者无需更新 applyNo={},{}",applyNo,operationLogDto);

        }
        return null;
    }

    @Override
    public JSONObject buildBody(LimitChangesResult result) {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("applyNo", result.getApplyNo());
        return jsonObject;
    }
}
