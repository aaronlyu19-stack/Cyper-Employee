package cn.caijiajia.fundcore.service.fundcore.esign.push.impl.aibank;

import cn.caijiajia.fundcore.bo.common.EsignMsg;
import cn.caijiajia.fundcore.bo.condition.CreditInfoCondition;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * 授信借款额度合同-补充协议
 */
@Slf4j
@Service
public class AiBankJkedhtAddESignService {

    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private ObtainUserInfoService obtainUserInfoService;

    @Autowired
    private CreditInfoService creditInfoService;

    /**
     * 封装ESign消息
     *
     * @param stageOrderNo
     * @return
     */
    public EsignMsg encapsulateMsg(String stageOrderNo) {

            StageOrder order = stageOrderService.getStageOrderByStageOrderNo(stageOrderNo);
            EsignMsg eSignMsg = EsignMsg.builder().bizSerial(order.getStageOrderNo())
                    .borrowerUid(order.getUid()).templateCode("aibank_jkedht").repair("true").build();
            UserApplyInfoResp userInfo = obtainUserInfoService.getUserInfo(order.getUid());
            // 模版参数
            Map<String, Object> params = Maps.newHashMap();
            // 合同编号 授信流水号 待定
             CreditInfo creditInfo = creditInfoService.queryCreditInfo(CreditInfoCondition.builder()
                     .uid(order.getUid()).bank(order.getFund())
                     .assetId(order.getAssetId()).build());
             String  creditApplyNo = creditInfo.getRsv1();
            params.put("creditApplyNo", creditApplyNo);
            // 借款人姓名 - 第二条 基本信息 借款人姓名
            params.put("userName", userInfo.getName());
            // 二代身份证号 - 第二条 基本信息 证件号码
            params.put("userIdNo", userInfo.getIdentificationNo());
            // 借款人手机号
            params.put("userMobile", userInfo.getMobile());
            // 借款日
//            String now = new SimpleDateFormat("yyyy年MM月dd日").format(new Date());
            params.put("signDate", "2019年10月24日");
            eSignMsg.setParam(params);
            return eSignMsg;

    }
}
