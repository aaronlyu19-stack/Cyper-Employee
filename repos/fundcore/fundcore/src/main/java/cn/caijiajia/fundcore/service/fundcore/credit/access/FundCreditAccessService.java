package cn.caijiajia.fundcore.service.fundcore.credit.access;

import cn.caijiajia.fundcore.bo.common.CreditAccessResult;
import cn.caijiajia.fundcore.bo.credit.QueryCreditAccessBo;
import cn.caijiajia.fundcore.enums.ObtainTypeEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.feign.obtiandata.resp.card.CardVo;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.service.fundcore.obtaindata.impl.ObtainDataFlowService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.gateway.obtaindata.card.ObtainCardService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/**
 * 查询用户资方授信许可
 *
 * @author 胡彪
 * @date 2019-12-05
 */
@Slf4j
@Service
public class FundCreditAccessService {

    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;
    @Autowired
    private ObtainUserInfoService obtainUserInfoService;
    @Autowired
    private ObtainDataFlowService obtainDataFlowService;
    @Autowired
    private ObtainCardService obtainCardService;


    public CreditAccessResult queryCreditAccess(@NonNull QueryCreditAccessBo queryCreditAccessBo) {
        String uid = queryCreditAccessBo.getUid();
        String bank = queryCreditAccessBo.getBank();
        UserApplyInfoResp userApplyInfo = obtainUserInfoService.getUserInfo(uid);
        CardVo cardVo = obtainCardService.getCardInfo(userApplyInfo.getDebitCardNo());
        Map<String,Object> map = new HashMap<>(2);
        map.put("uid",uid);
        JSONObject userDeviceInfo = obtainDataFlowService.obtainData(bank, ObtainTypeEnum.CREDIT_ACCESS, map);
        JSONObject jsonObject = new JSONObject();
        jsonObject.put(GwParamKeyConstant.UID, uid);
        jsonObject.put(GwParamKeyConstant.BANK, queryCreditAccessBo.getBank());
        jsonObject.put(GwParamKeyConstant.DATA, userApplyInfo);
        jsonObject.put(GwParamKeyConstant.CUSTOMER_LEVEL, queryCreditAccessBo.getCustomerLevel());
        jsonObject.put(GwParamKeyConstant.CARD_INFO,cardVo);
        if (ObjectUtil.isNotNull(userDeviceInfo)) {
            jsonObject.put(GwParamKeyConstant.DEVICE_INFO, userDeviceInfo);
        }
        return fundGatewayAdaptor.sendMsg(bank, TransCodeEnum.CREDIT_ACCESS, jsonObject.toJSONString(), CreditAccessResult.class);
    }


    public CreditAccessResult queryCreditAccessByMd5(String bank, String idNoMd5,String phoneNoMd5,String phoneAndIdNomd5) {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("idNoMd5", idNoMd5);
        jsonObject.put("phoneNoMd5", phoneNoMd5);
        jsonObject.put("phoneAndIdNomd5", phoneAndIdNomd5);
        jsonObject.put(GwParamKeyConstant.BANK, bank);
        return fundGatewayAdaptor.sendMsg(bank, TransCodeEnum.CREDIT_ACCESS, jsonObject.toJSONString(), CreditAccessResult.class);
    }
}
