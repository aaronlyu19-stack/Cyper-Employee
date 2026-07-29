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
import cn.caijiajia.fundcore.enums.CreditAccessEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.enums.UserTypeEnum;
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
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * 资方允许授信过滤器
 *
 * @Author wangjingyuan
 * @Date 2019-10-25 19:08
 * @Version 1.0
 **/
@Slf4j
@Service
@SupportBank(value = BankEnum.MIBANK, supportBanks = {BankEnum.QHJT, BankEnum.PSBCXJ, BankEnum.TCQZC, BankEnum.BILIBAO, BankEnum.FENQILEFUND, BankEnum.PPDAIFUND,
        BankEnum.WLSKFUND, BankEnum.WXQZC, BankEnum.HBXJBANK, BankEnum.SMYFUND, BankEnum.DUXIAOMAN,BankEnum.ZYXJBANK, BankEnum.SGFQ,BankEnum.JRFUND,BankEnum.ORANGEFUND,BankEnum.QMQB,
        BankEnum.HXHFUND,BankEnum.ORANGEFUNDJJFF,BankEnum.BRQXL,BankEnum.BRFUND,BankEnum.HAOFENQI,BankEnum.HLFUND,BankEnum.CREDITFLY,BankEnum.YINGXIAOHUA,BankEnum.HAIERGXJ,BankEnum.XHYFUND,
        BankEnum.GOMEFUND,BankEnum.QMQB,BankEnum.XHQB,BankEnum.XYFUND, BankEnum.XYFUNDV2, BankEnum.YXHFUND,BankEnum.QHJT,
        BankEnum.ZHONGANDAI,BankEnum.XIAOHUIFU,BankEnum.SMYFUNDV2
})
public class FundCreditAccessFilter implements ICreditAccessFilter {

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

    private static final Integer QUERY_ACCESS_TYPE = 1;

    private static final Integer QUERY_LIMIT_TYPE = 2;

    private static final String BASE_FAIL_REASON = "撞库不通过 ： ";

    /**
     * 调用资方接口判断是否可以授信
     *
     * @param creditInfo  授信信息
     * @param lendTransBo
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
        log.debug("FundCreditAccessFilter 获取客户等级，请求参数:{}，响应结果:{}", JSON.toJSONString(customerLevelBo), JSON.toJSONString(customerLevelDto));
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
                    // 用户已在该平台授信，更新授信状态为失败
                    lendTransBo.setInsideReject(true);
                    lendTransBo.getLendProcess().setCreditResult(CreditApplyResult.builder()
                            .reason(BASE_FAIL_REASON + creditAccessResult.getRetMsg())
                            .build());
                    creditInfoHandlerFactory.findCorrectService(CreditHandlerType.CREDIT_FAILED).handler(CreditContext.builder()
                            .fund(lendTransBo.getBank()).uid(lendTransBo.getUid()).assetId(lendTransBo.getAssetId()).lendTransBo(lendTransBo).build());
                    return new Tuple<>(CreditAccessEnum.UNACCESS, creditAccessResult.getRetMsg());
                } else {
                    creditInfoService.updateCreditInfo(creditInfo.getId(), getUserFlag(creditAccessResult.getAccessType()));
                    // 保存客户等级
                    customerLevelServiceFactory.getCustomerLevelService(creditInfo.getChannel()).saveCustomerLevel(customerLevelDto);
                    // 如果返回的准入类型为2，证明客户已在资方授信，我们直接去查询客户的额度即可
                    if (creditAccessResult.getAccessType() != null && QUERY_LIMIT_TYPE.equals(creditAccessResult.getAccessType())) {
                        return new Tuple<>(CreditAccessEnum.QUERY_LIMIT, creditAccessResult.getRetMsg());
                    }
                    return new Tuple<>(CreditAccessEnum.ACCESS, creditAccessResult.getRetMsg());
                }
            default:
                return new Tuple<>(CreditAccessEnum.UNKNOWN, creditAccessResult.getRetMsg());
        }
    }

    private String getUserFlag(Integer accessType) {
        String userFlag = UserTypeEnum.NEW_USER.getCode();
        if (QUERY_LIMIT_TYPE.equals(accessType) || QUERY_ACCESS_TYPE.equals(accessType)) {
            userFlag = UserTypeEnum.OLD_USER.getCode();
        }
        return userFlag;
    }
}

