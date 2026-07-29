package cn.caijiajia.file.process;

import cn.caijiajia.loancore.dal.dao.ILoanRepayDetailFileDao;
import cn.caijiajia.loancore.dal.dao.ILoanRepayFileDao;
import cn.caijiajia.loancore.dal.dao.ILoanTermFileDao;
import cn.caijiajia.loancore.dal.dao.domain.LoanRepayDetailDO;
import cn.caijiajia.loancore.dal.dao.domain.LoanRepayFileDO;
import cn.caijiajia.loancore.dal.dao.domain.LoanTermFileDO;
import cn.caijiajia.loancore.dal.dao.factory.DaoFactory;
import cn.caijiajia.loancore.loancorebatch.context.RepayFileContext;
import cn.caijiajia.loancore.loancorebatch.processor.daily.file.process.RepayFileDataProcess;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class RepayFileDataProcessTest {

    @Mock
    private DaoFactory daoFactory;

    @Mock
    private ILoanRepayFileDao loanRepayFileDao;

    @Mock
    private ILoanRepayDetailFileDao loanRepayDetailFileDao;

    @Mock
    private ILoanTermFileDao loanTermFileDao;

    // 测试专用子类，暴露protected的doProcess方法
    private static class TestableRepayFileDataProcess extends RepayFileDataProcess {
        public RepayFileContext doProcessPublic(RepayFileContext context) {
            return super.doProcess(context);
        }
    }

    private TestableRepayFileDataProcess process;

    @Before
    public void setUp() {
        process = new TestableRepayFileDataProcess();
        process.setDaoFactory(daoFactory);
    }

    @Test
    public void testDoProcess_success() {
        RepayFileContext context = new RepayFileContext();
        context.setUid("uid123");

        LoanRepayFileDO repayFileDO = new LoanRepayFileDO();
        repayFileDO.setBatchNo("batchA");
        repayFileDO.setRepaySerialNo("serialB");

        LoanRepayDetailDO detail1 = new LoanRepayDetailDO();
        detail1.setBillNo("bill1");
        List<LoanRepayDetailDO> repayDetailDOList = Arrays.asList(detail1);

        LoanTermFileDO term1 = new LoanTermFileDO();
        term1.setFileTag(null);
        List<LoanTermFileDO> loanTermFileDOList = Arrays.asList(term1);

        when(daoFactory.getDao(ILoanRepayFileDao.class)).thenReturn(loanRepayFileDao);
        when(loanRepayFileDao.findById(123L, "uid123")).thenReturn(repayFileDO);

        when(daoFactory.getDao(ILoanRepayDetailFileDao.class)).thenReturn(loanRepayDetailFileDao);
        when(loanRepayDetailFileDao.findAllByCondition("batchA", "serialB", "uid123")).thenReturn(repayDetailDOList);

        when(daoFactory.getDao(ILoanTermFileDao.class)).thenReturn(loanTermFileDao);
        when(loanTermFileDao.findAllByCondition("batchA", Arrays.asList("bill1"), "uid123")).thenReturn(loanTermFileDOList);

        RepayFileContext result = process.doProcessPublic(context);

        assertSame(repayFileDO, result.getRepayFileDOMap().get(repayFileDO.getRepaySerialNo()));
        assertSame(repayDetailDOList, result.getRepayDetailMap().get(repayFileDO.getRepaySerialNo()));
    }

    @Test(expected = RuntimeException.class)
    public void testDoProcess_repayDetailListEmpty() {
        RepayFileContext context = new RepayFileContext();
        context.setUid("uid123");

        LoanRepayFileDO repayFileDO = new LoanRepayFileDO();
        repayFileDO.setBatchNo("batchA");
        repayFileDO.setRepaySerialNo("serialB");

        when(daoFactory.getDao(ILoanRepayFileDao.class)).thenReturn(loanRepayFileDao);
        when(loanRepayFileDao.findById(123L, "uid123")).thenReturn(repayFileDO);

        when(daoFactory.getDao(ILoanRepayDetailFileDao.class)).thenReturn(loanRepayDetailFileDao);
        when(loanRepayDetailFileDao.findAllByCondition("batchA", "serialB", "uid123")).thenReturn(Collections.emptyList());

        process.doProcessPublic(context);
    }

    /**
     * 测试场景: 只获取 fileTag 为空的分期文件数据
     */
    @Test
    public void testDoProcess_filterByEmptyFileTag() {
        RepayFileContext context = new RepayFileContext();
        context.setUid("uid123");

        LoanRepayFileDO repayFileDO = new LoanRepayFileDO();
        repayFileDO.setBatchNo("batchA");
        repayFileDO.setRepaySerialNo("serialB");

        LoanRepayDetailDO detail1 = new LoanRepayDetailDO();
        detail1.setBillNo("bill1");
        LoanRepayDetailDO detail2 = new LoanRepayDetailDO();
        detail2.setBillNo("bill2");
        List<LoanRepayDetailDO> repayDetailDOList = Arrays.asList(detail1, detail2);

        // 构造混合数据:包含空标签和有标签的分期文件
        LoanTermFileDO termWithEmptyTag1 = new LoanTermFileDO();
        termWithEmptyTag1.setFileTag(null);
        termWithEmptyTag1.setBillNo("bill1");

        LoanTermFileDO termWithEmptyTag2 = new LoanTermFileDO();
        termWithEmptyTag2.setFileTag("");
        termWithEmptyTag2.setBillNo("bill2");

        LoanTermFileDO termWithTag = new LoanTermFileDO();
        termWithTag.setFileTag("LEND_SNAPSHOT");
        termWithTag.setBillNo("bill1");

        List<LoanTermFileDO> allTermFiles = Arrays.asList(termWithEmptyTag1, termWithEmptyTag2, termWithTag);

        when(daoFactory.getDao(ILoanRepayFileDao.class)).thenReturn(loanRepayFileDao);
        when(loanRepayFileDao.findById(123L, "uid123")).thenReturn(repayFileDO);

        when(daoFactory.getDao(ILoanRepayDetailFileDao.class)).thenReturn(loanRepayDetailFileDao);
        when(loanRepayDetailFileDao.findAllByCondition("batchA", "serialB", "uid123")).thenReturn(repayDetailDOList);

        when(daoFactory.getDao(ILoanTermFileDao.class)).thenReturn(loanTermFileDao);
        when(loanTermFileDao.findAllByCondition("batchA", Arrays.asList("bill1", "bill2"), "uid123")).thenReturn(allTermFiles);

        RepayFileContext result = process.doProcessPublic(context);

        // 验证结果:termFileDoMap 应该只包含 fileTag 为空的数据
        assertNotNull(result.getTermFileDoMap());
        assertTrue(result.getTermFileDoMap().values().stream()
                .flatMap(List::stream)
                .allMatch(term -> term.getFileTag() == null || term.getFileTag().isEmpty()));
    }

    /**
     * 测试场景: 所有分期文件都有标签,过滤后为空列表
     */
    @Test(expected = RuntimeException.class)
    public void testDoProcess_allTermsHaveTag_resultEmpty() {
        RepayFileContext context = new RepayFileContext();
        context.setUid("uid123");

        LoanRepayFileDO repayFileDO = new LoanRepayFileDO();
        repayFileDO.setBatchNo("batchA");
        repayFileDO.setRepaySerialNo("serialB");

        LoanRepayDetailDO detail1 = new LoanRepayDetailDO();
        detail1.setBillNo("bill1");
        List<LoanRepayDetailDO> repayDetailDOList = Arrays.asList(detail1);

        // 所有分期文件都有标签
        LoanTermFileDO term1 = new LoanTermFileDO();
        term1.setFileTag("LEND_SNAPSHOT");
        term1.setBillNo("bill1");

        LoanTermFileDO term2 = new LoanTermFileDO();
        term2.setFileTag("OTHER_TAG");
        term2.setBillNo("bill1");

        List<LoanTermFileDO> allTermFiles = Arrays.asList(term1, term2);

        when(daoFactory.getDao(ILoanRepayFileDao.class)).thenReturn(loanRepayFileDao);
        when(loanRepayFileDao.findById(123L, "uid123")).thenReturn(repayFileDO);

        when(daoFactory.getDao(ILoanRepayDetailFileDao.class)).thenReturn(loanRepayDetailFileDao);
        when(loanRepayDetailFileDao.findAllByCondition("batchA", "serialB", "uid123")).thenReturn(repayDetailDOList);

        when(daoFactory.getDao(ILoanTermFileDao.class)).thenReturn(loanTermFileDao);
        when(loanTermFileDao.findAllByCondition("batchA", Arrays.asList("bill1"), "uid123")).thenReturn(allTermFiles);

        // 应该抛出异常,因为过滤后为空
        process.doProcessPublic(context);
    }

    /**
     * 测试场景: 数据库返回的所有分期文件 fileTag 都为空
     */
    @Test
    public void testDoProcess_allTermsWithEmptyTag() {
        RepayFileContext context = new RepayFileContext();
        context.setUid("uid123");

        LoanRepayFileDO repayFileDO = new LoanRepayFileDO();
        repayFileDO.setBatchNo("batchA");
        repayFileDO.setRepaySerialNo("serialB");

        LoanRepayDetailDO detail1 = new LoanRepayDetailDO();
        detail1.setBillNo("bill1");
        List<LoanRepayDetailDO> repayDetailDOList = Arrays.asList(detail1);

        // 所有分期文件 fileTag 都为空
        LoanTermFileDO term1 = new LoanTermFileDO();
        term1.setFileTag(null);
        term1.setBillNo("bill1");

        LoanTermFileDO term2 = new LoanTermFileDO();
        term2.setFileTag("");
        term2.setBillNo("bill1");

        LoanTermFileDO term3 = new LoanTermFileDO();
        term3.setFileTag(null);
        term3.setBillNo("bill1");

        List<LoanTermFileDO> allTermFiles = Arrays.asList(term1, term2, term3);

        when(daoFactory.getDao(ILoanRepayFileDao.class)).thenReturn(loanRepayFileDao);
        when(loanRepayFileDao.findById(123L, "uid123")).thenReturn(repayFileDO);

        when(daoFactory.getDao(ILoanRepayDetailFileDao.class)).thenReturn(loanRepayDetailFileDao);
        when(loanRepayDetailFileDao.findAllByCondition("batchA", "serialB", "uid123")).thenReturn(repayDetailDOList);

        when(daoFactory.getDao(ILoanTermFileDao.class)).thenReturn(loanTermFileDao);
        when(loanTermFileDao.findAllByCondition("batchA", Arrays.asList("bill1"), "uid123")).thenReturn(allTermFiles);

        RepayFileContext result = process.doProcessPublic(context);

        // 验证结果:应该返回所有数据
        assertNotNull(result.getTermFileDoMap());
        long totalCount = result.getTermFileDoMap().values().stream()
                .mapToLong(List::size)
                .sum();
        assertEquals(3, totalCount);
    }

    /**
     * 测试场景: 多个账单号,部分有标签部分无标签
     */
    @Test
    public void testDoProcess_multipleBillNos_mixedTags() {
        RepayFileContext context = new RepayFileContext();
        context.setUid("uid123");

        LoanRepayFileDO repayFileDO = new LoanRepayFileDO();
        repayFileDO.setBatchNo("batchA");
        repayFileDO.setRepaySerialNo("serialB");

        LoanRepayDetailDO detail1 = new LoanRepayDetailDO();
        detail1.setBillNo("bill1");
        LoanRepayDetailDO detail2 = new LoanRepayDetailDO();
        detail2.setBillNo("bill2");
        List<LoanRepayDetailDO> repayDetailDOList = Arrays.asList(detail1, detail2);

        // bill1 有一个空标签和一个有标签的
        LoanTermFileDO term1Empty = new LoanTermFileDO();
        term1Empty.setFileTag(null);
        term1Empty.setBillNo("bill1");
        term1Empty.setTermNo(1);

        LoanTermFileDO term1WithTag = new LoanTermFileDO();
        term1WithTag.setFileTag("LEND_SNAPSHOT");
        term1WithTag.setBillNo("bill1");
        term1WithTag.setTermNo(2);

        // bill2 只有空标签
        LoanTermFileDO term2Empty = new LoanTermFileDO();
        term2Empty.setFileTag(null);
        term2Empty.setBillNo("bill2");
        term2Empty.setTermNo(1);

        List<LoanTermFileDO> allTermFiles = Arrays.asList(term1Empty, term1WithTag, term2Empty);

        when(daoFactory.getDao(ILoanRepayFileDao.class)).thenReturn(loanRepayFileDao);
        when(loanRepayFileDao.findById(123L, "uid123")).thenReturn(repayFileDO);

        when(daoFactory.getDao(ILoanRepayDetailFileDao.class)).thenReturn(loanRepayDetailFileDao);
        when(loanRepayDetailFileDao.findAllByCondition("batchA", "serialB", "uid123")).thenReturn(repayDetailDOList);

        when(daoFactory.getDao(ILoanTermFileDao.class)).thenReturn(loanTermFileDao);
        when(loanTermFileDao.findAllByCondition("batchA", Arrays.asList("bill1", "bill2"), "uid123")).thenReturn(allTermFiles);

        RepayFileContext result = process.doProcessPublic(context);

        // 验证结果:应该只包含空标签的数据
        assertNotNull(result.getTermFileDoMap());

        // bill1 应该只有 1 条空标签数据
        assertEquals(1, result.getTermFileDoMap().get("bill1").size());
        assertEquals(Integer.valueOf(1), result.getTermFileDoMap().get("bill1").get(0).getTermNo());

        // bill2 应该有 1 条空标签数据
        assertEquals(1, result.getTermFileDoMap().get("bill2").size());
    }
}
