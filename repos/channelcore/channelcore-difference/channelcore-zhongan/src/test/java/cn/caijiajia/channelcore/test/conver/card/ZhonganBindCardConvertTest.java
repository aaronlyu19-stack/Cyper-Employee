package cn.caijiajia.channelcore.test.conver.card;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendTrailLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserInfoWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.difference.zhongan.conver.card.ZhonganBindCardConvert;
import cn.caijiajia.channelcore.difference.zhongan.entity.webvo.card.ZhonganBindCardRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.BindCardResponse;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.vcode.IVcodeService;
import cn.caijiajia.channelcore.test.PowerMockBaseTest;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import static cn.caijiajia.channelcore.enums.RespSystemCode.STATUS_S;
import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.when;

public class ZhonganBindCardConvertTest extends PowerMockBaseTest {

    @InjectMocks
    private ZhonganBindCardConvert zhonganBindCardConvert;

    @Mock
    private ILendBasicService lendBasicService;
    @Mock
    private UserApplyWrapMapper userApplyWrapMapper;
    @Mock
    private IVcodeService vcodeService;
    @Mock
    private UserInfoWrapMapper userInfoWrapMapper;
    @Mock
    private LendTrailLogWrapMapper lendTrailLogWrapMapper;

    @Test
    public void convertorToRequest() throws Exception{
        HttpReqContextLocal.creation();
        UserApply userApply = new UserApply() ;
        when(userApplyWrapMapper, "getUserApplyPassByCuid", any(),any()).thenReturn(userApply);

//        Vcode vcode = new Vcode();
//        when(vcodeService, "getLastSeqNo", any(),any()).thenReturn(vcode);
        UserInfo userInfo = new UserInfo() ;
        userInfo.setName("dwdw");
        when(userInfoWrapMapper, "queryByUidAndChannel", any(),any()).thenReturn(userInfo);

        zhonganBindCardConvert.convertorToRequest(JSONObject.parseObject("{\"bankCode\":\"ABC\",\"apiName\":\"bindCardOTP\",\"channelNo\":\"DL-ZAXD001\",\"mobile\":\"1879***29\",\"cardType\":\"DEBIT_CARD\",\"reqNo\":\"f76d808b-2f0f-4fd2-95de-365dde608d62\",\"certiType\":\"I\",\"bankName\":\"农业银行\",\"cardNo\":\"6228***70\",\"outerOtpApplyNo\":\"HB202205261648411960376664\",\"cardUse\":\"WITHDRAW_AND_REPAY\",\"reqDate\":\"2022-05-26 16:48:41\",\"outerCreditApplyNo\":\"HB202205131813450070175882\",\"name\":\"汪建海\",\"certiNo\":\"5201***10\",\"applyTime\":\"2022-05-26 16:48:41\",\"thirdUserNo\":\"DLJD_DL-ZAXD001_144221190\"}"));
    }

    @Test
    public void convertToDto() {
        HttpReqContextLocal.creation();
        ZhonganBindCardRequest zhonganBindCardRequest=new ZhonganBindCardRequest();
        HttpReqContextLocal.getArgs().put("zhonganBindCardRequest",zhonganBindCardRequest);
        BindCardResponse bindCardResponse =new BindCardResponse();

       zhonganBindCardConvert.convertToDto(bindCardResponse);
    }

    @Test
    public void convertToDto01() {
        HttpReqContextLocal.creation();
        ZhonganBindCardRequest zhonganBindCardRequest=new ZhonganBindCardRequest();
        HttpReqContextLocal.getArgs().put("zhonganBindCardRequest",zhonganBindCardRequest);
        BindCardResponse bindCardResponse =new BindCardResponse();
        bindCardResponse.setResult(STATUS_S.getCode());
        zhonganBindCardConvert.convertToDto(bindCardResponse);
    }
}