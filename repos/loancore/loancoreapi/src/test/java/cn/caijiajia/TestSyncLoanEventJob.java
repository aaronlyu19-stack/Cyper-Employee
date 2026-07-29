package cn.caijiajia;

import cn.caijiajia.loancore.job.SyncLoanEventJob;
import org.apache.commons.lang3.tuple.Pair;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.MockitoAnnotations;

import java.util.List;

/**
 * 测试事件同步数据库分配
 * @author zfl
 * @date 2025/5/23 11:46
 */
public class TestSyncLoanEventJob {

    @InjectMocks
    private SyncLoanEventJob syncLoanEventJob;

    @Before
    public void init() {
        MockitoAnnotations.initMocks(this);
    }
    @Test
    public void testGetAssignment() {
        Pair<Integer, List<String>> assignment = syncLoanEventJob.getAssignment(1, 4, 2, 16);
        Assert.assertEquals(0, (int) assignment.getLeft());
        Assert.assertEquals(4, assignment.getRight().size());
        Assert.assertTrue(assignment.getRight().contains("4"));
        Assert.assertTrue(assignment.getRight().contains("5"));
        Assert.assertTrue(assignment.getRight().contains("6"));
        Assert.assertTrue(assignment.getRight().contains("7"));

        assignment = syncLoanEventJob.getAssignment(2, 6, 2, 16);
        Assert.assertEquals(0, (int) assignment.getLeft());
        Assert.assertEquals(2, assignment.getRight().size());
        Assert.assertTrue(assignment.getRight().contains("6"));
        Assert.assertTrue(assignment.getRight().contains("7"));

        assignment = syncLoanEventJob.getAssignment(2,4, 2, 14);
        Assert.assertEquals(1, (int) assignment.getLeft());
        Assert.assertEquals(4, assignment.getRight().size());
        Assert.assertTrue(assignment.getRight().contains("7"));
        Assert.assertTrue(assignment.getRight().contains("8"));
        Assert.assertTrue(assignment.getRight().contains("9"));
        Assert.assertTrue(assignment.getRight().contains("10"));
    }
}
