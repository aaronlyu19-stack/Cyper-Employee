package cn.caijiajia.channelcore.components.service.loan;

import cn.caijiajia.channelcore.components.domain.loan.LoanLogBO;
import cn.caijiajia.channelcore.components.domain.loan.LoanSyncBO;
import cn.caijiajia.channelcore.components.domain.loan.TermExtLogBO;
import cn.caijiajia.channelcore.components.domain.loan.TermLogBO;
import cn.caijiajia.channelcore.constants.enums.LoanSyncStatus;
import cn.caijiajia.channelcore.enums.Indicator;
import cn.caijiajia.channelcore.repository.entity.LoanSyncRecord;
import cn.caijiajia.channelcore.req.LoanSyncRequest;
import cn.caijiajia.channelcore.resp.LoanSyncResponse;
import cn.caijiajia.channelcore.vo.LoanLogVO;
import cn.caijiajia.channelcore.vo.TermExtLogVO;
import cn.caijiajia.channelcore.vo.TermLogVO;
import cn.caijiajia.loancore.common.dto.LoanLogDTO;
import cn.caijiajia.loancore.common.dto.TermExtLogDTO;
import cn.caijiajia.loancore.common.dto.TermLogDTO;
import cn.caijiajia.loancore.common.req.LoanSyncReq;
import org.junit.Before;
import org.junit.Test;
import org.mapstruct.factory.Mappers;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

import static org.junit.Assert.*;

/**
 * LoanConvertor 单元测试
 * 测试 MapStruct 转换器的各种对象转换方法
 *
 * @author wangtaotao
 * @date 2025/12/29
 */
public class LoanConvertorTest {

    private LoanConvertor convertor;

    @Before
    public void setUp() {
        convertor = Mappers.getMapper(LoanConvertor.class);
    }

    /**
     * 测试 Request -> BO 转换
     */
    @Test
    public void testConvertLoanSyncBO() {
        // 准备测试数据
        LoanSyncRequest request = createTestLoanSyncRequest();

        // 执行转换
        LoanSyncBO result = convertor.convertLoanSyncBO(request);

        // 验证基础字段
        assertNotNull(result);
        assertEquals(request.getChannel(), result.getChannel());
        assertEquals(request.getRequestSerial(), result.getRequestSerial());
        assertEquals(request.getChannelUid(), result.getOpenId());
        assertEquals(request.getChannelOrderNo(), result.getChannelOrderNo());
        assertEquals(request.getChannelLoanEventId(), result.getChannelLoanEventId());
        assertEquals(request.getLendIncome(), result.getLendIncome());

        // 验证嵌套对象
        assertNotNull(result.getLoanLog());
        assertNotNull(result.getTermLogs());
        assertEquals(1, result.getTermLogs().size());
        assertNotNull(result.getTermExtLogs());
        assertEquals(1, result.getTermExtLogs().size());

        // 验证忽略字段为null
        assertNull(result.getUid());
        assertNull(result.getOrderNo());
        assertNull(result.getLendSerial());
        assertNull(result.getLoanSyncStatus());
        assertNull(result.getCode());
        assertNull(result.getMsg());
    }

    /**
     * 测试 BO -> Response 转换
     */
    @Test
    public void testConvertLoanSyncResp() {
        // 准备测试数据
        LoanSyncBO bo = new LoanSyncBO();
        bo.setLoanSyncStatus(LoanSyncStatus.SUCCESS);
        bo.setCode("SUCCESS");
        bo.setMsg("同步成功");

        // 执行转换
        LoanSyncResponse result = convertor.convertLoanSyncResp(bo);

        // 验证结果
        assertNotNull(result);
        assertEquals(LoanSyncStatus.SUCCESS, result.getStatus());
        assertEquals("SUCCESS", result.getCode());
        assertEquals("同步成功", result.getMsg());
    }

    /**
     * 测试 BO -> 外部接口请求 转换
     */
    @Test
    public void testConvertLoanSyncReq() {
        // 准备测试数据
        LoanSyncBO bo = createTestLoanSyncBO();

        // 执行转换
        LoanSyncReq result = convertor.convertLoanSyncReq(bo);

        // 验证基础字段映射
        assertNotNull(result);
        assertEquals(bo.getLendSerial(), result.getLendBizSerial());
        assertEquals(bo.getOrderNo(), result.getBillNo());
        assertEquals(bo.getChannelLoanEventId(), result.getShEventId());

        // 验证嵌套对象转换
        assertNotNull(result.getLoanLog());
        assertEquals(bo.getOrderNo(), result.getLoanLog().getBillNo());

        assertNotNull(result.getTermLogs());
        assertEquals(1, result.getTermLogs().size());
        assertEquals(bo.getOrderNo(), result.getTermLogs().get(0).getBillNo());

        assertNotNull(result.getTermExtLogs());
        assertEquals(1, result.getTermExtLogs().size());
        assertEquals(bo.getOrderNo(), result.getTermExtLogs().get(0).getBillNo());
    }

    /**
     * 测试 BO -> 数据库实体 转换
     */
    @Test
    public void testConvertLoanSyncRecord() {
        // 准备测试数据
        LoanSyncBO bo = createTestLoanSyncBO();
        bo.setLoanSyncStatus(LoanSyncStatus.SUCCESS);

        // 执行转换
        LoanSyncRecord result = convertor.convertLoanSyncRecord(bo);

        // 验证基础字段
        assertNotNull(result);
        assertEquals(bo.getChannel(), result.getChannel());
        assertEquals(bo.getRequestSerial(), result.getRequestSerial());
        assertEquals(bo.getOpenId(), result.getCuid());
        assertEquals(bo.getChannelOrderNo(), result.getChannelOrderNo());
        assertEquals(LoanSyncStatus.SUCCESS.name(), result.getSyncStatus());

        // 验证序列化字段
        assertNotNull(result.getLoanSyncInfo());
        assertTrue(result.getLoanSyncInfo().contains("\"channel\":\"YQG\""));

        // 验证忽略字段
        assertNull(result.getId());
        assertNull(result.getCreatedAt());
        assertNull(result.getUpdatedAt());
    }

    /**
     * 测试 LoanLogVO -> LoanLogBO 转换
     */
    @Test
    public void testConvertLoanLogVO() {
        // 准备测试数据
        LoanLogVO vo = createTestLoanLogVO();

        // 执行转换
        LoanLogBO result = convertor.convertLoanLogVO(vo);

        // 验证字段映射
        assertNotNull(result);
        assertEquals(vo.getChannelUid(), result.getChannelUid());
        assertEquals(vo.getChannelOrderNo(), result.getChannelOrderNo());
        assertEquals(vo.getEventId(), result.getEventId());
        assertEquals(vo.getAdjustType(), result.getAdjustType());
        assertEquals(vo.getLoanPrin(), result.getLoanPrin());
        assertEquals(vo.getLoanTerm(), result.getLoanTerm());
        assertEquals(vo.getIntRate(), result.getIntRate());
        assertEquals(vo.getLendingDate(), result.getLendingDate());

        // 验证忽略字段
        assertNull(result.getOrderNo());
        assertNull(result.getUid());
        assertNull(result.getBankCardId());
    }

    /**
     * 测试 TermLogVO -> TermLogBO 转换
     */
    @Test
    public void testConvertTermLogVO() {
        // 准备测试数据
        TermLogVO vo = createTestTermLogVO();

        // 执行转换
        TermLogBO result = convertor.convertTermLogVO(vo);

        // 验证字段映射
        assertNotNull(result);
        assertEquals(vo.getChannelUid(), result.getChannelUid());
        assertEquals(vo.getChannelOrderNo(), result.getChannelOrderNo());
        assertEquals(vo.getTermNo(), result.getTermNo());
        assertEquals(vo.getAdjustType(), result.getAdjustType());
        assertEquals(vo.getPostOrigSchdPrin(), result.getPostOrigSchdPrin());
        assertEquals(vo.getPostOrigSchdInt(), result.getPostOrigSchdInt());

        // 验证忽略字段
        assertNull(result.getOrderNo());
        assertNull(result.getUid());
    }

    /**
     * 测试 TermExtLogVO -> TermExtLogBO 转换
     */
    @Test
    public void testConvertTermExtLogVO() {
        // 准备测试数据
        TermExtLogVO vo = createTestTermExtLogVO();

        // 执行转换
        TermExtLogBO result = convertor.convertTermExtLogVO(vo);

        // 验证字段映射
        assertNotNull(result);
        assertEquals(vo.getChannelUid(), result.getChannelUid());
        assertEquals(vo.getChannelOrderNo(), result.getChannelOrderNo());
        assertEquals(vo.getTermNo(), result.getTermNo());
        assertEquals(vo.getAdjustType(), result.getAdjustType());

        // 验证忽略字段
        assertNull(result.getOrderNo());
        assertNull(result.getUid());
    }

    /**
     * 测试 LoanLogBO -> LoanLogDTO 转换
     */
    @Test
    public void testConvertLoanLog() {
        // 准备测试数据
        LoanLogBO bo = createTestLoanLogBO();

        // 执行转换
        LoanLogDTO result = convertor.convertLoanLog(bo);

        // 验证字段映射
        assertNotNull(result);
        assertEquals(bo.getOrderNo(), result.getBillNo());
        assertEquals(bo.getEventId(), result.getEventId());
        assertEquals(bo.getAdjustType(), result.getAdjustType());
        assertEquals(bo.getLoanPrin(), result.getLoanPrin());
        assertEquals(bo.getLoanTerm(), result.getLoanTerm());
        assertEquals(bo.getIntRate(), result.getIntRate());
    }

    /**
     * 测试 TermLogBO -> TermLogDTO 转换
     */
    @Test
    public void testConvertTermLog() {
        // 准备测试数据
        TermLogBO bo = createTestTermLogBO();

        // 执行转换
        TermLogDTO result = convertor.convertTermLog(bo);

        // 验证字段映射
        assertNotNull(result);
        assertEquals(bo.getOrderNo(), result.getBillNo());
        assertEquals(bo.getTermNo(), result.getTermNo());
        assertEquals(bo.getAdjustType(), result.getAdjustType());
        assertEquals(bo.getPostOrigSchdPrin(), result.getPostOrigSchdPrin());
        assertEquals(bo.getPostOrigSchdInt(), result.getPostOrigSchdInt());

        // 验证 termId 被忽略
        assertNull(result.getTermId());
    }

    /**
     * 测试 TermExtLogBO -> TermExtLogDTO 转换
     */
    @Test
    public void testConvertTermExtLog() {
        // 准备测试数据
        TermExtLogBO bo = createTestTermExtLogBO();

        // 执行转换
        TermExtLogDTO result = convertor.convertTermExtLog(bo);

        // 验证字段映射
        assertNotNull(result);
        assertEquals(bo.getOrderNo(), result.getBillNo());
        assertEquals(bo.getAdjustType(), result.getAdjustType());

        // 验证 termId 被忽略
        assertNull(result.getTermId());
    }

    /**
     * 测试 TermLogVO 列表转换
     */
    @Test
    public void testConvertTermLogVOList() {
        // 准备测试数据
        TermLogVO vo1 = createTestTermLogVO();
        vo1.setTermNo(1);
        TermLogVO vo2 = createTestTermLogVO();
        vo2.setTermNo(2);
        List<TermLogVO> voList = Arrays.asList(vo1, vo2);

        // 执行转换
        List<TermLogBO> result = convertor.convertTermLogVOList(voList);

        // 验证结果
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals(Integer.valueOf(1), result.get(0).getTermNo());
        assertEquals(Integer.valueOf(2), result.get(1).getTermNo());
    }

    /**
     * 测试 TermExtLogVO 列表转换
     */
    @Test
    public void testConvertTermExtLogVOList() {
        // 准备测试数据
        TermExtLogVO vo1 = createTestTermExtLogVO();
        vo1.setTermNo(1);
        TermExtLogVO vo2 = createTestTermExtLogVO();
        vo2.setTermNo(2);
        List<TermExtLogVO> voList = Arrays.asList(vo1, vo2);

        // 执行转换
        List<TermExtLogBO> result = convertor.convertTermExtLogVOList(voList);

        // 验证结果
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals(Integer.valueOf(1), result.get(0).getTermNo());
        assertEquals(Integer.valueOf(2), result.get(1).getTermNo());
    }

    /**
     * 测试 TermLogBO 列表转换
     */
    @Test
    public void testConvertTermLogList() {
        // 准备测试数据
        TermLogBO bo1 = createTestTermLogBO();
        bo1.setTermNo(1);
        TermLogBO bo2 = createTestTermLogBO();
        bo2.setTermNo(2);
        List<TermLogBO> boList = Arrays.asList(bo1, bo2);

        // 执行转换
        List<TermLogDTO> result = convertor.convertTermLogList(boList);

        // 验证结果
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals(Integer.valueOf(1), result.get(0).getTermNo());
        assertEquals(Integer.valueOf(2), result.get(1).getTermNo());
    }

    /**
     * 测试 TermExtLogBO 列表转换
     */
    @Test
    public void testConvertTermExtLogList() {
        // 准备测试数据
        TermExtLogBO bo1 = createTestTermExtLogBO();
        bo1.setTermNo(1);
        TermExtLogBO bo2 = createTestTermExtLogBO();
        bo2.setTermNo(2);
        List<TermExtLogBO> boList = Arrays.asList(bo1, bo2);

        // 执行转换
        List<TermExtLogDTO> result = convertor.convertTermExtLogList(boList);

        // 验证结果
        assertNotNull(result);
        assertEquals(2, result.size());
    }

    /**
     * 测试序列化方法 - 正常场景
     */
    @Test
    public void testSerializeLoanSyncInfo_Success() {
        // 准备测试数据
        LoanSyncBO bo = createTestLoanSyncBO();

        // 执行序列化
        String result = convertor.serializeLoanSyncInfo(bo);

        // 验证结果
        assertNotNull(result);
        assertTrue(result.contains("\"channel\":\"YQG\""));
        assertTrue(result.contains("\"requestSerial\":\"REQ20251229001\""));
        assertTrue(result.contains("\"lendSerial\":\"LEND20251229001\""));
    }

    /**
     * 测试序列化方法 - null 场景
     */
    @Test
    public void testSerializeLoanSyncInfo_Null() {
        // 执行序列化
        String result = convertor.serializeLoanSyncInfo(null);

        // 验证结果
        assertNull(result);
    }

    // ==================== 辅助方法 ====================

    /**
     * 创建测试用的 LoanSyncRequest
     */
    private LoanSyncRequest createTestLoanSyncRequest() {
        LoanSyncRequest request = new LoanSyncRequest();
        request.setChannel("YQG");
        request.setRequestSerial("REQ20251229001");
        request.setChannelUid("U123456789");
        request.setChannelOrderNo("ORDER20251229001");
        request.setChannelLoanEventId("EVENT20251229001");
        request.setLendIncome(Indicator.Y);
        request.setLoanLog(createTestLoanLogVO());
        request.setTermLogs(Arrays.asList(createTestTermLogVO()));
        request.setTermExtLogs(Arrays.asList(createTestTermExtLogVO()));
        return request;
    }

    /**
     * 创建测试用的 LoanSyncBO
     */
    private LoanSyncBO createTestLoanSyncBO() {
        LoanSyncBO bo = new LoanSyncBO();
        bo.setChannel("YQG");
        bo.setRequestSerial("REQ20251229001");
        bo.setLendSerial("LEND20251229001");
        bo.setUid("U123456789");
        bo.setOpenId("U123456789");
        bo.setChannelOrderNo("ORDER20251229001");
        bo.setOrderNo("ORDER_SH_001");
        bo.setChannelLoanEventId("EVENT20251229001");
        bo.setLendIncome(Indicator.Y);
        bo.setLoanLog(createTestLoanLogBO());
        bo.setTermLogs(Arrays.asList(createTestTermLogBO()));
        bo.setTermExtLogs(Arrays.asList(createTestTermExtLogBO()));
        return bo;
    }

    /**
     * 创建测试用的 LoanLogVO
     */
    private LoanLogVO createTestLoanLogVO() {
        LoanLogVO vo = new LoanLogVO();
        vo.setChannelUid("U123456789");
        vo.setChannelOrderNo("ORDER20251229001");
        vo.setEventId("EVENT20251229001");
        vo.setAdjustType("REPAY");
        vo.setLoanPrin(50000);
        vo.setLoanTerm(12);
        vo.setIntRate(new BigDecimal("0.12"));
        vo.setLendingDate(new Date());
        return vo;
    }

    /**
     * 创建测试用的 LoanLogBO
     */
    private LoanLogBO createTestLoanLogBO() {
        LoanLogBO bo = new LoanLogBO();
        bo.setChannelUid("U123456789");
        bo.setChannelOrderNo("ORDER20251229001");
        bo.setOrderNo("ORDER_SH_001");
        bo.setEventId("EVENT20251229001");
        bo.setAdjustType("REPAY");
        bo.setLoanPrin(50000);
        bo.setLoanTerm(12);
        bo.setIntRate(new BigDecimal("0.12"));
        bo.setLendingDate(new Date());
        return bo;
    }

    /**
     * 创建测试用的 TermLogVO
     */
    private TermLogVO createTestTermLogVO() {
        TermLogVO vo = new TermLogVO();
        vo.setChannelUid("U123456789");
        vo.setChannelOrderNo("ORDER20251229001");
        vo.setTermNo(1);
        vo.setAdjustType("REPAY");
        vo.setPostOrigSchdPrin(new BigDecimal("4000.00"));
        vo.setPostOrigSchdInt(new BigDecimal("500.00"));
        return vo;
    }

    /**
     * 创建测试用的 TermLogBO
     */
    private TermLogBO createTestTermLogBO() {
        TermLogBO bo = new TermLogBO();
        bo.setChannelUid("U123456789");
        bo.setChannelOrderNo("ORDER20251229001");
        bo.setOrderNo("ORDER_SH_001");
        bo.setTermNo(1);
        bo.setAdjustType("REPAY");
        bo.setPostOrigSchdPrin(new BigDecimal("4000.00"));
        bo.setPostOrigSchdInt(new BigDecimal("500.00"));
        return bo;
    }

    /**
     * 创建测试用的 TermExtLogVO
     */
    private TermExtLogVO createTestTermExtLogVO() {
        TermExtLogVO vo = new TermExtLogVO();
        vo.setChannelUid("U123456789");
        vo.setChannelOrderNo("ORDER20251229001");
        vo.setTermNo(1);
        vo.setAdjustType("REPAY");
        return vo;
    }

    /**
     * 创建测试用的 TermExtLogBO
     */
    private TermExtLogBO createTestTermExtLogBO() {
        TermExtLogBO bo = new TermExtLogBO();
        bo.setChannelUid("U123456789");
        bo.setChannelOrderNo("ORDER20251229001");
        bo.setOrderNo("ORDER_SH_001");
        bo.setTermNo(1);
        bo.setAdjustType("REPAY");
        return bo;
    }
}