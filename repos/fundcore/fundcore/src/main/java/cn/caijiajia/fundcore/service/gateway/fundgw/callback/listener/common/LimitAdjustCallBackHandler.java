package cn.caijiajia.fundcore.service.gateway.fundgw.callback.listener.common;

import cn.caijiajia.fundcore.annotation.SupportBizEnum;
import cn.caijiajia.fundcore.bo.common.LimitAdjustCallBackBo;
import cn.caijiajia.fundcore.bo.credit.CreditChangeDto;
import cn.caijiajia.fundcore.bo.credit.NotifyCreditChangeDto;
import cn.caijiajia.fundcore.bo.operationlog.OperationLogDto;
import cn.caijiajia.fundcore.configuration.CommonConfigs;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.CreditInfoWithBLOBs;
import cn.caijiajia.fundcore.enums.AccountStatusEnum;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.OperationLogBizTypeEnum;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.OperationLogService;
import cn.caijiajia.fundcore.service.fundcore.credit.LightAssetCreditService;
import cn.caijiajia.fundcore.service.gateway.fundgw.callback.event.FundGwCallbackEvent;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.CreditStatusEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Slf4j
@Service
@SupportBizEnum(supportBiz = {BizSupportEnum.LIMIT_ADJUST_CALL_BACK})
public class LimitAdjustCallBackHandler extends DefaultFundgwCallbackHandler<LimitAdjustCallBackBo> {
    @Autowired
    protected CreditInfoService creditInfoService;
    @Autowired
    private LightAssetCreditService lightAssetCreditService;
    @Autowired
    private OperationLogService operationLogService;
    @Autowired
    protected CommonConfigs commonConfigs;

    @Override
    protected String getBizSerial(FundGwCallbackEvent event, LimitAdjustCallBackBo result) {
        log.info("LimitAdjustCallBackHandler event={},result={}",event,result);
        if(event.getBank() != null
                && !BankEnum.TCQZC.name().equals(event.getBank().name())){
            return zyxjBankLimitCalllBackHandle(event,result);
        }
        String applyNo =    result.getCreditApplyNo();
        String businessType= result.getBusinessType();
        String memberId =   result.getMemberId();
        String notifyType=  result.getNotifyType();
        String changeTime=  result.getChangeTime();
        if(StringUtils.isAnyEmpty(applyNo,businessType,memberId,notifyType,changeTime)){
            event.setCode(10001);
            event.setMessage("必输项存在空值，请检查");
            return null;
        }
        CreditInfo creditInfo =creditInfoService.queryCreditInfoByCertNo(memberId);
        if(creditInfo!=null){
            if("1".equals(businessType)){//额度调整
                String changeBeforeAmount= result.getChangeBeforeAmount();
                String changeAfterAmount= result.getChangeAfterAmount();
                String validityStartDate=result.getValidityStartDate();
                String validityEndDate=result.getValidityEndDate();
                if(StringUtils.isAnyEmpty(changeBeforeAmount,changeAfterAmount,validityStartDate,validityEndDate)){
                    event.setCode(10003);
                    event.setMessage("额度相关必输项存在空值，请检查");
                    return null;
                }
                CreditInfoWithBLOBs creditInfoWithBLOBs= new CreditInfoWithBLOBs();
                creditInfoWithBLOBs.setId(creditInfo.getId());
                creditInfoWithBLOBs.setCreditLimit(Integer.valueOf(changeAfterAmount));
                Integer availableLimit=Integer.valueOf(changeAfterAmount)-creditInfo.getCreditLimit()+creditInfo.getCreditAvailableLimit();
                creditInfoWithBLOBs.setCreditAvailableLimit(availableLimit>0?availableLimit:0);
//                creditInfoWithBLOBs.setRsv2(validityEndDate);
                creditInfoService.updateCreditInfoByBo(creditInfoWithBLOBs);
                log.info("LimitAdjustCallBackHandler提额成功,creditInfoWithBLOBs= {}",creditInfoWithBLOBs);

            }else if("2".equals(businessType)){//利率调整
                String changeAfterRate= result.getChangeAfterRate();
                CreditInfoWithBLOBs creditInfoWithBLOBs= new CreditInfoWithBLOBs();
                creditInfoWithBLOBs.setId(creditInfo.getId());
                creditInfoWithBLOBs.setFundInterestRate(new BigDecimal(changeAfterRate));
                creditInfoService.updateCreditInfoByBo(creditInfoWithBLOBs);
                log.info("LimitAdjustCallBackHandler提额成功,creditInfoWithBLOBs= {}",creditInfoWithBLOBs);
            }else{
                event.setCode(10013);
                event.setMessage("调整类型无法识别，请检查");
                return null;
            }
            event.setCode(200);
            event.setMessage("调额调价成功");
            log.info("LimitAdjustCallBackHandler提额成功,creditAvailableLimit= {}",result);

            return result.getCreditApplyNo();
        }
        event.setCode(10002);
        result.setCode("10002");
        event.setMessage("授信信息不存在，请检查");
        return null;
    }

    /**
     * 中原调额调价
     * @param event
     * @param result
     * @return
     */
    public String zyxjBankLimitCalllBackHandle(FundGwCallbackEvent event, LimitAdjustCallBackBo result){
        String applyNo =    result.getCreditApplyNo();
        String businessType= result.getBusinessType();
        if(StringUtils.isAnyEmpty(applyNo,businessType,businessType)){
            event.setCode(10001);
            event.setMessage("必输项存在空值，请检查");
            return null;
        }
        CreditInfo creditInfo =creditInfoService.getCreditInfoByCreditNo(applyNo);
        if(creditInfo!=null){
            if("01".equals(businessType)){
                //额度调整
                String changeAfterAmount= result.getChangeAfterAmount();
                if(StringUtils.isAnyEmpty(changeAfterAmount)){
                    event.setCode(10003);
                    event.setMessage("额度相关必输项存在空值，请检查");
                    return null;
                }
                CreditInfoWithBLOBs creditInfoWithBLOBs= new CreditInfoWithBLOBs();
                creditInfoWithBLOBs.setId(creditInfo.getId());
                creditInfoWithBLOBs.setCreditLimit(Integer.valueOf(changeAfterAmount));
                Integer availableLimit=Integer.valueOf(changeAfterAmount)-creditInfo.getCreditLimit()+creditInfo.getCreditAvailableLimit();
                creditInfoWithBLOBs.setCreditAvailableLimit(availableLimit>0?availableLimit:0);
//                creditInfoWithBLOBs.setRsv2(validityEndDate);
                creditInfoService.updateCreditInfoByBo(creditInfoWithBLOBs);
                lightAssetCreditService.saveLogAndNotify(NotifyCreditChangeDto.builder().uid(creditInfo.getUid()).limit(Integer.valueOf(changeAfterAmount)).build());

                log.info("LimitAdjustCallBackHandler提额成功,creditInfoWithBLOBs= {}",creditInfoWithBLOBs);

            }else if("02".equals(businessType)){
                String validityEndDate=result.getValidityEndDate();
                if(StringUtils.isAnyEmpty(validityEndDate)){
                    event.setCode(10004);
                    event.setMessage("额度期限相关必输项存在空值，请检查");
                    return null;
                }
                CreditInfoWithBLOBs creditInfoWithBLOBs= new CreditInfoWithBLOBs();
                creditInfoWithBLOBs.setId(creditInfo.getId());
                creditInfoWithBLOBs.setRsv2(validityEndDate);
                creditInfoService.updateCreditInfoByBo(creditInfoWithBLOBs);
            }else if("03".equals(businessType)){//利率调整
                String changeAfterRate= result.getChangeAfterRate();
                if(StringUtils.isAnyEmpty(changeAfterRate)){
                    event.setCode(10004);
                    event.setMessage("额度利率相关必输项存在空值，请检查");
                    return null;
                }
                CreditInfoWithBLOBs creditInfoWithBLOBs= new CreditInfoWithBLOBs();
                creditInfoWithBLOBs.setId(creditInfo.getId());
                creditInfoWithBLOBs.setFundInterestRate(new BigDecimal(changeAfterRate));
                creditInfoService.updateCreditInfoByBo(creditInfoWithBLOBs);
                // 记录利率日志
                lightAssetCreditService.saveChangeRateLog(CreditChangeDto.builder().bizType(OperationLogBizTypeEnum.INTEREST_RATE).uid(creditInfo.getUid()).value(changeAfterRate).build());
                log.info("LimitAdjustCallBackHandler提额成功,creditInfoWithBLOBs= {}",creditInfoWithBLOBs);
            }else if("04".equals(businessType)){
                String creditStatus= result.getNotifyType();
                if(StringUtils.isAnyEmpty(creditStatus)){
                    event.setCode(10005);
                    event.setMessage("额度状态相关必输项存在空值，请检查");
                    return null;
                }
                CreditInfoWithBLOBs creditInfoWithBLOBs= new CreditInfoWithBLOBs();
                creditInfoWithBLOBs.setId(creditInfo.getId());
                creditInfoWithBLOBs.setCreditStatus(CreditStatusEnum.valueOf(creditStatus).name());
                creditInfoService.updateCreditInfoByBo(creditInfoWithBLOBs);
                OperationLogDto unifyOperationLogDto = OperationLogDto.builder()
                        .bizType(OperationLogBizTypeEnum.CREDIT_APPLY)
                        .uid(creditInfo.getUid())
                        .bizSerial(creditInfo.getRsv3())
                        .beforeValue(creditInfo.getCreditStatus())
                        .value(CreditStatusEnum.valueOf(creditStatus).name())
                        .fund(creditInfo.getChannel())
                        .requestInfo(JSONObject.toJSONString(creditInfo))
                        .rsv2(creditInfo.getRsv3())
                        .rsv3(creditInfo.getRsv3())
                        .build();
                operationLogService.saveLog(unifyOperationLogDto);
            }else{
                event.setCode(10013);
                event.setMessage("调整类型无法识别，请检查");
                return null;
            }
            event.setCode(200);
            event.setMessage("调额调价成功");
            log.info("LimitAdjustCallBackHandler提额成功,creditAvailableLimit= {}",result);

            return result.getCreditApplyNo();
        }
        event.setCode(10002);
        result.setCode("10002");
        event.setMessage("授信信息不存在，请检查");
        return null;
    }
    @Override
    public JSONObject buildBody(LimitAdjustCallBackBo result) {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("applyNo", result.getCreditApplyNo());
        log.info("LimitAdjustCallBackHandler buildBody= {}",JSONObject.toJSONString(result));
        return jsonObject;
    }
}
