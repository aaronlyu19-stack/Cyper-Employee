package cn.caijiajia.channelcore.difference.skzx.conver.card;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.BindCardWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendTrailLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.RepayTrailLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendTrailLog;
import cn.caijiajia.channelcore.dal.mybatis.model.RepayTrailLog;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.Vcode;
import cn.caijiajia.channelcore.difference.skzx.PowerMockBaseTest;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.BindCardResponse;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.enums.SystemChannel;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.common.vcode.IVcodeService;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.when;

/**
 * <pre>
 *
 * </pre>
 * Created by wangtaotao on 2022/12/29.
 */
public class SkzxBindCardConvertorTest extends PowerMockBaseTest {

    @InjectMocks
    private SkzxBindCardConvertor skzxBindCardConvertor;
    @Mock
    private UserApplyWrapMapper userApplyWrapMapper;
    @Mock
    private IVcodeService vcodeService;
    @Mock
    private LendTrailLogWrapMapper lendTrailLogWrapMapper;
    @Mock
    private RepayTrailLogWrapMapper repayTrailLogWrapMapper;
    @Mock
    private BindCardWrapMapper bindCardWrapMapper;

    @Test
    public void test() throws Exception {
        HttpReqContextLocal.creation();
        ParameterThreadLocal.setRequestChannel(SystemChannel.SKZX.getChannel());
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, SystemChannel.SKZX.getChannel());
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTEKEY, SystemChannel.SKZX.getChannel());
        when(userApplyWrapMapper, "getUserApplyPassByCuid", any(), any()).thenReturn(new UserApply());
        final Vcode vcode = new Vcode();
        vcode.setCreatedAt(DateUtil.getStartOfToday());
        when(vcodeService, "getLastSeqNo", any(), any()).thenReturn(vcode);
        when(bindCardWrapMapper, "queryByCuidAndChannelAndCardNoAndAssetBank", any(), any(), any(), any()).thenReturn(null);
        LendTrailLog lendTrailLog = new LendTrailLog();
        lendTrailLog.setCuid("12cdw1xsds1111");
        when(lendTrailLogWrapMapper, "getLendTrailLogBySerialAndChannelLatest", any(), any()).thenReturn(lendTrailLog);
        RepayTrailLog repayTrailLog = new RepayTrailLog();
        repayTrailLog.setCuid("12cdw1xsds1111");
        when(repayTrailLogWrapMapper, "getRepayTrailLogBySerialAndChannelLatest", any(), any()).thenReturn(repayTrailLog);
        skzxBindCardConvertor.convertorToRequest(JSONObject.parseObject("{\n" +
                "    \"userId\":\"12cdw1xsds1111\",\n" +
                "    \"certificationApplyNo\":\"{% mock 'guid' %}\",\n" +
                "    \"bankCode\":\"0003\",\n" +
                "    \"idCardNo\":\"420101198202124623\",\n" +
                "    \"userMobile\":\"18266768899\",\n" +
                "    \"userName\":\"孔晨涛\",\n" +
                "    \"bankCardNo\":\"6222022005001212438\",\n" +
                "    \"agreementTime\":\"20221223155101\",\n" +
                "    \"method\":\"applyCertification\"\n" +
                "}"));
        skzxBindCardConvertor.convertorToRequest(JSONObject.parseObject("{\n" +
                "    \"userId\":\"12cdw1xsds1111\",\n" +
                "    \"certificationApplyNo\":\"{% mock 'guid' %}\",\n" +
                "    \"bankCode\":\"0003\",\n" +
                "    \"idCardNo\":\"420101198202124623\",\n" +
                "    \"userMobile\":\"18266768899\",\n" +
                "    \"userName\":\"孔晨涛\",\n" +
                "    \"bankCardNo\":\"6222022005001212438\",\n" +
                "    \"agreementTime\":\"20221223155101\",\n" +
                "    \"method\":\"applyCertification\",\n" +
                "    \"certificationCode\":\"LEND_bedbc1a1-d1a8-479b-aed7-9222d5d95aac11\"\n" +
                "}"));
        skzxBindCardConvertor.convertorToRequest(JSONObject.parseObject("{\n" +
                "    \"userId\":\"12cdw1xsds1111\",\n" +
                "    \"certificationApplyNo\":\"{% mock 'guid' %}\",\n" +
                "    \"bankCode\":\"0003\",\n" +
                "    \"idCardNo\":\"420101198202124623\",\n" +
                "    \"userMobile\":\"18266768899\",\n" +
                "    \"userName\":\"孔晨涛\",\n" +
                "    \"bankCardNo\":\"6222022005001212438\",\n" +
                "    \"agreementTime\":\"20221223155101\",\n" +
                "    \"method\":\"applyCertification\",\n" +
                "    \"certificationCode\":\"REPAY_bedbc1a1-d1a8-479b-aed7-9222d5d95aac11\"\n" +
                "}"));

        BindCardResponse response = new BindCardResponse();
        response.setResult(RespChannelCoreCode.STATUS_S.getCode());
        skzxBindCardConvertor.convertToDto(response);

        //公共异常处理
        skzxBindCardConvertor.exceptionConvert(new ServiceException());
        skzxBindCardConvertor.exceptionConvert(new BizException());

    }
}