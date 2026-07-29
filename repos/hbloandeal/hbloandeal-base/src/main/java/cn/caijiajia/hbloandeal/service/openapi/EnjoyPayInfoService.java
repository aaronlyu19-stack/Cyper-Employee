package cn.caijiajia.hbloandeal.service.openapi;

import cn.caijiajia.cardengine.common.constant.SystemNoCode;
import cn.caijiajia.cardengine.common.req.defaultcard.DefaultDebitCardQueryReq;
import cn.caijiajia.cardengine.common.resp.DefaultDebitCardResp;
import cn.caijiajia.cardengine.feign.SignDebitCardFeignClient;
import cn.caijiajia.cardengine.feign.proxy.SignDebitCardFeignClientProxy;
import cn.caijiajia.hbloandeal.common.bo.EnjoyPayInfoResp;
import cn.caijiajia.hbloandeal.common.enums.BlockCodeEnum;
import cn.caijiajia.hbloandeal.common.enums.TipTypeEnum;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.delegator.CardEngineFeignClient;
import cn.caijiajia.hbloandeal.delegator.RealriskFeignClient;
import cn.caijiajia.hbloandeal.service.SwitchConfigService;
import cn.caijiajia.loan.common.req.bill.BillSummaryReq;
import cn.caijiajia.loan.common.resp.bill.BillSummaryResp;
import cn.caijiajia.loan.proxy.LoanBillFeignClientProxy;
import cn.caijiajia.loanutil.enums.AuditStatus;
import cn.caijiajia.realrisk.common.resp.UserBlockResp;
import com.alibaba.fastjson.JSON;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.Map;

/**
 * @author shehong
 * @date 2019/9/12
 */
@Service
public class EnjoyPayInfoService {

    @Autowired
    private RealriskFeignClient realriskFeignClient;

    @Autowired
    private CardEngineFeignClient signDebitCardRpc;

    @Autowired
    private LoanBillFeignClientProxy loanFeignClient;

    @Autowired
    private Configs configs;

    @Autowired
    private SwitchConfigService switchConfigService;

    @Autowired
    private SignDebitCardFeignClient signDebitCardFeignClient;

    private static final String REQUEST_SOURCE = "hbloandeal";

    public boolean hasEnjoyPayDefaultRepayCard(String uid) {
        DefaultDebitCardQueryReq req = new DefaultDebitCardQueryReq();
        req.setSystemNo(SystemNoCode.HB);
        req.setBizType(cn.caijiajia.cardengine.common.constant.BizTypeCode.ENJOY_PAY);
        req.setRequestSource(REQUEST_SOURCE);
        req.setUid(uid);
        DefaultDebitCardResp defaultDebitCardResp;
        if (switchConfigService.cardenegineOfflineSwitch()) {
            Map params = JSON.parseObject(JSON.toJSONString(req), Map.class);
            defaultDebitCardResp = signDebitCardFeignClient.fetchDefaultDebitCard(params);
        } else {
            defaultDebitCardResp = signDebitCardRpc.fetchDefaultDebitCard(req);
        }
        if (defaultDebitCardResp != null && StringUtils.isNotEmpty(defaultDebitCardResp.getCardId())) {
            return true;
        }
        return false;
    }

    //设置出账日、还款日
    public void updateEnjoyPayBillDate(EnjoyPayInfoResp enjoyPayInfo, String uid){
        //获取账单状态
        BillSummaryReq billSummaryReq = new BillSummaryReq(uid);
        BillSummaryResp billSummaryResp = loanFeignClient.summary(billSummaryReq);
        if (billSummaryResp != null) {
            enjoyPayInfo.setOutAccountDate(billSummaryResp.getOutAccountDate());
            enjoyPayInfo.setRepayDate(billSummaryResp.getRepayDate());
        }
    }

    //展示提示话术
    public void updatePromptMessage(EnjoyPayInfoResp enjoyPayInfo, String uid, String auditStatus){
        Map<String, String> enjoyOpenApiConfig = configs.getEnjoyOpenApiTipConfig();
        TipTypeEnum tipTypeEnum;

        //未申完或审核中
        if (AuditStatus.CREATED.name().equals(auditStatus) || AuditStatus.AUDITING.name().equals(auditStatus)) {
            tipTypeEnum = TipTypeEnum.valueOf(auditStatus);
            enjoyPayInfo.setTips(enjoyOpenApiConfig.get(tipTypeEnum.name()));
            return;
        }

        //管制码
        UserBlockResp userBlocks = realriskFeignClient.getUserBlocks(uid);
        if (userBlocks != null && CollectionUtils.isNotEmpty(userBlocks.getCodeList())) {
            //展示优先级最高的管制码
            String supremeBlockCode = userBlocks.getCodeList().stream().max(Comparator.comparingInt(block -> BlockCodeEnum.valueOf(block).getPriority())).get();
            tipTypeEnum = getBlockCodeType(supremeBlockCode);
            enjoyPayInfo.setTips(enjoyOpenApiConfig.get(tipTypeEnum.name()));
        }
    }


    //对管制码进行分类
    private TipTypeEnum getBlockCodeType(String blockCode){
        BlockCodeEnum blockCodeEnum = BlockCodeEnum.valueOf(blockCode);
        TipTypeEnum tipTypeEnum;
        switch (blockCodeEnum){
            case P:
            case C:
            case B:
            case Q:
            case A:
                tipTypeEnum = TipTypeEnum.OVERDUE;
                break;
            case T:
            case R:
                tipTypeEnum = TipTypeEnum.PRESS_TO_REPAY;
                break;
            case E:
            case K:
                tipTypeEnum = TipTypeEnum.FAKE;
                break;
            case F:
            case G:
                tipTypeEnum = TipTypeEnum.CHANGE_PHONE_NUMBER;
                break;
            default:
                tipTypeEnum = TipTypeEnum.OTHER;
                break;
        }
        return tipTypeEnum;
    }
}
