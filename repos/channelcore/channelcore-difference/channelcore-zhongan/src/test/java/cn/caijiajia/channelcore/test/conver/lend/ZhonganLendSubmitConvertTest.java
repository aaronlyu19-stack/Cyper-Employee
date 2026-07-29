package cn.caijiajia.channelcore.test.conver.lend;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.difference.zhongan.conver.lend.ZhonganLendSubmitConvert;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.test.PowerMockBaseTest;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import javax.validation.Validator;

import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.when;

public class ZhonganLendSubmitConvertTest extends PowerMockBaseTest {

    @InjectMocks
    private ZhonganLendSubmitConvert zhonganLendSubmitConvert;

    @Mock
    private Validator validator;
    @Mock
    private ConfigsUtil configsUtil;
    @Mock
    private ILendBasicService lendBasicService;
    @Mock
    private UserApplyWrapMapper userApplyWrapMapper;

    @Test
    public void convertorToRequest() throws Exception{
        HttpReqContextLocal.creation();
        UserApply userApply =new UserApply();
        when(userApplyWrapMapper, "getUserApplyPassByCuid", any(),any()).thenReturn(userApply);

        LendOrder lendOrder = new LendOrder();
        lendOrder.setLoanStatus("LEND_SUCCESS");
        when(lendBasicService, "queryBySerialAndChannel", any(),any()).thenReturn(lendOrder);

        zhonganLendSubmitConvert.convertorToRequest("{\"debitCardInfo\":{\"bankCode\":\"PSBOC\",\"bankName\":\"邮政储蓄银行\",\"cardNo\":\"6217***05\",\"phoneNo\":\"1817***27\",\"cardName\":\"潘圣\"},\"relationNo\":\"\",\"apiName\":\"loanApply\",\"totalInstallmentNo\":3,\"channelNo\":\"DL-ZAXD001\",\"loanOuterNo\":\"HBJDZADPA20972458420220526190954679\",\"loanType\":\"2\",\"mobile\":\"1817***27\",\"reqNo\":\"2dba6597-7b94-4913-91f7-b28623c490ea\",\"loanAmount\":2900.00,\"loanName\":\"用户申请借款\",\"repayWay\":\"20\",\"reqDate\":\"2022-05-26 19:09:55\",\"outerCreditApplyNo\":\"HB202205161448030070959783\",\"loanDate\":\"2022-05-26 19:09:55\",\"loanPurpose\":\"09\",\"thirdUserNo\":\"DLJD_DL-ZAXD001_209724584\"}");
    }

    @Test
    public void convertorToRequest01() throws Exception{
        HttpReqContextLocal.creation();
        UserApply userApply =new UserApply();
        when(userApplyWrapMapper, "getUserApplyPassByCuid", any(),any()).thenReturn(userApply);
        JSONObject channelParam = new JSONObject();
        when(configsUtil, "getChannelParam",any()).thenReturn(channelParam);
        zhonganLendSubmitConvert.convertorToRequest("{\"debitCardInfo\":{\"bankCode\":\"PSBOC\",\"bankName\":\"邮政储蓄银行\",\"cardNo\":\"6217***05\",\"phoneNo\":\"1817***27\",\"cardName\":\"潘圣\"},\"relationNo\":\"\",\"apiName\":\"loanApply\",\"totalInstallmentNo\":3,\"channelNo\":\"DL-ZAXD001\",\"loanOuterNo\":\"HBJDZADPA20972458420220526190954679\",\"loanType\":\"2\",\"mobile\":\"1817***27\",\"reqNo\":\"2dba6597-7b94-4913-91f7-b28623c490ea\",\"loanAmount\":2900.00,\"loanName\":\"用户申请借款\",\"repayWay\":\"20\",\"reqDate\":\"2022-05-26 19:09:55\",\"outerCreditApplyNo\":\"HB202205161448030070959783\",\"loanDate\":\"2022-05-26 19:09:55\",\"loanPurpose\":\"09\",\"thirdUserNo\":\"DLJD_DL-ZAXD001_209724584\"}");
    }

    @Test
    public void convertToDto() {
        HttpReqContextLocal.creation();
        zhonganLendSubmitConvert.convertToDto(new Object());
    }
}