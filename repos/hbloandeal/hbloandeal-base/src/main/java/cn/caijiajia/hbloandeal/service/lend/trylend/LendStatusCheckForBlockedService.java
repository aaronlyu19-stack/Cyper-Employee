package cn.caijiajia.hbloandeal.service.lend.trylend;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.bo.LendPrepositionRecord;
import cn.caijiajia.hbloandeal.bo.RiskForceBlockAlertInfo;
import cn.caijiajia.hbloandeal.bo.RiskForceBlockAlertV2Info;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.contants.TryLendNextStep;
import cn.caijiajia.hbloandeal.lend.resp.TryLendResp;
import cn.caijiajia.hbloandeal.lend.v2.common.AlertInfo;
import cn.caijiajia.hbloandeal.lend.v2.common.ConfirmInfo;
import cn.caijiajia.hbloandeal.lend.v2.common.TryLendV2NextStep;
import cn.caijiajia.hbloandeal.lend.v2.trylend.TryLendV2Resp;
import cn.caijiajia.hbloandeal.service.LendPrepositionRecordService;
import cn.caijiajia.hbloandeal.service.lend.LoanAccountFunctionService;
import cn.caijiajia.hbloandeal.util.StringUtil;
import cn.caijiajia.lendengine.common.resp.LendGetUserLendDataResp;
import cn.caijiajia.loanproduct.common.Resp.OrderInfoResp;
import cn.caijiajia.loanproduct.common.Resp.StageOrderInfoResp;
import cn.caijiajia.loanproduct.common.constant.StageOrderStatus;
import cn.caijiajia.riskbizcore.common.resp.RiskBizBlockResp;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.Map;

@Service
@Slf4j
public class LendStatusCheckForBlockedService {

    @Autowired
    private Configs configs;

    @Autowired
    private UserLendDataService userLendDataService;

    @Autowired
    private LoanAccountFunctionService loanAccountFunctionService;

    @Autowired
    private LendPrepositionRecordService recordService;

    private static String TRACK_NAME_BLOCK = "用户被管制";

    private static String NEGATIVE_TEXT = "我知道了";


    public TryLendV2Resp buildConfirmBlockInfo(Map<String,RiskForceBlockAlertV2Info> blockAlertInfo,String uid,RiskBizBlockResp resp){
        Map<String, Object> orders = loanAccountFunctionService.getOrders(uid, null, null, "false");
        RiskForceBlockAlertV2Info info = blockAlertInfo.get("default");
        StageOrderInfoResp orderList = JSON.parseObject(JSON.toJSONString(orders), StageOrderInfoResp.class);
        List<String> status = Lists.newArrayList();
        for (OrderInfoResp stageOrder : orderList.getOrderInfoList()) {
            status.add(stageOrder.getLendStatus());
        }
        if (status.contains(StageOrderStatus.EXCEED.toString()) && blockAlertInfo.containsKey("EXCEED")) {
            info = blockAlertInfo.get("EXCEED");
        } else if (status.contains(StageOrderStatus.LENDING.toString()) && blockAlertInfo.containsKey("LENDING")) {
            info = blockAlertInfo.get("LENDING");
        }
        if (StringUtil.isNotEmpty(info.getButtonRedirect()) && StringUtil.isNotEmpty(info.getBlockButton())) {
            ConfirmInfo confirmInfo = ConfirmInfo.builder().message(info.getBlockMessage())
                    .title(info.getBlockTitle())
                    .positiveInfo(ConfirmInfo.PositiveInfo.builder().text(info.getBlockButton()).url(info.getButtonRedirect()).build())
                    .negativeInfo(ConfirmInfo.NegativeInfo.builder().text(NEGATIVE_TEXT).url("").build())
                    .trackName(TRACK_NAME_BLOCK)
                    .build();
            return TryLendV2Resp.builder()
                    .nextStep(TryLendV2NextStep.NEXT_STEP_CONFIRM_TOOLTIP)
                    .confirmInfo(confirmInfo)
                    .build();
        } else if(info.getBlockMessage().contains("%s")){
            Integer iRBDays = Integer.valueOf((String)resp.getExtendInfoMap().get("RBDays"));
            Integer iRBedDays = Integer.valueOf((String)resp.getExtendInfoMap().get("RBedDays"));
            ConfirmInfo confirmInfo = ConfirmInfo.builder().message(String.format(info.getBlockMessage(),iRBDays-iRBedDays))
                    .title(info.getBlockTitle())
                    .positiveInfo(ConfirmInfo.PositiveInfo.builder().text(info.getBlockButton()).url(info.getButtonRedirect()).build())
                    .negativeInfo(ConfirmInfo.NegativeInfo.builder().text(NEGATIVE_TEXT).url("").build())
                    .trackName(TRACK_NAME_BLOCK)
                    .build();
            return TryLendV2Resp.builder()
                    .nextStep(TryLendV2NextStep.NEXT_STEP_CONFIRM_TOOLTIP)
                    .confirmInfo(confirmInfo).build();
        }else {
            AlertInfo alertInfo = AlertInfo.builder().message(info.getBlockMessage())
                    .title(info.getBlockTitle())
                    .trackName(TRACK_NAME_BLOCK).build();
            return TryLendV2Resp.builder()
                    .nextStep(TryLendV2NextStep.NEXT_STEP_ALERT_TOOLTIP)
                    .alertInfo(alertInfo).build();
        }
    }
}
