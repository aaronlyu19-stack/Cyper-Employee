package cn.caijiajia.zhx.daily;

import cn.caijiajia.DataFileUtil;
import cn.caijiajia.aliyun.service.oss.AliOssService;
import cn.caijiajia.cloud.service.oss.api.OssService;
import cn.caijiajia.cloud.service.oss.api.model.ObjectListing;
import cn.caijiajia.loancore.common.resp.FileIncomeNoticeResp;
import cn.caijiajia.loancore.component.bo.common.LoanFileRechargeConfig;
import cn.caijiajia.loancore.component.bo.income.FileIncomeBO;
import cn.caijiajia.loancore.component.config.Configs;
import cn.caijiajia.loancore.component.service.file.OssFileService;
import cn.caijiajia.loancore.component.service.income.FileIncomeService;
import cn.caijiajia.loancore.dal.dao.*;
import cn.caijiajia.loancore.dal.dao.domain.*;
import cn.caijiajia.loancore.dal.dao.factory.DaoFactory;
import cn.caijiajia.xd.XdBaseTest;
import cn.caijiajia.zhx.ZhxBaseTest;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;

import java.io.InputStream;
import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;


/**
 * 文件入账通知单测
 *
 * @author wangzhicheng
 **/
public class FileIncomeNoticeTest extends ZhxBaseTest {

    @Autowired
    private FileIncomeService fileIncomeService;

    @Autowired
    private OssFileService ossFileService;

    @MockBean
    private OssService ossService;

    @MockBean
    private AliOssService aliOssService;

    @Autowired
    private DaoFactory daoFactory;

    private void clearDataAndMock(String filePath){
        clearData();
        mock(filePath);
    }

    private void clearData(){
        String batchNo = "RD_JSYH-20250601-1";
        daoFactory.getDao(ILoanRechargeTaskDao.class).deleteAllByBatchNo(batchNo);
        daoFactory.getDao(ILoanLendFileDao.class).deleteAllByBatchNo(batchNo);

        daoFactory.getDao(ILoanFileDao.class).deleteAllByBatchNo(batchNo);
        daoFactory.getDao(ILoanTermFileDao.class).deleteAllByBatchNo(batchNo);

        daoFactory.getDao(ILoanRepayFileDao.class).deleteAllByBatchNo(batchNo);
        daoFactory.getDao(ILoanRepayDetailFileDao.class).deleteAllByBatchNo(batchNo);
    }

    private void mock(String filePath) {
        // MOCK OSS
        ObjectListing listing = DataFileUtil.readFile("income/object_listing.json", ObjectListing.class);
        Mockito.when(ossService.listObjects(Mockito.anyString(), Mockito.anyString())).thenReturn(listing);

        ClassLoader classLoader = this.getClass().getClassLoader();
        InputStream inputStream = classLoader.getResourceAsStream(filePath);
        Mockito.when(ossService.downloadFile(Mockito.anyString(), Mockito.anyString())).thenReturn(inputStream);
        ossFileService.setOssService(ossService);

        // MOCK Config
        LoanFileRechargeConfig fileRechargeConfig = DataFileUtil.readFile("income/config/file_recharge_config.json", LoanFileRechargeConfig.class);
        Mockito.when(configs.getLoanFileRechargeConfig()).thenReturn(fileRechargeConfig);
        fileIncomeService.setConfigs(configs);
    }

    /**
     * 借款文件入账通知
     *
     * 1.幂等判断
     * 2.回灌文件入账任务初始化
     * 3.异步处理回灌文件任务
     * 4.返回成功响应
     */
    @Test
    public void lendFileIncomeNotice() {
        clearDataAndMock("income/lend_file.txt");
        // 借款文件入账通知
        List<FileIncomeBO> fileIncomeBOList = DataFileUtil.readFileList("income/req/lend_file_income_notice.json", FileIncomeBO.class);
        FileIncomeNoticeResp fileIncomeNoticeResp = fileIncomeService.fileIncomeNotice("RD_JSYH-20250601-1", fileIncomeBOList);

        // 校验响应状态
        Assert.assertEquals("SUCCESS", fileIncomeNoticeResp.getHandleStatus());

        // 校验文件任务数量、总条数、状态
        assertRechargeTask(1);

        // 校验借款文件明细 数量、状态、内容
        List<LoanLendFileDO> lendFileDOS = daoFactory.getDao(ILoanLendFileDao.class).findAllByCondition("RD_JSYH-20250601-1");
        Assert.assertEquals(1, lendFileDOS.size());
        Assert.assertEquals("INIT", lendFileDOS.get(0).getHandleStatus());
        Assert.assertEquals("RD_JSYH-20250601-1", lendFileDOS.get(0).getBatchNo());
        Assert.assertEquals("FGOCH202506011381005", lendFileDOS.get(0).getBillNo());
        Assert.assertEquals("5d5a2abe-c463-4671-91c8-27daadc932b7", lendFileDOS.get(0).getUid());
        Assert.assertEquals("2b52fa45-1c16-4488-863b-ed958698649b", lendFileDOS.get(0).getExBizOrderId());
        Assert.assertEquals("CH202506011381005", lendFileDOS.get(0).getOutOrderNo());
        Assert.assertEquals("CH202506011381005", lendFileDOS.get(0).getFundOrderNo());
        Assert.assertEquals(1749088937000L, lendFileDOS.get(0).getLendDate().getTime());
        Assert.assertEquals(1749088937000L, lendFileDOS.get(0).getWithdrawDate().getTime());
        Assert.assertEquals(Integer.valueOf(1000), lendFileDOS.get(0).getLoanPrincipal());
        Assert.assertEquals(Integer.valueOf(12), lendFileDOS.get(0).getLoanTerm());
        Assert.assertEquals("0", lendFileDOS.get(0).getLendPurpose());
        Assert.assertEquals("CREDIT_GURANTEE", lendFileDOS.get(0).getProductCd());
        Assert.assertEquals(new BigDecimal("0.35990000"), lendFileDOS.get(0).getRiskIntRate());
        Assert.assertEquals("JSYH", lendFileDOS.get(0).getBank());
        Assert.assertEquals("JSYH", lendFileDOS.get(0).getAssetId());
        Assert.assertEquals("RD_JSYH", lendFileDOS.get(0).getChannel());

        // 借款文件入账通知幂等
        FileIncomeNoticeResp fileIncomeNoticeResp1 = fileIncomeService.fileIncomeNotice("RD_JSYH-20250601-1", fileIncomeBOList);

        // 校验响应状态
        Assert.assertEquals("SUCCESS", fileIncomeNoticeResp1.getHandleStatus());

        // 校验文件任务数量
        List<LoanRechargeTaskDO> rechargeFileTaskList1 = daoFactory.getDao(ILoanRechargeTaskDao.class).findRechargeTaskList("RD_JSYH-20250601-1");
        rechargeFileTaskList1 = rechargeFileTaskList1.stream().filter(task -> "LEND".equals(task.getFileType())).collect(Collectors.toList());
        Assert.assertEquals(1, rechargeFileTaskList1.size());
    }

    /**
     * 分期文件入账通知
     *
     */
    @Test
    public void termFileIncomeNotice() {
        clearDataAndMock("income/term_file.txt");
        // 分期文件入账通知
        List<FileIncomeBO> fileIncomeBOList = DataFileUtil.readFileList("income/req/term_file_income_notice.json", FileIncomeBO.class);
        FileIncomeNoticeResp fileIncomeNoticeResp = fileIncomeService.fileIncomeNotice("RD_JSYH-20250601-1", fileIncomeBOList);

        // 校验响应状态
        Assert.assertEquals("SUCCESS", fileIncomeNoticeResp.getHandleStatus());

        // 校验文件任务数量、总条数、状态
        assertRechargeTask(3);

        // 校验账务文件数量、状态、内容
        List<LoanFileDO> loanFileDOList = daoFactory.getDao(ILoanFileDao.class)
                .findAllByCondition(
                        "RD_JSYH-20250601-1",
                        Collections.singletonList("FGOCH202506011381005"),
                        Collections.singletonList("5d5a2abe-c463-4671-91c8-27daadc932b7")
                );
        Assert.assertEquals(1, loanFileDOList.size());
        Assert.assertEquals("RD_JSYH-20250601-1", loanFileDOList.get(0).getBatchNo());
        Assert.assertEquals("FGOCH202506011381005", loanFileDOList.get(0).getBillNo());
        Assert.assertEquals("5d5a2abe-c463-4671-91c8-27daadc932b7", loanFileDOList.get(0).getUid());
        Assert.assertEquals("INIT", loanFileDOList.get(0).getHandleStatus());

        // 校验分期文件数量、内容
        List<LoanTermFileDO> termFileDOList = daoFactory.getDao(ILoanTermFileDao.class).findAllByCondition("RD_JSYH-20250601-1");
        Assert.assertEquals(3, termFileDOList.size());
        Assert.assertEquals("RD_JSYH-20250601-1", termFileDOList.get(0).getBatchNo());
        Assert.assertEquals("FGOCH202506011381005", termFileDOList.get(0).getBillNo());
        Assert.assertEquals("5d5a2abe-c463-4671-91c8-27daadc932b7", termFileDOList.get(0).getUid());
        Assert.assertEquals(Integer.valueOf(1), termFileDOList.get(0).getTermNo());
        Assert.assertEquals(1749052800000L, termFileDOList.get(0).getPmtDueDate().getTime());
        Assert.assertEquals(Integer.valueOf(1000), termFileDOList.get(0).getSchdTotalPrin());
        Assert.assertEquals(Integer.valueOf(100), termFileDOList.get(0).getSchdTotalInt());
        Assert.assertEquals(Integer.valueOf(100), termFileDOList.get(0).getSchdTotalGuarFee());
        Assert.assertEquals(Integer.valueOf(100), termFileDOList.get(0).getSchdTotalPen());
        Assert.assertEquals(Integer.valueOf(100), termFileDOList.get(0).getSchdTotalPreFee());

        Assert.assertEquals("RD_JSYH-20250601-1", termFileDOList.get(1).getBatchNo());
        Assert.assertEquals("FGOCH202506011381005", termFileDOList.get(1).getBillNo());
        Assert.assertEquals("5d5a2abe-c463-4671-91c8-27daadc932b7", termFileDOList.get(1).getUid());
        Assert.assertEquals(Integer.valueOf(2), termFileDOList.get(1).getTermNo());
        Assert.assertEquals(1751644800000L, termFileDOList.get(1).getPmtDueDate().getTime());
        Assert.assertEquals(Integer.valueOf(2000), termFileDOList.get(1).getSchdTotalPrin());
        Assert.assertEquals(Integer.valueOf(200), termFileDOList.get(1).getSchdTotalInt());
        Assert.assertEquals(Integer.valueOf(200), termFileDOList.get(1).getSchdTotalGuarFee());
        Assert.assertEquals(Integer.valueOf(200), termFileDOList.get(1).getSchdTotalPen());
        Assert.assertEquals(Integer.valueOf(200), termFileDOList.get(1).getSchdTotalPreFee());

        Assert.assertEquals("RD_JSYH-20250601-1", termFileDOList.get(2).getBatchNo());
        Assert.assertEquals("FGOCH202506011381005", termFileDOList.get(2).getBillNo());
        Assert.assertEquals("5d5a2abe-c463-4671-91c8-27daadc932b7", termFileDOList.get(2).getUid());
        Assert.assertEquals(Integer.valueOf(3), termFileDOList.get(2).getTermNo());
        Assert.assertEquals(1754323200000L, termFileDOList.get(2).getPmtDueDate().getTime());
        Assert.assertEquals(Integer.valueOf(3000), termFileDOList.get(2).getSchdTotalPrin());
        Assert.assertEquals(Integer.valueOf(300), termFileDOList.get(2).getSchdTotalInt());
        Assert.assertEquals(Integer.valueOf(300), termFileDOList.get(2).getSchdTotalGuarFee());
        Assert.assertEquals(Integer.valueOf(300), termFileDOList.get(2).getSchdTotalPen());
        Assert.assertEquals(Integer.valueOf(300), termFileDOList.get(2).getSchdTotalPreFee());

        // 分期文件入账通知幂等
        FileIncomeNoticeResp fileIncomeNoticeResp1 = fileIncomeService.fileIncomeNotice("RD_JSYH-20250601-1", fileIncomeBOList);

        // 校验响应状态
        Assert.assertEquals("SUCCESS", fileIncomeNoticeResp1.getHandleStatus());

        // 校验文件任务数量
        List<LoanRechargeTaskDO> rechargeFileTaskList1 = daoFactory.getDao(ILoanRechargeTaskDao.class).findRechargeTaskList("RD_JSYH-20250601-1");
        rechargeFileTaskList1 = rechargeFileTaskList1.stream().filter(task -> "TERM_PLAN".equals(task.getFileType())).collect(Collectors.toList());
        Assert.assertEquals(1, rechargeFileTaskList1.size());
    }

    private void assertRechargeTask(Integer totalCount) {
        List<LoanRechargeTaskDO> rechargeFileTaskList = daoFactory.getDao(ILoanRechargeTaskDao.class).findRechargeTaskList("RD_JSYH-20250601-1");
        Assert.assertEquals(1, rechargeFileTaskList.size());
        Assert.assertEquals(totalCount.intValue(), rechargeFileTaskList.get(0).getTotalCount().intValue());
        Assert.assertEquals("READY", rechargeFileTaskList.get(0).getHandleStatus());
    }

    /**
     * 还款文件入账通知
     *
     */
    @Test
    public void repayFileIncomeNotice() {
        clearDataAndMock("income/repay_file.txt");

        // 还款文件入账通知
        List<FileIncomeBO> fileIncomeBOList = DataFileUtil.readFileList("income/req/repay_file_income_notice.json", FileIncomeBO.class);
        FileIncomeNoticeResp fileIncomeNoticeResp = fileIncomeService.fileIncomeNotice("RD_JSYH-20250601-1", fileIncomeBOList);

        // 校验响应状态
        Assert.assertEquals("SUCCESS", fileIncomeNoticeResp.getHandleStatus());

        // 校验文件任务数量、总条数、状态
        assertRechargeTask(3);

        // 校验账务文件数量、状态、内容
        List<LoanRepayFileDO> repayFileDOList = daoFactory
                .getDao(ILoanRepayFileDao.class)
                .findAllByCondition(
                        "RD_JSYH-20250601-1",
                        Collections.singletonList("d8e04fe9-2dbf-462e-a90f-0b646e867148"),
                        Collections.singletonList("5d5a2abe-c463-4671-91c8-27daadc932b7")
                );
        Assert.assertEquals(1, repayFileDOList.size());
        Assert.assertEquals("RD_JSYH-20250601-1", repayFileDOList.get(0).getBatchNo());
        Assert.assertEquals("d8e04fe9-2dbf-462e-a90f-0b646e867148", repayFileDOList.get(0).getRepaySerialNo());
        Assert.assertEquals("MANUAL_REPAY", repayFileDOList.get(0).getDeductType());
        Assert.assertEquals("5d5a2abe-c463-4671-91c8-27daadc932b7", repayFileDOList.get(0).getUid());
        Assert.assertEquals(1749088937000L, repayFileDOList.get(0).getRepayTime().getTime());
        Assert.assertEquals(Integer.valueOf(25200), repayFileDOList.get(0).getRepayAmount());
        Assert.assertEquals("INIT", repayFileDOList.get(0).getHandleStatus());

        // 校验分期文件数量、内容
        List<LoanRepayDetailDO> repayDetailDOList = daoFactory.getDao(ILoanRepayDetailFileDao.class).findAllByCondition("RD_JSYH-20250601-1");
        Assert.assertEquals(3, repayDetailDOList.size());
        Assert.assertEquals("RD_JSYH-20250601-1", repayDetailDOList.get(0).getBatchNo());
        Assert.assertEquals("d8e04fe9-2dbf-462e-a90f-0b646e867148", repayDetailDOList.get(0).getRepaySerialNo());
        Assert.assertEquals("FGOCH202506011381005", repayDetailDOList.get(0).getBillNo());
        Assert.assertEquals("5d5a2abe-c463-4671-91c8-27daadc932b7", repayDetailDOList.get(0).getUid());
        Assert.assertEquals(Integer.valueOf(1), repayDetailDOList.get(0).getTermNo());
        Assert.assertEquals(Integer.valueOf(1000), repayDetailDOList.get(0).getRepayPrin());
        Assert.assertEquals(Integer.valueOf(100), repayDetailDOList.get(0).getRepayInt());
        Assert.assertEquals(Integer.valueOf(100), repayDetailDOList.get(0).getRepayGuarfee());
        Assert.assertEquals(Integer.valueOf(100), repayDetailDOList.get(0).getRepayPen());
        Assert.assertEquals(Integer.valueOf(100), repayDetailDOList.get(0).getRepayPreFee());

        Assert.assertEquals("RD_JSYH-20250601-1", repayDetailDOList.get(1).getBatchNo());
        Assert.assertEquals("d8e04fe9-2dbf-462e-a90f-0b646e867148", repayDetailDOList.get(1).getRepaySerialNo());
        Assert.assertEquals("FGOCH202506011381005", repayDetailDOList.get(1).getBillNo());
        Assert.assertEquals("5d5a2abe-c463-4671-91c8-27daadc932b7", repayDetailDOList.get(1).getUid());
        Assert.assertEquals(Integer.valueOf(2), repayDetailDOList.get(1).getTermNo());
        Assert.assertEquals(Integer.valueOf(2000), repayDetailDOList.get(1).getRepayPrin());
        Assert.assertEquals(Integer.valueOf(200), repayDetailDOList.get(1).getRepayInt());
        Assert.assertEquals(Integer.valueOf(200), repayDetailDOList.get(1).getRepayGuarfee());
        Assert.assertEquals(Integer.valueOf(200), repayDetailDOList.get(1).getRepayPen());
        Assert.assertEquals(Integer.valueOf(200), repayDetailDOList.get(1).getRepayPreFee());

        Assert.assertEquals("RD_JSYH-20250601-1", repayDetailDOList.get(2).getBatchNo());
        Assert.assertEquals("d8e04fe9-2dbf-462e-a90f-0b646e867148", repayDetailDOList.get(2).getRepaySerialNo());
        Assert.assertEquals("FGOCH202506011381005", repayDetailDOList.get(2).getBillNo());
        Assert.assertEquals("5d5a2abe-c463-4671-91c8-27daadc932b7", repayDetailDOList.get(2).getUid());
        Assert.assertEquals(Integer.valueOf(3), repayDetailDOList.get(2).getTermNo());
        Assert.assertEquals(Integer.valueOf(3000), repayDetailDOList.get(2).getRepayPrin());
        Assert.assertEquals(Integer.valueOf(300), repayDetailDOList.get(2).getRepayInt());
        Assert.assertEquals(Integer.valueOf(300), repayDetailDOList.get(2).getRepayGuarfee());
        Assert.assertEquals(Integer.valueOf(300), repayDetailDOList.get(2).getRepayPen());
        Assert.assertEquals(Integer.valueOf(300), repayDetailDOList.get(2).getRepayPreFee());
    }

    @Test
    public void scheduleRetryFailFileTest(){
        // 账务文件批次清理——重置指定批次文件任务状态
        clearData();
        List<LoanRechargeTaskDO> loanRechargeTaskDOS = DataFileUtil.readFileList("income/loan_recharge_task_success.json", LoanRechargeTaskDO.class);
        daoFactory.getDao(ILoanRechargeTaskDao.class).saveAll(loanRechargeTaskDOS);
        fileIncomeService.scheduleRetryFailFile("RD_JSYH-20250601-1", "N", "SUCCESS");
        List<LoanRechargeTaskDO> loanRechargeTaskDOList = daoFactory.getDao(ILoanRechargeTaskDao.class).findRechargeTaskList("RD_JSYH-20250601-1");
        Assert.assertEquals(2, loanRechargeTaskDOList.size());
        Assert.assertEquals("READY", loanRechargeTaskDOList.get(0).getHandleStatus());
    }

    @Override
    protected void mock() {

    }
}
