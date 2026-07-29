package cn.caijiajia.fundcore.service.fundcore.contract.fix;


import cn.caijiajia.aliyun.service.core.auth.AliyunVaultContext;
import cn.caijiajia.awsservice.S3Service;
import cn.caijiajia.cloud.service.oss.api.model.ListObjectsRequest;
import cn.caijiajia.cloud.service.oss.api.model.OSSObjectSummary;
import cn.caijiajia.cloud.service.oss.api.model.ObjectListing;
import cn.caijiajia.contract.common.req.ContractInfoQueryReq;
import cn.caijiajia.contract.common.resp.ContractCreatedQueryResp;
import cn.caijiajia.contract.feignclient.ContractFeignClient;
import cn.caijiajia.filegw.common.req.FileGwTransferReq;
import cn.caijiajia.filegw.common.req.SubFileTransferReq;
import cn.caijiajia.fundcore.bo.common.EsignMsg;
import cn.caijiajia.fundcore.bo.contract.FixContractDpBo;
import cn.caijiajia.fundcore.domain.ContractLog;
import cn.caijiajia.fundcore.enums.ESignStateEnum;
import cn.caijiajia.fundcore.feign.obtiandata.resp.card.CardVo;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.infrustracture.mq.producer.ESignProducer;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.ContractLogService;
import cn.caijiajia.fundcore.service.gateway.filegw.FileGwTransferAdapter;
import cn.caijiajia.fundcore.service.gateway.obtaindata.card.ObtainCardService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import cn.caijiajia.fundcore.util.UuidUtils;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;
import java.util.regex.Pattern;

@Slf4j
@Service
public class FixContractByDpService {

    @Autowired
    private ESignProducer eSignProducer;
    @Autowired
    private S3Service s3Service;
    @Resource
    private ObtainUserInfoService obtainUserInfoService;
    @Autowired
    private ObtainCardService obtainCardService;
    @Autowired
    private FileGwTransferAdapter fileGwTransferAdapter;
    @Autowired
    private ContractLogService contractLogService;
    @Autowired
    private ContractFeignClient contractFeignClient;
    @Value("${aws.s3.bucketName.contract}")
    private String contractBucket;
    private static final int SUCCESS_CODE = 200;

    private String FILE_GW_TRANSFER = "FILE_GW_TRANSFER";
    private String SEND_GENERATE_CONTRACT_MSG = "SEND_GENERATE_CONTRACT_MSG";

    private String QUERY_CONTRACT_RESULT = "QUERY_CONTRACT_RESULT";

    public void fixContract(FixContractDpBo fixContractDpBo) {
        // 解析大数据文件
        // 组装消息发送到 esign
        AtomicInteger atomicInteger = new AtomicInteger();
        Consumer<String> consumer = null;
        if (FILE_GW_TRANSFER.equals(fixContractDpBo.getFixType())) {
            consumer = transfer(atomicInteger);
        }
        if (SEND_GENERATE_CONTRACT_MSG.equals(fixContractDpBo.getFixType())) {
            consumer = sendMsg(atomicInteger, fixContractDpBo);
        }
        if (QUERY_CONTRACT_RESULT.equals(fixContractDpBo.getFixType())) {
            consumer = queryContractResultConsumer(atomicInteger, fixContractDpBo);
        }

        readOssData(fixContractDpBo, consumer);

        log.info("FixContractByDpService,已执行的总数,{}", atomicInteger.get());
    }

    /**
     * 用来补 消息生成协议
     *
     * @param atomicInteger
     * @param fixContractDpBo
     * @return
     */
    private Consumer<String> queryContractResultConsumer(AtomicInteger atomicInteger, FixContractDpBo fixContractDpBo) {
        return (line) -> {
            queryContractResult(line, fixContractDpBo);
            atomicInteger.incrementAndGet();
        };
    }

    private void queryContractResult(String line, FixContractDpBo fixContractDpBo) {
        try {
            // 资方0|订单号1|UID2|模板编号3|是否补签4|是否落表5|还款卡号6|签约日7|扩展参数8
            String separator = Optional.ofNullable(fixContractDpBo.getSeparator()).orElse("|");
            String[] dataStr = line.split(Pattern.quote(separator));
            String bank = dataStr[0];
            String orderNo = dataStr[1];
            String uid = dataStr[2];
            String templateCode = dataStr[3];
            boolean ifRecord = "1".equals(dataStr[5]);
            if (!ifRecord) {
                return;
            }
            DbKeyThreadlocalStore.setBankThreadLocal(bank);
            ContractInfoQueryReq contractInfoQueryReq = ContractInfoQueryReq.builder()
                    .uid(uid)
                    .templateCodeList(Arrays.asList(templateCode))
                    .bizSerial(orderNo).build();
            log.info("ContractEsignGenerateProcess协议查询处理中,{}", JSONObject.toJSONString(contractInfoQueryReq));
            ContractCreatedQueryResp contractCreatedQueryResp = contractFeignClient.queryContractInfo(contractInfoQueryReq);
            if (contractCreatedQueryResp != null
                    && contractCreatedQueryResp.getContractInfoList() != null
                    && !contractCreatedQueryResp.getContractInfoList().isEmpty()) {
                List<ContractCreatedQueryResp.ContractInfo> contractList = contractCreatedQueryResp.getContractInfoList();
                contractList.forEach(o -> {
                    if (SUCCESS_CODE == o.getResCode()) {
                        contractLogService.updateSuccessContractLogByEsignInterface(o.getBizSerial(), o.getTemplateCode(), o.getContractPath(), contractBucket);
                    }
                });
            }
        } finally {
            DbKeyThreadlocalStore.clearBankThreadLocal();
        }
    }

    /**
     * 用来补 消息生成协议
     *
     * @param atomicInteger
     * @param fixContractDpBo
     * @return
     */
    private Consumer<String> sendMsg(AtomicInteger atomicInteger, FixContractDpBo fixContractDpBo) {
        return (line) -> {
            EsignMsg esignMsg = buildEsignMsg(line, fixContractDpBo);
            if (esignMsg == null) {
                return;
            }
            atomicInteger.incrementAndGet();
            eSignProducer.sendESignMessage(Arrays.asList(esignMsg));
        };
    }

    /**
     * 用来调用文件网关，做文件转换
     *
     * @param atomicInteger
     * @return
     */
    private Consumer<String> transfer(AtomicInteger atomicInteger) {
        return (line) -> {
            FileGwTransferReq fileGwTransferReq = buildFileGwReq(line);
            if (fileGwTransferReq == null) {
                return;
            }
            atomicInteger.incrementAndGet();
            fileGwTransferAdapter.transfer(fileGwTransferReq);
        };

    }

    /**
     * 文件行内容
     * 资方,接口ID,桶名,源文件路径,目的日期,目的路径(可控),源文件拓展类型
     *
     * @param line
     * @return
     */
    private FileGwTransferReq buildFileGwReq(String line) {
        String[] dataArr = line.split(",");
        String bank = dataArr[0];
        String interfaceId = dataArr[1];
        String s3Bucket = dataArr[2];
        String srcFileId = dataArr[3];
        HashMap<String, Object> extFields = Maps.newHashMap();
        extFields.put("dstDate", getData(dataArr, 4));
        FileGwTransferReq fileGwTransferReq = FileGwTransferReq.builder()
                .bizSerial(UuidUtils.getUuid())
                .interfaceId(interfaceId)
                .subFileTransferReqs(Arrays.asList(SubFileTransferReq.builder()
                        .s3Bucket(s3Bucket)
                        .srcFileId(srcFileId)
                        .dstFileName(getData(dataArr, 5))
                        .srcFileExt(getData(dataArr, 6))
                        .build()))
                .extField(extFields)
                .build();
        return fileGwTransferReq;
    }


    private String getData(String[] arr, int index) {
        if (arr.length > index) {
            return arr[index];
        }
        return null;
    }

    public static final String BIGDATA_FLAG = "bigdata";

    private void readOssData(FixContractDpBo fixContractDpBo, Consumer<String> consumer) {
        String ossBucket = fixContractDpBo.getOssBucket();
        String ossPath = fixContractDpBo.getOssPath();

        // 可能会存在多个文件
        try {
            if (ossBucket.contains(BIGDATA_FLAG)) {
                AliyunVaultContext.setAccount(BIGDATA_FLAG);
            }
            log.info("FixContractByDpService,开始处理修复协议,{} ", fixContractDpBo);
            ListObjectsRequest objectsRequest = new ListObjectsRequest();
            objectsRequest.setBucketName(ossBucket);
            objectsRequest.setMaxKeys(1000);
            objectsRequest.setPrefix(ossPath);
            ObjectListing listing = s3Service.listObjects(objectsRequest);
            if (listing.getObjectSummaries().isEmpty()) {
                log.warn("FixContractByDpService,处理修复协议为空，bucketName {},ossPatch {} ", ossBucket, ossPath);
                return;
            }
            AtomicInteger atomicInteger = new AtomicInteger();
            for (OSSObjectSummary ossObjectSummary : listing.getObjectSummaries()) {
                try {
                    log.info("FixContractByDpService,bucketName:{},key:{}", ossObjectSummary.getBucketName(), ossObjectSummary.getKey());
                    try (InputStream in = s3Service.downloadFile(ossBucket, ossObjectSummary.getKey());
                         BufferedReader reader = new BufferedReader(new InputStreamReader(in))) {
                        String line;
                        while ((line = reader.readLine()) != null) {
                            consumer.accept(line);
                            atomicInteger.incrementAndGet();

                        }
                    } catch (Exception e) {
                        log.warn("FixContractByDpService,下载文件异常,{},{}", ossBucket, ossObjectSummary.getKey(), e);
                        throw new RuntimeException("FixContractByDpService，读取异常");
                    }

                } catch (Exception e) {
                    log.warn("FixContractByDpService.通过桶下载解析文件异常", e);
                }
            }
            log.info("已读取的总数,{}", atomicInteger.get());
        } catch (Exception e) {
            log.warn("FixContractByDpService,通过桶下载解析文件异常", e);
        } finally {
            if (ossBucket.contains(BIGDATA_FLAG)) {
                AliyunVaultContext.removeAccount();
            }
        }
    }

    /**
     * 文件行内容
     * 资方0|订单号1|UID2|模板编号3|是否补签4|还款卡号5|签约日6|扩展参数7
     *
     * @param line
     * @param fixContractDpBo
     * @return
     */
    private EsignMsg buildEsignMsg(String line, FixContractDpBo fixContractDpBo) {
        EsignMsg esignMsg = new EsignMsg();
        try {
            // 资方0|订单号1|UID2|模板编号3|是否补签4|是否落表5|还款卡号6|签约日7|扩展参数8
            String separator = Optional.ofNullable(fixContractDpBo.getSeparator()).orElse("|");
            String[] dataStr = line.split(Pattern.quote(separator));
            String bank = dataStr[0];
            String orderNo = dataStr[1];
            esignMsg.setBizSerial(orderNo);
            esignMsg.setBorrowerUid(dataStr[2]);
            esignMsg.setTemplateCode(dataStr[3]);
            esignMsg.setRepair(dataStr[4]);
            esignMsg.setNewCreationFlag(dataStr.length > 9 ? dataStr[9] : null);
            boolean ifRecord = "1".equals(dataStr[5]);
            String cardNo = dataStr[6];
            String signDay = dataStr[7];
            String extendParam = dataStr[8];
            // 用户申请信息
            UserApplyInfoResp userApplyInfo = getUserApplyInfo(esignMsg.getBorrowerUid());
            // 还款卡信息
            CardVo repayCardInfo = getCardVo(cardNo);

            Map<String, Object> param = new HashMap<>();
            if (userApplyInfo != null) {
                param.put("userName", userApplyInfo.getName());
                param.put("userIdNo", userApplyInfo.getIdentificationNo());
                param.put("userMobile", userApplyInfo.getMobile());
                param.put("contactAddr", StringUtils.defaultIfBlank(userApplyInfo.getIdentAddress(), userApplyInfo.getAddress()));
                param.put("userEmail", StringUtils.defaultIfBlank(userApplyInfo.getEmail(), "/"));
            }
            if (repayCardInfo != null) {
                param.put("repayCardBank", repayCardInfo.getBankName());
            }
            param.put("contractNoNew", orderNo);
            param.put("cardNo", cardNo);
            param.put("signDay", signDay);

            if (extendParam.contains("{")) {
                JSONObject extendJson = JSONObject.parseObject(extendParam);
                param.putAll(extendJson);
            }
            esignMsg.setParam(param);
            log.info("FixContractByDpService,消息体:{}", JSONObject.toJSONString(esignMsg));
            if (ifRecord) {
                DbKeyThreadlocalStore.setBankThreadLocal(bank);
                recordDb(bank, esignMsg);
            }
            return esignMsg;
        } catch (Exception e) {
            log.warn("FixContractByDpService,buildEsignMsg异常,{}", line, e);
            return null;
        } finally {
            DbKeyThreadlocalStore.clearBankThreadLocal();
        }
    }

    private void recordDb(String bank, EsignMsg esignMsg) {
        ContractLog newContractLog = new ContractLog();
        newContractLog.setContractSerial(esignMsg.getBizSerial());
        newContractLog.setContractName(esignMsg.getTemplateCode());
        newContractLog.setState(ESignStateEnum.INIT.name());
        newContractLog.setFund(bank);
        contractLogService.insertSelective(newContractLog);

    }

    private CardVo getCardVo(String cardNo) {
        try {
            return obtainCardService.getCardInfo(cardNo);
        } catch (Exception e) {
            log.warn("FixContractByDpService,getCardVo:{}", cardNo, e);
            return null;
        }
    }

    private UserApplyInfoResp getUserApplyInfo(String borrowerUid) {
        try {
            return obtainUserInfoService.getUserInfo(borrowerUid);
        } catch (Exception e) {
            log.warn("FixContractByDpService,getUserApplyInfo:{}", borrowerUid, e);
            return null;
        }
    }


}
