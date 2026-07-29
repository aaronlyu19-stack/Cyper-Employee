package cn.caijiajia.channelcore.difference.yzf.conver.credit;

import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditResponse;
import com.alibaba.fastjson.JSON;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.MockitoAnnotations;

import static org.junit.Assert.*;

/**
 * @author wuxiaoxing
 * @date 2024/9/26 10:51
 */
public class YzfQueryCreditConvertTest {
    @InjectMocks
    private YzfQueryCreditConvert yzfQueryCreditConvert;

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void convertToDto() {
        String resp = "{\"accountStatus\":\"ACTIVE\",\"applyNo\":\"TC0000202307181605001\",\"applyTime\":1724064517000,\"approvalTime\":1727250686000,\"expiryTime\":1729180800000,\"feeRateInfoList\":[{\"annualFeeRate\":0.2399,\"dayFeeRate\":4.0E-4,\"feeRate\":0.0134,\"stage\":3},{\"annualFeeRate\":0.2399,\"dayFeeRate\":3.0E-4,\"feeRate\":0.0118,\"stage\":6},{\"annualFeeRate\":0.3599,\"dayFeeRate\":5.0E-4,\"feeRate\":0.0171,\"stage\":12}],\"identificationNo\":\"42010119820625381X\",\"lawId\":\"f303e8cb-7f96-464d-87ca-c18f65aff83e\",\"limit\":10000000,\"loanDayRate\":[4.0E-4,3.0E-4,5.0E-4],\"loanRate\":[0.2399,0.2399,0.3599],\"loanTerm\":[3,6,12],\"loanUnit\":2,\"maxAmount\":10000000,\"minAmount\":50000,\"rangeAmount\":100,\"result\":\"S\",\"uid\":\"c054f7e4-0be3-401c-9d68-2b87f31a00af\",\"userApplyPrimaryId\":41380,\"userId\":\"tcjr202307181538\"}";
        yzfQueryCreditConvert.convertToDto(JSON.parseObject(resp, QueryCreditResponse.class));

    }
}