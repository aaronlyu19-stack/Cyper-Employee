package cn.caijiajia.loancore.dal;

import cn.caijiajia.BaseTest;
import cn.caijiajia.loancore.dal.dao.impl.standard.entity.CfgChangeRecordEntity;
import cn.caijiajia.loancore.dal.dao.impl.standard.repository.CfgChangeRecordRepository;
import org.junit.Assert;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Optional;

/**
 * <pre>
 *
 * </pre>
 * Created by wangtaotao on 2024/8/19.
 */
public class CfgChangeRecordRepositoryTest extends BaseTest {

    @Autowired
    private CfgChangeRecordRepository cfgChangeRecordRepository;

    @Test
    public void test() {
        Optional<CfgChangeRecordEntity> optional = cfgChangeRecordRepository.findByChangeNo("1234");
        Assert.assertFalse(optional.isPresent());
    }
}
