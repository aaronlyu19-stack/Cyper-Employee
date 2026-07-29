package cn.caijiajia.channelcore.difference.bairong.conver.card;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.BindCardWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendTrailLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.RepayTrailLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.BindCard;
import cn.caijiajia.channelcore.dal.mybatis.model.LendTrailLog;
import cn.caijiajia.channelcore.dal.mybatis.model.RepayTrailLog;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.difference.bairong.PowerMockBaseTest;
import cn.caijiajia.channelcore.difference.bairong.entity.webvo.BairongOutDTO;
import cn.caijiajia.channelcore.difference.bairong.enums.RespBairongSysCode;
import cn.caijiajia.channelcore.difference.bairong.service.BairongCreditQueryService;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.BindCardResponse;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.exception.TerminationException;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.vcode.IVcodeService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.CardSignStatusEnum;
import cn.caijiajia.channelcore.utils.DateUtil;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;

import java.util.Date;

import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.when;

public class BairongBindCardConvertTest extends PowerMockBaseTest {

    @InjectMocks
    private BaiRongBindCardConvert bairongBindCardConvert;
    @Mock
    private ConfigsUtil configsUtil;
    @Mock
    private IVcodeService vcodeService;
    @Mock
    private UserApplyWrapMapper userApplyWrapMapper;
    @Mock
    private LendTrailLogWrapMapper lendTrailLogWrapMapper;
    @Mock
    private BindCardWrapMapper bindCardWrapMapper;
    @Mock
    private BairongCreditQueryService bairongCreditQueryService;
    @Mock
    private RepayTrailLogWrapMapper repayTrailLogWrapMapper;
    @Test
    public void test() throws Exception {
        RepayTrailLog repayTrailLog = new RepayTrailLog();
        Mockito.when(repayTrailLogWrapMapper.getRepayTrailLogByCuidAndChannelLatest(Mockito.anyString(), Mockito.anyString()))
                        .thenReturn(repayTrailLog);
        Mockito.when(bairongCreditQueryService.queryAgentIdByLawId(Mockito.anyString()))
                .thenReturn(null);

        Mockito.when(bindCardWrapMapper.queryByCuidAndChannelAndCardNoAndAssetBank(Mockito.anyString(), Mockito.anyString(), Mockito.anyString(), Mockito.anyString()))
                .thenAnswer(e->{
                    BindCard bindCard = new BindCard();
                    bindCard.setSignStatus(CardSignStatusEnum.Y.name());
                    bindCard.setUpdatedAt(DateUtil.getDateAddN(new Date(),-1));
                    return bindCard;
                })
                .thenAnswer(e->{
                    BindCard bindCard = new BindCard();
                    bindCard.setSignStatus(CardSignStatusEnum.N.name());
                    bindCard.setUpdatedAt(DateUtil.getDateAddN(new Date(),-1));
                    return bindCard;
                });
        HttpReqContextLocal.creation();
        when(vcodeService, "getLastSeqNo", any(), any()).thenReturn(null);
        when(userApplyWrapMapper, "getUserApplyBySerial", any(), any()).thenReturn(new UserApply());
        when(lendTrailLogWrapMapper, "getLendTrailLogByCuidAndChannelLatest", any(), any()).thenReturn(new LendTrailLog());

        JSONObject jsonObject = JSONObject.parseObject("{\"applyId\":2011665470,\"phone\":\"138825655222\",\"bankCardNum\":\"6217256633252266\",\"name\":\"罗全福\",\"cid\":\"5202***18\"} ");
        jsonObject.put("stage", 2);
        bairongBindCardConvert.convertorToRequest(jsonObject);
        bairongBindCardConvert.convertToDto(JSONObject.parseObject(
                "{\"bizContent\":\"{\\\"data\\\":{\\\"isBankSendDynamic\\\":true},\\\"errorMsg\\\":\\\"成功\\\",\\\"resultCode\\\":\\\"000000\\\"}\",\"encryptType\":\"AES\",\"errorMsg\":\"提交成功\",\"respCode\":\"0000\",\"respDateTime\":\"20220322 143143\"}"
                , BindCardResponse.class));

        //公共异常处理
        bairongBindCardConvert.exceptionConvert(new ServiceException("1111"));
        bairongBindCardConvert.exceptionConvert(new BizException());
        bairongBindCardConvert.exceptionConvert(new TerminationException(BairongOutDTO.builder()
                .code(RespBairongSysCode.ERROR_API.getCode())
                .msg("error")
                .build()));

    }


}
