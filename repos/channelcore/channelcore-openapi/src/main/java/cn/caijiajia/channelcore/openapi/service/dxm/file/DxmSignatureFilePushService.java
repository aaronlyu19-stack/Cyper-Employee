package cn.caijiajia.channelcore.openapi.service.dxm.file;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.*;
import cn.caijiajia.channelcore.dal.mybatis.model.*;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.enums.LendOrderExtStatusEnum;
import cn.caijiajia.channelcore.enums.SceneCodeEnum;
import cn.caijiajia.channelcore.enums.TradeBatchFileTransfer;
import cn.caijiajia.channelcore.enums.TradeBatchProcessStatusEnum;
import cn.caijiajia.channelcore.integration.http.feign.esign.EsignFeignClient;
import cn.caijiajia.channelcore.service.bo.common.ContractCodeConfig;
import cn.caijiajia.channelcore.service.common.batchfile.ITradeBatchFileService;
import cn.caijiajia.channelcore.service.config.Configs;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.CommonConsts;
import cn.caijiajia.channelcore.service.consts.CreditStatusEnum;
import cn.caijiajia.channelcore.service.consts.LendScene;
import cn.caijiajia.channelcore.service.localized.TradeBatchFileService;
import cn.caijiajia.channelcore.utilities.encrptor.des.MD5Util;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.cloud.service.oss.api.OssService;
import cn.caijiajia.esign.common.bo.SnapshotResponse;
import cn.hutool.core.lang.UUID;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.io.FileUtils;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.*;

/**
 * @author wuxiaoxing
 * @date 2023/9/4 17:57
 */
@Service
@Slf4j
public class DxmSignatureFilePushService {

    @Autowired
    private EsignFeignClient esignFeignClient;
    @Autowired
    private LendOrderExtWrapMapper lendOrderExtWrapMapper;
    @Autowired
    private LendOrderWrapMapper lendOrderWrapMapper;
    @Autowired
    private Configs configs;
    @Autowired
    private ConfigsUtil configsUtil;
    @Autowired
    private OssService ossService;
    @Autowired
    private UserApplyWrapMapper userApplyWrapMapper;
    @Autowired
    private BindCardWrapMapper bindCardWrapMapper;
    @Autowired
    private DxmFileUtil dxmFileUtil;
    @Autowired
    private ITradeBatchFileService tradeBatchFileServiceImpl;
    @Autowired
    private TradeBatchFileService tradeBatchFileService;
    @Autowired
    private ReconFileConfigWrapMapper reconFileConfigWrapMapper;

    public void filePush(String batchNo, String fileType, String pushFileDate) {
        List<TradeBatchFile> batchList = tradeBatchFileServiceImpl.findAllByChannelAndFileTypeAndBatchNo(SystemConstant.DXM_ROUTENAME,
                fileType, batchNo);

        if (!batchList.isEmpty()) {
            log.info(">>>{} 检测到 {},{},{} 已存在,忽略!", SystemConstant.DXM_ROUTENAME, fileType, fileType, batchNo);
            return;
        }

        String fileDate;
        try {
            fileDate = DateUtil.getDateAddN(batchNo, -1);
            pushFileDate = StringUtils.isNotBlank(pushFileDate) ? pushFileDate : fileDate;
        } catch (Exception e) {
            log.error("解析日期异常.", e);
            throw new RuntimeException("解析日期异常.", e);
        }

        ChannelConfig channelConfig = configsUtil.fetchChannelConfigGray(SystemConstant.DXM_ROUTENAME);
        Map<String, String> contractMap = channelConfig.getContractConfig().getContractMap();

        String filterLendCode = contractMap.containsKey(CommonConsts.FILTER_LEND_CODE) && StringUtils.isNotBlank(contractMap.get(CommonConsts.FILTER_LEND_CODE))
                ? contractMap.get(CommonConsts.FILTER_LEND_CODE) : StringUtils.EMPTY;
        String filterCreditApplyCode = contractMap.containsKey(CommonConsts.FILTER_CREDIT_APPLY_CODE) && StringUtils.isNotBlank(contractMap.get(CommonConsts.FILTER_CREDIT_APPLY_CODE))
                ? contractMap.get(CommonConsts.FILTER_CREDIT_APPLY_CODE) :StringUtils.EMPTY;
        String filterBindCardCode = contractMap.containsKey(CommonConsts.FILTER_BIND_CARD_CODE) && StringUtils.isNotBlank(contractMap.get(CommonConsts.FILTER_BIND_CARD_CODE))
                ? contractMap.get(CommonConsts.FILTER_BIND_CARD_CODE) : StringUtils.EMPTY;

        List<String> fileNames = Lists.newArrayList();

        downLoadLendFile(fileType, pushFileDate, fileNames, StringUtils.isNotBlank(filterLendCode) ? Arrays.asList(filterLendCode.split(",")) : Lists.newArrayList());
        downLoadCreditFile(fileType, pushFileDate, fileNames, StringUtils.isNotBlank(filterCreditApplyCode) ? Arrays.asList(filterCreditApplyCode.split(",")) : Lists.newArrayList());
        downLoadBindCardFile(fileType, pushFileDate, fileNames, StringUtils.isNotBlank(filterBindCardCode) ? Arrays.asList(filterBindCardCode.split(",")) : Lists.newArrayList());

        if (CollectionUtils.isNotEmpty(fileNames)) {
            fileNames.add("detail.csv");
            dxmFileUtil.encryptFile(fileType, fileType + fileDate, fileNames, ".tar.gz");

            ReconFileConfig reconFileConfig = reconFileConfigWrapMapper.queryByChannelAndFileType(SystemConstant.DXM_ROUTENAME, fileType);

            dxmFileUtil.uploadFile(DxmFileUtil.TMP_PATH + "/" + fileType, fileType + fileDate, reconFileConfig,".tar.gz");

        }

        TradeBatchFile batchFile = new TradeBatchFile();
        batchFile.setAddress(fileType);
        batchFile.setBatchNo(batchNo);
        batchFile.setChannel(SystemConstant.DXM_ROUTENAME);
        batchFile.setCreatedAt(new Date());
        batchFile.setUpdatedAt(batchFile.getCreatedAt());
        batchFile.setFileName(fileType);
        batchFile.setFileType(fileType);
        batchFile.setFileUuid(UUID.randomUUID().toString());
        batchFile.setProcessStatus(TradeBatchProcessStatusEnum.S.name());//处理中
        batchFile.setFileTransfer(TradeBatchFileTransfer.O.name());//文件是 [输出|输入]
        batchFile.setSuperiorNo(batchFile.getFileUuid());
        tradeBatchFileService.insert(batchFile);
    }

    public void downLoadLendFile(String fileType, String fileDate, List<String> fileNames, List<String> filterCodeList) {
        List<LendOrderExt> lendOrders = lendOrderExtWrapMapper.queryLendOrderExtsByChannelAndBatchNo(SystemConstant.DXM_ROUTENAME, fileDate, LendOrderExtStatusEnum.SUCCESS.name());
        if (CollectionUtils.isEmpty(lendOrders)) {
            return;
        }

        for (LendOrderExt lendOrderExt : lendOrders) {
            LendOrder lendOrder = lendOrderWrapMapper.queryByOrderNoAndChannel(lendOrderExt.getOrderNo(), SystemConstant.DXM_ROUTENAME);
            //获取签章协议
            List<SnapshotResponse> snapshotResponseList = this.getSnapshotsByScene("hb", null, null, lendOrder.getUid(),
                    SceneCodeEnum.LOAN_STEP.name(), "api", SystemConstant.DXM_ROUTENAME);
            if (CollectionUtils.isEmpty(snapshotResponseList)) {
                log.warn("DXM 未查询到本订单 {} 协议！", lendOrderExt.getOrderNo());
            }
            for (SnapshotResponse snapshotResponse : snapshotResponseList) {
                Map paramsMap = JSONObject.parseObject(snapshotResponse.getParams(), Map.class);
                if (!lendOrderExt.getOrderNo().equals(snapshotResponse.getBizSerial())
                        && (paramsMap == null || !lendOrderExt.getOrderNo().equals(paramsMap.get("contractNoNew")))) {
                    log.warn("DXM非本订单协议，忽略...inOrderNo={},snapshotResponse={}", lendOrderExt.getOrderNo(), JSONObject.toJSON(snapshotResponse));
                    continue;
                }

                if (CollectionUtils.isNotEmpty(filterCodeList) && !filterCodeList.contains(snapshotResponse.getTemplateCode())) {
                    continue;
                }

                downLoadFileFromOss(snapshotResponse, lendOrder.getSerial(), lendOrder.getCuid(), fileType, fileNames);
            }
        }

    }

    public void downLoadCreditFile(String fileType, String fileDate, List<String> fileNames, List<String> filterCodeList) {
        List<UserApply> userApplyList = userApplyWrapMapper.queryUserApplysByChannelAndBatchNo(SystemConstant.DXM_ROUTENAME, fileDate, CreditStatusEnum.ACCEPTED.name());
        if (CollectionUtils.isEmpty(userApplyList)) {
            return;
        }
        for (UserApply userApply : userApplyList) {
            List<SnapshotResponse> snapshotResponseList = this.getSnapshotsByScene("hb", null, null, userApply.getUid(),
                    SceneCodeEnum.APPLY_STEP.name(), "api", SystemConstant.DXM_ROUTENAME);
            if (CollectionUtils.isEmpty(snapshotResponseList)) {
                log.warn("DXM 未查询到该用户 {} 授信协议！", userApply.getUid());
            }
            for (SnapshotResponse snapshotResponse : snapshotResponseList) {
                if(!userApply.getLawid().equals(snapshotResponse.getBizSerial())){
                    log.warn("DXM非该用户授信协议，忽略...serial={},snapshotResponse={}", userApply.getSerial(), JSON.toJSON(snapshotResponse));
                    continue;
                }
                if (!DateUtil.convert2Str(snapshotResponse.getCreatedAt(), DateUtil.SECOND_DATE_FORMAT).equals(fileDate)) {
                    log.warn("DXM非该用户授信协议，忽略...serial={},snapshotResponse={}", userApply.getSerial(), JSON.toJSON(snapshotResponse));
                    continue;
                }
                if (CollectionUtils.isNotEmpty(filterCodeList) && !filterCodeList.contains(snapshotResponse.getTemplateCode())) {
                    continue;
                }
                downLoadFileFromOss(snapshotResponse, userApply.getSerial(), userApply.getCuid(), fileType, fileNames);
            }
        }

    }

    public void downLoadBindCardFile(String fileType, String fileDate, List<String> fileNames, List<String> filterCodeList) {
        List<BindCard> bindCardList = bindCardWrapMapper.queryBindCardsByChannelAndBatchNo(SystemConstant.DXM_ROUTENAME, fileDate, "PAYMENT", "Y");
        if (CollectionUtils.isEmpty(bindCardList)) {
            return;
        }
        for (BindCard bindCard : bindCardList) {
            if (StringUtils.isBlank(bindCard.getUid()) && LendScene.PRE_LEND.name().equals(bindCard.getLendScene())) {
                log.info("downLoadBindCardFile:{}无uid", bindCard.getSerial());
                continue;
            }
            List<SnapshotResponse> snapshotResponseList = this.getSnapshotsByScene("hb", null, null, bindCard.getUid(),
                    SceneCodeEnum.BINDCARD_STEP.name(), "api", SystemConstant.DXM_ROUTENAME);
            if (CollectionUtils.isEmpty(snapshotResponseList)) {
                log.warn("DXM 未查询到该用户 {},serial {} 绑卡协议！", bindCard.getUid(), bindCard.getSerial());
            }
            for (SnapshotResponse snapshotResponse : snapshotResponseList) {
                Map paramsMap = JSONObject.parseObject(snapshotResponse.getParams(), Map.class);
                if (!DateUtil.convert2Str(snapshotResponse.getCreatedAt(), DateUtil.SECOND_DATE_FORMAT).equals(fileDate) ||
                        Objects.isNull(paramsMap) ||
                        !bindCard.getBankCardNo().equals(paramsMap.get("cardNo"))) {
                    log.warn("DXM非该卡绑卡协议，忽略...serial={},snapshotResponse={}", bindCard.getSerial(), JSONObject.toJSON(snapshotResponse));
                    continue;
                }
                if (CollectionUtils.isNotEmpty(filterCodeList) && !filterCodeList.contains(snapshotResponse.getTemplateCode())) {
                    continue;
                }
                downLoadFileFromOss(snapshotResponse, bindCard.getSerial(), bindCard.getCuid(), fileType, fileNames);
            }
        }
    }

    public void downLoadFileFromOss(SnapshotResponse snapshotResponse, String orderId, String customerId, String fileType, List<String> fileNames) {
        String bucketName = snapshotResponse.getBucketName();
        if (StringUtils.isEmpty(bucketName)) {
            log.warn("esign oss bucketName is null.snapshotResponse={}", JSONObject.toJSON(snapshotResponse));
            bucketName = configs.getEsignOssBucketName();
        }
        String filePath = snapshotResponse.getFilePath();
        ContractCodeConfig contractCodeConfig = configsUtil.contractCodeConfigMapping(SystemConstant.DXM_ROUTENAME, snapshotResponse.getTemplateCode());
        String protocolType = snapshotResponse.getTemplateCode();
        String originPdfName = snapshotResponse.getName();
        if (Objects.nonNull(contractCodeConfig)) {
            protocolType = contractCodeConfig.getCode();
            if (StringUtils.isNotBlank(contractCodeConfig.getTitle())) {
                originPdfName = contractCodeConfig.getTitle();
            }
        }
        String pdfName = StringUtils.upperCase(MD5Util.md5Hex(orderId + "_" + customerId + "_" + protocolType + "_" + originPdfName)) + ".pdf";
        InputStream inputStream = null;
        try {
            File file = new File(String.format("%s/%s", DxmFileUtil.TMP_PATH, fileType));
            if (!file.exists()) {
                file.mkdirs();
            }

            inputStream = ossService.downloadFile(bucketName, filePath);
            String localTempFilePath = String.format("%s/%s/%s", DxmFileUtil.TMP_PATH, fileType, pdfName);
            FileUtils.writeByteArrayToFile(new File(localTempFilePath), IOUtils.toByteArray(inputStream), false);

            String localTempDetailFilePath = String.format("%s/%s/%s", DxmFileUtil.TMP_PATH, fileType, "detail.csv");
            String detail = orderId + "," + customerId + "," + protocolType + "," + originPdfName + "\n";
            FileUtils.writeByteArrayToFile(new File(localTempDetailFilePath), detail.getBytes(StandardCharsets.UTF_8), true);

            fileNames.add(pdfName);

        } catch (IOException e) {
            log.error("下载pdf异常", e);
            throw new RuntimeException("下载pdf异常", e);
        } finally {
            if (Objects.nonNull(inputStream)) {
                try {
                    inputStream.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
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
