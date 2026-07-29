package cn.caijiajia.fundcore.service.fundcore.credit.access.filter.impl;

import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.Tuple;
import cn.caijiajia.fundcore.bo.common.CreditAccessResult;
import cn.caijiajia.fundcore.bo.common.CreditApplyResult;
import cn.caijiajia.fundcore.bo.credit.CreditContext;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.enums.CreditAccessEnum;
import cn.caijiajia.fundcore.enums.ObtainTypeEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.enums.UserTypeEnum;
import cn.caijiajia.fundcore.enums.credit.CreditHandlerType;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.credit.access.filter.ICreditAccessFilter;
import cn.caijiajia.fundcore.service.fundcore.credit.handler.CreditInfoHandlerFactory;
import cn.caijiajia.fundcore.service.fundcore.obtaindata.impl.ObtainDataFlowService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/**
 * 资方允许授信过滤器
 *
 * @Author wangjingyuan
 * @Date 2019-10-25 19:08
 * @Version 1.0
 **/
@Slf4j
@Service
@SupportBank(value = BankEnum.JDGOLDBAR)
public class JdGoldBarCreditAccessFilter implements ICreditAccessFilter {

    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;
    @Autowired
    private ObtainUserInfoService obtainUserInfoService;
    @Autowired
    private CreditInfoService creditInfoService;
    @Autowired
    private ObtainDataFlowService obtainDataFlowService;

    @Autowired
    private CreditInfoHandlerFactory creditInfoHandlerFactory;

    private static final String BASE_FAIL_REASON = "撞库不通过 ： ";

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
        Map<String,Object> map = new HashMap<>(2);
        map.put("uid",creditInfo.getUid());
        JSONObject userDeviceInfo = obtainDataFlowService.obtainData(creditInfo.getChannel(), ObtainTypeEnum.CREDIT_ACCESS, map);
        jsonObject.put(GwParamKeyConstant.UID, creditInfo.getUid());
        jsonObject.put(GwParamKeyConstant.DATA, userApplyInfo);
        jsonObject.put(GwParamKeyConstant.BANK, lendTransBo.getBank());
        jsonObject.put(GwParamKeyConstant.BIZ_SERIAL, lendTransBo.getBizSerial());
        if (ObjectUtil.isNotNull(userDeviceInfo)) {
            jsonObject.put(GwParamKeyConstant.DEVICE_INFO, userDeviceInfo);
        }
        CreditAccessResult creditAccessResult = fundGatewayAdaptor.sendMsg(creditInfo.getChannel(), TransCodeEnum.CREDIT_ACCESS, jsonObject.toJSONString(), CreditAccessResult.class);
        if (creditAccessResult == null) {
            return new Tuple<>(CreditAccessEnum.UNKNOWN, "授信许可查询未明");
        }
        switch (creditAccessResult.getStatus()) {
            case SUCCESS:
                if ("0".equals(creditAccessResult.getAccess())){
                    lendTransBo.getLendProcess().setCreditResult(CreditApplyResult.builder()
                            .reason(BASE_FAIL_REASON + "用户准入失败")
                            .build());
                    lendTransBo.setInsideReject(true);
                    creditInfoHandlerFactory.findCorrectService(CreditHandlerType.CREDIT_FAILED).handler(CreditContext.builder()
                            .fund(lendTransBo.getBank()).uid(lendTransBo.getUid()).assetId(lendTransBo.getAssetId()).lendTransBo(lendTransBo).build());
                    return new Tuple<>(CreditAccessEnum.UNACCESS, "用户准入失败");
                }else {
                    creditInfoService.updateCreditInfo(creditInfo.getId(), getUserFlag(creditAccessResult.getUserStu()));
                    return new Tuple<>(CreditAccessEnum.ACCESS, creditAccessResult.getRetMsg());
                }
            default:
                return new Tuple<>(CreditAccessEnum.UNKNOWN, creditAccessResult.getRetMsg());
        }
    }

    private String getUserFlag(String userStu) {
        String userFlag = UserTypeEnum.NEW_USER.getCode();
        if ("1".equals(userStu)) {
            userFlag = UserTypeEnum.OLD_USER.getCode();
        }
        return userFlag;
    }
}

