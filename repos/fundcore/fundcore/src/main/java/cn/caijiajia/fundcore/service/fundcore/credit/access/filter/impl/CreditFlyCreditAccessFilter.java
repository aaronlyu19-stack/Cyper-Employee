package cn.caijiajia.fundcore.service.fundcore.credit.access.filter.impl;

import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.Tuple;
import cn.caijiajia.fundcore.bo.common.CreditAccessResult;
import cn.caijiajia.fundcore.bo.common.CreditApplyResult;
import cn.caijiajia.fundcore.bo.common.TransLogBo;
import cn.caijiajia.fundcore.bo.credit.CreditContext;
import cn.caijiajia.fundcore.bo.credit.CustomerLevelBo;
import cn.caijiajia.fundcore.bo.customerinfo.CustomerLevelDto;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.CreditConfigs;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.CreditInfoWithBLOBs;
import cn.caijiajia.fundcore.enums.CreditAccessEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.enums.credit.CreditHandlerType;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.fundcore.credit.CustomerLevelServiceFactory;
import cn.caijiajia.fundcore.service.fundcore.credit.access.filter.ICreditAccessFilter;
import cn.caijiajia.fundcore.service.fundcore.credit.handler.CreditInfoHandlerFactory;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.CreditStatusEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * 信用飞资方允许授信过滤器
 *
 **/
@Slf4j
@Service
@SupportBank(value = BankEnum.YQGFUND)
public class CreditFlyCreditAccessFilter implements ICreditAccessFilter {

    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;
    @Autowired
    private ObtainUserInfoService obtainUserInfoService;
    @Autowired
    private CreditInfoService creditInfoService;

    @Autowired
    private CustomerLevelServiceFactory customerLevelServiceFactory;
    @Autowired
    private CreditInfoHandlerFactory creditInfoHandlerFactory;

    @Autowired
    private TransLogService transLogService;

    @Autowired
    private CreditConfigs creditConfigs;

    /**
     * 调用资方接口判断是否可以授信
     *
     * @param creditInfo
     * @return
     */
    @Override
    public Tuple<CreditAccessEnum, String> isCreditAccess(CreditInfo creditInfo, LendTransBo lendTransBo) {
        UserApplyInfoResp userApplyInfo = obtainUserInfoService.getUserInfo(creditInfo.getUid());
        JSONObject jsonObject = new JSONObject();
        jsonObject.put(GwParamKeyConstant.UID, creditInfo.getUid());
        jsonObject.put(GwParamKeyConstant.BANK, lendTransBo.getBank());
        jsonObject.put(GwParamKeyConstant.BIZ_SERIAL, lendTransBo.getBizSerial());
        if (lendTransBo.getLendProcess() != null) {
            jsonObject.put(GwParamKeyConstant.APPLY_NO, StringUtils.isNotBlank(lendTransBo.getLendProcess().getCreditApplyNo()) ? lendTransBo.getLendProcess().getCreditApplyNo() : "");
        }
        jsonObject.put(GwParamKeyConstant.DATA, userApplyInfo);
        // 获取并添加客户等级
        CustomerLevelBo customerLevelBo = CustomerLevelBo.build().setUid(creditInfo.getUid()).setBank(creditInfo.getChannel());
        CustomerLevelDto customerLevelDto = customerLevelServiceFactory.getCustomerLevelService(creditInfo.getChannel())
                .getCustomerLevel(customerLevelBo);
        log.info("FundCreditAccessFilter 获取客户等级，请求参数:{}，响应结果:{}", JSON.toJSONString(customerLevelBo), JSON.toJSONString(customerLevelDto));
        if (Objects.nonNull(customerLevelDto)) {
            jsonObject.put(GwParamKeyConstant.CUSTOMER_LEVEL, customerLevelDto.getCustomerLevel());
        }
        CreditAccessResult creditAccessResult = fundGatewayAdaptor.sendMsg(creditInfo.getChannel(), TransCodeEnum.CREDIT_ACCESS, jsonObject.toJSONString(), CreditAccessResult.class);
        if (creditAccessResult == null) {
            return new Tuple<>(CreditAccessEnum.UNKNOWN, "授信许可查询未明");
        }

        TransLogBo transLogBo = TransLogBo.builder()
                .uid(creditInfo.getUid())
                .bizSerial(lendTransBo.getBizSerial())
                .result(creditAccessResult)
                .transType(TransType.CREDIT_ADMISSION)
                .subTransType(TransType.SECONDARY_ADMISSION)
                .build();
        // 授信二次撞库结果记录
        transLogService.insertOrUpdatedCreditAdmissionLog(transLogBo);

        switch (creditAccessResult.getStatus()) {
            case SUCCESS:
                //增加资方灰度逻辑，灰度列表中的资方， 撞库不通过特殊处理，仍去授信
                if (creditAccessResult.getIsAlreadyCredit() && !creditConfigs.getIgnoreCreditAccessGrayBankList().contains(lendTransBo.getBank())) {
                    if (CreditStatusEnum.CREATED.toString().equals(creditInfo.getCreditStatus())){
                        lendTransBo.setInsideReject(true);
                        lendTransBo.getLendProcess().setCreditResult(CreditApplyResult.builder()
                                .reason("授信准入失败")
                                .build());
                        creditInfoHandlerFactory.findCorrectService(CreditHandlerType.CREDIT_FAILED).handler(CreditContext.builder()
                                .fund(lendTransBo.getBank()).uid(lendTransBo.getUid()).assetId(lendTransBo.getAssetId()).lendTransBo(lendTransBo).build());
                    }else if(CreditStatusEnum.PROCESSING.toString().equals(creditInfo.getCreditStatus())){
                        CreditInfoWithBLOBs updCreditInfo = new CreditInfoWithBLOBs();
                        updCreditInfo.setId(creditInfo.getId());
                        updCreditInfo.setCreditStatus(CreditStatusEnum.SUCCESS.toString());
                        creditInfoService.updateByPrimaryKeySelective(updCreditInfo);
                    }
                    return new Tuple<>(CreditAccessEnum.UNACCESS, creditAccessResult.getRetMsg());
                } else {
                    // 保存客户等级
                    customerLevelServiceFactory.getCustomerLevelService(creditInfo.getChannel()).saveCustomerLevel(customerLevelDto);
                    return new Tuple<>(CreditAccessEnum.ACCESS, creditAccessResult.getRetMsg());
                }
            default:
                return new Tuple<>(CreditAccessEnum.UNKNOWN, creditAccessResult.getRetMsg());
        }
    }
}

