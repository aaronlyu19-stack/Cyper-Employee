package cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.ccicbank;

import cn.caijiajia.bizflow.process.mapper.BfFlowInfoMapper;
import cn.caijiajia.fundcore.bo.common.FileTransferBo;
import cn.caijiajia.fundcore.configuration.FileTransferConfigs;
import cn.caijiajia.fundcore.domain.SettleCert;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.FileGenTypeEnum;
import cn.caijiajia.fundcore.service.fundcore.common.SettleCertService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.support.BfFlowParam;
import cn.caijiajia.fundcore.support.BfTaskThreadFactory;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.fundcore.util.SequenceUtil;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * 扣款明细文件
 */
@Slf4j
@Service
public class CcicbankSettleAndTransferService {

    private static final ThreadLocal<Date> DATE_STR = new ThreadLocal<>();

    @Autowired
    protected FileTransferConfigs fileTransferConfigs;
    @Autowired
    protected BfFlowInfoMapper bfFlowInfoMapper;
    @Autowired
    protected BizFlowFactory bizFlowFactory;
    @Autowired
    protected BfTaskThreadFactory threadFactory;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private SettleCertService settleCertService;

    public String getGenInfos(Date execDt) {
        List<SettleCert> settleCerts = settleCertService.queryAllCertByApplyTime(execDt);
        StringBuffer stringBuffer = new StringBuffer();
        if (CollectionUtils.isNotEmpty(settleCerts)) {
            settleCerts.stream().forEach(settleCert -> {
                StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(settleCert.getStageOrderNo());
                stringBuffer.append(stageOrder.getLoanReceiptNo())
                        .append(System.getProperty("line.separator"));
            });
        }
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


    @Autowired
    private SequenceUtil sequenceUtil;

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
        String bsKey = "ccicbank_settle_file";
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
}
