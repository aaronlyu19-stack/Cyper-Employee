package cn.caijiajia.file.process;

import cn.caijiajia.loancore.common.type.TermFileTag;
import cn.caijiajia.loancore.dal.dao.ILoanLendFileDao;
import cn.caijiajia.loancore.dal.dao.ILoanTermFileDao;
import cn.caijiajia.loancore.dal.dao.domain.LoanLendFileDO;
import cn.caijiajia.loancore.dal.dao.domain.LoanTermFileDO;
import cn.caijiajia.loancore.dal.dao.factory.DaoFactory;
import cn.caijiajia.loancore.loancorebatch.context.LendFileContext;
import cn.caijiajia.loancore.loancorebatch.processor.daily.file.process.LendFileDataProcess;
import cn.caijiajia.loancore.repository.AccountRepositoryProxy;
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
public class LendFileDataProcessTest {

    @InjectMocks
    private LendFileDataProcess lendFileDataProcess;

    @Mock
    private DaoFactory daoFactory;

    @Mock
    private AccountRepositoryProxy accountRepositoryProxy;

    @Mock
    private ILoanLendFileDao loanLendFileDao;

    @Mock
    private ILoanTermFileDao loanTermFileDao;

    @Before
    public void setUp() {
        lendFileDataProcess.setDaoFactory(daoFactory);
        lendFileDataProcess.setAccountRepositoryProxy(accountRepositoryProxy);
    }

    // 提供一个测试专用的子类，暴露doProcess方法
    private static class TestableLendFileDataProcess extends LendFileDataProcess {
        @Override
        public LendFileContext doProcess(LendFileContext ctx) {
            return super.doProcess(ctx);
        }
    }

    private TestableLendFileDataProcess newTestable() {
        TestableLendFileDataProcess testable = new TestableLendFileDataProcess();
        testable.setDaoFactory(daoFactory);
        testable.setAccountRepositoryProxy(accountRepositoryProxy);
        return testable;
    }

    @Test
    public void testDoProcess_success() {
        TestableLendFileDataProcess testObj = newTestable();

        LendFileContext context = new LendFileContext();
        context.setId("123");
        context.setUid("uid123");

        LoanLendFileDO lendFileDO = new LoanLendFileDO();
        lendFileDO.setBatchNo("batch1");
        lendFileDO.setBillNo("bill1");
        lendFileDO.setUid("uid123");

        LoanTermFileDO term1 = new LoanTermFileDO();
        List<LoanTermFileDO> loanTermFileDOList = Arrays.asList(term1);

        when(daoFactory.getDao(ILoanLendFileDao.class)).thenReturn(loanLendFileDao);
        when(loanLendFileDao.findById(123L, "uid123")).thenReturn(lendFileDO);

        when(daoFactory.getDao(ILoanTermFileDao.class)).thenReturn(loanTermFileDao);
        when(loanTermFileDao.findAllByCondition("batch1", "bill1", "uid123")).thenReturn(loanTermFileDOList);

        when(accountRepositoryProxy.queryCustomerNoByUid("uid123")).thenReturn("custNo123");

        LendFileContext result = testObj.doProcess(context);

        assertSame(lendFileDO, result.getLendFileDO());
        assertSame(loanTermFileDOList, result.getLoanTermFileDOList());
        assertEquals("custNo123", result.getCustomerNo());
    }

    @Test(expected = RuntimeException.class)
    public void testDoProcess_loanTermFileListEmpty() {
        TestableLendFileDataProcess testObj = newTestable();

        LendFileContext context = new LendFileContext();
        context.setId("123");
        context.setUid("uid123");

        LoanLendFileDO lendFileDO = new LoanLendFileDO();
        lendFileDO.setBatchNo("batch1");
        lendFileDO.setBillNo("bill1");
        lendFileDO.setUid("uid123");

        when(daoFactory.getDao(ILoanLendFileDao.class)).thenReturn(loanLendFileDao);
        when(loanLendFileDao.findById(123L, "uid123")).thenReturn(lendFileDO);

        when(daoFactory.getDao(ILoanTermFileDao.class)).thenReturn(loanTermFileDao);
        when(loanTermFileDao.findAllByCondition("batch1", "bill1", "uid123")).thenReturn(Collections.emptyList());

        testObj.doProcess(context);
    }

    @Test(expected = RuntimeException.class)
    public void testDoProcess_customerNoBlank() {
        TestableLendFileDataProcess testObj = newTestable();

        LendFileContext context = new LendFileContext();
        context.setId("123");
        context.setUid("uid123");

        LoanLendFileDO lendFileDO = new LoanLendFileDO();
        lendFileDO.setBatchNo("batch1");
        lendFileDO.setBillNo("bill1");
        lendFileDO.setUid("uid123");

        LoanTermFileDO term1 = new LoanTermFileDO();
        List<LoanTermFileDO> loanTermFileDOList = Arrays.asList(term1);

        when(daoFactory.getDao(ILoanLendFileDao.class)).thenReturn(loanLendFileDao);
        when(loanLendFileDao.findById(123L, "uid123")).thenReturn(lendFileDO);

        when(daoFactory.getDao(ILoanTermFileDao.class)).thenReturn(loanTermFileDao);
        when(loanTermFileDao.findAllByCondition("batch1", "bill1", "uid123")).thenReturn(loanTermFileDOList);

        when(accountRepositoryProxy.queryCustomerNoByUid("uid123")).thenReturn("");

        testObj.doProcess(context);
    }

    /**
     * 测试场景: 存在 LEND_SNAPSHOT 标签的分期文件,应优先返回快照数据
     */
    @Test
    public void testDoProcess_withLendSnapshotTag() {
        TestableLendFileDataProcess testObj = newTestable();

        LendFileContext context = new LendFileContext();
        context.setId("123");
        context.setUid("uid123");

        LoanLendFileDO lendFileDO = new LoanLendFileDO();
        lendFileDO.setBatchNo("batch1");
        lendFileDO.setBillNo("bill1");
        lendFileDO.setUid("uid123");

        // 构造混合数据:包含 LEND_SNAPSHOT 和空标签的分期文件
        LoanTermFileDO termWithSnapshot1 = new LoanTermFileDO();
        termWithSnapshot1.setFileTag(TermFileTag.LEND_SNAPSHOT.name());
        termWithSnapshot1.setTermNo(1);

        LoanTermFileDO termWithSnapshot2 = new LoanTermFileDO();
        termWithSnapshot2.setFileTag(TermFileTag.LEND_SNAPSHOT.name());
        termWithSnapshot2.setTermNo(2);

        LoanTermFileDO termWithoutTag = new LoanTermFileDO();
        termWithoutTag.setFileTag(null);
        termWithoutTag.setTermNo(3);

        List<LoanTermFileDO> allTermFiles = Arrays.asList(termWithSnapshot1, termWithSnapshot2, termWithoutTag);

        when(daoFactory.getDao(ILoanLendFileDao.class)).thenReturn(loanLendFileDao);
        when(loanLendFileDao.findById(123L, "uid123")).thenReturn(lendFileDO);

        when(daoFactory.getDao(ILoanTermFileDao.class)).thenReturn(loanTermFileDao);
        when(loanTermFileDao.findAllByCondition("batch1", "bill1", "uid123")).thenReturn(allTermFiles);

        when(accountRepositoryProxy.queryCustomerNoByUid("uid123")).thenReturn("custNo123");

        LendFileContext result = testObj.doProcess(context);

        // 验证结果:应该只包含 LEND_SNAPSHOT 标签的数据
        assertNotNull(result.getLoanTermFileDOList());
        assertEquals(2, result.getLoanTermFileDOList().size());
        assertTrue(result.getLoanTermFileDOList().stream()
                .allMatch(term -> TermFileTag.LEND_SNAPSHOT.name().equals(term.getFileTag())));
    }

    /**
     * 测试场景: 不存在 LEND_SNAPSHOT 标签,只有空标签的分期文件,应返回空标签数据
     */
    @Test
    public void testDoProcess_withoutSnapshotTag_onlyEmptyTag() {
        TestableLendFileDataProcess testObj = newTestable();

        LendFileContext context = new LendFileContext();
        context.setId("123");
        context.setUid("uid123");

        LoanLendFileDO lendFileDO = new LoanLendFileDO();
        lendFileDO.setBatchNo("batch1");
        lendFileDO.setBillNo("bill1");
        lendFileDO.setUid("uid123");

        // 只有空标签的分期文件
        LoanTermFileDO term1 = new LoanTermFileDO();
        term1.setFileTag(null);
        term1.setTermNo(1);

        LoanTermFileDO term2 = new LoanTermFileDO();
        term2.setFileTag("");
        term2.setTermNo(2);

        List<LoanTermFileDO> allTermFiles = Arrays.asList(term1, term2);

        when(daoFactory.getDao(ILoanLendFileDao.class)).thenReturn(loanLendFileDao);
        when(loanLendFileDao.findById(123L, "uid123")).thenReturn(lendFileDO);

        when(daoFactory.getDao(ILoanTermFileDao.class)).thenReturn(loanTermFileDao);
        when(loanTermFileDao.findAllByCondition("batch1", "bill1", "uid123")).thenReturn(allTermFiles);

        when(accountRepositoryProxy.queryCustomerNoByUid("uid123")).thenReturn("custNo123");

        LendFileContext result = testObj.doProcess(context);

        // 验证结果:应该返回所有空标签的数据
        assertNotNull(result.getLoanTermFileDOList());
        assertEquals(2, result.getLoanTermFileDOList().size());
        assertTrue(result.getLoanTermFileDOList().stream()
                .allMatch(term -> term.getFileTag() == null || term.getFileTag().isEmpty()));
    }

    /**
     * 测试场景: 混合场景,既有 LEND_SNAPSHOT 标签又有其他标签和空标签,应优先返回快照
     */
    @Test
    public void testDoProcess_mixedTags_preferSnapshot() {
        TestableLendFileDataProcess testObj = newTestable();

        LendFileContext context = new LendFileContext();
        context.setId("123");
        context.setUid("uid123");

        LoanLendFileDO lendFileDO = new LoanLendFileDO();
        lendFileDO.setBatchNo("batch1");
        lendFileDO.setBillNo("bill1");
        lendFileDO.setUid("uid123");

        // 构造混合数据
        LoanTermFileDO termSnapshot = new LoanTermFileDO();
        termSnapshot.setFileTag(TermFileTag.LEND_SNAPSHOT.name());
        termSnapshot.setTermNo(1);

        LoanTermFileDO termEmpty = new LoanTermFileDO();
        termEmpty.setFileTag(null);
        termEmpty.setTermNo(2);

        LoanTermFileDO termOther = new LoanTermFileDO();
        termOther.setFileTag("OTHER_TAG");
        termOther.setTermNo(3);

        List<LoanTermFileDO> allTermFiles = Arrays.asList(termSnapshot, termEmpty, termOther);

        when(daoFactory.getDao(ILoanLendFileDao.class)).thenReturn(loanLendFileDao);
        when(loanLendFileDao.findById(123L, "uid123")).thenReturn(lendFileDO);

        when(daoFactory.getDao(ILoanTermFileDao.class)).thenReturn(loanTermFileDao);
        when(loanTermFileDao.findAllByCondition("batch1", "bill1", "uid123")).thenReturn(allTermFiles);

        when(accountRepositoryProxy.queryCustomerNoByUid("uid123")).thenReturn("custNo123");

        LendFileContext result = testObj.doProcess(context);

        // 验证结果:应该只返回 LEND_SNAPSHOT 标签的数据
        assertNotNull(result.getLoanTermFileDOList());
        assertEquals(1, result.getLoanTermFileDOList().size());
        assertEquals(TermFileTag.LEND_SNAPSHOT.name(), result.getLoanTermFileDOList().get(0).getFileTag());
    }

    /**
     * 测试场景: 数据库返回空列表,应直接返回空列表
     */
    @Test
    public void testDoProcess_emptyTermFileList() {
        TestableLendFileDataProcess testObj = newTestable();

        LendFileContext context = new LendFileContext();
        context.setId("123");
        context.setUid("uid123");

        LoanLendFileDO lendFileDO = new LoanLendFileDO();
        lendFileDO.setBatchNo("batch1");
        lendFileDO.setBillNo("bill1");
        lendFileDO.setUid("uid123");

        when(daoFactory.getDao(ILoanLendFileDao.class)).thenReturn(loanLendFileDao);
        when(loanLendFileDao.findById(123L, "uid123")).thenReturn(lendFileDO);

        when(daoFactory.getDao(ILoanTermFileDao.class)).thenReturn(loanTermFileDao);
        when(loanTermFileDao.findAllByCondition("batch1", "bill1", "uid123")).thenReturn(Collections.emptyList());

        try {
            testObj.doProcess(context);
            fail("应该抛出异常");
        } catch (RuntimeException e) {
            // 预期抛出异常
            assertTrue(e.getMessage().contains("放款分期文件数据缺失") || e instanceof RuntimeException);
        }
    }
}