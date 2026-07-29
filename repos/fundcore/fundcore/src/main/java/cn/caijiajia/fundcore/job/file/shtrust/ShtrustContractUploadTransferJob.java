package cn.caijiajia.fundcore.job.file.shtrust;

import cn.caijiajia.bankgateway.common.constant.StageOrderStatus;
import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.bizflow.process.domain.BfFlowInfo;
import cn.caijiajia.bizflow.process.mapper.BfFlowInfoMapper;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.bo.config.EsignConfig;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.config.job.ShtrustJobActive;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.configuration.ESignConfigs;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.ContractLog;
import cn.caijiajia.fundcore.domain.ContractLogExample;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StageOrderExample;
import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.mapper.ContractLogMapper;
import cn.caijiajia.fundcore.mapper.StageOrderMapper;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.BfFlowService;
import cn.caijiajia.fundcore.service.fundcore.esign.support.ESignConfigAnalysisService;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.util.Strings;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@JobInfo(jobName = "shtrustContractUploadTransferJob")
@ShtrustJobActive
public class ShtrustContractUploadTransferJob extends FundcoreJobExecutor {
    @Autowired
    protected Configs configs;
    @Autowired
    protected BfFlowInfoMapper bfFlowInfoMapper;
    @Autowired
    protected BfFlowService bfFlowService;
    @Autowired
    protected BizFlowFactory bizFlowFactory;
    @Autowired
    private StageOrderMapper stageOrderMapper;
    @Autowired
    private ESignConfigs eSignConfigs;
    @Autowired
    private ContractLogMapper contractLogMapper;

    @Autowired
    private ESignConfigAnalysisService eSignConfigAnalysisService;


    @Override
    protected void executeInternal(String externalData) {
        try {

            // 判断是否有限制日期
            Date startDt;
            String bank = DbKeyThreadlocalStore.getBankThreadLocal();
            if (Strings.isNotEmpty(externalData)) {
                if (externalData.contains(":")) {
                    String[] dateStrAry = externalData.split(":");
                    Date beginDate = DateUtils.stringToDate(dateStrAry[0], DateStyle.YYYYMMDD);
                    Date endDate = DateUtils.stringToDate(dateStrAry[1], DateStyle.YYYYMMDD);
                    while (beginDate.compareTo(endDate) <= 0) {
                        process(beginDate);
                        beginDate = new DateTime(beginDate).plusDays(1).toDate();
                    }
                } else if (isJsonArray(externalData)) {
                    List<String> dateStrs = JSONArray.parseArray(externalData, String.class);
                    for (String dateStr : dateStrs) {
                        startDt = DateUtils.stringToDate(dateStr, "yyyyMMdd");
                        process(startDt);
                    }
                } else {
                    startDt = DateUtils.stringToDate(externalData, "yyyyMMdd");
                    process(startDt);
                }
            } else {
                startDt = DateTime.now().plusDays(-1).toDate();
                process(startDt);

            }
        } catch (CjjServerException | CjjClientException e) {
            throw e;
        } catch (Exception e) {
            log.warn("上传文件失败", e);
            throw new CjjServerException(ErrorResponse.CONTRACT_UPLOAD_ERR_CODE, "上传文件失败");
        }
    }

    /***
     * 判断是否是jsonarray
     * @param jsonStr
     * @return
     */
    public boolean isJsonArray(String jsonStr) {
        try {
            JSONArray.parseArray(jsonStr, String.class);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public void process(Date date) {
        List<EsignConfig.BankEsignInfo> eSignInfos = eSignConfigAnalysisService.getTmplCodeInfo(DbKeyThreadlocalStore.getBankThreadLocal());
        if (eSignInfos == null || eSignInfos.size() == 0) {
            log.warn("本应用不支持或未配置资方：" + DbKeyThreadlocalStore.getBankThreadLocal());
            return;
        }
        // 获取待处理的esign的接口Id及模板Code
        Map<String, String> idCodeMappings = eSignInfos.stream()
                .collect(Collectors.toMap(EsignConfig.BankEsignInfo::getTemplateCode, EsignConfig.BankEsignInfo::getInterfaceId));
        List<String> tmplCodes = Lists.newArrayList(idCodeMappings.keySet());
        Integer count = getCount(date);
        Integer begin = 0;
        Integer limit = limit();
        while (count > begin) {
            StageOrderExample stageOrderExample = createStageOrderExample(date);
            stageOrderExample.setOrderByClause("id limit " + begin + "," + limit);
            List<StageOrder> orders = stageOrderMapper.selectByExample(stageOrderExample);
            for (StageOrder order : orders) {
                String orderNo = order.getStageOrderNo();
                // 查询订单的合同记录
                ContractLogExample clExample = new ContractLogExample();
                clExample.createCriteria()
                        .andContractNameIn(tmplCodes)
                        .andStateEqualTo(BizFlowStatus.SUCCESS.toString())
                        .andContractSerialEqualTo(order.getStageOrderNo());
                List<ContractLog> contractLogs = contractLogMapper.selectByExample(clExample);
                if (CollectionUtils.isNotEmpty(contractLogs)) {
                    try {
                        LendForm lendForm = new LendForm();
                        lendForm.setStageOrderNo(orderNo);
                        lendForm.setUid(order.getUid());
                        lendForm.setBank(order.getFund());
                        lendForm.setAssetId(order.getAssetId());
                        BfFlowInfo flowInfo = bfFlowService.queryBfFlow(order.getBizSerial(), BizFlowStatus.SUCCESS);
                        LendTransBo lendTransBo;
                        if (flowInfo != null && StringUtils.isNotBlank(flowInfo.getRequestParam())) {
                            lendTransBo = JSONObject.parseObject(JSONObject.parseObject(flowInfo.getRequestParam()).getString("value"), LendTransBo.class);
                        } else {
                            lendTransBo = LendTransBo.builder().lendForm(lendForm).bank(order.getFund()).assetId(order.getAssetId()).build();
                        }
                        String bsKey = configs.getContractUploadBsKey().get(DbKeyThreadlocalStore.getBankThreadLocal());
                        String bizSerial = String.join("_", orderNo, bsKey, DateUtils.dateToString(new Date(), DateStyle.YYYYMMDD));
                        log.info("创建协议上传资方业务流:{}", bizSerial);
                        bizFlowFactory.runBizFlow(DbKeyThreadlocalStore.getBankThreadLocal(), bsKey, bizSerial, Maps.newHashMap(), lendTransBo);
                    } catch (Exception e) {
                        log.warn(String.format("订单%s的合同推送失败，等待下次重试", orderNo, e));
                    }
                } else {
                    log.info("{}当前订单协议未生成，需推送esign", orderNo);
                }
            }
            begin += limit;
        }
    }

    @Override
    public String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.SHTRUST.name());
        return externalData;
    }


    public Integer limit() {
        return 500;
    }

    private StageOrderExample createStageOrderExample(Date date) {
        StageOrderExample stageOrderExample = new StageOrderExample();
        if (eSignConfigs.getEsignOrderbyHbStatus().contains(DbKeyThreadlocalStore.getBankThreadLocal())) {
            stageOrderExample.createCriteria()
                    .andBizDateEqualTo(new DateTime(date).withTimeAtStartOfDay().toDate())
                    .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
        } else {
            stageOrderExample.createCriteria().andHbStatusIn(
                    Lists.newArrayList(StageOrderStatus.LENDING.toString(), StageOrderStatus.PAY_OFF.toString()))
                    .andBizDateEqualTo(new DateTime(date).withTimeAtStartOfDay().toDate())
                    .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
        }
        return stageOrderExample;
    }

    public Integer getCount(Date date) {
        return stageOrderMapper.countByExample(createStageOrderExample(date));
    }
}
