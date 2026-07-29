package cn.caijiajia.fundcore.service.fundcore.batch.xwyh;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.fundcore.bo.reconciliation.AssistPlanBo;
import cn.caijiajia.fundcore.bo.reconciliation.XwyhPostLoanStatusBo;
import cn.caijiajia.fundcore.constant.exception.CommonExceptionFactory;
import cn.caijiajia.fundcore.domain.PostLoanStatus;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.BfFlowService;
import cn.caijiajia.fundcore.service.fundcore.common.PostLoanStatusService;
import cn.caijiajia.fundcore.service.fundcore.repair.RepairOrderService;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.MoneyUtil;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
public class XwyhUploadPostLoanStatusService extends XwyhCommonHandleFileService {
    private final static String PART_FILE_NAME = "_loan_status_i.";

    private List<PostLoanStatus> postLoanStatusList = Lists.newLinkedList();

    @Autowired
    private BfFlowService bfFlowService;

    @Autowired
    private BizFlowFactory bizFlowFactory;

    @Autowired
    private PostLoanStatusService postLoanStatusService;

    @Autowired
    private XwyhHandleSuccessOrder xwyhHandleSuccessOrder;

    @Autowired
    private RepairOrderService repairOrderService;

    public void execute(Date date) {
        newBizFlowTask(date);
    }

    public void newBizFlowTask(Date date) {
        Map<String, String> uploadPostLoanStatusBsKey = configs.getUploadPostLoanStatusBzKey();
        String bsKey = uploadPostLoanStatusBsKey.get(DbKeyThreadlocalStore.getBankThreadLocal());
        String bizSerial = UUID.randomUUID().toString();
        bizFlowFactory.createBizFlow(bsKey, bizSerial, Maps.newHashMap(), AssistPlanBo.builder().bizSerial(bizSerial).date(date).build());
    }

    public void handleUploadPostLoanDataTask(Date date) {
        String dateStr = null;
        try {
            dateStr = DateUtils.dateToString(date, DateStyle.YYYYMMDD);
            createFile(dateStr, getPartFileName(PART_FILE_NAME), SUFFIX);
            // 上传昨天放款成功的借据
            Integer countSuccessOrder = xwyhHandleSuccessOrder.execute(date);
            // 得到post_loan_status表中可用的数据
            execute0(date);
            List<XwyhPostLoanStatusBo> postLoanStatusBos = getPostLoanStatusBo(postLoanStatusList);
            // 将查出的数据封装起来，得到XwyhPostLoanStatus集合并写入到文件中
            writeDataToTmpFile(postLoanStatusBos, getFilePath(dateStr, getPartFileName(PART_FILE_NAME), SUFFIX), true);
            // 执行完毕，再上传到S3上
            uploadFileToS3(dateStr);
            uploadOkFileToS3(dateStr, getPartFileName(PART_FILE_NAME), countSuccessOrder + postLoanStatusBos.size());
            // 最后更新当天的post_loan_status为不可用
            postLoanStatusService.updatePostLoanStatusToUsable(date);
        } catch (Exception e) {
            log.warn("上传贷后数据文件到s3异常", e);
            throw CommonExceptionFactory.jobExecuteException;
        } finally {
            postLoanStatusList.clear();
            deleteFile();
            deleteOkFile(dateStr, getPartFileName(PART_FILE_NAME));
        }
    }

    private List<XwyhPostLoanStatusBo> getPostLoanStatusBo(List<PostLoanStatus> postLoanStatusList) {
        List<XwyhPostLoanStatusBo> postLoanStatusBos = Lists.newLinkedList();
        Map<String, List<PostLoanStatus>> collect = postLoanStatusList.stream().collect(Collectors.groupingBy(PostLoanStatus::getStageOrderNo));
        for (Map.Entry<String, List<PostLoanStatus>> entry : collect.entrySet()) {
            // 结清的只记录一条数据，其他的记录多条数据
            String originOrderNo = repairOrderService.getOriginOrderNo(entry.getKey());
            if (entry.getValue().stream().filter(postLoan -> postLoan.getStageNo().equals(postLoan.getTotalStage())
                    && StagePlanStatusEnum.PAY_OFF.toString().equals(postLoan.getStatus())).count() == 1) {
                XwyhPostLoanStatusBo xwyhPostLoanStatusBo = new XwyhPostLoanStatusBo();
                xwyhPostLoanStatusBo.setParOrderNo(originOrderNo);
                xwyhPostLoanStatusBo.setXwOrderNo(entry.getValue().get(0).getXwContractNo());
                xwyhPostLoanStatusBo.setTotalStage(entry.getValue().get(0).getTotalStage());
                xwyhPostLoanStatusBo.setCurrentStage(entry.getValue().get(0).getTotalStage());
                xwyhPostLoanStatusBo.setDuePrin(MoneyUtil.fen2Yuan(entry.getValue().stream().mapToInt(PostLoanStatus::getDuePrin).sum()));
                xwyhPostLoanStatusBo.setDueInt(MoneyUtil.fen2Yuan(entry.getValue().stream().mapToInt(PostLoanStatus::getDueInt).sum()));
                xwyhPostLoanStatusBo.setDueFee(MoneyUtil.fen2Yuan(entry.getValue().stream().mapToInt(PostLoanStatus::getDueFee).sum()));
                xwyhPostLoanStatusBo.setRepayPrin(MoneyUtil.fen2Yuan(entry.getValue().stream().mapToInt(PostLoanStatus::getRepayPrin).sum()));
                xwyhPostLoanStatusBo.setRepayInt(MoneyUtil.fen2Yuan(entry.getValue().stream().mapToInt(PostLoanStatus::getRepayInt).sum()));
                xwyhPostLoanStatusBo.setRepayFee(MoneyUtil.fen2Yuan(entry.getValue().stream().mapToInt(PostLoanStatus::getRepayFee).sum()));
                xwyhPostLoanStatusBo.setUndrawnPrin(BigDecimal.ZERO);
                xwyhPostLoanStatusBo.setOverdueDays(0);
                xwyhPostLoanStatusBo.setOverduePrin(BigDecimal.ZERO);
                xwyhPostLoanStatusBo.setOverdueInt(BigDecimal.ZERO);
                xwyhPostLoanStatusBo.setOverdueFee(BigDecimal.ZERO);
                xwyhPostLoanStatusBo.setStatus("正常");
                xwyhPostLoanStatusBo.setReportDate(DateUtils.dateToString(entry.getValue().get(0).getReportDate(), DateStyle.YYYYMMDD));
                postLoanStatusBos.add(xwyhPostLoanStatusBo);
            } else {
                entry.getValue().stream().forEach(postLoanStatus -> {
                    XwyhPostLoanStatusBo xwyhPostLoanStatusBo = new XwyhPostLoanStatusBo();
                    xwyhPostLoanStatusBo.setParOrderNo(originOrderNo);
                    xwyhPostLoanStatusBo.setXwOrderNo(postLoanStatus.getXwContractNo());
                    xwyhPostLoanStatusBo.setTotalStage(postLoanStatus.getTotalStage());
                    xwyhPostLoanStatusBo.setCurrentStage(postLoanStatus.getStageNo());
                    xwyhPostLoanStatusBo.setDuePrin(MoneyUtil.fen2Yuan(postLoanStatus.getDuePrin()));
                    xwyhPostLoanStatusBo.setDueInt(MoneyUtil.fen2Yuan(postLoanStatus.getDueInt()));
                    xwyhPostLoanStatusBo.setDueFee(MoneyUtil.fen2Yuan(postLoanStatus.getDueFee()));
                    xwyhPostLoanStatusBo.setRepayPrin(MoneyUtil.fen2Yuan(postLoanStatus.getRepayPrin()));
                    xwyhPostLoanStatusBo.setRepayInt(MoneyUtil.fen2Yuan(postLoanStatus.getRepayInt()));
                    xwyhPostLoanStatusBo.setRepayFee(MoneyUtil.fen2Yuan(postLoanStatus.getRepayFee()));
                    xwyhPostLoanStatusBo.setUndrawnPrin(MoneyUtil.fen2Yuan(postLoanStatus.getUndrawnPrin()));
                    xwyhPostLoanStatusBo.setOverdueDays(postLoanStatus.getOverdueDay());
                    xwyhPostLoanStatusBo.setOverduePrin(MoneyUtil.fen2Yuan(postLoanStatus.getOverduePrin()));
                    xwyhPostLoanStatusBo.setOverdueInt(MoneyUtil.fen2Yuan(postLoanStatus.getOverdueInt()));
                    xwyhPostLoanStatusBo.setOverdueFee(MoneyUtil.fen2Yuan(postLoanStatus.getOverdueFee()));
                    xwyhPostLoanStatusBo.setStatus(StagePlanStatusEnum.LENDING.toString().equals(postLoanStatus.getStatus()) && postLoanStatus.getOverdueDay() > 0 ? "逾期" : "正常");
                    xwyhPostLoanStatusBo.setReportDate(DateUtils.dateToString(entry.getValue().get(0).getReportDate(), DateStyle.YYYYMMDD));
                    postLoanStatusBos.add(xwyhPostLoanStatusBo);
                });
            }
        }
        return postLoanStatusBos;
    }

    /**
     * 检查获取核心的订单分期的任务是否完成
     * @param date
     * @return
     */
    public boolean checkTaskFinish(Date date) {
        Date afterDate = new DateTime(date).plusDays(1).toDate();
        return bfFlowService.taskIsFinish(configs.getPostLoanStatusBsKey().get(DbKeyThreadlocalStore.getBankThreadLocal()), afterDate);
    }

    @Override
    public Integer getCount(Date date) {
        return postLoanStatusService.countUsablePostLoanByDate(date);
    }

    @Override
    public void handle(Date date, Integer begin, Integer limit) {
        List<PostLoanStatus> postLoanStatuses = postLoanStatusService.getUsablePostLoanByLimit(date, begin, limit);
        postLoanStatusList.addAll(postLoanStatuses);
    }
}
