package cn.caijiajia.fundcore.service.collectfile;

import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import static org.junit.Assert.*;

public class CommonFileNoticeServiceTest extends BaseMockTest {

    @InjectMocks
    CommonFileNoticeService commonFileNoticeService;
    @Mock
    private FundGatewayAdaptor fundGatewayAdaptor;


    @Test
    public void notice() {
        commonFileNoticeService.notice(new LendTransBo());
    }

    @Test
    public void testNotice() {
        commonFileNoticeService.notice("SRCBANK","/ccc",new JSONObject());

    }

    @Test
    public void process() {
        commonFileNoticeService.process("SRCBNAK");
    }
}