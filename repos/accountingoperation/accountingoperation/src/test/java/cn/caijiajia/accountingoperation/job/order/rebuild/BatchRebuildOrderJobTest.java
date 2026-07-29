package cn.caijiajia.accountingoperation.job.order.rebuild;

import cn.caijiajia.accountingoperation.base.BaseUnitTest;
import cn.caijiajia.accountingoperation.service.order.rebuild.BatchOrderRebuildService;
import org.junit.Ignore;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static org.junit.Assert.*;

/**
 * create date: 2020/9/29
 *
 * @author yuzhimin
 */
@Ignore
public class BatchRebuildOrderJobTest extends BaseUnitTest {

    @Autowired
    private BatchOrderRebuildService batchOrderRebuildService;

    @Ignore
    @Test
    public void execute() {
        batchOrderRebuildService.batchRebuildOrders(null);
    }
}
