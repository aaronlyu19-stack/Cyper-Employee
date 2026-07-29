package cn.caijiajia.fundcore.service.pipeline.v2.esign.second.zjrcbank;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundcore.bo.common.EsignSecondSign;
import cn.caijiajia.fundcore.bo.common.FileTransferNode;
import cn.caijiajia.fundcore.bo.common.FileTransferResultBo;
import cn.caijiajia.fundcore.bo.config.EsignConfig;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.infrustracture.mq.producer.ESignProducer;
import cn.caijiajia.fundcore.service.CommonService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.fundcore.esign.support.ESignConfigAnalysisService;
import cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.FileTransferService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.UuidUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import static java.util.stream.Collectors.toList;

/**
 * 放款成功就去资方获取需要回灌的协议
 * <p>
 * Created by huangshimin on 2019-10-23.
 */
@Slf4j
@Component
public class EsignSecondFundLendProcess extends AutoNameProcess<LendTransBo> {

    @Value("${aws.s3.bucketName.bankgateway}")
    private String bankGatewayBucketName;
    @Value("${aws.s3.bucketName.contract}")
    private String contractBucketName;
    @Autowired
    private ESignProducer eSignProducer;
    @Autowired
    private FileTransferService fileTransferService;
    @Autowired
    private TransLogService transLogService;
    @Autowired
    private ESignConfigAnalysisService eSignConfigAnalysisService;
    @Autowired
    private CommonService commonService;

    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        String bank = lendTransBo.getBank();

        // 紫金每日22点之后协议回灌，增加时间判断
        if (BankEnum.ZJRCBANK.name().equals(bank) && new DateTime().getHourOfDay() < 22) {
            return createPausedProcessResult("紫金获取回签协议未到时间");
        }

        String uid = lendTransBo.getLendForm().getUid();
        LendForm lendForm = lendTransBo.getLendForm();
        String orderNo = lendForm.getStageOrderNo();
        String bizSerial = lendForm.getBizSerial();

        //获取到需要回灌的相关协议
        List<EsignConfig.BankEsignInfo> bankEsignInfos = eSignConfigAnalysisService.getRechargeInfo(bank + "." + BizSupportEnum.LEND.name());

        //优先校验是否有回灌记录并且是成功的
        List<EsignConfig.BankEsignInfo> isEsignSecondSuc = bankEsignInfos.stream().filter(bankEsignInfo -> commonService.checkReChargeStatus(bankEsignInfo.getTemplateCode(), bank, orderNo)).collect(toList());

        //如果成功的和需要回灌的数量一致，就是全部回灌成功
        if (isEsignSecondSuc.size() == bankEsignInfos.size()) {
            return createSuccessProcessResult();
        }

        //紫金取放款成功时间，做填充参数
        TransLog log = transLogService.findTransLogByBizSerial(bizSerial);

        //额外参数
        JSONObject extParams = new JSONObject();
        Optional.ofNullable(log).ifPresent(transLog -> extParams.put("lendApplyDate", transLog.getMerchDate()));

        //构建文件网关请求参数并发送回灌请求
        buildParamAndTransfer(lendTransBo, bank, uid, orderNo, bankEsignInfos, extParams);
        return createPausedProcessResult("等待回灌结果");
    }

    private void buildParamAndTransfer(LendTransBo lendTransBo, String bank, String uid, String orderNo,
                                       List<EsignConfig.BankEsignInfo> needBankEsignInfos,
                                       JSONObject extParams) {
        //放款申请号
        String applyNo = lendTransBo.getLendProcess().getLendResult().getApplyNo();

        List<EsignSecondSign> esignSecondSigns = needBankEsignInfos.stream().map(bankEsignInfo -> {
            FileTransferResultBo resultBo = transfer(bankEsignInfo, bank, extParams, orderNo, applyNo);
            try {
                // 封装回灌消息
                return resultBo == null ? null : EsignSecondSign.builder()
                        .bizSerial(orderNo)
                        .templateCode(bankEsignInfo.getTemplateCode())
                        .borrowerUid(uid)
                        .bucketName(bankGatewayBucketName)
                        .filePath(resultBo.getDstPath())
                        .build();
            } catch (Exception e) {
                log.warn("执行文件传输失败", e);
                return null;
            }
        }).filter(Objects::nonNull)
                .collect(toList());

        esignSecondSigns.forEach(eSignProducer::sendEsignSecond);
    }

    public FileTransferResultBo transfer(EsignConfig.BankEsignInfo bankEsignInfo, String bank, JSONObject extParams, String orderNo, String applyNo) {
        Map<String, Object> exts = Maps.newHashMap();

        Optional.ofNullable(extParams.getDate("lendApplyDate")).ifPresent(applyDate -> exts.put("lendDate", DateUtils.dateToString(applyDate, DateStyle.YYYY_MM_DD)));

        exts.put("applyNo", applyNo);
        FileTransferNode node = FileTransferNode.builder()
                .bizSerial(UuidUtils.getUuid())
                .interfaceId(bankEsignInfo.getRechargeFileGwTransferId())
                .ext(exts)
                .build();
        FileTransferResultBo resultBo = fileTransferService.executeFileTransfer(node);
        if (resultBo == null || resultBo.getStatus() != StatusEnum.SUCCESS) {
            log.warn(String.format("订单%s二次签署文件下载%s失败", orderNo, bankEsignInfo.getRechargeFileGwTransferId()));
            throw new CjjClientException(ErrorResponse.FTP_UPLOAD_FILE_ERR_CODE,
                    String.format("订单%s二次签署文件下载失败", orderNo));
        }
        return resultBo;
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }

}
