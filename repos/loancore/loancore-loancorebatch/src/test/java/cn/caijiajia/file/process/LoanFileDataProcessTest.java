package cn.caijiajia.file.process;

import cn.caijiajia.loancore.dal.dao.ILoanFileDao;
import cn.caijiajia.loancore.dal.dao.ILoanTermFileDao;
import cn.caijiajia.loancore.dal.dao.domain.LoanFileDO;
import cn.caijiajia.loancore.dal.dao.domain.LoanTermFileDO;
import cn.caijiajia.loancore.dal.dao.factory.DaoFactory;
import cn.caijiajia.loancore.loancorebatch.context.LoanFileContext;
import cn.caijiajia.loancore.loancorebatch.processor.daily.file.process.LoanFileDataProcess;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.*;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class LoanFileDataProcessTest {

    @Mock
    private DaoFactory daoFactory;

    @Mock
    private ILoanFileDao loanFileDao;

    @Mock
    private ILoanTermFileDao loanTermFileDao;

    // 定义测试专用子类，暴露doProcess为public
    private static class TestableLoanFileDataProcess extends LoanFileDataProcess {
        public LoanFileContext doProcessPublic(LoanFileContext ctx) {
            return super.doProcess(ctx);
        }
    }

    private TestableLoanFileDataProcess process;

    @Before
    public void setUp() {
        process = new TestableLoanFileDataProcess();
        process.setDaoFactory(daoFactory);
    }

    @Test
    public void testDoProcess_success() {
        LoanFileContext context = new LoanFileContext();
        context.setId("123");
        context.setUid("uid123");

        LoanFileDO loanFileDO = new LoanFileDO();
        loanFileDO.setBatchNo("batch1");
        loanFileDO.setBillNo("bill1");

        LoanTermFileDO term1 = new LoanTermFileDO();
        List<LoanTermFileDO> loanTermFileDOList = Arrays.asList(term1);

        when(daoFactory.getDao(ILoanFileDao.class)).thenReturn(loanFileDao);
        when(loanFileDao.findById(123L, "uid123")).thenReturn(loanFileDO);

        when(daoFactory.getDao(ILoanTermFileDao.class)).thenReturn(loanTermFileDao);
        when(loanTermFileDao.findAllByCondition("batch1", "bill1", "uid123")).thenReturn(loanTermFileDOList);

        LoanFileContext result = process.doProcessPublic(context);

        assertSame(loanFileDO, result.getLoanFileDO());
        assertSame(loanTermFileDOList, result.getLoanTermFileDOList());
    }

    @Test(expected = RuntimeException.class)
    public void testDoProcess_loanTermFileListEmpty() {
        LoanFileContext context = new LoanFileContext();
        context.setId("123");
        context.setUid("uid123");

        LoanFileDO loanFileDO = new LoanFileDO();
        loanFileDO.setBatchNo("batch1");
        loanFileDO.setBillNo("bill1");

        when(daoFactory.getDao(ILoanFileDao.class)).thenReturn(loanFileDao);
        when(loanFileDao.findById(123L, "uid123")).thenReturn(loanFileDO);

        when(daoFactory.getDao(ILoanTermFileDao.class)).thenReturn(loanTermFileDao);
        when(loanTermFileDao.findAllByCondition("batch1", "bill1", "uid123")).thenReturn(Collections.emptyList());

        process.doProcessPublic(context);
    }

    /**
     * 测试场景: 只获取 fileTag 为空的分期文件数据
     */
    @Test
    public void testDoProcess_filterByEmptyFileTag() {
        LoanFileContext context = new LoanFileContext();
        context.setId("123");
        context.setUid("uid123");

        LoanFileDO loanFileDO = new LoanFileDO();
        loanFileDO.setBatchNo("batch1");
        loanFileDO.setBillNo("bill1");

        // 构造混合数据:包含空标签和有标签的分期文件
        LoanTermFileDO termWithEmptyTag1 = new LoanTermFileDO();
        termWithEmptyTag1.setFileTag(null);
        termWithEmptyTag1.setTermNo(1);

        LoanTermFileDO termWithEmptyTag2 = new LoanTermFileDO();
        termWithEmptyTag2.setFileTag("");
        termWithEmptyTag2.setTermNo(2);

        LoanTermFileDO termWithTag = new LoanTermFileDO();
        termWithTag.setFileTag("LEND_SNAPSHOT");
        termWithTag.setTermNo(3);

        List<LoanTermFileDO> allTermFiles = Arrays.asList(termWithEmptyTag1, termWithEmptyTag2, termWithTag);

        when(daoFactory.getDao(ILoanFileDao.class)).thenReturn(loanFileDao);
        when(loanFileDao.findById(123L, "uid123")).thenReturn(loanFileDO);

        when(daoFactory.getDao(ILoanTermFileDao.class)).thenReturn(loanTermFileDao);
        when(loanTermFileDao.findAllByCondition("batch1", "bill1", "uid123")).thenReturn(allTermFiles);

        LoanFileContext result = process.doProcessPublic(context);

        // 验证结果:应该只包含 fileTag 为空的数据
        assertNotNull(result.getLoanTermFileDOList());
        assertEquals(2, result.getLoanTermFileDOList().size());
        assertTrue(result.getLoanTermFileDOList().stream()
                .allMatch(term -> term.getFileTag() == null || term.getFileTag().isEmpty()));
    }

    /**
     * 测试场景: 所有分期文件都有标签,过滤后为空列表
     */
    @Test(expected = RuntimeException.class)
    public void testDoProcess_allTermsHaveTag_resultEmpty() {
        LoanFileContext context = new LoanFileContext();
        context.setId("123");
        context.setUid("uid123");

        LoanFileDO loanFileDO = new LoanFileDO();
        loanFileDO.setBatchNo("batch1");
        loanFileDO.setBillNo("bill1");

        // 所有分期文件都有标签
        LoanTermFileDO term1 = new LoanTermFileDO();
        term1.setFileTag("LEND_SNAPSHOT");
        term1.setTermNo(1);

        LoanTermFileDO term2 = new LoanTermFileDO();
        term2.setFileTag("OTHER_TAG");
        term2.setTermNo(2);

        List<LoanTermFileDO> allTermFiles = Arrays.asList(term1, term2);

        when(daoFactory.getDao(ILoanFileDao.class)).thenReturn(loanFileDao);
        when(loanFileDao.findById(123L, "uid123")).thenReturn(loanFileDO);

        when(daoFactory.getDao(ILoanTermFileDao.class)).thenReturn(loanTermFileDao);
        when(loanTermFileDao.findAllByCondition("batch1", "bill1", "uid123")).thenReturn(allTermFiles);

        // 应该抛出异常,因为过滤后为空
        process.doProcessPublic(context);
    }

    /**
     * 测试场景: 数据库返回的所有分期文件 fileTag 都为空
     */
    @Test
    public void testDoProcess_allTermsWithEmptyTag() {
        LoanFileContext context = new LoanFileContext();
        context.setId("123");
        context.setUid("uid123");

        LoanFileDO loanFileDO = new LoanFileDO();
        loanFileDO.setBatchNo("batch1");
        loanFileDO.setBillNo("bill1");

        // 所有分期文件 fileTag 都为空
        LoanTermFileDO term1 = new LoanTermFileDO();
        term1.setFileTag(null);
        term1.setTermNo(1);

        LoanTermFileDO term2 = new LoanTermFileDO();
        term2.setFileTag("");
        term2.setTermNo(2);

        LoanTermFileDO term3 = new LoanTermFileDO();
        term3.setFileTag(null);
        term3.setTermNo(3);

        List<LoanTermFileDO> allTermFiles = Arrays.asList(term1, term2, term3);

        when(daoFactory.getDao(ILoanFileDao.class)).thenReturn(loanFileDao);
        when(loanFileDao.findById(123L, "uid123")).thenReturn(loanFileDO);

        when(daoFactory.getDao(ILoanTermFileDao.class)).thenReturn(loanTermFileDao);
        when(loanTermFileDao.findAllByCondition("batch1", "bill1", "uid123")).thenReturn(allTermFiles);

        LoanFileContext result = process.doProcessPublic(context);

        // 验证结果:应该返回所有数据
        assertNotNull(result.getLoanTermFileDOList());
        assertEquals(3, result.getLoanTermFileDOList().size());
    }
}
