package cn.caijiajia.hbloandeal.service.lend.trylend;

import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.lend.resp.TryLendResp;
import cn.caijiajia.lendengine.common.bo.AssetBank;
import cn.caijiajia.loan.common.req.order.GetStageOrdersReq;
import cn.caijiajia.loan.common.req.order.GetStageOrdersResp;
import cn.caijiajia.loan.proxy.LoanFeignClientProxy;
import cn.caijiajia.loanproduct.common.constant.StageOrderStatus;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * @ClassName UserLendDataService
 * @Author wangzhenbin
 * @Date 2019/6/12 2:41 PM
 * @Version 1.0
 **/
@Service
@Slf4j
public class UserLendDataService {

    @Autowired
    private Configs configs;

    @Autowired
    private LoanFeignClientProxy loanStageOrderDelegator;

    public boolean isFirstLend(String uid) {
        GetStageOrdersReq getStageOrdersReq = new GetStageOrdersReq();
        getStageOrdersReq.setIncludePlan(false);
        getStageOrdersReq.setUid(uid);
        if (configs.getFirstLendOptimize() != null && configs.getFirstLendOptimize() == 1) {
            getStageOrdersReq.setStatuses(StringUtils.join(Arrays.asList(StageOrderStatus.LENDING.name(),
                    StageOrderStatus.EXCEED.name(),
                    StageOrderStatus.PAY_OFF.name(),
                    StageOrderStatus.THIRD_PAYING.name()), ","));
        }
        GetStageOrdersResp getStageOrdersResp = JSONObject.parseObject(JSONObject.toJSONString(loanStageOrderDelegator.getStageOrders(
                getStageOrdersReq.getUid(),
                getStageOrdersReq.getOrderNo(),
                null,
                getStageOrdersReq.getCreationSerial(),
                getStageOrdersReq.getIncludePlan(),
                getStageOrdersReq.getAccountNo(),
                getStageOrdersReq.getStatuses(),
                getStageOrdersReq.getIncludeCardNo(),
                getStageOrdersReq.getChannel()
        )), GetStageOrdersResp.class);
        return getStageOrdersResp == null || CollectionUtils.isEmpty(getStageOrdersResp.getOrderInfoList());
    }

    public TryLendResp.ConfirmInfo buildConfirmInfo(String title, String message, String positiveText, String positiveUrl, String trackName) {
        return TryLendResp.ConfirmInfo.builder()
                .title(title)
                .message(message)
                .negativeInfo(null)
                .positiveInfo(TryLendResp.ConfirmInfo.PositiveInfo.builder()
                        .text(positiveText)
                        .url(positiveUrl).build())
                .trackName(trackName)
                .build();
    }

    public TryLendResp.ConfirmInfo buildDsConfirmInfo(String title, String message, String positiveText, String positiveUrl, String negativeText, String trackName) {
        return TryLendResp.ConfirmInfo.builder()
                .title(title)
                .message(message)
                .negativeInfo(TryLendResp.ConfirmInfo.NegativeInfo.builder()
                        .text(negativeText)
                        .build())
                .positiveInfo(TryLendResp.ConfirmInfo.PositiveInfo.builder()
                        .text(positiveText)
                        .url(positiveUrl).build())
                .trackName(trackName)
                .build();
    }

}
