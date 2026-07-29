package cn.caijiajia.channelcore.openapi.convert.htjr;

import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditApplyRequest;
import cn.caijiajia.channelcore.openapi.constant.htjr.HtjrRelationEnum;
import cn.caijiajia.channelcore.openapi.entity.htjr.HtjrRelationInfo;
import com.google.common.collect.Lists;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.List;

import static org.junit.Assert.*;

/**
 * @author wuxiaoxing
 * @date 2024/8/6 16:33
 */
@RunWith(PowerMockRunner.class)
public class HtjrCreditApplyConvertServiceImplTest {

    @InjectMocks
    private HtjrCreditApplyConvertServiceImpl htjrCreditApplyConvertService;

    @Test
    public void enhanceContactInfo() {
        List<HtjrRelationInfo> relationInfos = Lists.newArrayList();
        CreditApplyRequest creditApplyRequest = new CreditApplyRequest();
        htjrCreditApplyConvertService.enhanceContactInfo(relationInfos,creditApplyRequest);

        List<HtjrRelationInfo> relationInfos1 = Lists.newArrayList();
        relationInfos1.add(HtjrRelationInfo.builder().relation(HtjrRelationEnum.BROTHER.name()).name("张三").mobileNo("123456789").build());
        relationInfos1.add(HtjrRelationInfo.builder().relation("未知").name("张三").mobileNo("123456789").build());
        htjrCreditApplyConvertService.enhanceContactInfo(relationInfos1,creditApplyRequest);

    }
}