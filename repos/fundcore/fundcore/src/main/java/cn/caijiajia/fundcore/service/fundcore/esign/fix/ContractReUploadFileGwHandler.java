package cn.caijiajia.fundcore.service.fundcore.esign.fix;

import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundcore.bo.common.FileTransferBo;
import cn.caijiajia.fundcore.bo.common.FileTransferNode;
import cn.caijiajia.fundcore.bo.config.EsignConfig;
import cn.caijiajia.fundcore.bo.job.ContractReUploadFileGwBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.configuration.ESignConfigs;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.ContractLog;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.ContractLogService;
import cn.caijiajia.fundcore.service.fundcore.common.RedisSerivce;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.assertj.core.util.Strings;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.task.TaskExecutor;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

@Slf4j
@Component
public class ContractReUploadFileGwHandler {


    @Autowired
    private BizFlowFactory bizFlowFactory;
    @Autowired
    private ContractLogService contractLogService;
    @Autowired
    private ESignConfigs eSignConfigs;
    @Autowired
    private Configs configs;
    @Autowired
    private RedisSerivce redisSerivce;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private ContractReTransferCompositeService contractReTransferCompositeService;
    @Resource
    protected TaskExecutor taskExecutor;

    private final static String REDIS_KEY = "FUNDCORE_CONTRACT_RE_UPLOAD_FILE_GW";


    public void asyncHandleData(String externalData) {
        log.info("重推协议到文件网关，开始执行异步任务，{}", externalData);
        try {
            if (StringUtils.isBlank(externalData)) {
                throw new CjjServerException(ErrorResponse.JOB_EXECUTE_EXCEPTION_CODE, ErrorResponse.JOB_EXECUTE_EXCEPTION_MSG);
            }
            ContractReUploadFileGwBo contractReUploadFileGwBo = JSONObject.toJavaObject(JSONObject.parseObject(externalData), ContractReUploadFileGwBo.class);
            log.info("重推协议到文件网关，当前开始ID:{}", contractReUploadFileGwBo.getStartId());
            String bank = contractReUploadFileGwBo.getBank();
            DbKeyThreadlocalStore.setBankThreadLocal(bank);

            if (CollectionUtils.isEmpty(contractReUploadFileGwBo.getContractSerialList())) {
                handleByPage(contractReUploadFileGwBo);
            } else {
                handleBySerial(contractReUploadFileGwBo);
            }
        } catch (Exception e) {
            log.warn("重推协议到文件网关，开启任务异常,{}", e, externalData);
        } finally {
            DbKeyThreadlocalStore.clearBankThreadLocal();

        }
    }

    public void handleBySerial(ContractReUploadFileGwBo fileGwBo) {
        for (String contractSerial : fileGwBo.getContractSerialList()) {
            List<ContractLog> contractLogs = contractLogService.selectByOrderNoAndTemplateCodes(contractSerial, fileGwBo.getContractNames());
            log.info("获取对应协议条数:{}", contractLogs.size());
            for (ContractLog contractLog : contractLogs) {
                startBizFlow(contractLog, fileGwBo);
            }
        }

    }

    private void handleByPage(ContractReUploadFileGwBo contractReUploadFileGwBo) {
        if (contractReUploadFileGwBo.getIfCache() == 1 && redisSerivce.cacheContain(REDIS_KEY)) {
            String startID = redisSerivce.get(REDIS_KEY);
            contractReUploadFileGwBo.setStartId(Integer.parseInt(startID));

        }

        Integer count = getCount(contractReUploadFileGwBo);
        Integer begin = 0;
        Integer limit = limit(contractReUploadFileGwBo);
        while (count > begin) {
            handle(contractReUploadFileGwBo, begin, limit);
            begin += limit;
        }
    }

    private void handle(ContractReUploadFileGwBo fileGwBo, Integer begin, Integer limit) {
        try {
            List<ContractLog> contractLogs = contractLogService.querySuccessContractLog(fileGwBo.getContractNames(),
                    fileGwBo.getStartId(),
                    DateUtils.stringToDate(fileGwBo.getCreatedAt(), DateStyle.YYYYMMDD), begin, limit);
            log.info("获取对应协议条数:{}", contractLogs.size());
            for (ContractLog contractLog : contractLogs) {
                startBizFlow(contractLog, fileGwBo);
                redisSerivce.set(REDIS_KEY, contractLog.getId().toString(), 2, TimeUnit.DAYS);

            }
        } catch (Exception e) {
            log.warn(String.format("重推协议到文件网关，资方%s的Esign合同传输异常", DbKeyThreadlocalStore.getBankThreadLocal()), e);
            throw e;
        }
    }

    private void startBizFlow(ContractLog contractLog, ContractReUploadFileGwBo fileGwBo) {

        try {
            String bank = fileGwBo.getBank();
            Map<String, EsignConfig.BankEsignInfo> eSignInfos = eSignConfigs.getESignInfos();
            EsignConfig.BankEsignInfo esignInfo = eSignInfos.values().stream().filter(bankEsignInfo -> bankEsignInfo.getTemplateCode().equals(contractLog.getContractName())).findFirst().orElse(null);
            if (esignInfo == null) {
                log.warn("重推协议到文件网关，重新上传异常，未获取到网关接口id配置：{}", JSON.toJSONString(contractLog));
                return;
            }
            StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(contractLog.getContractSerial());
            FileTransferNode transferNode = contractReTransferCompositeService.transfer(stageOrder, contractLog);

            if (transferNode == null) {
                throw new CjjClientException(ErrorResponse.CONTRACT_UPLOAD_ERR_CODE, "合同未完成，等待重试");
            }
            FileTransferBo bo = FileTransferBo.builder().bank(bank).first(transferNode).build();
            String bizSerial = Strings.concat(contractLog.getContractSerial(), "_", contractLog.getId(), "_", System.currentTimeMillis());
            String bsKey = configs.getContractUploadBsKey().get(bank);
            bizFlowFactory.createBizFlow(Optional.ofNullable(bsKey).orElse(fileGwBo.getBsKey()), bizSerial, Maps.newHashMap(), bo);
        } catch (Exception e) {
            log.warn("重推协议到文件网关，创建业务流异常:{}", JSON.toJSONString(contractLog), e);
            throw e;
        }
    }

    private Integer limit(ContractReUploadFileGwBo contractReUploadFileGwBo) {
        return contractReUploadFileGwBo.getLimit();
    }

    private Integer getCount(ContractReUploadFileGwBo fileGwBo) {
        if (fileGwBo.getCount() != null) {
            return fileGwBo.getCount();
        }
        return contractLogService.countSuccessContractLog(fileGwBo.getContractNames(),
                fileGwBo.getStartId(),
                DateUtils.stringToDate(fileGwBo.getCreatedAt(), DateStyle.YYYYMMDD));
    }


}
