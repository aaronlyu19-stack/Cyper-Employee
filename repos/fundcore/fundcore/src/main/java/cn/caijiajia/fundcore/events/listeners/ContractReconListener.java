package cn.caijiajia.fundcore.events.listeners;

import cn.caijiajia.fundcore.bo.common.EsignMsg;
import cn.caijiajia.fundcore.bo.common.LprQueryResult;
import cn.caijiajia.fundcore.configuration.ESignConfigs;
import cn.caijiajia.fundcore.domain.ReconContractDiffInfo;
import cn.caijiajia.fundcore.events.ContractReconEvent;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.configmigration.ConfigurationService;
import cn.caijiajia.fundcore.service.fundcore.common.ReconContractDiffInfoService;
import cn.caijiajia.fundcore.service.fundcore.lpr.impl.DefaultLprInfoResolveService;
import cn.caijiajia.fundcore.util.UuidUtils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.assertj.core.util.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEvent;
import org.springframework.context.event.EventListener;
import org.springframework.context.event.SmartApplicationListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 协议对账监听器
 * 监听协议发送动作，记录对账信息
 */
@Service
@Slf4j
public class ContractReconListener {

    @Autowired
    private ReconContractDiffInfoService reconContractDiffInfoService;

    @Autowired
    private ESignConfigs eSignConfigs;

    @Autowired
    private DefaultLprInfoResolveService defaultLprInfoResolveService;

    @Autowired
    private ConfigurationService configurationService;


    private static final List<String> PARAM_KEYS = new ArrayList<>();

    static {
        PARAM_KEYS.add("interestrate");
    }



    @Async(value = "bizflowThreadPoolExecutor")
    @EventListener
    public void onApplicationEvent(ContractReconEvent event) {
        try {
            ContractReconEvent contractReconEvent = event;
            if (StringUtils.isBlank(contractReconEvent.getBank())) {
                log.warn("协议对账监听异常，bank信息为空，event：{}", JSON.toJSONString(contractReconEvent));
                return;
            }

            log.info("接收到协议对账事件，开始处理：{}",JSON.toJSONString(event));

            if (!supportsFunds(contractReconEvent)) {
                log.warn("协议对账不支持该资方，请添加配置，bank:{}",contractReconEvent.getBank());
                return;
            }
            //过滤需要监听处理的消息数据
            filterMessage(contractReconEvent);

            log.info("协议对账事件，过滤后的消息为：{}",JSON.toJSONString(contractReconEvent));

            DbKeyThreadlocalStore.setBankThreadLocal(contractReconEvent.getBank());

            addReconContractDiffInfo(contractReconEvent);

        } catch (Exception e) {
            log.warn("协议对账监听异常,event：{}",JSON.toJSONString(event),e);
        }finally {
            DbKeyThreadlocalStore.clearBankThreadLocal();
        }


    }

    private void filterMessage(ContractReconEvent contractReconEvent) {
        List<EsignMsg> lists = (List<EsignMsg>) contractReconEvent.getSource();
        lists = lists.stream().filter(esignMsg -> {
            for (Map.Entry<String,Object> entry : esignMsg.getParam().entrySet()) {
                if (PARAM_KEYS.contains(entry.getKey())) {
                    return true;
                }
            }
            return false;
        }).collect(Collectors.toList());
        contractReconEvent.setSource(lists);

    }

    private void addReconContractDiffInfo(ContractReconEvent contractReconEvent) {
        List<EsignMsg> lists = (List<EsignMsg>) contractReconEvent.getSource();
        for (EsignMsg esignMsg : lists) {

            try {
                ReconContractDiffInfo info = new ReconContractDiffInfo();
                info.setBizSerial(UuidUtils.getUuid());
                info.setStageOrderNo(esignMsg.getBizSerial());
                info.setFund(contractReconEvent.getBank());
                info.setUid(esignMsg.getBorrowerUid());
                info.setTemplateCode(esignMsg.getTemplateCode());
                for (Map.Entry<String,Object> entry : esignMsg.getParam().entrySet()) {
                    if (PARAM_KEYS.contains(entry.getKey())) {
                        info.setFieldName(entry.getKey());
                        info.setFieldType("String");
                        info.setOriginalVal(genOriginalVal(contractReconEvent.getBank(),contractReconEvent.getAssetId(),entry.getKey()));
                        info.setTransformVal(genTransFormVal(contractReconEvent.getBank(),entry));
                        info.setExtParams(genExtParams(entry.getKey()));
                        info.setParamsSnapshot(JSON.toJSONString(esignMsg));
                        info.setFund(contractReconEvent.getBank());
                        this.reconContractDiffInfoService.insertOrUpdateReconContractDiffInfo(info);
                    }

                }
            } catch (Exception e) {
                log.warn("协议对账监听插入数据异常,{}",JSON.toJSONString(esignMsg),e);
            }


        }
    }

    private String genTransFormVal(String bank, Map.Entry<String, Object> entry) {
        if ("interestrate".equalsIgnoreCase(entry.getKey())) {
            return new BigDecimal(entry.getValue().toString()).setScale(2,BigDecimal.ROUND_HALF_UP).toString();
        }
        return entry.getValue().toString();

    }

    private String genExtParams(String key) {
        //获取LPR基准利率，以百信LPR基准利率为准
        if (key.equalsIgnoreCase("interestrate")) {
            LprQueryResult lprResult = defaultLprInfoResolveService.getLprInfo("AIBANK");
            BigDecimal lprRate = new BigDecimal(lprResult.getBaseRate()).multiply(new BigDecimal(100));
            JSONObject jsonObject = new JSONObject();
            jsonObject.fluentPut("lprRate", lprRate.toString());
            return JSON.toJSONString(jsonObject);

        }
        return null;
    }

    private String genOriginalVal(String bank,String assetId,String key) {

        //获取资金成本
        if (key.equalsIgnoreCase("interestrate")) {
            String fundInterestRate = this.configurationService.getInterestRate(bank, assetId);
            if (StringUtils.isBlank(fundInterestRate)) {
                return "0";
            }
            BigDecimal interestRate = new BigDecimal(fundInterestRate).setScale(2, BigDecimal.ROUND_HALF_UP);
            return interestRate.toString();

        }
        throw new RuntimeException(String.format("为获取到资金成本配置：bank:%s,key:%s",bank,key));
    }

    public boolean supportsFunds(ContractReconEvent contractReconEvent) {
        List<String> funds = Optional.ofNullable(eSignConfigs.getEsignReconFunds()).orElse(Lists.newArrayList());
        return funds.contains(contractReconEvent.getBank());
    }





}
