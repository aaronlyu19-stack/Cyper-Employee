package cn.caijiajia.channelcore.difference.ppd.conver.lend;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.difference.ppd.PowerMockBaseTest;
import cn.caijiajia.channelcore.difference.ppd.entity.webvo.lend.PPdLendCheckRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendCheckRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendCheckResponse;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.service.consts.CreditStatusEnum;
import com.alibaba.fastjson.JSON;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;

/**
 * @author wuxiaoxing
 * @date 2023/12/11 10:25
 */
public class PPdLendCheckConvertTest extends PowerMockBaseTest {

    @InjectMocks
    private PPdLendCheckConvert pPdLendCheckConvert;
    @Mock
    private UserApplyWrapMapper userApplyWrapMapper;
    @Test
    public void convertorToRequest() {
        UserApply userApply = new UserApply();
        userApply.setSerial(String.valueOf(123));
        userApply.setStatus(CreditStatusEnum.ACCEPTED.name());

        Mockito.when(userApplyWrapMapper.getUserApplyBySerial(Mockito.anyString(), Mockito.anyString()))
                .thenReturn(userApply);

        PPdLendCheckRequest ppdLendCheckRequest = new PPdLendCheckRequest();
        ppdLendCheckRequest.setOrderNo("1111");
        LendCheckRequest lendCheckRequest = (LendCheckRequest) pPdLendCheckConvert.convertorToRequest(JSON.toJSONString(ppdLendCheckRequest));
    }

    @Test
    public void convertToDto() {
        // 创建一个模拟的 LendCheckResponse 对象
        LendCheckResponse lendCheckResponse = new LendCheckResponse();

        // 创建一个模拟的 Response 对象
        Response response = pPdLendCheckConvert.convertToDto(lendCheckResponse);


    }
}