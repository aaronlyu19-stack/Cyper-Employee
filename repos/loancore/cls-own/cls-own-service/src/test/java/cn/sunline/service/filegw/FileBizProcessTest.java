package cn.sunline.service.filegw;

import cn.caijiajia.filegw.common.req.FileGwNotifyReq;
import cn.caijiajia.filegw.common.resp.RespCode;
import cn.caijiajia.filegw.spi.IFileBizProcess;
import cn.sunline.BaseTest;
import org.junit.Assert;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;

/**
 * <pre>
 *
 * </pre>
 * Created by wangtaotao on 2021/2/18.
 */
@Profile("local")
public class FileBizProcessTest extends BaseTest {

    @Autowired
    private IFileBizProcess fileBizProcess;

    @Test
    public void process(){
        FileGwNotifyReq req = new FileGwNotifyReq();
        req.setInterfaceId("d.loancore.ccic.repayplan.file");
        RespCode respCode = fileBizProcess.process(req);
        Assert.assertTrue(respCode.isSuccess());
    }
}
