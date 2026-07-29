package cn.caijiajia.fundcore.service.fundcore.esign.recharge;

import cn.caijiajia.aliyun.service.core.auth.AliyunVaultContext;
import cn.caijiajia.cloud.service.oss.api.OssService;
import cn.caijiajia.cloud.service.oss.api.model.ListObjectsRequest;
import cn.caijiajia.cloud.service.oss.api.model.OSSObjectSummary;
import cn.caijiajia.cloud.service.oss.api.model.ObjectListing;
import cn.caijiajia.contract.common.resp.ContractNeedRechargeQueryResp;
import cn.caijiajia.filegw.common.req.HistoryDaysTransferReq;
import cn.caijiajia.filegw.common.vo.DateNode;
import cn.caijiajia.fundcore.bo.condition.CreditInfoCondition;
import cn.caijiajia.fundcore.bo.fundcorebo.CommonEsignRechargeBo;
import cn.caijiajia.fundcore.bo.req.FileOperateReq;
import cn.caijiajia.fundcore.configuration.CommonConfigs;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.CreditInfoSnapshot;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.feign.filegw.FilegwFeignClient;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.RedisSerivce;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.credit.handler.CreditInfoSnapshotService;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.assertj.core.util.Strings;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 协议回灌文件操作
 */
@Slf4j
@Service
public class ContractRechageFileOperateService {


    /**
     * 步骤：
     * 1.根据EsignRecharge_bankName/shuheFileName 判断OSS上有没有对应的协议回灌文件
     * 1.1 若存在，执行流程3
     * 1.2 若不存在，执行流程2、流程3（拉取文件并回灌） ，或执行流程2（仅拉取文件）
     * 2.若OSS上没有文件，判断协议SFTP文件路径是否多参数
     * 2.1 是，组装参数去SFTP上拉取对应的文件，文件路径目标日期为：文件目标日期 > DP-7 >授信or放款日期 > 当前日期
     * 2.1.1 若读取的是DP的文件，默认文件日期为授信or放款日期，针对有授信协议的资方，授信协议目标日期参数引用最好配置为${},避免协议跨日
     * 2.1.2 若根据订单和模板补协议回灌，则拉取指定日期的SFTP文件
     * 2.2 否，根据协议模板code、日期、BANK 分组，组装参数去SFTP上拉取对应的文件
     * 2.2.1 若文件来源于DP，默认拉取近7天的协议回灌文件
     * 2.2.2 若根据订单回灌，文件拉取目标日期的顺序为：文件目标日期>授信or放款日期 > 当前日期
     * 3.协议回灌
     * 3.1 重复步骤1，判断OSS上有没有对应的协议回灌文件
     * 3.1.1 文件存在，直接推回灌的协议文件至协议系统，流程结束
     * 3.1.2 文件不存在，流程直接结束
     * 4. 步骤2 步骤3 可单独执行
     */

    @Autowired
    private ContractRechargeToEsignService contractRechargeToEsignService;

    @Autowired
    private CreditInfoService creditInfoService;

    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private CreditInfoSnapshotService creditInfoSnapshotService;

    @Autowired
    private OssService ossService;

    @Autowired
    private FilegwFeignClient filegwFeignClient;

    @Autowired
    private Configs configs;

    @Value("${aws.s3.bucketName.bankgateway}")
    private String bucketName;

    @Autowired
    protected RedisSerivce redisSerivce;

    @Autowired
    private CommonConfigs commonConfigs;

    @Autowired
    private BizFlowFactory bizFlowFactory;

    //fundcore:contract:recharge:bank:interfaceId
    private static final String CONTRACT_RECHARGE_FILE_OPERATE = "fundcore:contract:recharge:%s:%s";

    private static String COMMON_RECHANGE_CONTRACT_BY_TEMPLATECODE = "contractRechargeByTemplateCode";


    public void contractRechargeFileOperate(FileOperateReq fileOperateReq){
        if(StringUtils.isNotBlank(fileOperateReq.getOssBucket()) && StringUtils.isNotBlank(fileOperateReq.getOssPath())){
            //根据OSS文件数据执行回灌
            List<CommonEsignRechargeBo> commonEsignRechargeBoList = this.readOssData(fileOperateReq);
            for(CommonEsignRechargeBo esignRecharge : commonEsignRechargeBoList){
                this.createBizFlow(esignRecharge);
            }

        }else if(CollectionUtils.isNotEmpty(fileOperateReq.getContractRechageBoList())){
            //根据订单号执行回灌
            for(FileOperateReq.ContractRechageBo contractRechageBo : fileOperateReq.getContractRechageBoList()){
                CommonEsignRechargeBo commonEsignRechargeBo = CommonEsignRechargeBo.builder()
                        .bank(fileOperateReq.getBank())
                        .contractTemplateCode(contractRechageBo.getContractTemplateCode())
                        .shuheFileName(contractRechageBo.getShuheFileName())
                        .stageOrderNo(contractRechageBo.getStageOrderNo())
                        .bizDate(contractRechageBo.getBizDate()).build();

                this.createBizFlow(commonEsignRechargeBo);
            }
        }
    }


    /**
     * 创建业务流
     *
     * @param commonEsignRechargeBo bo
     */
    private void createBizFlow(CommonEsignRechargeBo commonEsignRechargeBo){
        StageOrder stageOrder = stageOrderService.getStageOrderWithBLOBsByOrderNo(commonEsignRechargeBo.getStageOrderNo());
        if (stageOrder == null) {
            log.warn("ContractRechageFileOperateService[协议回灌订单信息缺失],{}", JSON.toJSONString(commonEsignRechargeBo));
            return ;
        }
        boolean isContractRechargeConf = Optional.ofNullable(configs.getContractRechargeConf()).map(v->v.containsKey(commonEsignRechargeBo.getBank())).orElse(false);
        if(!isContractRechargeConf){
            log.warn("ContractRechageFileOperateService[协议回灌配置不存在],{}", JSON.toJSONString(commonEsignRechargeBo));
            return ;
        }

        List<CommonEsignRechargeBo.TemplateCodeConfig> templateCodeConfigs =
                Optional.ofNullable(configs.getContractRechargeConf())
                        .map(v->v.get(commonEsignRechargeBo.getBank()))
                        .map(v->v.get("templateCodeConfigs"))
                        .filter(Objects::nonNull)
                        .map(JSON::toJSONString)
                        .map(v->JSON.parseArray(v, CommonEsignRechargeBo.TemplateCodeConfig.class))
                        .orElse(null);
        boolean containsTemplateCode = templateCodeConfigs != null && templateCodeConfigs.stream().anyMatch(
                templateCode -> templateCode.getTemplateCode().equals(commonEsignRechargeBo.getContractTemplateCode()));
        if(!containsTemplateCode){
            log.warn("ContractRechageFileOperateService[协议回灌配置templateCode不存在],{}", JSON.toJSONString(commonEsignRechargeBo));
            return ;
        }

        String bsKey = Optional.ofNullable(commonConfigs.getSyncBizFlowKeyConfig())
                .map(entry -> entry.get(COMMON_RECHANGE_CONTRACT_BY_TEMPLATECODE))
                .orElse(null);

        String bizSerial = Strings.concat(stageOrder.getBizSerial(), "_", System.currentTimeMillis());
        bizFlowFactory.createBizFlow(bsKey, bizSerial, new HashMap<>(), commonEsignRechargeBo);
    }

    /**
     * 组装参数调用文件网关下载
     *
     * @param commonEsignRechargeBo
     * @param beginDate
     * @param endDate
     */
    public void transferFile(CommonEsignRechargeBo commonEsignRechargeBo,Date beginDate,Date endDate,StageOrder stageOrder){
        HistoryDaysTransferReq historyDaysTransferReq = HistoryDaysTransferReq.builder()
                .interfaceId(commonEsignRechargeBo.getTemplateCodeConfig().getFilegwInterfaceId())
                .needCheckIdempotentNo(Boolean.TRUE).build();
        if(Objects.equals(commonEsignRechargeBo.getTemplateCodeConfig().isSpecialParam(),Boolean.FALSE)){
            String redisKey = String.format(CONTRACT_RECHARGE_FILE_OPERATE,commonEsignRechargeBo.getBank(),commonEsignRechargeBo.getTemplateCodeConfig().getFilegwInterfaceId());
            //获取执行的时间区间
            List<Date> excuteDate = getTimeIntervalByRedis(beginDate,endDate,redisSerivce.get(redisKey));
            if(CollectionUtils.isNotEmpty(excuteDate)){
                DateNode dateNode = DateNode.builder().begin(excuteDate.get(0)).end(excuteDate.get(excuteDate.size() -1)).build();
                historyDaysTransferReq.setHistoryDayRanges(Arrays.asList(dateNode));
                //根据时间区间和参数调用文件网关
                filegwFeignClient.historyDaysTransfer(historyDaysTransferReq);
                //重置缓存区间
                setRedisValue(beginDate,endDate,redisSerivce.get(redisKey),redisKey);
            }
        }else{
            DateNode dateNode = DateNode.builder().begin(beginDate).end(endDate).build();
            historyDaysTransferReq.setHistoryDayRanges(Arrays.asList(dateNode));
            //拓展参数
            Map<String,Object> extField = convertExtField(commonEsignRechargeBo.getContractTemplateCode(),
                    commonEsignRechargeBo.getBank(),stageOrder);
            historyDaysTransferReq.setExtField(extField);
            //根据时间区间和参数调用文件网关
            filegwFeignClient.historyDaysTransfer(historyDaysTransferReq);
        }

    }

    /**
     * 获取执行的时间区间
     *
     * @param beginDate 开始时间
     * @param endDate 结束时间
     * @param redisValue redisValue
     * @return
     */
    private List<Date> getTimeIntervalByRedis(Date beginDate,Date endDate, String redisValue){
        List<String> redisValueList = StringUtils.isNotBlank(redisValue) ? JSONArray.parseArray(redisValue,String.class) : new ArrayList<>();
        List<Date> dateList = new ArrayList<>();
        Date tempDate = beginDate;
        do{
            if(!redisValueList.contains(DateUtils.dateToString(tempDate,DateStyle.YYYYMMDD))){
                dateList.add(tempDate);
            }
            tempDate = DateUtils.addDay(tempDate,1);
        }while(tempDate.before(endDate));
        return dateList;
    }

    /**
     * 设置缓存时间为1个小时
     *
     * @param beginDate 开始时间
     * @param endDate 结束时间
     * @param redisValue redisValue
     * @param redisKey redisKey
     */
    private void setRedisValue(Date beginDate,Date endDate, String redisValue,String redisKey){
        List<String> redisValueList = StringUtils.isNotBlank(redisValue) ? JSONArray.parseArray(redisValue,String.class) : new ArrayList<>();
        Date tempDate = beginDate;
        do{
            if (!redisValueList.contains(DateUtils.dateToString(tempDate,DateStyle.YYYYMMDD))) {
                redisValueList.add(DateUtils.dateToString(tempDate,DateStyle.YYYYMMDD));
            }
            tempDate = DateUtils.addDay(tempDate, 1);
        }while (tempDate.before(endDate));
        redisSerivce.set(redisKey,JSONObject.toJSONString(redisValueList),1, TimeUnit.HOURS);
    }

    /**
     * 判断OSS上面是否有对应模板的协议回灌文件
     *
     * @param commonEsignRechargeBo
     * @param stageOrder
     * @param creditInfo
     * @return
     */
    public boolean doesObjectExist(CommonEsignRechargeBo commonEsignRechargeBo,StageOrder stageOrder,CreditInfo creditInfo){
        ContractNeedRechargeQueryResp.ContractNeedRechargeInfo contractNeedRechargeInfo = new ContractNeedRechargeQueryResp.ContractNeedRechargeInfo();
        contractNeedRechargeInfo.setShuheFileName(commonEsignRechargeBo.getShuheFileName());
        contractNeedRechargeInfo.setTemplateCode(commonEsignRechargeBo.getContractTemplateCode());
        //通过入参传的数禾文件名拼接OSS路径EsignRecharge_资方名称/协议名
        String fileName =  contractRechargeToEsignService.getContractFilePath(stageOrder,commonEsignRechargeBo.getBank(),contractNeedRechargeInfo,creditInfo);
        if(Objects.isNull(fileName)){
            //根据S3 兜底配置拼接OSS路径EsignRecharge_资方名称/协议名
            fileName = contractRechargeToEsignService.getS3FilePath(stageOrder, commonEsignRechargeBo.getBank(), commonEsignRechargeBo.getContractTemplateCode(), creditInfo);
        }
        if(fileName!=null && ossService.doesObjectExist(bucketName, fileName)) {
            return true;
        }
        return false;
    }

    /**
     *
     *
     * @param templateCode
     * @param bank
     * @param order
     * @return
     */
    public Map<String,Object> convertExtField(String templateCode, String bank, StageOrder order){
        // FileGW扩展字段
        Map<String,Object> exts = new HashMap<>();
        // 执行文件传输
        String folderName = new StringBuilder().append("/").append(bank).append("/")
                .append(templateCode).toString();
        String applyNo = order.getTransSerial();
        CreditInfo creditInfo = creditInfoService.queryCreditInfo(CreditInfoCondition.builder()
                .uid(order.getUid()).bank(order.getFund())
                .assetId(order.getAssetId()).build());

        exts.put("stageOrderNo", order.getStageOrderNo());
        exts.put("creditNo", creditInfo !=null ? creditInfo.getCreditNo() : null);
        exts.put("creditApplyNo", getCreditApplyNo(order) != null ? getCreditApplyNo(order) :(creditInfo !=null ? creditInfo.getRsv1() : null));
        exts.put("creditAt", convertCreditAt(order,creditInfo));
        exts.put("applyNo", applyNo);
        exts.put("folderName", folderName);
        exts.put("bizDt", DateUtils.dateToString(order.getBizDate(), DateStyle.YYYYMMDD));
        exts.put("date", DateUtils.dateToString(order.getBizDate(), DateStyle.YYYY_MM_DD));
        exts.put("loanNo", order.getLoanReceiptNo());
        exts.put("transSerial", order.getTransSerial());
        exts.put("loanBizNo", JSONObject.parseObject(order.getRespInfo()).getString("loanBizNo"));
        exts.put("projNo", configs.getFundAssetId().get(order.getAssetId()));
        exts.put("applySeq",applyNo);

        return exts;
    }

    /**
     * 授信日期
     *
     * @param order 订单信息
     * @param creditInfo 授信信息
     * @return 授信日期
     */
    private String convertCreditAt(StageOrder order,CreditInfo creditInfo){
        if(StringUtils.isNotBlank(order.getCreditApplyNo()) && creditInfo != null){
            CreditInfoSnapshot creditInfoSnapshot = creditInfoSnapshotService.queryCreditInfoSnapshotByApplyNo(order.getCreditApplyNo());
            return creditInfoSnapshot!=null ? DateUtils.dateToString(creditInfoSnapshot.getCreatedAt(), DateStyle.YYYYMMDD) : DateUtils.dateToString(creditInfo.getCreditAt(), DateStyle.YYYYMMDD);
        }
        return creditInfo !=null ? DateUtils.dateToString(creditInfo.getCreditAt(), DateStyle.YYYYMMDD) : null;
    }

    /**
     * 授信申请号
     *
     * @param stageOrder
     * @return
     */
    private String getCreditApplyNo(StageOrder stageOrder){
        try{
            if(Lists.newArrayList(BankEnum.MSFUND.name()).contains(stageOrder.getFund())){
                return JSONObject.parseObject(stageOrder.getRespInfo()).getString("creditApplyNo");
            }
        }catch (Exception e){
            log.warn("协议回灌获取授信流水号异常，{}",JSONObject.toJSONString(stageOrder));
        }
        return StringUtils.isNotBlank(stageOrder.getCreditApplyNo()) ? stageOrder.getCreditApplyNo() : null;
    }

    /**
     * 读取OSS文件的数据
     *
     * @param fileOperateReq
     * @return
     */
    public List<CommonEsignRechargeBo> readOssData(FileOperateReq fileOperateReq){
        String ossBucket = fileOperateReq.getOssBucket();
        String ossPath = fileOperateReq.getOssPath();
        String bank = fileOperateReq.getBank();

        try {
            if (ossBucket.contains("bigdata")) {
                AliyunVaultContext.setAccount("bigdata");
            }
            ListObjectsRequest objectsRequest = new ListObjectsRequest();
            objectsRequest.setBucketName(ossBucket);
            objectsRequest.setMaxKeys(1000);
            objectsRequest.setPrefix(ossPath);
            ObjectListing listing = ossService.listObjects(objectsRequest);
            if (listing.getObjectSummaries().isEmpty()) {
                log.warn("ContractRechageFileOperateService,读取OSS协议回灌文件为空，bank:{},bucketName:{},ossPath:{} ", bank,ossBucket, ossPath);
                return null;
            }
            AtomicInteger atomicInteger = new AtomicInteger();
            List<CommonEsignRechargeBo> commonEsignRechargeBoList = new ArrayList<>();
            for (OSSObjectSummary ossObjectSummary : listing.getObjectSummaries()) {
                try {
                    log.info("ContractRechageFileOperateService,bucketName:{},key:{}", ossObjectSummary.getBucketName(), ossObjectSummary.getKey());
                    try (InputStream in = ossService.downloadFile(ossBucket, ossObjectSummary.getKey());
                         BufferedReader reader = new BufferedReader(new InputStreamReader(in))) {
                        String line;
                        while ((line = reader.readLine()) != null) {
                            String[] split = line.split("\\|");
                            CommonEsignRechargeBo readOssData = new CommonEsignRechargeBo();
                            readOssData.setContractTemplateCode(split[0]);
                            readOssData.setStageOrderNo(split[1]);
                            readOssData.setShuheFileName(split[3]);
                            readOssData.setBank(bank);
                            commonEsignRechargeBoList.add(readOssData);
                            atomicInteger.incrementAndGet();
                        }
                    } catch (Exception e) {
                        log.warn("ContractRechageFileOperateService,下载文件异常,{},{}", ossBucket, ossObjectSummary.getKey(), e);
                        throw new RuntimeException("ContractRechageFileOperateService，读取异常");
                    }

                } catch (Exception e) {
                    log.warn("ContractRechageFileOperateService.通过桶下载解析文件异常", e);
                }
            }
            log.info("已读取的总数,{}", atomicInteger.get());
            return commonEsignRechargeBoList;
        } finally {
            if (ossBucket.contains("bigdata")) {
                AliyunVaultContext.removeAccount();
            }
        }
    }

}