package cn.caijiajia.file.writer;

import cn.caijiajia.loancore.dal.dao.ILoanFileDao;
import cn.caijiajia.loancore.dal.dao.domain.LoanFileDO;
import cn.caijiajia.loancore.dal.dao.factory.DaoFactory;
import cn.caijiajia.loancore.loancorebatch.context.LoanFileContext;
import cn.caijiajia.loancore.loancorebatch.processor.daily.file.service.FileDataService;
import cn.caijiajia.loancore.loancorebatch.processor.daily.file.writer.LoanFileDataItemWriter;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.*;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class LoanFileDataItemWriterTest {

    @Mock
    private FileDataService fileDataService;

    @Mock
    private DaoFactory daoFactory;

    @Mock
    private ILoanFileDao loanFileDao;

    // 测试专用子类，暴露protected的doWrite方法
    private static class TestableLoanFileDataItemWriter extends LoanFileDataItemWriter {
        public void doWritePublic(List<? extends LoanFileContext> list) {
            super.doWrite(list);
        }
    }

    private TestableLoanFileDataItemWriter writer;

    @Before
    public void setUp() {
        writer = new TestableLoanFileDataItemWriter();
        writer.setFileDataService(fileDataService);
        writer.setDaoFactory(daoFactory);
    }

    @Test
    public void testDoWrite_emptyList() {
        writer.doWritePublic(Collections.emptyList());
        verify(fileDataService, never()).syncTerm(any());
        verify(daoFactory, never()).getDao(any());
    }

    @Test
    public void testDoWrite_normal() {
        LoanFileContext ctx1 = mock(LoanFileContext.class);
        LoanFileContext ctx2 = mock(LoanFileContext.class);
        LoanFileDO fileDO1 = new LoanFileDO();
        LoanFileDO fileDO2 = new LoanFileDO();
        when(ctx1.getLoanFileDO()).thenReturn(fileDO1);
        when(ctx2.getLoanFileDO()).thenReturn(fileDO2);

        List<LoanFileContext> list = Arrays.asList(ctx1, ctx2);

        when(daoFactory.getDao(ILoanFileDao.class)).thenReturn(loanFileDao);

        writer.doWritePublic(list);

        // 校验分期同步
        verify(fileDataService).syncTerm(ctx1);
        verify(fileDataService).syncTerm(ctx2);

        // 校验保存状态
        verify(loanFileDao).saveAll(
                argThat(arg -> arg.contains(fileDO1) && arg.contains(fileDO2) && arg.size() == 2)
        );
        // 校验状态已设置
        assert fileDO1.getHandleStatus().equals("SUCCESS");
        assert fileDO2.getHandleStatus().equals("SUCCESS");
    }

    @Test
    public void testDoWrite_singleItem() {
        LoanFileContext ctx = mock(LoanFileContext.class);
        LoanFileDO fileDO = new LoanFileDO();
        when(ctx.getLoanFileDO()).thenReturn(fileDO);

        when(daoFactory.getDao(ILoanFileDao.class)).thenReturn(loanFileDao);

        writer.doWritePublic(Collections.singletonList(ctx));

        verify(fileDataService).syncTerm(ctx);
        verify(loanFileDao).saveAll(
                argThat(arg -> arg.contains(fileDO) && arg.size() == 1)
        );
        assert fileDO.getHandleStatus().equals("SUCCESS");
    }
}
