package cn.caijiajia.channelcore.difference.jingdong.service;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendOrderExtWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendOrderWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.*;
import cn.caijiajia.channelcore.difference.jingdong.config.JingdongFilePushPropertiesConfig;
import cn.caijiajia.channelcore.difference.jingdong.constants.JingdongSystemConstant;
import cn.caijiajia.channelcore.difference.jingdong.processor.pipeline.JingdongLendFilePushSftpPipeline;
import cn.caijiajia.channelcore.difference.jingdong.web.filter.util.DesSecurityManager;
import cn.caijiajia.channelcore.enums.*;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.integration.http.feign.esign.EsignFeignClient;
import cn.caijiajia.channelcore.module.remoting.rpc.job.pipeline.trigger.CommonPipelineServiceImpl;
import cn.caijiajia.channelcore.service.common.batchfile.impl.TradeBatchDetailFileServiceImpl;
import cn.caijiajia.channelcore.service.common.batchfile.impl.TradeBatchFileServiceImpl;
import cn.caijiajia.channelcore.service.common.card.ICardBasicService;
import cn.caijiajia.channelcore.service.config.Configs;
import cn.caijiajia.channelcore.service.localized.TradeBatchDetailFileService;
import cn.caijiajia.channelcore.service.localized.TradeBatchFileService;
import cn.caijiajia.channelcore.utilities.ftp.FtpSupport;
import cn.caijiajia.channelcore.utilities.ftp.SftpCommons;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.cloud.service.oss.api.OssService;
import cn.caijiajia.esign.common.bo.SnapshotResponse;
import cn.hutool.core.lang.UUID;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.ResourceUtils;

import javax.annotation.Resource;
import java.util.Base64;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.*;

import static cn.caijiajia.channelcore.difference.jingdong.constants.JingdongSystemConstant.RouteName_Code;

@Service
@Slf4j
public class JingdongLendFileUploadService {

    @Autowired
    private OssService ossService;
    @Autowired
    private TradeBatchDetailFileServiceImpl tradeBatchDetailFileServiceImpl;
    @Autowired
    private EsignFeignClient esignFeignClient;
    @Autowired
    private TradeBatchFileServiceImpl tradeBatchFileServiceImpl;
    @Autowired
    private LendOrderWrapMapper lendOrderWrapMapper;
    @Autowired
    private JingdongFilePushPropertiesConfig jingdongFilePushPropertiesConfig;
    @Resource
    private Configs configs;
    @Value("${caijiajia.aliyun.oss.objStore.bucketName}")
    private String bucketName;
    @Autowired
    private UserApplyWrapMapper userApplyWrapMapper;
    @Autowired
    private CommonPipelineServiceImpl commonPipelineServiceImpl;
    @Autowired
    private TradeBatchFileService tradeBatchFileService;
    @Autowired
    private TradeBatchDetailFileService tradeBatchDetailFileService;
    @Autowired
    private JingdongLendFilePushSftpPipeline jingdongLendFilePushSftpPipeline;
    @Autowired
    private LendOrderExtWrapMapper lendOrderExtWrapMapper;
    @Resource
    private ICardBasicService cardBasicService;

    private static final SimpleDateFormat SDF_DATE = new SimpleDateFormat("yyyyMMdd");


    private static final String fileType = "签章协议";
    private static final String fileName = "签章协议";

    @Transactional(transactionManager = "transactionManager")
    public void lendFileHandle(String batchNo) {
        List<TradeBatchFile> batchList = tradeBatchFileServiceImpl
                .findAllByChannelAndFileTypeAndBatchNo(JingdongSystemConstant.RouteName_Code, fileType, batchNo);
        if (!batchList.isEmpty()) {
            log.info(">>>检测到 {},{},{} 已存在! 忽略.", fileType, fileName, batchNo);
            return;
        }

        String fileDate;
        try {
            fileDate = DateUtil.getDateAddN(batchNo, -1);
        } catch (Exception e) {
            log.error("解析日期异常.", e);
            throw new RuntimeException("解析日期异常.", e);
        }
        // T-1日订单
        List<String> lendOrders = lendOrderExtWrapMapper.queryLendOrdersByChannelAndBatchNo(RouteName_Code, fileDate, LendOrderExtStatusEnum.SUCCESS.name());
        log.info("jingdong lendFileHandle fileDate={},lendOrders={}", fileDate, JSONObject.toJSONString(lendOrders));
        if (CollectionUtils.isEmpty(lendOrders)) {
            return;
        }
        ///////
        TradeBatchFile batchFile = new TradeBatchFile();
        batchFile.setBatchNo(batchNo);
        batchFile.setChannel(JingdongSystemConstant.RouteName_Code);
        batchFile.setCreatedAt(new Date());
        batchFile.setUpdatedAt(batchFile.getCreatedAt());
        batchFile.setFileName(fileType);
        batchFile.setFileType(fileType);
        batchFile.setFileUuid(UUID.randomUUID().toString());
        batchFile.setProcessStatus(TradeBatchProcessStatusEnum.P.name());//处理中
        batchFile.setFileTransfer(TradeBatchFileTransfer.O.name());//文件是 [输出|输入]
        batchFile.setSuperiorNo(batchFile.getFileUuid());

        tradeBatchFileService.insert(batchFile);
        //////
        TradeBatchDetailFile batchDetail = new TradeBatchDetailFile();
        batchDetail.setBatchNo(batchFile.getBatchNo());
        batchDetail.setBatchUuid(batchFile.getFileUuid());
        batchDetail.setChannel(batchFile.getChannel());
        batchDetail.setCreatedAt(batchFile.getCreatedAt());
        batchDetail.setUpdatedAt(batchFile.getCreatedAt());
        batchDetail.setContext(JSONObject.toJSONString(lendOrders));
        tradeBatchDetailFileService.insert(batchDetail);

        JSONObject facts = new JSONObject();
        facts.put("batchNo", batchNo);
        facts.put("fileName", fileName);
        facts.put("fileType", fileType);
        facts.put("channel", JingdongSystemConstant.RouteName_Code);
        commonPipelineServiceImpl.pushPipeline(UUID.fastUUID().toString(), facts, jingdongLendFilePushSftpPipeline);

    }

    //    @Transactional
    public void lendFilePushSftp(String batchNo, String fileName, String fileType, String channel) throws RuntimeException {
        log.info("LendFileUploadService lendFilePushSftp doing...batchNo={},fileName={},fileType={},channel={}",
                batchNo, fileName, fileType, channel);
        List<TradeBatchFile> tradeBatchFiles = tradeBatchFileServiceImpl
                .findAllByChannelAndFileTypeAndBatchNo(channel, fileType, batchNo);
        if (tradeBatchFiles.isEmpty()) {
            log.info(">>>lendFilePushSftp tradeBatchFile JDJQ 为空,忽略! batchNo:{},fileType:{}", new Object[]{batchNo, fileType});
            return;
        }
        ;
        if (tradeBatchFiles.size() > 1)
            log.warn(">>>警告,JDJQ签章文件任务不应该有多个 , fileType:" + fileType + ";batchNo:" + batchNo);
        TradeBatchFile batchFile = tradeBatchFiles.get(0);
        TradeBatchDetailFile batchDetailFile = tradeBatchDetailFileServiceImpl
                .findAllByChannelAndBatchUuid(channel, batchFile.getFileUuid());
        if (null == batchDetailFile) {
            log.info("lendFilePushSftp tradeBatchDetailFile JDJQ签章文件任务为空,忽略! batchNo:{},fileType:{},channel:{}", batchNo, fileType, channel);
            return;
        }

        String contextStr = batchDetailFile.getContext();
        JSONArray context = JSONObject.parseArray(contextStr);
        log.info("jingdong lendFile JSONArray context={}", JSONObject.toJSONString(context));
        // 借款内容为空,则无签章协议
        if (context.isEmpty()) {
            log.info(">>JSON序列化对象为空,value:{}", batchDetailFile.getContext());
            return;
        }
        Iterator<Object> it = context.iterator();
        List<Map> ordersMap = new ArrayList<>();
        while (it.hasNext()) {
            String inOrderNo = String.valueOf(((JSONObject) it.next()).get("orderNo"));
            Map<String, String> map = new HashMap();
            map.put("inOrderNo", inOrderNo);
            // get lendOrder
            log.info("lendFilePushSftp queryByOrderNoAndChannel... inOrderNo={},channel={}", inOrderNo, channel);
            LendOrder lendOrder = lendOrderWrapMapper.queryByOrderNoAndChannel(inOrderNo, channel);
            log.info("jingdong lendFilePushSftp lendOrder={}", JSONObject.toJSONString(lendOrder));
            // 授信流水号  借款流水号  银行卡号
            UserApply userApply = userApplyWrapMapper.getUserApplyPass(lendOrder.getUid(), channel);
            //绑卡记录
            BindCard bindCard = cardBasicService.queryByCuidAndChannelAndCardNo(lendOrder.getCuid(), channel, lendOrder.getBankCardNo());

            map.put("uid", lendOrder.getUid());
            map.put("channel", channel);
            map.put("batchNo", batchNo);
            map.put("applySerial", userApply.getSerial());
            map.put("applyDate", DateUtil.convertSimpleDateString(userApply.getCreatedAt()));
            map.put("lendSerial", lendOrder.getSerial());
            map.put("lendDate", DateUtil.convertSimpleDateString(lendOrder.getCreatedAt()));
            map.put("bindSerial",bindCard.getSerial());
            map.put("bindDate", DateUtil.convertSimpleDateString(bindCard.getCreatedAt()));

            ordersMap.add(map);
        }
        // upload pdf
        this.uploadLendFile(ordersMap, channel);
        //持久化更新
        tradeBatchFileService.updatebatchFileById(batchFile.getId(), TradeBatchProcessStatusEnum.S.name());
    }

    //上传文件
    private void uploadLendFile(List<Map> ordersMap, String channel) throws RuntimeException {
        log.info("LendFileUploadService uploadLendFile...ordersMap={}", ordersMap);
        if (CollectionUtils.isNotEmpty(ordersMap)) {
            // SFTP 连接 ..
            FtpSupport ftpSupport = new SftpCommons();
            try {
                //私钥必须先获取绝对路径
                File file = ResourceUtils.getFile("classpath:" + jingdongFilePushPropertiesConfig.getPrivateKeyFile());
                ftpSupport.connectUsePrivateKey(jingdongFilePushPropertiesConfig.getServiceIp(), jingdongFilePushPropertiesConfig.getServicePort(),
                        jingdongFilePushPropertiesConfig.getUser(),file.getAbsolutePath());
                log.info("打开sftp成功！");
            } catch (Exception e) {
                log.error("jingdong sftp 连接失败", e);
                throw new RuntimeException("jingdong sftp 连接失败", e);
            }

            JSONObject channelParams = configs.getChannelParams().get(channel);
            if (null == channelParams) {
                log.warn("签章协议上传渠道:{}不存在..", channel);
                throw new ServiceException(ChannelBusinessErrorEnum.PARAM_ERROR);
            }
            List<String> sceneCodes = JSONArray.parseArray(channelParams.getJSONArray("sceneCodes").toJSONString(), String.class);
            try {
                for (Map map : ordersMap) {
                    String batchNo = String.valueOf(map.get("batchNo"));
                    String applySerial = String.valueOf(map.get("applySerial"));
                    String lendSerial = String.valueOf(map.get("lendSerial"));
                    String bindSerial=String.valueOf(map.get("bindSerial"));

                    String fileDate;
                    try {
                        fileDate = DateUtil.getDateAddN(batchNo, -1);
                    } catch (Exception e) {
                        log.error("解析日期异常.", e);
                        throw new RuntimeException("解析日期异常.", e);
                    }

//                    String outOrderNo=String.valueOf(map.get("outOrderNo"));
                    String inOrderNo = String.valueOf(map.get("inOrderNo"));
                    Map<String, String> contractNameMapping = configs.getJingdongContractNameMapping();
                    if (CollectionUtils.isNotEmpty(sceneCodes)) {

                        for (String sceneCode : sceneCodes) {
                            String serial = null;
                            // 获取签章协议
                            List<SnapshotResponse> snapshotResponseList = this.getSnapshotsByScene("hb", serial, null, String.valueOf(map.get("uid")),
                                    sceneCode, "api", String.valueOf(map.get("channel")));
                            log.info("uploadLendFile getSnapshotsByScene...inOrderNo={},map={},snapshotResponseList={}", inOrderNo, map, JSONObject.toJSONString(snapshotResponseList));
                            if (CollectionUtils.isNotEmpty(snapshotResponseList)) {
                                for (SnapshotResponse snapshotResponse : snapshotResponseList) {
                                    Map paramsMap = JSONObject.parseObject(snapshotResponse.getParams(), Map.class);
                                    //借款环节签章协议 ，根据订单过滤
                                    if (SceneCodeEnum.LOAN_STEP.name().equals(sceneCode)) {
                                        if (!inOrderNo.equals(snapshotResponse.getBizSerial())
                                                && (paramsMap == null || !inOrderNo.equals(paramsMap.get("contractNoNew")))) {
                                            log.info("jingdong非本订单协议，忽略...inOrderNo={},snapshotResponse={}", inOrderNo, JSONObject.toJSON(snapshotResponse));
                                            continue;
                                        }
                                    }
                                    String bucketName = snapshotResponse.getBucketName();
                                    if (StringUtils.isEmpty(bucketName)) {
                                        log.warn("esign oss bucketName is null.snapshotResponse={}", JSONObject.toJSON(snapshotResponse));
                                        bucketName = configs.getEsignOssBucketName();
                                    }
                                    String filePath = snapshotResponse.getFilePath();
                                    String originPdfName = snapshotResponse.getName();
                                    String templateCode = snapshotResponse.getTemplateCode();
                                    InputStream inputStream = null;
                                    //目录最后一级为协议编码
                                    String uploadPdfName = contractNameMapping.get(templateCode);
                                    if (uploadPdfName == null) {
                                        log.info("jingdong 签章协议不在配置范围内.map={},snapshotResponse={}", map, JSONObject.toJSONString(snapshotResponse));
                                        continue;
                                    }



                                    try {
                                        //路径
                                        String ftpPath=null;
                                        inputStream = ossService.downloadFile(bucketName, filePath);
                                        //文件名
                                        if (SceneCodeEnum.APPLY_STEP.name().equals(sceneCode)) {
                                            //用户授信流水号
                                            ftpPath ="/download/"+ channelParams.getString("appId").toLowerCase() + "/" + map.get("applyDate") + "/invpdf/agreement/" + applySerial + "/";
                                        }
                                        if (SceneCodeEnum.LOAN_STEP.name().equals(sceneCode)) {
                                            //借款流水号
                                            ftpPath ="/download/"+ channelParams.getString("appId").toLowerCase() + "/" + map.get("lendDate") + "/invpdf/agreement/" + lendSerial + "/";
                                        }
                                        if (SceneCodeEnum.BINDCARD_STEP.name().equals(sceneCode)) {
                                            //绑卡流水号
                                            ftpPath ="/download/"+ channelParams.getString("appId").toLowerCase() + "/" + map.get("bindDate") + "/invpdf/changeWithholdCard/agreement/" + bindSerial + "/";
                                        }
                                        //创建目录
                                        ftpSupport.mkdirs(ftpPath);
                                        String fileName = ftpPath + "/"+uploadPdfName + ".txt";
                                        //京东要求对协议文件要用des加密后转base64存储txt文件
                                        byte[] bytes = IOUtils.toByteArray(inputStream);
                                        byte[] bt = DesSecurityManager.encrypt(bytes, DesSecurityManager.format(channelParams.getString("desKey")));
                                        String stringDes = Base64.getEncoder().encodeToString(bt);
                                        log.info("jingdong 签章协议转换成加密文本长度为:{}", stringDes.length());
                                        InputStream inputStreamDes = IOUtils.toInputStream(stringDes, StandardCharsets.UTF_8.name());
                                        // 采用默认的传输模式：OVERWRITE
                                        ftpSupport.put(inputStreamDes, fileName);
                                        log.info("jingdong uploadLendFile 上传成功...originPdfName={},fileName={}", originPdfName, fileName);
                                        inputStream.close();
                                    } catch (IOException e) {
                                        log.error("LendFileUploadService uploadLendFile call oss exception.bucketName={},filePath={}", bucketName, filePath, e);
                                        throw new RuntimeException("jingdong oss downloadFile or ftpSupport put exception", e);
                                    } finally {
                                        try {
                                            if (null != inputStream) {
                                                inputStream.close();
                                            }
                                        } catch (IOException e) {
                                            log.error("关闭流异常", e);
//                                            throw new RuntimeException("jingdong sftp 关闭流异常",e);
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            } catch (Exception e) {
                log.error("LendFileUploadService uploadLendFile exception.ordersMap={}", ordersMap, e);
                throw new RuntimeException("jingdong sftp upload exception", e);
            } finally {
                ftpSupport.disconnect();
            }
        }
    }


    // 获取文件 oss 信息
    public List<SnapshotResponse> getSnapshotsByScene(String source, String serial, String templateCode,
                                                      String uid, String sceneCode, String fromApp, String channel) {
        return esignFeignClient.snapshotsByScene(source, serial,
                templateCode, uid, sceneCode, fromApp, channel);
    }


}
