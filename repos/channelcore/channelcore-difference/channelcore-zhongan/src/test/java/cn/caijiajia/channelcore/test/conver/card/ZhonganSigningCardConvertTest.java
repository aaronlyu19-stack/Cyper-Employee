package cn.caijiajia.channelcore.test.conver.card;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.Vcode;
import cn.caijiajia.channelcore.difference.zhongan.conver.card.ZhonganSigningCardConvert;
import cn.caijiajia.channelcore.difference.zhongan.entity.webvo.card.ZhonganSigningCardRequest;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.vcode.IVcodeService;
import cn.caijiajia.channelcore.test.PowerMockBaseTest;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.when;

public class ZhonganSigningCardConvertTest extends PowerMockBaseTest {

    @InjectMocks
    private ZhonganSigningCardConvert zhonganSigningCardConvert;

    @Mock
    private UserApplyWrapMapper userApplyWrapMapper;
    @Mock
    private IVcodeService vcodeService;

    @Test
    public void convertorToRequest() throws Exception{
        HttpReqContextLocal.creation();

        UserApply userApply = new UserApply();
        when(userApplyWrapMapper, "getUserApplyPassByCuid", any(),any()).thenReturn(userApply);

        Vcode vcode = new Vcode();
        when(vcodeService, "getLastSeqNo", any(),any()).thenReturn(vcode);

        zhonganSigningCardConvert.convertorToRequest(JSONObject.parseObject("{\"bankCode\":\"ABC\",\"apiName\":\"bindCard\",\"verifyCode\":\"083438\",\"channelNo\":\"DL-ZAXD001\",\"mobile\":\"1366***49\",\"cardType\":\"DEBIT_CARD\",\"reqNo\":\"7914b300-b0de-4d68-8b5d-786491d41c5d\",\"otpApplyNo\":\"HB202205261711291960459421\",\"certiType\":\"I\",\"bankName\":\"农业银行\",\"type\":1,\"cardNo\":\"6228***16\",\"cardUse\":\"WITHDRAW_AND_REPAY\",\"reqDate\":\"2022-05-26 17:11:41\",\"outerCreditApplyNo\":\"HB202205261617340470575196\",\"name\":\"李东胜\",\"certiNo\":\"3505***52\",\"applyTime\":\"2022-05-26 17:11:41\",\"thirdUserNo\":\"DLJD_DL-ZAXD001_201199544\",\"outerApplyNo\":\"HB202205261711412170513908\"} "));
    }

    @Test
    public void convertToDto() {
        HttpReqContextLocal.creation();
        DefaultResponseBody defaultResponseBody =new DefaultResponseBody();

        ZhonganSigningCardRequest zhonganSigningCardRequest = new ZhonganSigningCardRequest();
        HttpReqContextLocal.getArgs().put("zhonganSigningCardRequest",zhonganSigningCardRequest);
        zhonganSigningCardConvert.convertToDto(defaultResponseBody);
    }

    @Test
    public void convertToDto01() {
        HttpReqContextLocal.creation();
        DefaultResponseBody defaultResponseBody =new DefaultResponseBody();
        defaultResponseBody.setResult(RespChannelCoreCode.STATUS_S.getCode());

        ZhonganSigningCardRequest zhonganSigningCardRequest = new ZhonganSigningCardRequest();
        HttpReqContextLocal.getArgs().put("zhonganSigningCardRequest",zhonganSigningCardRequest);
        zhonganSigningCardConvert.convertToDto(defaultResponseBody);
    }
}