package cn.caijiajia.fundcore.service.fundcore.esign.push;

import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.bo.common.EsignMsg;
import cn.caijiajia.fundcore.bo.config.EsignConfig;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.config.groovy.GroovyBean;
import cn.caijiajia.fundcore.config.groovy.GroovyScriptContentConfigs;
import cn.caijiajia.fundcore.config.groovy.GroovyScriptSupportOperationEnum;
import cn.caijiajia.fundcore.configuration.ESignConfigs;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.context.SpringApplicationContextManager;
import cn.caijiajia.fundcore.domain.ContractLog;
import cn.caijiajia.fundcore.events.ContractReconEvent;
import cn.caijiajia.fundcore.infrustracture.mq.producer.ESignProducer;
import cn.caijiajia.fundcore.service.fundcore.common.ContractLogService;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.util.*;

import static java.util.stream.Collectors.toList;

/**
 * 签约消息推送
 *
 * @Author wangjingyuan
 * @Date 2019-06-20 11:23
 * @Version 1.0
 **/
@Slf4j
@Service
public class ESignMsgSendCompositeService {

    @Autowired
    private Map<String, IESignMsgSendService> services;
    @Autowired
    private ESignProducer eSignProducer;
    @Autowired
    private ESignConfigs eSignConfigs;
    @Autowired
    private ContractLogService contractLogServices;

    @Autowired
    private ApplicationContext applicationContext;

    @Resource
    private GroovyScriptContentConfigs groovyScriptContentConfigs;

    /**
     * 封装并推送ESign信息
     *
     * @param interfaceIds
     * @param lendTransBo
     */
    public void pushESignMsg(List<String> interfaceIds, LendTransBo lendTransBo) {
        log.info("准备推送esign消息{}",JSONObject.toJSONString(lendTransBo));
        List<EsignMsg> esignMsgs = buildEsignMsg(interfaceIds, lendTransBo);
        contractLogServices.batchInsert(esignMsgs);
        // 推送Esign队列
        eSignProducer.sendESignMessage(esignMsgs);

        log.info("开始发送协议对账事件");
        applicationContext.publishEvent(new ContractReconEvent<>(lendTransBo.getBank(),lendTransBo.getLendForm().getAssetId(),esignMsgs));
    }

    /**
     * 封装并推送ESign信息
     *
     * @param interfaceIds
     * @param lendTransBo
     */
    public void pushESignMsgWithoutDb(List<String> interfaceIds, LendTransBo lendTransBo) {
        // 推送Esign队列
        eSignProducer.sendESignMessage(buildEsignMsg(interfaceIds, lendTransBo));

        log.info("开始发送协议对账事件,{}", JSON.toJSONString(lendTransBo));
        applicationContext.publishEvent(new ContractReconEvent<>(lendTransBo.getBank(),lendTransBo.getLendForm().getAssetId(),buildEsignMsg(interfaceIds, lendTransBo)));
    }

    public List<EsignMsg> buildEsignMsg(List<String> interfaceIds, LendTransBo lendTransBo) {
        return interfaceIds.stream().map(interfaceId -> {
            EsignConfig.BankEsignInfo bankESignInfo = eSignConfigs.getESignInfos().get(interfaceId);
            if (bankESignInfo == null) {
                log.warn(String.format("%s不存在对应的合同配置", interfaceId));
                return null;
            }
            EsignMsg eSignMsg = confirmESignMsgService(lendTransBo.getBank()).get(bankESignInfo.getAssembleClassName()).encapsulateMsg(bankESignInfo, lendTransBo);
            // 如果为修复协议，repair设为true
            if(lendTransBo.isFixEsignFlag()){
                eSignMsg.setRepair("true");
            }
            log.info("推送Esign消息*：{}", JSONObject.toJSONString(eSignMsg));
            return eSignMsg;
        }).collect(toList());
    }

    public List<EsignMsg> buildEsignMsgRepair(List<String> interfaceIds, LendTransBo lendTransBo) {
        return interfaceIds.stream().map(interfaceId -> {
            EsignConfig.BankEsignInfo bankESignInfo = eSignConfigs.getESignInfos().get(interfaceId);
            if (bankESignInfo == null) {
                log.warn(String.format("%s不存在对应的合同配置", interfaceId));
                return null;
            }
            EsignMsg eSignMsg = confirmESignMsgService(lendTransBo.getBank()).get(bankESignInfo.getAssembleClassName()).encapsulateMsg(bankESignInfo, lendTransBo);
            // 如果为修复协议，repair设为true
            if(lendTransBo.isFixEsignFlag()){
                eSignMsg.setRepair("true");
            }
            log.info("推送Esign消息*：{}", JSONObject.toJSONString(eSignMsg));
            return eSignMsg;
        }).collect(toList());
    }

    public void pushESignMsgWithoutDb(List<String> interfaceIds, LendTransBo lendTransBo, List<ContractLog> contractLogs) {
        List<String> contractNames = Lists.transform(contractLogs, ContractLog::getContractName);
        List<EsignMsg> eSignMsgs = interfaceIds.stream().map(interfaceId -> {
            EsignConfig.BankEsignInfo bankESignInfo = eSignConfigs.getESignInfos().get(interfaceId);
            if (contractNames.contains(bankESignInfo.getTemplateCode())) {
                EsignMsg eSignMsg = confirmESignMsgService(lendTransBo.getBank()).get(bankESignInfo.getAssembleClassName()).encapsulateMsg(bankESignInfo, lendTransBo);
                log.info("推送Esign消息：{}", JSONObject.toJSONString(eSignMsg));
                return eSignMsg;
            }
            return null;
        }).collect(toList());
        // 推送Esign队列
        eSignMsgs.removeAll(Collections.singleton(null));
        eSignProducer.sendESignMessage(eSignMsgs);

        log.info("开始发送协议对账事件");
        applicationContext.publishEvent(new ContractReconEvent<>(lendTransBo.getBank(),lendTransBo.getLendForm().getAssetId(),eSignMsgs));
    }

    /**
     * 确定使用哪种bean：JavaBean or GroovyBean
     */
    private Map<String, IESignMsgSendService> confirmESignMsgService(String bank) {
        Map<String, IESignMsgSendService> eSignMsgSendServiceMap;
        Map<String, List<String>> scriptOpenedBankMap = groovyScriptContentConfigs.getGroovyScriptOpenedBankMap();
        if (scriptOpenedBankMap.containsKey(bank)
                && scriptOpenedBankMap.get(bank).contains(GroovyScriptSupportOperationEnum.ESIGN_MSG.getOperation())) {
            log.info("构建esign数据走groovy脚本逻辑，bank=[{}]", bank);
            eSignMsgSendServiceMap = getGroovyBeanMap(bank);
        } else {
            eSignMsgSendServiceMap = services;
        }
        return eSignMsgSendServiceMap;
    }

    /**
     * 将services中的groovy bean移除
     */
    @PostConstruct
    private void excludeGroovyBean() {
        if (MapUtils.isEmpty(services)) {
            return;
        }
        Iterator<Map.Entry<String, IESignMsgSendService>> iterator = services.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<String, IESignMsgSendService> entry = iterator.next();
            IESignMsgSendService eSignMsgSendService = services.get(entry.getKey());
            if (eSignMsgSendService != null && eSignMsgSendService.getClass().isAnnotationPresent(GroovyBean.class)) {
                iterator.remove();
            }
        }
    }

    /**
     * 从applicationContext获取IESignMsgSendService的groovy bean，并且标记了type=esign
     *
     * @param bank 资方名称
     * @return 实现了IESignMsgSendServiced的groovy bean的Map
     */
    private Map<String, IESignMsgSendService> getGroovyBeanMap(String bank) {
        List<IESignMsgSendService> eSignMsgSendServices = SpringApplicationContextManager.getGroovyTargetServices(IESignMsgSendService.class, BankEnum.valueOf(bank), "esign");
        if(CollectionUtils.isEmpty(eSignMsgSendServices)){
            throw new CjjServerException(ErrorResponse.SYSTEM_ERROR_CODE, String.format("未找到合适的groovy脚本实现的电子签章IESignMsgSendService，bank=[%s]", bank));
        }
        Map<String, IESignMsgSendService> map = new HashMap<>(16);
        for (IESignMsgSendService service : eSignMsgSendServices) {
            String clazzName = service.getClass().getSimpleName();
            map.put(clazzName.substring(0, 1).toLowerCase() + clazzName.substring(1), service);
        }
        return map;
    }
}
