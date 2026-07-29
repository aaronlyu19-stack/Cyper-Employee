package cn.caijiajia.fundcore.service.fundcore.batch.xwyh;

import cn.caijiajia.fundcore.bo.reconciliation.AssistOrderBo;
import cn.caijiajia.fundcore.bo.reconciliation.XwyhDisbursementBo;
import cn.caijiajia.fundcore.constant.exception.CommonExceptionFactory;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.MoneyUtil;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.BufferedWriter;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.math.BigDecimal;
import java.util.*;

@Slf4j
@Service
public class XwyhUploadStagePlanService extends XwyhCommonHandleFileService {
    private final static String PART_FILE_NAME = "_loan_disbursement_i.";

    private List<StagePlan> stagePlanList = Lists.newLinkedList();

    private Map<String, AssistOrderBo> assistOrderBoMap = Maps.newHashMap();

    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private StagePlanService stagePlanService;

    public void execute(Date date) {
        execute0(date);
        List<XwyhDisbursementBo> disbursementBos = getDisbursementBos(assistOrderBoMap, stagePlanList);
        String dateStr = null;
        try {
            dateStr = DateUtils.dateToString(date, DateStyle.YYYYMMDD);
            createFile(dateStr, getPartFileName(PART_FILE_NAME), SUFFIX);
            try (Writer writer = new BufferedWriter(new OutputStreamWriter(
                    new FileOutputStream(getFilePath(dateStr, getPartFileName(PART_FILE_NAME), SUFFIX)), "UTF-8"))){
                for (XwyhDisbursementBo xwyhDisbursementBo : disbursementBos) {
                    writer.write(appendDisbursementBoString(xwyhDisbursementBo));
                    writer.write(System.getProperty("line.separator"));
                    writer.flush();
                }
            }
            uploadFileToS3(dateStr);
            uploadOkFileToS3(dateStr, getPartFileName(PART_FILE_NAME), disbursementBos.size());
        } catch (Exception e) {
            log.warn("bank=XWYH,上传还款计划文件到s3异常", e);
            throw CommonExceptionFactory.jobExecuteException;
        } finally {
            assistOrderBoMap.clear();
            stagePlanList.clear();
            deleteFile();
            deleteOkFile(dateStr, getPartFileName(PART_FILE_NAME));
        }
    }

    public String appendDisbursementBoString(XwyhDisbursementBo xwyhDisbursementBo) {
        StringBuilder sbTmp = new StringBuilder();
        sbTmp.append(xwyhDisbursementBo.getParOrderNo()).append(STR);
        sbTmp.append(xwyhDisbursementBo.getXwOrderNo()).append(STR);
        sbTmp.append(xwyhDisbursementBo.getProductId()).append(STR);
        sbTmp.append(xwyhDisbursementBo.getAmount()).append(STR);
        sbTmp.append(xwyhDisbursementBo.getPaidInt()).append(STR);
        sbTmp.append(xwyhDisbursementBo.getLoanDate()).append(STR);
        sbTmp.append(xwyhDisbursementBo.getLoanEndDate()).append(STR);
        sbTmp.append(xwyhDisbursementBo.getTotalStage()).append(STR);
        sbTmp.append(xwyhDisbursementBo.getStageNo()).append(STR);
        sbTmp.append(xwyhDisbursementBo.getRepayDate()).append(STR);
        sbTmp.append(xwyhDisbursementBo.getPrincipal()).append(STR);
        sbTmp.append(xwyhDisbursementBo.getInterest()).append(STR);
        sbTmp.append(xwyhDisbursementBo.getFee()).append(STR);
        return sbTmp.toString();
    }

    private List<XwyhDisbursementBo> getDisbursementBos(Map<String, AssistOrderBo> assistOrderBoMap, List<StagePlan> stagePlanList) {
        List<XwyhDisbursementBo> xwyhDisbursementBos = Lists.newLinkedList();
        if (CollectionUtils.isNotEmpty(stagePlanList)) {
            for (StagePlan stagePlan : stagePlanList) {
                AssistOrderBo assistOrderBo = assistOrderBoMap.get(stagePlan.getStageOrderNo());
                XwyhDisbursementBo xwyhDisbursementBo = new XwyhDisbursementBo();
                xwyhDisbursementBo.setParOrderNo(stagePlan.getStageOrderNo());
                xwyhDisbursementBo.setXwOrderNo(assistOrderBo.getXwOrderNo());
                xwyhDisbursementBo.setProductId(configs.getBankProperties().get(BankEnum.XWYH.toString()).get("xwyh_productId").toString());
                xwyhDisbursementBo.setAmount(MoneyUtil.fen2Yuan(assistOrderBo.getLoanAmt()));
                xwyhDisbursementBo.setPaidInt(BigDecimal.ZERO);
                xwyhDisbursementBo.setLoanDate(DateUtils.dateToString(assistOrderBo.getLoanDate(), DateStyle.YYYYMMDD));
                xwyhDisbursementBo.setLoanEndDate(DateUtils.dateToString(assistOrderBo.getLoanEndDate(), DateStyle.YYYYMMDD));
                xwyhDisbursementBo.setTotalStage(stagePlan.getTotalStage());
                xwyhDisbursementBo.setStageNo(stagePlan.getStageNo());
                xwyhDisbursementBo.setRepayDate(DateUtils.dateToString(stagePlan.getRepayDate(), DateStyle.YYYYMMDD));
                xwyhDisbursementBo.setPrincipal(MoneyUtil.fen2Yuan(stagePlan.getPrincipal()));
                xwyhDisbursementBo.setInterest(MoneyUtil.fen2Yuan(stagePlan.getInterest()));
                xwyhDisbursementBo.setFee(MoneyUtil.fen2Yuan(Optional.ofNullable(stagePlan.getFee()).orElse(0)));
                xwyhDisbursementBos.add(xwyhDisbursementBo);
            }
        }
        return xwyhDisbursementBos;
    }

    @Override
    public Integer getCount(Date date) {
        return stageOrderService.countSuccessOrderByDate(date);
    }

    @Override
    public void handle(Date date, Integer begin, Integer limit) {
        List<StageOrder> stageOrders = stageOrderService.getSuccessOrderByLimit(date, begin, limit);
        stageOrders.forEach(stageOrder -> {
            List<StagePlan> stagePlans = stagePlanService.getStagePlanByStageOrderNo(stageOrder.getStageOrderNo());
            stagePlans.sort(Comparator.comparing(StagePlan::getStageNo));
            stagePlanList.addAll(stagePlans);
            assistOrderBoMap.put(stageOrder.getStageOrderNo(), AssistOrderBo.builder().xwOrderNo(stageOrder.getFundAccountNo())
                    .loanAmt(stageOrder.getAmount()).loanDate(stageOrder.getBizDate()).loanEndDate(stagePlans.get(stageOrder.getTotalStage() - 1).getRepayDate()).build());
        });
    }
 }
