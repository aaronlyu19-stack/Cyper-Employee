package cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.ccicbank;

import cn.caijiajia.bankgateway.common.constant.TranType;
import cn.caijiajia.fundcore.bo.common.FileTransferBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.domain.TransLogExample;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.FileGenTypeEnum;
import cn.caijiajia.fundcore.mapper.TransLogMapper;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.support.BfFlowParam;
import cn.caijiajia.fundcore.support.BfTaskThreadFactory;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.MoneyUtil;
import cn.caijiajia.fundcore.util.SequenceUtil;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.Date;
import java.util.List;

/**
 * 扣款明细文件
 */
@Slf4j
@Service
public class CcicbankPaymentAndTransferService {

    private static final ThreadLocal<Date> DATE_STR = new ThreadLocal<>();
    private static final String SPLIT_SYMBOL = "|";

    @Autowired
    protected BizFlowFactory bizFlowFactory;
    @Autowired
    protected BfTaskThreadFactory threadFactory;
    @Autowired
    private TransLogMapper transLogMapper;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private SequenceUtil sequenceUtil;
    @Autowired
    private TransLogService transLogService;

    public String getGenInfos(Date execDt) {

        StringBuilder stringBuffer = new StringBuilder();

        TransLogExample transLogExample = new TransLogExample();
        transLogExample.createCriteria().andMerchDateEqualTo(execDt)
                .andTransTypeEqualTo(TranType.REPAY.toString());
        List<TransLog> transLogs = transLogMapper.selectByExample(transLogExample);
        transLogs.stream().forEach(transLog -> {
            stringBuffer.append(getLoanNo(transLog.getStageOrderNo()))
                    .append(SPLIT_SYMBOL)
                    //扣款流水号
                    .append(getSerialNo(transLog))
                    .append(SPLIT_SYMBOL)
                    .append(DateUtils.dateToString(transLog.getMerchDate(), DateStyle.YYYYMMDDHHMMSS))
                    .append(SPLIT_SYMBOL)
                    .append(MoneyUtil.fen2Yuan(transLog.getAmount()))
                    .append(SPLIT_SYMBOL)
                    .append(getRepayType(transLog.getStageOrderNo(), Lists.newArrayList(transLog.getEndStage()), "1".equals(transLog.getRsv1())))
                    .append(SPLIT_SYMBOL)
                    .append(getOperateType(transLog.getRespCode()))
                    .append(SPLIT_SYMBOL)
                    .append(System.getProperty("line.separator"));
        });
        return stringBuffer.toString();
    }

    /**
     * 创建文件生成和上传的流程
     *
     * @param execDt
     * @param bank
     * @param fgType
     */
    public void genAndTransfer(Date execDt, String bank, FileGenTypeEnum fgType) {
        try {
            DATE_STR.set(execDt);
            // 创建文件生成及上传的决策流
            BfFlowParam param = createGenFlowParam(bank, fgType, execDt);
            bizFlowFactory.runBizFlow(bank, param.getBsKey(), param.getBizSerial(), param.getFacts(), param.getBo());

        } catch (Exception e) {
            log.warn("genAndTransfer异常{}", e);
        } finally {
            DATE_STR.remove();
        }
    }

    /**
     * 创建生成文件流参数
     *
     * @param bank
     * @param fgType
     * @return
     */
    protected BfFlowParam createGenFlowParam(String bank, FileGenTypeEnum fgType, Date execDate) {
        Date dateStr = DATE_STR.get();
        if (execDate == null) {
            dateStr = execDate;
        }
        String bsKey = "ccicbank_payment_file";
        String seqNo = sequenceUtil.getSequenceValue();
        String subBizSerial = String.format("FG_%s_%s_%s", bank, fgType, seqNo);
        //产品码_渠道码_PayDetail_yyyymmdd.txt
        String fileName = "CCICBANK_" + fgType;
        FileTransferBo fileTransferBo = FileTransferBo.builder()
                .fileName(fileName).contentType("txt").bank(bank)
                .fileGenType(fgType).execDate(dateStr).build();
        return BfFlowParam.builder().bsKey(bsKey)
                .bizSerial(subBizSerial)
                .facts(Maps.newHashMap())
                .bo(fileTransferBo).build();
    }

    public String getOperateType(String repayWay) {
        //操作类型
        if (repayWay.equals("MANUAL_REPAY") || repayWay.equals("MANUAL_DEDUCT")) {
            return "00";
        } else if (repayWay.equals("AUTO_DEDUCT")) {
            return "01";
        } else {
            return "02";
        }
    }

    public String getRepayType(String orderNo, List<Integer> integerList, boolean settle) {
        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(orderNo);
        if (stageOrder.getTotalStage().equals(Collections.max(integerList)) && settle) {
            return "01";
        } else {
            return "00";
        }
    }

    public String getSerialNo(TransLog transLog) {
        if (StringUtils.isBlank(transLog.getSerialNo())) {
            String repayNo = sequenceUtil.getSeqNo(transLog.getBank(), BizSupportEnum.REPAY);
            transLog.setSerialNo(repayNo);
            transLogService.updateByPrimaryKeySelective(transLog);
            return repayNo;
        }
        return transLog.getSerialNo();
    }

    public String getLoanNo(String orderNo) {
        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(orderNo);
        return stageOrder.getLoanReceiptNo();
    }
}
