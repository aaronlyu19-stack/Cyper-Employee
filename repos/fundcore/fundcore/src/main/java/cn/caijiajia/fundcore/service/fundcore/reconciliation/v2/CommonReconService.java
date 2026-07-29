package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2;

import cn.caijiajia.bankgateway.common.bo.ReconCounts;
import cn.caijiajia.bankgateway.common.bo.ReconDiffInfoBo;
import cn.caijiajia.bankgateway.common.bo.ReconResultBo;
import cn.caijiajia.bankgateway.common.constant.RecSummaryStatus;
import cn.caijiajia.bankgateway.common.constant.ReconConstants;
import cn.caijiajia.bankgateway.common.constant.ReconType;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.constant.ReconciliationConstant;
import cn.caijiajia.fundcore.domain.ReconciliationDifLog;
import cn.caijiajia.fundcore.domain.ReconciliationSummary;
import cn.caijiajia.fundcore.infrustracture.mq.producer.BankDockingProducer;
import cn.caijiajia.fundcore.mapper.ReconciliationDifLogMapper;
import cn.caijiajia.fundcore.mapper.ReconciliationSummaryMapper;
import cn.caijiajia.fundcore.mapper.StagePlanMapper;
import cn.caijiajia.fundcore.mapper.TransLogMapper;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.fundcore.file.s3.S3FileTransferService;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.impl.BankDockingReconService;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.AnalysisCompositeService;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.nio.charset.Charset;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 放款对账
 *
 * @Author wangjingyuan
 * @Date 2019-06-23 14:22
 * @Version 1.0
 **/
@Slf4j
public abstract class CommonReconService extends BankDockingReconService {

    @Autowired
    private S3FileTransferService s3FileTransferService;
    @Autowired
    private AnalysisCompositeService analysisCompositeService;
    @Autowired
    protected ReconciliationDifLogMapper reconciliationDifLogMapper;
    @Autowired
    protected BankDockingProducer bankDockingProducer;
    @Autowired
    protected ReconciliationSummaryMapper reconciliationSummaryMapper;
    @Autowired
    protected StagePlanService stagePlanService;
    @Autowired
    protected StagePlanMapper stagePlanMapper;
    @Autowired
    protected StageOrderService stageOrderService;
    @Autowired
    protected TransLogMapper transLogMapper;
    @Autowired
    protected TransLogService transLogService;

    /**
     * 获取文件内容
     *
     * @param dateStr
     * @param type
     * @return
     */
    @Override
    public String findReconFile(String dateStr, String type) {
        try {
            // 约定下载路径为：Reconciliation_资方名称/对账类型/日期，日期就是文件名
            String fileName = assembFileName(dateStr, type);
            String fileContent = downFilefromS3(fileName);
            log.info("{}下载对账文件内容：{}", fileName,fileContent);
            return fileContent;
        } catch (Exception e) {
            log.warn("对账文件获取失败", e);
            throw new CjjServerException(e);
        }
    }

    /**
     * 获取文件内容
     *
     * @param dateStr 日期
     * @param type    类型
     * @param charset 编码
     * @return 文件内容
     */
    public String findReconFile(String dateStr, String type, String charset) {
        try {
            // 约定下载路径为：Reconciliation_资方名称/对账类型/日期，日期就是文件名
            String fileName = assembFileName(dateStr, type);
            String fileContent = downLoadFileFromS3ByCharSet(fileName, charset);
            log.info("{}下载对账文件内容：{}", fileName, fileContent);
            return fileContent;
        } catch (Exception e) {
            log.warn("对账文件获取失败", e);
            throw new CjjServerException(e);
        }
    }

    protected String assembFileName(String dateStr, String type) {
        String bank = DbKeyThreadlocalStore.getBankThreadLocal();
        StringBuilder fileNameBuilder = new StringBuilder();
        fileNameBuilder.append(String.format(ReconciliationConstant.RECONCILIATION_PATH, bank)).append("/");
        fileNameBuilder.append(type).append("/");
        fileNameBuilder.append(dateStr);
        // S3对账文件路径
        return fileNameBuilder.toString();
    }

    protected String getChartName() {
        return Charset.defaultCharset().name();
    }

    protected String downFilefromS3(String fileName) {
        return s3FileTransferService.downloadString(fileName, getChartName());
    }

    protected String downLoadFileFromS3ByCharSet(String fileName, String charset) {
        return s3FileTransferService.downloadString(fileName, charset);
    }

    protected String downFilefromS3(String bucketName, String fileName) {
        return s3FileTransferService.downloadString(bucketName, fileName, getChartName());
    }

    /**
     * 文件解析
     * <p>
     * 通过不同的资方来解析不同的文件格式
     *
     * @param fileStr
     * @param type
     * @return
     */
    @Override
    public List<JSONObject> parseFile(String fileStr, String type) {
        return analysisCompositeService.parseFile(fileStr, type);
    }


    /**
     * 保存差异数据
     *
     * @param map
     * @param orderDate
     */
    @Override
    public void saveDif2DB(Map<String, Object> map, Date orderDate) {
        ReconciliationDifLog record = new ReconciliationDifLog();
        encapsulateDiffRecord(map, record);
        // 记录差异类型
        record.setType(map.get(ReconConstants.RECON_DIF_TYPE) == null ? "" : map.get(ReconConstants.RECON_DIF_TYPE).toString());
        record.setTradeType(map.get(ReconConstants.RECON_TYPE) == null ? "" : map.get(ReconConstants.RECON_TYPE).toString());
        record.setReconDate(new Date());
        record.setOrderDate(orderDate);
        record.setModifiedTime(new Date());
        record.setChannel(DbKeyThreadlocalStore.getBankThreadLocal());
        reconciliationDifLogMapper.insertSelective(record);
        // 更新订单对账状态
        updateReconStatus(map);

        // 队列推送对账差异
        ReconDiffInfoBo reconDiffInfoBo = new ReconDiffInfoBo();
        BeanUtils.copyProperties(record, reconDiffInfoBo);
        bankDockingProducer.sendReconDiffInfo(reconDiffInfoBo);
    }


    /**
     * 汇总对账信息
     *
     * @param reconCounts
     * @param orderDate
     */
    @Override
    public void summaryRecon(ReconCounts reconCounts, Date orderDate) {
        // 记录汇总信息
        ReconciliationSummary reconSummary = new ReconciliationSummary();
        reconSummary.setBank(DbKeyThreadlocalStore.getBankThreadLocal());
        reconSummary.setSummaryDate(new Date());
        reconSummary.setType(getReconType().toString());
        reconSummary.setStatus(RecSummaryStatus.DONE.toString());
        reconSummary.setSummaryOrderDate(orderDate);
        reconSummary.setOrderSumCountHb(reconCounts.getHbLoanCount().get());
        reconSummary.setOrderSumCountBank(reconCounts.getBankLoanCount().get());
        reconSummary.setAmountHb(reconCounts.getHbLoanAmt().get());
        reconSummary.setAmountBank(reconCounts.getBankLoanAmt().get());
        reconSummary.setSingleOutCountHb(reconCounts.getHbLoanSingleOutCount().get());
        reconSummary.setSingleOutCountBank(reconCounts.getBankLoanSingleOutCount().get());
        reconSummary.setDifferentCount(reconCounts.getLoanDifCount().get());
        reconSummary.setSuccessCount(reconCounts.getLoanSuccessCount().get());
        reconciliationSummaryMapper.insertSelective(reconSummary);

        // 队列推送对账汇总结果
        ReconResultBo reconResultBo = new ReconResultBo();
        BeanUtils.copyProperties(reconSummary, reconResultBo);
        bankDockingProducer.sendReconResult(reconResultBo);
    }

    /**
     * 添加diff元素
     *
     * @param map
     */
    protected void encapsulateDiffRecord(Map<String, Object> map, ReconciliationDifLog record) {

    }

    /**
     * 对账类型
     *
     * @return
     */
    protected ReconType getReconType() {
        return null;
    }
}
