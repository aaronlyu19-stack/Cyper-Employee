package cn.caijiajia.file.writer;

import cn.caijiajia.loancore.common.type.FileTaskStatusEnum;
import cn.caijiajia.loancore.dal.dao.domain.LoanLendFileDO;
import cn.caijiajia.loancore.dal.dao.factory.DaoFactory;
import cn.caijiajia.loancore.loancorebatch.context.LendFileContext;
import cn.caijiajia.loancore.loancorebatch.processor.daily.file.service.FileDataService;
import cn.caijiajia.loancore.loancorebatch.processor.daily.file.writer.LendFileDataItemWriter;
import cn.caijiajia.loancore.repository.LoanFileIncomeRepositoryProxy;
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
public class LendFileDataItemWriterTest {

    @Mock
    private FileDataService fileDataService;

    @Mock
    private DaoFactory daoFactory;

    @Mock
    private LoanFileIncomeRepositoryProxy loanFileIncomeRepositoryProxy;

    // 测试专用子类，暴露protected的doWrite方法
    private static class TestableLendFileDataItemWriter extends LendFileDataItemWriter {
        public void doWrite(List<? extends LendFileContext> list) {
            super.doWrite(list);
        }
    }

    private TestableLendFileDataItemWriter writer;

    @Before
    public void setUp() {
        writer = new TestableLendFileDataItemWriter();
        // 使用setter方法注入
        writer.setFileDataService(fileDataService);
        writer.setLoanFileIncomeRepositoryProxy(loanFileIncomeRepositoryProxy);
    }

    @Test
    public void testDoWrite_emptyList() {
        writer.doWrite(Collections.emptyList());

        verify(fileDataService, never()).lend(any());
        verify(loanFileIncomeRepositoryProxy, never()).saveLendFileAndLoanFile(anyList(), anyString(), anyString());
    }

    @Test
    public void testDoWrite_normal() {
        // 准备测试数据
        LendFileContext ctx1 = mock(LendFileContext.class);
        LendFileContext ctx2 = mock(LendFileContext.class);

        LoanLendFileDO fileDO1 = new LoanLendFileDO();
        LoanLendFileDO fileDO2 = new LoanLendFileDO();

        when(ctx1.getLendFileDO()).thenReturn(fileDO1);
        when(ctx2.getLendFileDO()).thenReturn(fileDO2);

        List<LendFileContext> list = Arrays.asList(ctx1, ctx2);

        // 执行测试
        writer.doWrite(list);

        // 验证调用
        // 验证每个context都调用了lend方法
        verify(fileDataService).lend(ctx1);
        verify(fileDataService).lend(ctx2);

        // 验证保存方法被正确调用，参数符合预期
        verify(loanFileIncomeRepositoryProxy).saveLendFileAndLoanFile(
                argThat(arg -> arg.contains(fileDO1) && arg.contains(fileDO2) && arg.size() == 2),
                eq("SUCCESS"),
                eq("")
        );
    }

    @Test
    public void testDoWrite_singleItem() {
        // 准备测试数据
        LendFileContext ctx = mock(LendFileContext.class);
        LoanLendFileDO fileDO = new LoanLendFileDO();
        when(ctx.getLendFileDO()).thenReturn(fileDO);

        // 执行测试
        writer.doWrite(Collections.singletonList(ctx));

        // 验证调用
        verify(fileDataService).lend(ctx);
        verify(loanFileIncomeRepositoryProxy).saveLendFileAndLoanFile(
                argThat(arg -> arg.contains(fileDO) && arg.size() == 1),
                eq(FileTaskStatusEnum.SUCCESS.name()),
                eq("")
        );
    }
}