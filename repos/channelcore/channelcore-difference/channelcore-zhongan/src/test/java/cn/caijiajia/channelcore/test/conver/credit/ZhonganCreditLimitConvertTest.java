package cn.caijiajia.channelcore.test.conver.credit;

import cn.caijiajia.channelcore.difference.zhongan.conver.credit.ZhonganCreditLimitConvert;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditLimitResponse;
import cn.caijiajia.channelcore.test.PowerMockBaseTest;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import javax.validation.Validator;

public class ZhonganCreditLimitConvertTest extends PowerMockBaseTest {

    @InjectMocks
    private ZhonganCreditLimitConvert zhonganCreditLimitConvert;

    @Mock
    private Validator validator;

    @Test
    public void convertorToRequest() {
        zhonganCreditLimitConvert.convertorToRequest("{\"apiName\":\"availAmountQuery\",\"channelNo\":\"DL-ZAXD001\",\"reqDate\":\"2022-05-26 17:51:23\",\"outerCreditApplyNo\":\"HB202205241506300680195820\",\"reqNo\":\"6a9309e0-0d81-4103-93f9-aab2cbdf51e0\",\"certiNo\":\"4210***37\",\"thirdUserNo\":\"DLJD_DL-ZAXD001_209270871\"}");
    }

    @Test
    public void convertToDto() {
        CreditLimitResponse creditLimitResponse=new CreditLimitResponse();
        zhonganCreditLimitConvert.convertToDto(creditLimitResponse);
    }

    @Test
    public void exceptionConvert() {
        zhonganCreditLimitConvert.exceptionConvert(new Exception());
    }
}