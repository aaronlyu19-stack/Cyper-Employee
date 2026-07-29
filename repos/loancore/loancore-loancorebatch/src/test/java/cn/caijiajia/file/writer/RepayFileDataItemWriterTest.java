package cn.caijiajia.file.writer;

import cn.caijiajia.loancore.common.type.FileTaskStatusEnum;
import cn.caijiajia.loancore.dal.dao.domain.LoanRepayFileDO;
import cn.caijiajia.loancore.loancorebatch.context.RepayFileContext;
import cn.caijiajia.loancore.loancorebatch.processor.daily.file.service.FileDataService;
import cn.caijiajia.loancore.loancorebatch.processor.daily.file.writer.RepayFileDataItemWriter;
import cn.caijiajia.loancore.repository.LoanFileIncomeRepositoryProxy;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.*;

import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class RepayFileDataItemWriterTest {

    @Mock
    private FileDataService fileDataService;

    @Mock
    private LoanFileIncomeRepositoryProxy loanFileIncomeRepositoryProxy;

    // 测试专用子类，暴露protected的doWrite方法
    private static class TestableRepayFileDataItemWriter extends RepayFileDataItemWriter {
        public void doWritePublic(List<? extends RepayFileContext> list) {
            super.doWrite(list);
        }
    }

    private TestableRepayFileDataItemWriter writer;

    @Before
    public void setUp() {
        writer = new TestableRepayFileDataItemWriter();
        writer.setFileDataService(fileDataService);
        writer.setLoanFileIncomeRepositoryProxy(loanFileIncomeRepositoryProxy);
    }

    @Test
    public void testDoWrite_emptyList() {
        writer.doWritePublic(Collections.emptyList());

        verify(fileDataService, never()).batchRepay(any(RepayFileContext.class));
        verify(loanFileIncomeRepositoryProxy, never()).saveRepayFileAndLoanFile(anyList(), anyString(), anyString(),anySet());
    }

    @Test
    public void testDoWrite_normal() {
        // 准备测试数据
        RepayFileContext ctx1 = mock(RepayFileContext.class);
        RepayFileContext ctx2 = mock(RepayFileContext.class);

        LoanRepayFileDO fileDO1 = new LoanRepayFileDO();
        LoanRepayFileDO fileDO2 = new LoanRepayFileDO();

        Map<String, LoanRepayFileDO> fileDOMap1 = new HashMap<>();
        Map<String, LoanRepayFileDO> fileDOMap2 = new HashMap<>();


        when(ctx1.getRepayFileDOMap()).thenReturn(fileDOMap1);
        when(ctx2.getRepayFileDOMap()).thenReturn(fileDOMap2);

        List<RepayFileContext> list = Arrays.asList(ctx1, ctx2);

        // 执行测试
        writer.doWritePublic(list);

        // 验证每个context都调用了repay方法
        verify(fileDataService).batchRepay(ctx1);
        verify(fileDataService).batchRepay(ctx2);

        // 验证保存方法被正确调用，参数符合预期
        verify(loanFileIncomeRepositoryProxy).saveRepayFileAndLoanFile(
                argThat(arg -> arg.contains(fileDO1) && arg.contains(fileDO2) && arg.size() == 2),
                eq(FileTaskStatusEnum.SUCCESS.name()),
                eq(null),
                anySet()
        );
    }

    @Test
    public void testDoWrite_singleItem() {
        // 准备测试数据
        RepayFileContext ctx = mock(RepayFileContext.class);
        LoanRepayFileDO fileDO = new LoanRepayFileDO();
        Map<String, LoanRepayFileDO> fileDOMap1 = new HashMap<>();
        when(ctx.getRepayFileDOMap()).thenReturn(fileDOMap1);

        // 执行测试
        writer.doWritePublic(Collections.singletonList(ctx));

        // 验证还款入账调用
        verify(fileDataService).batchRepay(ctx);

        // 验证文件状态更新
        verify(loanFileIncomeRepositoryProxy).saveRepayFileAndLoanFile(
                argThat(arg -> arg.contains(fileDO) && arg.size() == 1),
                eq(FileTaskStatusEnum.SUCCESS.name()),
                eq(null),any()
        );
    }
}

