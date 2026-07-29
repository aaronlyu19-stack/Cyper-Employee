package cn.caijiajia.fundcore.service.fundcore.file.analysis.impl;

import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundcore.annotation.FileGenType;
import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.bo.common.FileTransferBo;
import cn.caijiajia.fundcore.bo.common.SingleAssembleResult;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.FileGenTypeEnum;
import cn.caijiajia.fundcore.service.debt.DebtOrderService;
import cn.caijiajia.fundcore.service.debt.DebtTransferContext;
import cn.caijiajia.fundcore.service.fundcore.common.RedisSerivce;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.MoneyUtil;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static cn.caijiajia.fundcore.constant.ErrorResponse.DEBT_CONFIG_IS_NULL_ERROR_MSG;

@Slf4j
@Component
@FileGenType(value = FileGenTypeEnum.DEBTTRANSFERFILE)
public class DebtTransferApplyFileAnalysisService extends FileAnalysisService {

    @Autowired
    private DebtOrderService debtOrderService;

    @Autowired
    private Configs configs;

    @Autowired
    private RedisSerivce redisSerivce;

    /**
     * 字段分割符
     */
    private static final String FIELD_DELIMITER = "|";


    @Override
    public List<String> getSourceData(String bank, Date executeDate) {
        if (configs.getBankProperties().get(bank) == null || !configs.getBankProperties().get(bank).containsKey("debtConfig")) {
            throw new CjjClientException(ErrorResponse.DEBT_CONFIG_IS_NULL_ERROR_CODE, DEBT_CONFIG_IS_NULL_ERROR_MSG);
        }


        Map debtConfig = JSON.parseObject(configs.getBankProperties().get(bank).get("debtConfig").toString(), Map.class);
        String ossBucketName = debtConfig.get("generateFileBucketName").toString();
        String ossPath = String.format(debtConfig.get("generateFileOssPath").toString(), bank, DateUtils.dateToString(executeDate, DateStyle.YYYYMMDD));

        List<String> debtAssetidList =  (List<String>) debtConfig.get("supportAssetIds");

        String debtTransferInBank = debtConfig.get("debtTransferInBank").toString();
        debtOrderService.setDebtFileStartTimeRedisKey(debtAssetidList);

        // 债转订单
        List<DebtTransferContext> debtTransferContexts = debtOrderService.processAndPrepareDebtOrders(debtAssetidList, debtTransferInBank, ossBucketName, ossPath);

        // 删除生成文件redis_key，主要为了避免再生成的时候，用户线上还款
        debtOrderService.deleteDebtFileStartTimeRedisKey(debtAssetidList);

        // 按照资方格式生成债转文件
        return debtTransferContexts.stream().map(debtTransferContext -> {
            StageOrder stageOrder = debtTransferContext.getStageOrder();
            RepayPlanItemBo minRepayPlanItem = debtTransferContext.getDebtRepayPlanItemBoList().stream()
                    .min(Comparator.comparing(RepayPlanItemBo::getStageNo))
                    .orElseThrow(() -> new IllegalArgumentException("还款计划列表不能为空"));

            // 拼接文本内容
            return new StringBuilder()
                    .append(configs.getFundAssetId().get(stageOrder.getAssetId())).append(FIELD_DELIMITER)
                    .append(debtConfig.get(stageOrder.getAssetId())).append(FIELD_DELIMITER)
                    .append(stageOrder.getCreditApplyNo()).append(FIELD_DELIMITER)
                    .append(stageOrder.getLoanReceiptNo()).append(FIELD_DELIMITER)
                    .append(DateUtils.dateToString(minRepayPlanItem.getAgreedRepayDate(), DateStyle.YYYY_MM_DD)).append(FIELD_DELIMITER)
                    .append(MoneyUtil.fen2Yuan(stageOrder.getAmount())).append(FIELD_DELIMITER)
                    .append(stageOrder.getTotalStage()).append(FIELD_DELIMITER)
                    .append(MoneyUtil.fen2Yuan(debtTransferContext.getDebtRepayPlanItemBoList().stream().mapToInt(RepayPlanItemBo::getDuePrincipal).sum())).append(FIELD_DELIMITER)
                    .append(MoneyUtil.fen2Yuan(debtTransferContext.getDebtRepayPlanItemBoList().stream().mapToInt(RepayPlanItemBo::getDueInterest).sum())).append(FIELD_DELIMITER)
                    .append(debtTransferContext.getDebtRepayPlanItemBoList().size()).append(FIELD_DELIMITER)
                    .append(MoneyUtil.fen2Yuan(debtTransferContext.getDebtTotalAmount())).append(FIELD_DELIMITER)
                    .append(MoneyUtil.fen2Yuan(debtTransferContext.getDebtTotalPrincipal())).append(FIELD_DELIMITER)
                    .append(FIELD_DELIMITER).toString();
        }).collect(Collectors.toList());

    }

    @Override
    public String analysis(String bank, String evidence) {
        SingleAssembleResult singleAssembleResult = SingleAssembleResult.builder()
                .contentList(Lists.newArrayList(evidence))
                .totalAmount(new BigDecimal(evidence.split("\\|")[10]))
                .build();
        return JSON.toJSONString(singleAssembleResult);
    }

    @Override
    public String assembleFileHead(FileTransferBo fileTransferBo) {
        return fileTransferBo.getContentLineNum() + FIELD_DELIMITER + fileTransferBo.getTotalAmount();
    }
}
