package cn.caijiajia.fundcore.job.file.standard;

import cn.caijiajia.fundcore.bo.common.FileTransferBo;
import cn.caijiajia.fundcore.enums.FileGenTypeEnum;
import cn.caijiajia.fundcore.service.fundcore.common.BankBizDecisionService;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.SequenceUtil;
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
public class FundStandardFileOperateFlowServiceImpl implements FundStandardFileOperateService {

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
            bizFlowFactory.runBizFlow(bank, BS_KEY, bizSerial, facts, fileTransferBo);
        } catch (Exception e) {
            log.warn("生成标准化文件生成流程异常,{},{}",bank,fileType,e);
            throw new RuntimeException(e);
        }
    }

}
