package cn.caijiajia.hbloandeal.service;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.common.constant.ErrorResponseConstants;
import cn.caijiajia.hbloandeal.config.ApiChannelCoreConfiguration;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.delegator.TradeOrderFeignClient;
import cn.caijiajia.hbloandeal.util.LoandealUtils;
import cn.caijiajia.hbloandeal.util.ParameterThreadLocalUtils;
import cn.caijiajia.hbloandeal.util.ThreadPoolUtil;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.tradeorder.common.req.stageorder.StagePlanQueryReq;
import cn.caijiajia.tradeorder.common.resp.stageorder.StagePlanDom;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 从tradeorder查询订单分期
 *
 * @author Seven
 */
@Service
@Slf4j
public class HomePageService {
    @Autowired
    private Configs configs;

    @Autowired
    private TradeOrderFeignClient tradeOrderFeignClient;

    @Autowired
    private ApiChannelCoreConfiguration apiChannelCoreConfiguration;


    private static final ExecutorService executorService = ThreadPoolUtil.newFixedThreadExecutor(100);


    public List<StagePlanDom> getRepayStatsInfoFromTradeOrder(String uid, Integer dayNum) {
        int verifyTimeout = configs.getTradeOrderResultTimeout();

        //请求tradeOrder订单分期查询
        Future<List<StagePlanDom>> stagePlanDomResultFuture = buildQueryStagePlanTask(uid);

        //规定时间内是否有返回结果
        List<StagePlanDom> stagePlanDomList = getQueryStagePlanResult(stagePlanDomResultFuture, verifyTimeout);

        //过滤拍拍贷订单
        List<String> filterChannelList = apiChannelCoreConfiguration.filterChannelList();
        stagePlanDomList = stagePlanDomList.stream().filter(x-> !filterChannelList.contains(x.getChannel())).collect(Collectors.toList());
        log.debug("首页卡片我的账单获取所有待还分期 stagePlanDomList:{}",JSONObject.toJSONString(stagePlanDomList));

        //选择出7/30日待还的分期订单
        List<StagePlanDom> pendingRepayment = new ArrayList<>();
        for (StagePlanDom stagePlanDom : stagePlanDomList) {
            Date repayDate = stagePlanDom.getRepayDate();
            int days = LoandealUtils.getDiffDays(new Date(), repayDate);
            if (days <= dayNum) {
                pendingRepayment.add(stagePlanDom);
            }

            //是否存在资方降级（可能资方出问题了）
            if (pendingRepayment.stream().anyMatch(StagePlanDom::isDownGrading)) {
                throw new CjjClientException(ErrorResponseConstants.TRADEORDER_LIGHT_ASSETS_DOWNGRADING_CODE, ErrorResponseConstants.TRADEORDER_LIGHT_ASSETS_DOWNGRADING_MSG);
            }
        }

        return pendingRepayment;
    }


    /**
     * tradeOrder订单分期查询请求
     *
     * @param uid 用户id
     * @return 返回分期订单的Future
     */
    private Future<List<StagePlanDom>> buildQueryStagePlanTask(String uid) {
        final Map<String, Object> allParamsMap = ParameterThreadLocalUtils.getAllParamsMap();
        return executorService.submit(() -> {
            ParameterThreadLocalUtils.setParameterThreadLocal(allParamsMap);
            StagePlanQueryReq stagePlanQueryReq = StagePlanQueryReq.builder()
                    .fetchPendingPlan(true)
                    .allowLooseData(configs.getTradeorderTolerateSwitch() == 1)
                    .uid(uid)
                    .build();
            return tradeOrderFeignClient.queryStagePlan(stagePlanQueryReq);
        });
    }

    /**
     * 规定时间内是否有返回结果
     *
     * @param stagePlanDomResultFuture Future
     * @param verifyTimeout            超时时间
     * @return 订单分期信息
     */
    private List<StagePlanDom> getQueryStagePlanResult(Future<List<StagePlanDom>> stagePlanDomResultFuture, int verifyTimeout) {
        try {
            return stagePlanDomResultFuture.get(verifyTimeout, TimeUnit.MILLISECONDS);
        } catch (Exception e) {
            log.warn("获取tradeOrder结果超时,uid:{}", ParameterThreadLocal.getUid(), e);
            throw new CjjClientException(e);
        }
    }
}
