package cn.sunline.cls.own.facility.query;

import cn.sunline.cls.base.facility.config.LoanCoreAppConfig;
import cn.sunline.cls.base.facility.config.TnqConfig;
import cn.sunline.cls.base.facility.manager.TermExtManager;
import cn.sunline.cls.base.facility.query.ContrInquirer;
import cn.sunline.cls.base.facility.query.LoanInquirer;
import cn.sunline.cls.base.facility.util.UidGrayUtil;
import cn.sunline.cls.infrastructure.shared.model.*;
import cn.sunline.cls.own.facility.query.bo.ClsLoanInfo;
import cn.sunline.cls.own.facility.query.bo.ClsTermInfo;
import cn.sunline.cls.own.facility.query.bo.TnqStmtDetailInfo;
import cn.sunline.cls.own.facility.query.req.LoanInfoQueryReq;
import cn.sunline.cls.own.facility.query.resp.LoanInfoQueryResp;
import com.google.common.collect.Lists;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.*;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.*;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

@RunWith(PowerMockRunner.class)
@PrepareForTest({UidGrayUtil.class})
public class TnqStmtDetailQueryServiceTest {

    @InjectMocks
    private TnqStmtDetailQueryService tnqStmtDetailQueryService;

    @Mock
    private ContrInquirer contrInquirer;

    @Mock
    private LoanCoreAppConfig loanCoreAppConfig;

    @Mock
    private TnqStmtDetailQueryService self;

    private TnqConfig tnqConfig;

    @Mock
    private ClsLoanInfoQueryService clsLoanInfoQueryService;

    @Mock
    private LoanInquirer loanInquirer;

    @Mock
    private TermExtManager termExtManager;


    @Before
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        tnqConfig = new TnqConfig();
        tnqConfig.setStmtDetailQueryArch(true);
        tnqConfig.setStmtDetailQueryArchUidPrefix(Arrays.asList("UID123"));

        when(loanCoreAppConfig.getTnqConfig()).thenReturn(tnqConfig);
    }

    /**
     * TC01: uid 为空，contrNo 非空，findContrByContrNo 返回非空值
     */
    @Test
    public void testQueryTnqStmtDetailInfo_uidFromContrNo() {
        String contrNo = "CON123";
        ClsLoanAcct clsLoanAcct = new ClsLoanAcct();
        clsLoanAcct.setUid("UID123");
        when(contrInquirer.findContrByContrNo(contrNo)).thenReturn(clsLoanAcct);
        when(self.queryTnqStmtDetailInfo(anyString(), anyString(), anyList())).thenReturn(new TnqStmtDetailInfo());

        TnqStmtDetailInfo result = tnqStmtDetailQueryService.queryTnqStmtDetailInfo(null, contrNo, Collections.singletonList("U"), Boolean.FALSE, Collections.emptyList());

        assertNotNull(result);
        verify(self).queryTnqStmtDetailInfo("UID123", contrNo, Collections.emptyList());
    }

    /**
     * TC02: uid 和 contrNo 均为空
     */
    @Test
    public void testQueryTnqStmtDetailInfo_bothUidAndContrNoEmpty() {
        TnqStmtDetailInfo result = tnqStmtDetailQueryService.queryTnqStmtDetailInfo(null, null, Collections.singletonList("U"), Boolean.FALSE, Collections.emptyList());
        assertNull(result);
    }

    /**
     * TC03: queryArch 为 false
     */
    @Test
    public void testQueryTnqStmtDetailInfo_queryArchFalse() {
        when(self.queryTnqStmtDetailInfo(anyString(), anyString(), anyList())).thenReturn(new TnqStmtDetailInfo());

        TnqStmtDetailInfo result = tnqStmtDetailQueryService.queryTnqStmtDetailInfo("UID123", "CON123", Collections.singletonList("U"), false, Collections.emptyList());

        assertNotNull(result);
        verify(self).queryTnqStmtDetailInfo("UID123", "CON123", Collections.emptyList());
    }

    /**
     * TC04: repayStatusList 包含非 S 状态
     */
    @Test
    public void testQueryTnqStmtDetailInfo_repayStatusNotS() {
        when(self.queryTnqStmtDetailInfo(anyString(), anyString(), anyList())).thenReturn(new TnqStmtDetailInfo());

        TnqStmtDetailInfo result = tnqStmtDetailQueryService.queryTnqStmtDetailInfo("UID123", "CON123", Arrays.asList("U", "P"), null, Collections.emptyList());

        assertNotNull(result);
        verify(self).queryTnqStmtDetailInfo("UID123", "CON123", Collections.emptyList());
    }

    /**
     * TC05: 配置允许归档查询且灰度命中
     */
    @Test
    public void testQueryTnqStmtDetailInfo_withArchHitGray() throws Exception {
        PowerMockito.mockStatic(UidGrayUtil.class);
        when(UidGrayUtil.grayV2(anyList(), anyString())).thenReturn(true);
        when(self.queryTnqStmtDetailInfoWithArch(anyString(), anyString(), anyList())).thenReturn(new TnqStmtDetailInfo());

        TnqStmtDetailInfo result = tnqStmtDetailQueryService.queryTnqStmtDetailInfo("UID123", "CON123", Collections.singletonList("S"), null, Collections.emptyList());

        assertNotNull(result);
        verify(self).queryTnqStmtDetailInfoWithArch("UID123", "CON123", Collections.emptyList());
        UidGrayUtil.grayV2(anyList(), eq("UID123"));
    }

    /**
     * TC06: 默认情况
     */
    @Test
    public void testQueryTnqStmtDetailInfo_defaultCase() {
        when(self.queryTnqStmtDetailInfo(anyString(), anyString(), anyList())).thenReturn(new TnqStmtDetailInfo());
        PowerMockito.mockStatic(UidGrayUtil.class);
        when(UidGrayUtil.grayV2(anyList(), anyString())).thenReturn(false);

        TnqStmtDetailInfo result = tnqStmtDetailQueryService.queryTnqStmtDetailInfo("UID123", "CON123", Collections.singletonList("S"), null, Collections.emptyList());

        assertNotNull(result);
        verify(self).queryTnqStmtDetailInfo("UID123", "CON123", Collections.emptyList());
    }

    /**
     * TC01: 正常流程，包含账单号过滤
     */
    @Test
    public void testQueryTnqStmtDetailInfo_WithStmtNoFilter() {
        String uid = "user1";
        String contrNo = "contr1";
        List<String> stmtNoList = Arrays.asList("stmt1");

        // 构造贷款数据
        ClsLoan clsLoan = new ClsLoan();
        clsLoan.setBillNo("bill1");
        List<ClsLoan> clsLoanList = Collections.singletonList(clsLoan);

        // 构造期供数据
        ClsTerm clsTerm = new ClsTerm();
        clsTerm.setTermId("term1");
        clsTerm.setUid(uid);
        clsTerm.setStmtNo("stmt1");
        List<ClsTerm> clsTermList = Collections.singletonList(clsTerm);

        // 构造标签数据
        ClsTermTag clsTermTag = new ClsTermTag();
        clsTermTag.setId(1L);
        List<ClsTermTag> clsTermTagList = Collections.singletonList(clsTermTag);

        // 构造扩展数据
        ClsTermExt clsTermExt = new ClsTermExt();
        clsTermExt.setId(1L);
        List<ClsTermExt> clsTermExtList = Collections.singletonList(clsTermExt);

        // 设置 mock 返回值
        when(loanInquirer.findLoanByContrNo(contrNo)).thenReturn(clsLoanList);
        when(loanInquirer.findSortedTermByContrNo(contrNo)).thenReturn(clsTermList);
        when(loanInquirer.findClsTermTagByTermIds(anyList(), anyList())).thenReturn(clsTermTagList);
        when(termExtManager.findTermExts(eq(uid), anyList())).thenReturn(clsTermExtList);

        // 调用被测方法
        TnqStmtDetailInfo result = tnqStmtDetailQueryService.queryTnqStmtDetailInfo(uid, contrNo, stmtNoList);

        // 验证结果
        assertNotNull(result);
        assertEquals(clsLoanList, result.getClsLoanList());
        assertEquals(1, result.getClsTermList().size());
        assertEquals(clsTermTagList, result.getClsTermTagList());
        assertEquals(clsTermExtList, result.getClsTermExtList());

        // 验证调用次数
        verify(loanInquirer, times(1)).findLoanByContrNo(contrNo);
        verify(loanInquirer, times(1)).findSortedTermByContrNo(contrNo);
        verify(loanInquirer, times(1)).findClsTermTagByTermIds(anyList(), anyList());
        verify(termExtManager, times(1)).findTermExts(eq(uid), anyList());
    }

    /**
     * TC02: 无账单号过滤
     */
    @Test
    public void testQueryTnqStmtDetailInfo_NoStmtNoFilter() {
        String uid = "user1";
        String contrNo = "contr1";
        List<String> stmtNoList = null;

        // 构造贷款数据
        ClsLoan clsLoan = new ClsLoan();
        clsLoan.setBillNo("bill1");
        List<ClsLoan> clsLoanList = Collections.singletonList(clsLoan);

        // 构造期供数据
        ClsTerm clsTerm = new ClsTerm();
        clsTerm.setTermId("term1");
        clsTerm.setUid(uid);
        clsTerm.setStmtNo("stmt1");
        List<ClsTerm> clsTermList = Collections.singletonList(clsTerm);

        // 构造标签数据
        ClsTermTag clsTermTag = new ClsTermTag();
        clsTermTag.setId(1L);
        List<ClsTermTag> clsTermTagList = Collections.singletonList(clsTermTag);

        // 构造扩展数据
        ClsTermExt clsTermExt = new ClsTermExt();
        clsTermExt.setId(1L);
        List<ClsTermExt> clsTermExtList = Collections.singletonList(clsTermExt);

        // 设置 mock 返回值
        when(loanInquirer.findLoanByContrNo(contrNo)).thenReturn(clsLoanList);
        when(loanInquirer.findSortedTermByContrNo(contrNo)).thenReturn(clsTermList);
        when(loanInquirer.findClsTermTagByTermIds(anyList(), anyList())).thenReturn(clsTermTagList);
        when(termExtManager.findTermExts(eq(uid), anyList())).thenReturn(clsTermExtList);

        // 调用被测方法
        TnqStmtDetailInfo result = tnqStmtDetailQueryService.queryTnqStmtDetailInfo(uid, contrNo, stmtNoList);

        // 验证结果
        assertNotNull(result);
        assertEquals(clsLoanList, result.getClsLoanList());
        assertEquals(clsTermList, result.getClsTermList());
        assertEquals(clsTermTagList, result.getClsTermTagList());
        assertEquals(clsTermExtList, result.getClsTermExtList());
    }

    /**
     * TC03: 无期供记录
     */
    @Test
    public void testQueryTnqStmtDetailInfo_EmptyTermList() {
        String uid = "user1";
        String contrNo = "contr1";
        List<String> stmtNoList = Collections.emptyList();

        // 构造空期供列表
        List<ClsLoan> clsLoanList = Collections.emptyList();
        List<ClsTerm> clsTermList = Collections.emptyList();

        // 设置 mock 返回值
        when(loanInquirer.findLoanByContrNo(contrNo)).thenReturn(clsLoanList);
        when(loanInquirer.findSortedTermByContrNo(contrNo)).thenReturn(clsTermList);

        // 调用被测方法
        TnqStmtDetailInfo result = tnqStmtDetailQueryService.queryTnqStmtDetailInfo(uid, contrNo, stmtNoList);

        // 验证结果
        assertNull(result);
    }

    /**
     * TC04: 标签为空
     */
    @Test
    public void testQueryTnqStmtDetailInfo_NullTermTagList() {
        String uid = "user1";
        String contrNo = "contr1";
        List<String> stmtNoList = Arrays.asList("stmt1");

        // 构造贷款数据
        ClsLoan clsLoan = new ClsLoan();
        clsLoan.setBillNo("bill1");
        List<ClsLoan> clsLoanList = Collections.singletonList(clsLoan);

        // 构造期供数据
        ClsTerm clsTerm = new ClsTerm();
        clsTerm.setTermId("term1");
        clsTerm.setUid(uid);
        clsTerm.setStmtNo("stmt1");
        List<ClsTerm> clsTermList = Collections.singletonList(clsTerm);

        // 设置 mock 返回值（标签为空）
        when(loanInquirer.findLoanByContrNo(contrNo)).thenReturn(clsLoanList);
        when(loanInquirer.findSortedTermByContrNo(contrNo)).thenReturn(clsTermList);
        when(loanInquirer.findClsTermTagByTermIds(anyList(), anyList())).thenReturn(null);
        when(termExtManager.findTermExts(eq(uid), anyList())).thenReturn(Collections.singletonList(new ClsTermExt()));

        // 调用被测方法
        TnqStmtDetailInfo result = tnqStmtDetailQueryService.queryTnqStmtDetailInfo(uid, contrNo, stmtNoList);

        // 验证结果
        assertNotNull(result);
        assertNull(result.getClsTermTagList());
    }

    /**
     * TC05: 扩展信息为空
     */
    @Test
    public void testQueryTnqStmtDetailInfo_NullTermExtList() {
        String uid = "user1";
        String contrNo = "contr1";
        List<String> stmtNoList = Arrays.asList("stmt1");

        // 构造贷款数据
        ClsLoan clsLoan = new ClsLoan();
        clsLoan.setBillNo("bill1");
        List<ClsLoan> clsLoanList = Collections.singletonList(clsLoan);

        // 构造期供数据
        ClsTerm clsTerm = new ClsTerm();
        clsTerm.setTermId("term1");
        clsTerm.setUid(uid);
        clsTerm.setStmtNo("stmt1");
        List<ClsTerm> clsTermList = Collections.singletonList(clsTerm);

        // 设置 mock 返回值（扩展信息为空）
        when(loanInquirer.findLoanByContrNo(contrNo)).thenReturn(clsLoanList);
        when(loanInquirer.findSortedTermByContrNo(contrNo)).thenReturn(clsTermList);
        when(loanInquirer.findClsTermTagByTermIds(anyList(), anyList())).thenReturn(Collections.singletonList(new ClsTermTag()));
        when(termExtManager.findTermExts(eq(uid), anyList())).thenReturn(null);

        // 调用被测方法
        TnqStmtDetailInfo result = tnqStmtDetailQueryService.queryTnqStmtDetailInfo(uid, contrNo, stmtNoList);

        // 验证结果
        assertNotNull(result);
        assertNull(result.getClsTermExtList());
    }


    /**
     * TC01: loanInfoQueryResp == null
     * 验证当贷款信息查询返回null时，函数应返回null
     */
    @Test
    public void testQueryTnqStmtDetailInfoWithArch_loanInfoNull() {
        // Arrange
        when(clsLoanInfoQueryService.queryLoanInfo(any(LoanInfoQueryReq.class))).thenReturn(null);

        // Act
        TnqStmtDetailInfo result = tnqStmtDetailQueryService.queryTnqStmtDetailInfoWithArch("UID123", "CON123", Collections.singletonList("STMT001"));

        // Assert
        assertNull(result);
    }

    /**
     * TC02: loanInfoQueryResp不为null但clsLoanInfos为空
     * 验证当贷款信息查询返回空列表时，函数应返回null
     */
    @Test
    public void testQueryTnqStmtDetailInfoWithArch_emptyLoanInfos() {
        // Arrange
        LoanInfoQueryResp loanInfoQueryResp = new LoanInfoQueryResp();
        loanInfoQueryResp.setClsLoanInfos(Collections.emptyList());
        when(clsLoanInfoQueryService.queryLoanInfo(any(LoanInfoQueryReq.class))).thenReturn(loanInfoQueryResp);

        // Act
        TnqStmtDetailInfo result = tnqStmtDetailQueryService.queryTnqStmtDetailInfoWithArch("UID123", "CON123", Collections.singletonList("STMT001"));

        // Assert
        assertNull(result);
    }

    /**
     * TC03: 成功过滤出匹配的ClsLoanInfo且提取各类信息成功
     * 验证正常情况下能正确提取并组装各类信息
     */
    @Test
    public void testQueryTnqStmtDetailInfoWithArch_success() {
        // Arrange
        setupMockDataForSuccessCase();

        // Act
        TnqStmtDetailInfo result = tnqStmtDetailQueryService.queryTnqStmtDetailInfoWithArch("UID123", "CON123", Collections.singletonList("STMT001"));

        // Assert
        assertNotNull(result);
        assertEquals(1, result.getClsLoanList().size());
        assertEquals(1, result.getClsTermList().size());
        assertEquals(1, result.getClsTermTagList().size());
        assertEquals(1, result.getClsTermExtList().size());
    }

    /**
     * TC04: 存在多个重复的贷款信息
     * 验证能正确去重贷款信息
     */
    @Test
    public void testQueryTnqStmtDetailInfoWithArch_duplicateLoans() {
        // Arrange
        setupMockDataForDuplicateLoans();

        // Act
        TnqStmtDetailInfo result = tnqStmtDetailQueryService.queryTnqStmtDetailInfoWithArch("UID123", "CON123", Collections.singletonList("STMT001"));

        // Assert
        assertNotNull(result);
        assertEquals(1, result.getClsLoanList().size());
    }

    /**
     * TC05: stmtNoList不为空且存在匹配的分期信息
     * 验证能正确根据账单号过滤分期信息
     */
    @Test
    public void testQueryTnqStmtDetailInfoWithArch_filterByStmtNo() {
        // Arrange
        setupMockDataForFilterByStmtNo();

        // Act
        TnqStmtDetailInfo result = tnqStmtDetailQueryService.queryTnqStmtDetailInfoWithArch("UID123", "CON123", Collections.singletonList("STMT001"));

        // Assert
        assertNotNull(result);
        assertEquals(1, result.getClsTermList().size());
    }

    /**
     * TC06: stmtNoList不为空但不存在匹配的分期信息
     * 验证当没有匹配账单号的分期信息时返回空列表
     */
    @Test
    public void testQueryTnqStmtDetailInfoWithArch_noMatchingStmtNo() {
        // Arrange
        setupMockDataForNoMatchingStmtNo();

        // Act
        TnqStmtDetailInfo result = tnqStmtDetailQueryService.queryTnqStmtDetailInfoWithArch("UID123", "CON123", Collections.singletonList("STMT999"));

        // Assert
        assertNotNull(result);
        assertTrue(result.getClsTermList().isEmpty());
    }

    // Helper methods for setting up mock data

    private void setupMockDataForSuccessCase() {
        // 创建贷款信息响应
        LoanInfoQueryResp loanInfoQueryResp = new LoanInfoQueryResp();

        // 创建贷款信息
        ClsLoanInfo clsLoanInfo = createMockClsLoanInfo("CON123", "STMT001");

        loanInfoQueryResp.setClsLoanInfos(Collections.singletonList(clsLoanInfo));
        when(clsLoanInfoQueryService.queryLoanInfo(any(LoanInfoQueryReq.class))).thenReturn(loanInfoQueryResp);
    }

    private void setupMockDataForDuplicateLoans() {
        // 创建贷款信息响应
        LoanInfoQueryResp loanInfoQueryResp = new LoanInfoQueryResp();

        // 创建两个相同的贷款信息
        ClsLoanInfo clsLoanInfo1 = createMockClsLoanInfo("CON123", "STMT001");
        ClsLoanInfo clsLoanInfo2 = clsLoanInfo1;

        loanInfoQueryResp.setClsLoanInfos(Arrays.asList(clsLoanInfo1, clsLoanInfo2));
        when(clsLoanInfoQueryService.queryLoanInfo(any(LoanInfoQueryReq.class))).thenReturn(loanInfoQueryResp);
    }

    private void setupMockDataForFilterByStmtNo() {
        // 创建贷款信息响应
        LoanInfoQueryResp loanInfoQueryResp = new LoanInfoQueryResp();

        // 创建包含两个不同账单号的贷款信息
        ClsLoanInfo clsLoanInfo = createMockClsLoanInfo("CON123", "STMT001");
        ClsTermInfo anotherTermInfo = createMockClsTermInfo("STMT002");

        clsLoanInfo.getClsTermInfos().add(anotherTermInfo);
        loanInfoQueryResp.setClsLoanInfos(Collections.singletonList(clsLoanInfo));

        when(clsLoanInfoQueryService.queryLoanInfo(any(LoanInfoQueryReq.class))).thenReturn(loanInfoQueryResp);
    }

    private void setupMockDataForNoMatchingStmtNo() {
        // 创建贷款信息响应
        LoanInfoQueryResp loanInfoQueryResp = new LoanInfoQueryResp();

        // 创建包含不同账单号的贷款信息
        ClsLoanInfo clsLoanInfo = createMockClsLoanInfo("CON123", "STMT002");

        loanInfoQueryResp.setClsLoanInfos(Collections.singletonList(clsLoanInfo));
        when(clsLoanInfoQueryService.queryLoanInfo(any(LoanInfoQueryReq.class))).thenReturn(loanInfoQueryResp);
    }

    private ClsLoanInfo createMockClsLoanInfo(String loanAcctNo, String stmtNo) {
        ClsLoanInfo clsLoanInfo = new ClsLoanInfo();

        // 设置贷款信息
        ClsLoan clsLoan = new ClsLoan();
        clsLoan.setLoanAcctNo(loanAcctNo);
        clsLoanInfo.setClsLoan(clsLoan);

        // 设置分期信息
        clsLoanInfo.setClsTermInfos(Lists.newArrayList(createMockClsTermInfo(stmtNo)));

        return clsLoanInfo;
    }

    private ClsTermInfo createMockClsTermInfo(String stmtNo) {
        ClsTermInfo clsTermInfo = new ClsTermInfo();

        // 设置分期信息
        ClsTerm clsTerm = new ClsTerm();
        clsTerm.setStmtNo(stmtNo);
        clsTerm.setId(1L);
        clsTermInfo.setClsTerm(clsTerm);

        // 设置其他相关信息
        clsTermInfo.setClsTermTag(new ClsTermTag());
        clsTermInfo.setClsTermExt(new ClsTermExt());

        return clsTermInfo;
    }
}
