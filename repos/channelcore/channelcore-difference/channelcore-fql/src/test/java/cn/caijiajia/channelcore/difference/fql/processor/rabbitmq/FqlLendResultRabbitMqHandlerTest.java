package cn.caijiajia.channelcore.difference.fql.processor.rabbitmq;

import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendOrderExtWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrderExt;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.difference.fql.processor.rabbitmq.FqlLendResultRabbitMqHandler;
import cn.caijiajia.channelcore.entity.mqdto.LendResultRabbitMqRequest;
import cn.caijiajia.channelcore.service.common.bizflow.BizFlowExeService;
import cn.caijiajia.channelcore.service.common.user.IUserService;
import com.alibaba.fastjson.JSONObject;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

/**
 * @author wuxiaoxing
 * @date 2023/2/15 14:20
 */
public class FqlLendResultRabbitMqHandlerTest {

    @InjectMocks
    private FqlLendResultRabbitMqHandler lendResultRabbitMqHandler;

    @Mock
    private IUserService userService;

    @Mock
    private LendOrderExtWrapMapper lendOrderExtWrapMapper;

    @Mock
    private BizFlowExeService bizFlowExeService;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void handle() {
        LendResultRabbitMqRequest request = JSONObject.parseObject("{\"applyTime\":1669882454513,\"assetType\":\"HEAVY_ASSET\",\"auditedOvertime\":false,\"availableLimit\":200000,\"bizType\":\"FLASH_PAY\",\"dlLend\":false,\"extField\":{\"seqNo\":\"221201bznuc1725833741343873592959\",\"channelType\":\"ALIPAY\",\"sourceAppId\":\"P00094A001\",\"couponId\":\"\",\"merchantCategoryType\":\"6301\",\"tradeDesc\":\"1|1|商诚融资担保有限公司%10036595%02%11%123456789012345%6301%1#1#商品1^CNY44.67^1|\",\"cardNo\":\"6236431685001303701\",\"sourcePlatformId\":\"P00094\",\"bindCardNo\":\"6236431685001303701\",\"merchantName\":\"商诚融资担保有限公司\",\"occupationDesc\":\"社会生产服务和生活服务人员\",\"merchantId\":\"10036595\",\"merchantCertId\":\"123456789012345\",\"cardAfterFour\":\"3701\",\"goodsName\":\"商品1\",\"merchantType\":\"6301\",\"leFlowBizSerial\":\"221201bznuc1725833741343873592959\",\"institutionId\":\"Z2007933000010\",\"leFlowIdentifier\":\"LE_BF_LEND_APPLY-DCP\",\"tradeDate\":\"20221201\",\"checkDate\":\"20221201\",\"lendRecordBizSerial\":\"221201bznuc1725833741343873592959\",\"merchantCertType\":\"11\",\"tradeAmount\":44.67,\"tradeTime\":\"161414\",\"occupationCode\":\"04\",\"combAcctNo\":\"f72fe744-c356-4ea9-a0c7-0c79a17fe161\",\"fundOrderNo\":\"2212015869220110203801844\",\"messageCode\":\"30001001\"},\"failedReason\":\"风控审核拒绝：HXH10001|HXH10007|HXH10023|HXH10026|HXH10043\",\"firstOrderNo\":\"EP202212011151832\",\"lendAmount\":4467,\"lendAmountByYuan\":\"44.67\",\"lendResultTime\":1669882455678,\"lendSource\":\"STAGESTORE\",\"lendStatus\":\"rejected\",\"lendTime\":1669882454513,\"mq_request_id\":\"e9cc0518-0f9e-4a74-93ea-1269b60b58b7\",\"orderNo\":\"EP202212011151832\",\"orderType\":\"NORMAL\",\"stage\":1,\"uid\":\"f72fe744-c356-4ea9-a0c7-0c79a17fe161\"}",
                LendResultRabbitMqRequest.class);

        Mockito.when(userService.queryByUid(Mockito.anyString())).thenReturn(new UserInfo());
        Mockito.when(lendOrderExtWrapMapper.queryExtByOrderNo(Mockito.anyString())).thenReturn(new LendOrderExt());
        Mockito.when(bizFlowExeService.callBackBizFlow(Mockito.anyString(), Mockito.any())).thenReturn(new BizflowResp());

        lendResultRabbitMqHandler.verifyParameter(request);
        lendResultRabbitMqHandler.handle(request);
        lendResultRabbitMqHandler.convertToDo(request);
        lendResultRabbitMqHandler.convertToDto(request);
    }
}