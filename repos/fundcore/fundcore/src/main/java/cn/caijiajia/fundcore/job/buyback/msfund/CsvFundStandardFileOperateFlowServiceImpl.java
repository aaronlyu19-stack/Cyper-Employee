package cn.caijiajia.fundcore.job.buyback.msfund;

import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.common.FileTransferBo;
import cn.caijiajia.fundcore.enums.FileGenTypeEnum;
import cn.caijiajia.fundcore.job.file.standard.FundStandardFileOperateService;
import cn.caijiajia.fundcore.service.fundcore.common.BankBizDecisionService;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.SequenceUtil;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.Map;

/**
 * 标准化-文件传输流程接口-基于决策流
 * 包括：文件内容组装-->文件上传S3-->文件合并-->文件传输
 *
 * @author admin
 */
@Slf4j
@Service
@SupportBank(value = BankEnum.MSFUND)
public class CsvFundStandardFileOperateFlowServiceImpl implements FundStandardFileOperateService {

    @Resource
    private BizFlowFactory bizFlowFactory;
    @Resource
    private BankBizDecisionService bankBizDecisionService;
    @Autowired
    protected SequenceUtil sequenceUtil;

    private static final String BS_KEY = "fundcore_standard_gen_merge_transfer";

    /**
     * 文件操作入口
     *
     * @param executeDate 执行时间
     * @param bank        资方bank
     * @param fileType    文件类型
     */
    @Override
    public void execute(Date executeDate, String bank, FileGenTypeEnum fileType) {
        try {
            String dateStr = DateUtils.dateToString(executeDate, DateStyle.YYYYMMDD);
            String seqNo = sequenceUtil.getSequenceValue();
            String bizSerial = String.format("SF_%s_%s_%s_%s", bank, fileType, dateStr, seqNo);
            log.info("标准化-文件流程entrance请求参数:{}", bizSerial);
            Map<String, Object> facts = bankBizDecisionService.getBankBizDecision(bank);
            facts.put("bank", bank);
            FileTransferBo fileTransferBo = FileTransferBo.builder()
                    .bizSerial(bizSerial)
                    .contentType(getContentType())
                    .bank(bank)
                    .fileGenType(fileType)
                    .execDate(executeDate)
                    .dateStr(dateStr)
                    .build();
            setGeneratedFilename(fileTransferBo);
            setAfterMergedFilename(fileTransferBo);
            bizFlowFactory.createBizFlow(BS_KEY, bizSerial, facts, fileTransferBo);
        } catch (Exception e) {
            log.warn("生成标准化文件生成流程异常,{},{}",bank,fileType,e);
            throw new RuntimeException(e);
        }
    }

    /**
     * 设置组装文件内容之后，生成的文件的文件名
     *
     * @param fileTransferBo 文件传输信息
     */
    @Override
    public void setGeneratedFilename(FileTransferBo fileTransferBo) {
        fileTransferBo.setGeneratedFilename(String.format("%s/%s/generate_%s.csv",
                fileTransferBo.getBank(),
                fileTransferBo.getFileGenType().name().toLowerCase(),
                fileTransferBo.getBizSerial()));
    }

    /**
     * 设置在S3上合并文件之后，生成的文件的文件名
     *
     * @param fileTransferBo 文件传输信息
     */
    @Override
    public void setAfterMergedFilename(FileTransferBo fileTransferBo) {
        fileTransferBo.setAfterMergedFilename(String.format("%s/%s/merged_%s.csv",
                fileTransferBo.getBank(),
                fileTransferBo.getFileGenType().name().toLowerCase(),
                fileTransferBo.getBizSerial()));
    }

}
