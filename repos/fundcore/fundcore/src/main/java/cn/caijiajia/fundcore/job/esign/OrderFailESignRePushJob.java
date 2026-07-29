package cn.caijiajia.fundcore.job.esign;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.bizflow.process.domain.BfFlowInfo;
import cn.caijiajia.fundcore.bo.config.EsignConfig;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.ContractLog;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.ESignStateEnum;
import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.BfFlowService;
import cn.caijiajia.fundcore.service.fundcore.common.ContractLogService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.fundcore.esign.push.ESignMsgSendCompositeService;
import cn.caijiajia.fundcore.service.fundcore.esign.support.ESignConfigAnalysisService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * ESign消息重推送
 *
 * @Author wangjingyuan
 * @Date 2019-06-23 17:24
 * @Version 1.0
 **/
@Slf4j
public class OrderFailESignRePushJob extends FundcoreJobExecutor {

    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private ESignConfigAnalysisService eSignConfigAnalysisService;
    @Autowired
    private ESignMsgSendCompositeService eSignMsgSendCompositeService;
    @Autowired
    private BfFlowService bfFlowService;
    @Autowired
    private TransLogService transLogService;
    @Autowired
    private ContractLogService contractLogService;

    @Override
    protected void executeInternal(String externalData) {
        String bank = DbKeyThreadlocalStore.getBankThreadLocal();
        List<EsignConfig.BankEsignInfo> eSignInfos = eSignConfigAnalysisService.getTmplCodeInfo(bank+".REPUSH_FAIL");
        if (eSignInfos == null || eSignInfos.size() == 0) {
            log.warn("本应用不支持或未配置资方：" + bank);
            return;
        }
        // 获取待处理的esign的接口Id及模板Code
        Map<String, String> idCodeMappings = eSignInfos.stream()
                .collect(Collectors.toMap(EsignConfig.BankEsignInfo::getTemplateCode, EsignConfig.BankEsignInfo::getInterfaceId));
        List<String> tmplCodes = Lists.newArrayList(idCodeMappings.keySet());
        if (StringUtils.isNotBlank(externalData)) {
            if (externalData.contains(":")) {
                String[] dateStrAry = externalData.split(":");
                Date beginDate = DateUtils.stringToDate(dateStrAry[0], DateStyle.YYYYMMDD);
                Date endDate = DateUtils.stringToDate(dateStrAry[1], DateStyle.YYYYMMDD);
                while (beginDate.compareTo(endDate) <= 0) {
                    esignMsgSend(beginDate, tmplCodes, idCodeMappings);
                    beginDate = new DateTime(beginDate).plusDays(1).toDate();
                }
            } else {
                Date date = DateUtils.stringToDate(externalData, DateStyle.YYYYMMDD);
                esignMsgSend(date, tmplCodes, idCodeMappings);
            }
        }
    }

    public void esignMsgSend(Date date, List<String> tmplCodes, Map<String, String> idCodeMappings) {
        String bank = DbKeyThreadlocalStore.getBankThreadLocal();
        // 计算限制时间
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.MINUTE, -10);
        Date limitDt = calendar.getTime();
        // 查询放款成功的订单
        List<StageOrder> stageOrders = stageOrderService.queryStageOrder(date);
        for (StageOrder order : stageOrders) {
            String orderNo = order.getStageOrderNo();
            // 查询订单的合同记录
            List<ContractLog> contractLogs = contractLogService.selectByOrderNoAndTemplateCodes(order.getStageOrderNo(), tmplCodes);
            if (contractLogs == null || contractLogs.size() == 0) {
                try {
                    LendForm lendForm = new LendForm();
                    lendForm.setStageOrderNo(orderNo);
                    lendForm.setUid(order.getUid());
                    BfFlowInfo flowInfo = bfFlowService.queryBfFlow(order.getBizSerial(), BizFlowStatus.SUCCESS);
                    LendTransBo lendTransBo;
                    if (flowInfo != null && StringUtils.isNotBlank(flowInfo.getRequestParam())) {
                        lendTransBo = JSONObject.parseObject(JSONObject.parseObject(flowInfo.getRequestParam()).getString("value"), LendTransBo.class);
                    } else {
                        lendTransBo = LendTransBo.builder().lendForm(lendForm).build();
                    }
                    TransLog transLog = transLogService.findTransLogByBizSerial(order.getBizSerial());
                    if (transLog != null) {
                        String respCode = transLog.getRespCode();
                        //内部原因(影像缺失)导致没有发起申请
                        if (String.valueOf(ErrorResponse.FILE_GET_ERR_CODE).equals(respCode)) {
                            log.info("订单{}的合同无需推送，因自身原因:{}",orderNo,transLog.getMessage());
                            break;
                        }
                    }
                    if (lendTransBo.getInsideReject()) {
                        //内部原因(影像缺失)导致没有发起申请
                        log.info("订单{}的合同无需推送，因自身原因:{}",orderNo,transLog.getMessage());
                        break;
                    }
                    eSignMsgSendCompositeService.pushESignMsg(Lists.newArrayList(idCodeMappings.values()), lendTransBo);
                } catch (Exception e) {
                    log.warn(String.format("订单%s的合同%s推送失败，等待下次重试", orderNo,
                            JSON.toJSONString(idCodeMappings.values())), e);
                }
            } else {
                // 过滤初始化合同记录并重新推送
                contractLogs.stream()
                        .filter(log ->
                                log.getState().equals(ESignStateEnum.INIT.toString())
                                        && log.getCreatedAt().before(limitDt))
                        .forEach(contractLog -> {
                            // 合同对应的模板Code
                            String tmplCode = contractLog.getContractName();
                            // 合同对应的interfaceId
                            String interfaceId = idCodeMappings.get(tmplCode);
                            try {
                                LendForm lendForm = new LendForm();
                                lendForm.setStageOrderNo(orderNo);
                                lendForm.setUid(order.getUid());
                                BfFlowInfo flowInfo = bfFlowService.queryBfFlow(order.getBizSerial(), BizFlowStatus.SUCCESS);
                                LendTransBo lendTransBo;
                                if (flowInfo != null && StringUtils.isNotBlank(flowInfo.getRequestParam())) {
                                    lendTransBo = JSONObject.parseObject(JSONObject.parseObject(flowInfo.getRequestParam()).getString("value"), LendTransBo.class);
                                } else {
                                    lendTransBo = LendTransBo.builder().lendForm(lendForm).build();
                                }
                                eSignMsgSendCompositeService.pushESignMsgWithoutDb(Lists.newArrayList(interfaceId), lendTransBo);
                            } catch (Exception e) {
                                log.warn(String.format("订单%s的合同%s推送失败，等待下次重试", orderNo, tmplCode), e);
                            }
                        });
            }
        }
    }
}
