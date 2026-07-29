package cn.caijiajia.accountingoperation.service.impl.tagbatch;

import cn.caijiajia.accountingoperation.BaseTest;
import cn.caijiajia.accountingoperation.service.tagbatch.TagBatchService;
import org.junit.Ignore;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static org.junit.Assert.*;

/**
 * create date: 2020/10/22
 *
 * @author yuzhimin
 */
@Ignore
public class TagBatchServiceImplTest extends BaseTest {

    @Autowired
    TagBatchService tagBatchService;

    @Test
    public void mergeBatchNo() {
        String externalData = "hx0004,test";
        try {
            tagBatchService.mergeBatchNo(externalData);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }
}
