package cn.caijiajia.fundcore.seq;

import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.util.SequenceUtil;
import lombok.extern.slf4j.Slf4j;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @Author wangjingyuan
 * @Date 2019-05-10 18:13
 * @Version 1.0
 **/
@Slf4j
public class SeqGeneratorTest extends BaseMockTest {
    @Autowired
    private SequenceUtil sequenceUtil;

    @Test
    public void test() {
        String item="CEBTRUST,REPAY,20190626";
        int idx = item.indexOf(",");
        String sss = item.substring(idx + 1);
    }

}
