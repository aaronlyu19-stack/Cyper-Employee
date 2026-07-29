package cn.caijiajia.fundcore.service.repay.spdbank;

import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.configuration.SpdBankConfigs;
import cn.caijiajia.fundcore.constant.CommonConstant;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.feign.obtiandata.resp.card.CardVo;
import cn.caijiajia.fundcore.service.fundcore.clearing.query.ClearingRepayQueryService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.fundcore.file.s3.S3FileTransferService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.card.ObtainCardService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author : majunchi
 * create at:  2022/11/14  19:14
 * @description: 浦发销账文件
 */
@Slf4j
@Service
public class SpdBankGeneratePaymentFileService {

    @Autowired
    private S3FileTransferService s3FileTransferService;

    @Autowired
    private ClearingRepayQueryService clearingRepayQueryService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private TransLogService transLogService;
    @Autowired
    private SpdBankConfigs spdBankConfigs;
    @Autowired
    private ObtainCardService obtainCardService;

    public static final String COMPENSATORY_PATH = "Reconciliation_SPDBANK/spdbank/trans/payment/%s";

    public static final String FILE_HEAD = "H|SPDBANK|";

    /**
     * 字分隔符
     */
    public static final String FIELD_SEPERATOR = "|";

    /**
     * /files/hbei/spdbank/hb/trans/yyyyMMddd/payment_yyyyMMdd
     *
     * @param generateDate
     */
    public void generateFileToBank(Date generateDate) {
        String filePath = String.format(COMPENSATORY_PATH, DateUtils.dateToString(generateDate, DateStyle.YYYYMMDD));

        List<RepayPlanItemBo> repayPlanItemBos = getHandRepayPlan(generateDate);
        if (CollectionUtils.isEmpty(repayPlanItemBos)) {
            // 上传文件流
            boolean uploadFlag = s3FileTransferService.uploadStrings(filePath, null, "");
            if (!uploadFlag) {
                throw new CjjClientException(ErrorResponse.FILE_ERR_CODE, ErrorResponse.FILE_ERR_MSG);
            }
            return;

        }
        Map<String, List<RepayPlanItemBo>> collect = repayPlanItemBos.stream().collect(Collectors.groupingBy(RepayPlanItemBo::getStageOrderNo));
        // 推送S3文件
        StringBuilder fileContent = new StringBuilder();
        for (String stageOrderNo : collect.keySet()) {
            StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(stageOrderNo);
            List<TransLog> transLogs = transLogService.listByOrderAndTransType(stageOrderNo, stageOrder.getFund(), TransType.INCOME.name());
            Map<Integer, RepayPlanItemBo> stageBoMap = collect.get(stageOrderNo).stream().collect(Collectors.toMap(RepayPlanItemBo::getStageNo, Function.identity()));
            for (TransLog transLog : transLogs) {
                try {
                    if (stageBoMap.containsKey(transLog.getBeginStage())) {
                        List<String> spdBankPaymentFileConf = spdBankConfigs.getSpdBankPaymentFileConf();
                        String cardNo = Optional.ofNullable(transLog.getCardNo()).orElse(stageOrder.getLendCardNo());
                        CardVo cardInfo = obtainCardService.getCardInfo(cardNo);
                        if (cardInfo == null) {
                            throw new RuntimeException("未获取到卡信息");
                        }
                        Map<String, String> spdBankCardBankNo = spdBankConfigs.getSpdBankCardBankNo();
                        Map<String, String> spdBankCardBankName = spdBankConfigs.getSpdBankCardBankName();
                        RepayPlanItemBo repayPlanItemBo = stageBoMap.get(transLog.getBeginStage());
                        JSONObject respInfo = StringUtils.isEmpty(transLog.getRespInfo()) ? new JSONObject() : JSONObject.parseObject(transLog.getRespInfo());
                        JSONObject repayExts = respInfo.getJSONObject("repayExts");
                        // 还款申请号
                        fileContent.append(repayExts == null ? "" : repayExts.get("repayApplyNo")).append(FIELD_SEPERATOR);
                        // 放款申请号
                        fileContent.append(stageOrder.getLoanReceiptNo()).append(FIELD_SEPERATOR);
                        // 扣款日期
                        fileContent.append(DateUtils.dateToString(Optional.ofNullable(transLog.getMerchDate()).orElse(repayPlanItemBo.getFundRepaidTime()), DateStyle.YYYYMMDD)).append(FIELD_SEPERATOR);

                        fileContent.append(repayExts == null ? "" : repayExts.get("hostSeqNo")).append(FIELD_SEPERATOR);
                        fileContent.append(transLog.getAmount()).append(FIELD_SEPERATOR);
                        fileContent.append(spdBankPaymentFileConf.size() > 0 ? spdBankPaymentFileConf.get(0) : "").append(FIELD_SEPERATOR);
                        fileContent.append(spdBankCardBankNo.get(cardInfo.getBankName())).append(FIELD_SEPERATOR);
                        fileContent.append(Optional.ofNullable(spdBankCardBankName.get(cardInfo.getBankName())).orElse(cardInfo.getBankName())).append(FIELD_SEPERATOR);
                        fileContent.append(cardNo).append(FIELD_SEPERATOR);
                        fileContent.append(cardInfo.getUname()).append(FIELD_SEPERATOR);
                        fileContent.append(repayPlanItemBo.getStagePlanNo());
                        fileContent.append(CommonConstant.LINE_SEPERATOR);

                    }
                } catch (Exception e) {
                    log.warn("浦发payment文件生成异常,{}",JSONObject.toJSONString(transLog),e);
                    throw e;
                }
            }
        }

        // 上传文件流
        boolean uploadFlag = s3FileTransferService.uploadStrings(filePath, null, fileContent.toString());
        if (!uploadFlag) {
            throw new CjjClientException(ErrorResponse.FILE_ERR_CODE, ErrorResponse.FILE_ERR_MSG);
        }

    }

    private List<RepayPlanItemBo> getHandRepayPlan(Date generateDate) {
        return clearingRepayQueryService.listByPayOffByFundRepaidTime(generateDate);
    }
}
