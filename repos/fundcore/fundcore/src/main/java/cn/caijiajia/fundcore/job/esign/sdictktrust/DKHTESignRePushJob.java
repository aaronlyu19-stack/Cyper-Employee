package cn.caijiajia.fundcore.job.esign.sdictktrust;

import cn.caijiajia.bizflow.process.domain.BfFlowInfo;
import cn.caijiajia.bizflow.process.service.BizFlowEngineService;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.service.fundcore.common.ContractLogService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.esign.push.ESignMsgSendCompositeService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Splitter;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;

import java.util.Date;
import java.util.List;
import java.util.Optional;

/**
 * ESign消息重推送
 *
 * @Author wangjingyuan
 * @Date 2019-06-23 17:24
 * @Version 1.0
 **/
@Slf4j
public class DKHTESignRePushJob extends FundcoreJobExecutor {

    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private ESignMsgSendCompositeService eSignMsgSendCompositeService;
    @Autowired
    private BizFlowEngineService bizFlowEngineService;
    @Autowired
    private ContractLogService contractLogService;

    private static final String INTERFACE_ID = "sdictktrust.dkht.contract_1";

    @Override
    protected void executeInternal(String externalData) {
        // 查询放款成功的订单
        List<String> externalList = Splitter.on(",").splitToList(externalData);
        if (CollectionUtils.isEmpty(externalList)) {
            log.warn("执行Job，传入数据有误，{}", externalData);
            return;
        }

        Date date = DateUtils.stringToDate(externalList.get(0), DateStyle.YYYYMMDD);
        String stageOrderNoGroup = externalList.size() > 0 ? externalList.get(1) : null;
        List<String> tmplCodes = Lists.newArrayList("guotou_dkht", "guotou1_dkht");

        List<String> stageOrderNos = Optional.ofNullable(stageOrderNoGroup).map(Splitter.on("|")::splitToList).orElse(null);
        List<StageOrder> stageOrders = stageOrderService.querySuccessStageOrderByDateAndOrderNo(date, stageOrderNos);

        for (StageOrder order : stageOrders) {
            String orderNo = order.getStageOrderNo();
            contractLogService.deleteLogByNameListAndSerial(tmplCodes, order.getStageOrderNo());

            BfFlowInfo bizFlowTaskByBizSerial = bizFlowEngineService.findBizFlowTaskByBizSerial(order.getBizSerial());
            if (bizFlowTaskByBizSerial == null) {
                log.warn("订单{}推送失败，等待下次重试", orderNo);
                return;
            }
            JSONObject jsonObject = JSONObject.parseObject(bizFlowTaskByBizSerial.getRequestParam());
            String value = jsonObject.getString("value");
            LendTransBo lendTransBo = JSONObject.parseObject(value, LendTransBo.class);
            try {
                eSignMsgSendCompositeService.pushESignMsgWithoutDb(Lists.newArrayList(INTERFACE_ID), lendTransBo);
            } catch (Exception e) {
                log.warn(String.format("订单%s的合同推送失败，请等待下次重试", orderNo), e);
            }
        }
    }
}
