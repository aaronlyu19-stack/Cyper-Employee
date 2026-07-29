package cn.sunline;

import cn.sunline.batch.exectorJob.datarecovery.RecoverClsOrderJob;
import org.junit.Ignore;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @program: cls-parent
 * @description:
 * @author: moruihai
 * @create: 2024-01-18 19:30
 **/
@Ignore
public class RecoverClsOrderJobTest extends BaseTest{

    @Autowired
    private RecoverClsOrderJob recoverClsOrderJob;

    @Test
    public void recoverClsOrderJob(){
        String externalData = "CH202401171000038";
        recoverClsOrderJob.execute(externalData);
    }
}
