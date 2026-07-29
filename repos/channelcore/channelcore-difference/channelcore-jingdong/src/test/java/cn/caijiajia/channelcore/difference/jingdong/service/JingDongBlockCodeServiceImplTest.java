package cn.caijiajia.channelcore.difference.jingdong.service;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.difference.jingdong.entity.JingdongBizInfo;
import cn.caijiajia.channelcore.difference.jingdong.entity.mqdto.JingdongLimitChangeNotifyBo;
import cn.caijiajia.channelcore.difference.jingdong.entity.webvo.JingdongResponseBody;
import cn.caijiajia.channelcore.difference.jingdong.enums.RespJingdongSysCode;
import cn.caijiajia.channelcore.entity.mqdto.BlockCodeRabbitMqRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditResponse;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.common.credit.impl.CreditQueryServiceImpl;
import cn.caijiajia.channelcore.service.consts.CreditStatusEnum;
import cn.caijiajia.channelcore.service.dict.ApiDictService;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.channelcoreapi.domain.riskaccount.RiskAccountBlockCodeBO;
import cn.caijiajia.channelcoreapi.service.riskaccount.RiskAccountService;
import org.apache.commons.lang3.StringUtils;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 京东风控服务测试类
 *
 * @author wuxiaoxing
 * @date 2023/12/12 19:23
 */
public class JingDongBlockCodeServiceImplTest {

    @InjectMocks
    private JingDongBlockCodeServiceImpl jingDongBlockCodeService;

    @Mock
    private UserApplyWrapMapper userApplyWrapMapper;

    @Mock
    private CreditQueryServiceImpl creditQueryService;

    @Mock
    private CommonService commonService;

    @Mock
    private ApiDictService apiDictService;

    @Mock
    private RiskAccountService riskAccountService;


    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void channel() {
    }

    @Test
    public void blockCodeNotify() {
        UserApply userApply = new UserApply();
        userApply.setStatus(CreditStatusEnum.ACCEPTED.name());
        userApply.setCreditLimit(1000);
        Mockito.when(userApplyWrapMapper.getUserApply(Mockito.anyString(), Mockito.anyString())).thenReturn(userApply);

        List<RiskAccountBlockCodeBO> blockCodeBOList = new ArrayList<>();
        blockCodeBOList.add(new RiskAccountBlockCodeBO().setBlockCode("code1"));
        blockCodeBOList.add(new RiskAccountBlockCodeBO().setBlockCode("code2"));
        Mockito.when(riskAccountService.queryRiskAccountBlockCodeList(Mockito.anyString())).thenReturn(blockCodeBOList);

        QueryCreditResponse queryCreditResponse = new QueryCreditResponse();
        queryCreditResponse.setApplyNo("applyNo");
        queryCreditResponse.setUserId("userId");
        List<Integer> loanTerm = new ArrayList<>();
        loanTerm.add(3);
        queryCreditResponse.setLoanTerm(loanTerm);
        queryCreditResponse.setLimit(2000);
        queryCreditResponse.setMaxAmount(3000);
        queryCreditResponse.setExpiryTime(new Date());
        Mockito.when(creditQueryService.creditQuery(Mockito.anyString(), Mockito.anyString())).thenReturn(queryCreditResponse);

        JingdongLimitChangeNotifyBo notify = JingdongLimitChangeNotifyBo.builder()
                .changeType(StringUtils.EMPTY)
                .applyNo("applyNo")
                .userId("userId")
                .supportPeriodBefore("term1,term2")
                .supportPeriodAfter("term1,term2")
                .totalAmountBefore(1000)
                .totalAmount(2000)
                .changeAmount(1000)
                .loanSurplusAmount(3000)
                .notifyType("FROZEN")
                .changeTime(DateUtil.convertSimpleTimeString(new Date()))
                .changeOperator("HB")
                .expiryTime(DateUtil.convertSimpleTimeString(queryCreditResponse.getExpiryTime()))
                .build();

        JingdongResponseBody notifOut = new JingdongResponseBody();
        notifOut.setBizInfo(new JingdongBizInfo());
        notifOut.getBizInfo().setBizCode(RespJingdongSysCode.SUCCESS.getCode());
        notifOut.getBizInfo().setBizMsg(RespJingdongSysCode.SUCCESS.getMsg());
        Mockito.when(commonService.egressPost(Mockito.anyString(), Mockito.anyString(), Mockito.any(), Mockito.any())).thenReturn(notifOut);

        BlockCodeRabbitMqRequest request = new BlockCodeRabbitMqRequest();
        request.setUid(String.valueOf(1));
        request.setOperateType("ADD");

        jingDongBlockCodeService.blockCodeNotify(request);
    }
}