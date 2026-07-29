package cn.caijiajia.channelcore.difference.skzx.service.credit;

import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyLog;
import cn.caijiajia.channelcore.difference.skzx.PowerMockBaseTest;
import cn.caijiajia.channelcore.difference.skzx.entity.webvo.credit.SkzxQueryCreditResponse;
import cn.caijiajia.channelcore.service.bo.account.UserApiAccountOutBo;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.consts.CreditStatusEnum;
import cn.hutool.json.JSONUtil;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.Date;

import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.when;

/**
 * <pre>
 *
 * </pre>
 * Created by wangtaotao on 2022/12/29.
 */
public class SkzxCreditApplyNotifyServiceImplTest extends PowerMockBaseTest {

    @InjectMocks
    private SkzxCreditApplyNotifyServiceImpl service;
    @Mock
    private SkzxQueryCreditService queryCreditService;
    @Mock
    private CommonService commonService;

    @Test
    public void test() throws Exception {
        SkzxQueryCreditResponse skzxQueryCreditResponse = JSONUtil.toBean("{\n" +
                "\t\"creditInfo\": {\n" +
                "\t\t\"beginDate\": \"20221227\",\n" +
                "\t\t\"creditAmt\": \"100000\",\n" +
                "\t\t\"creditTime\": \"20221227175210\",\n" +
                "\t\t\"creditType\": \"C\",\n" +
                "\t\t\"endDate\": \"20991231\",\n" +
                "\t\t\"status\": \"NR\",\n" +
                "\t\t\"usedAmt\": \"0\"\n" +
                "\t},\n" +
                "\t\"productInfoList\": [{\n" +
                "\t\t\"earlyRepay\": \"N\",\n" +
                "\t\t\"feeRate\": 0.0,\n" +
                "\t\t\"intRate\": 4.0E-4,\n" +
                "\t\t\"maxLoanAmt\": \"50000\",\n" +
                "\t\t\"minLoanAmt\": \"500\",\n" +
                "\t\t\"ointRate\": 0.0,\n" +
                "\t\t\"rateType\": \"0\",\n" +
                "\t\t\"repayMethod\": \"01\",\n" +
                "\t\t\"stepAmt\": \"500\",\n" +
                "\t\t\"term\": \"3\",\n" +
                "\t\t\"yearRate\": 0.2199\n" +
                "\t}, {\n" +
                "\t\t\"earlyRepay\": \"N\",\n" +
                "\t\t\"feeRate\": 0.0,\n" +
                "\t\t\"intRate\": 5.0E-4,\n" +
                "\t\t\"maxLoanAmt\": \"50000\",\n" +
                "\t\t\"minLoanAmt\": \"500\",\n" +
                "\t\t\"ointRate\": 0.0,\n" +
                "\t\t\"rateType\": \"0\",\n" +
                "\t\t\"repayMethod\": \"01\",\n" +
                "\t\t\"stepAmt\": \"500\",\n" +
                "\t\t\"term\": \"6\",\n" +
                "\t\t\"yearRate\": 0.3599\n" +
                "\t}, {\n" +
                "\t\t\"earlyRepay\": \"N\",\n" +
                "\t\t\"feeRate\": 0.0,\n" +
                "\t\t\"intRate\": 4.0E-4,\n" +
                "\t\t\"maxLoanAmt\": \"50000\",\n" +
                "\t\t\"minLoanAmt\": \"500\",\n" +
                "\t\t\"ointRate\": 0.0,\n" +
                "\t\t\"rateType\": \"0\",\n" +
                "\t\t\"repayMethod\": \"01\",\n" +
                "\t\t\"stepAmt\": \"500\",\n" +
                "\t\t\"term\": \"12\",\n" +
                "\t\t\"yearRate\": 0.2699\n" +
                "\t}],\n" +
                "\t\"status\": \"S\"\n" +
                "}", SkzxQueryCreditResponse.class);
        when(queryCreditService, "handle", any()).thenReturn(skzxQueryCreditResponse);
        service.channel();
        service.serviceId();
        final UserApply userApply = new UserApply();
        userApply.setUpdatedAt(new Date());
        service.notify(CreditStatusEnum.ACCEPTED.name(), new UserApiAccountOutBo(), userApply, new UserApplyLog());
    }
}