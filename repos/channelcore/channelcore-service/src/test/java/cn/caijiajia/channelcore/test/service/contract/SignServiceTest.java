package cn.caijiajia.channelcore.test.service.contract;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendOrderExtWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendOrderWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.BindCard;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrderExt;
import cn.caijiajia.channelcore.integration.http.feign.esign.EsignFeignClient;
import cn.caijiajia.channelcore.integration.http.feign.loancore.LoanCoreDelegator;
import cn.caijiajia.channelcore.service.common.contract.impl.SignServiceImpl;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.test.PowerMockBaseTest;
import cn.caijiajia.esign.common.bo.SnapshotResponse;
import cn.sunline.feignclient.model.tnq.bill.LoanInfoNewItemFeignV2;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.gson.reflect.TypeToken;
import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.ArrayList;
import java.util.List;

import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.when;

/**
 * <pre>
 *
 * </pre>
 * Created by wangtaotao on 2022/10/17.
 */
@Ignore
public class SignServiceTest extends PowerMockBaseTest {

    @InjectMocks
    private SignServiceImpl signService;
    @Mock
    private LendOrderWrapMapper lendOrderWrapMapper;
    @Mock
    private LendOrderExtWrapMapper lendOrderExtWrapMapper;
    @Mock
    private ConfigsUtil configsUtil;
    @Mock
    private LoanCoreDelegator loanCoreDelegator;
    @Mock
    private EsignFeignClient esignFeignClient;

    @Before
    public void init(){
        JSONObject channelParam=new JSONObject();
        String accessType="MOBILE";
        channelParam.put("accessTypeList", Lists.newArrayList(accessType));
        channelParam.put("businessType","API_ASSET");
        channelParam.put("sceneCodes",Lists.newArrayList("APPLY_STEP","LOAN_STEP","BINDCARD_STEP"));

        BindCard bindCard=new BindCard();
        List<BindCard> bindCards =new ArrayList<>();
        bindCards.add(bindCard);
        try {
            when(configsUtil,"getChannelParam",any()).thenReturn(channelParam);
            when(configsUtil,"getChannelBusinessType",any()).thenReturn("API_ASSET");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Test
    public void getSceneSignsTest() throws Exception {
        String uid = "44cfb271-020c-4c49-9803-96a01a1cff59";
        String orderNo = "AS202207061000065";
        LendOrder lendOrder = new LendOrder();
        lendOrder.setUid(uid);
        when(lendOrderWrapMapper,"queryByOrderNoAndChannel",any(),any()).thenReturn(lendOrder);
        LendOrderExt lendOrderExt = new LendOrderExt();
        lendOrderExt.setBank("JDJR");
        when(lendOrderExtWrapMapper,"queryExtByOrderNo",any()).thenReturn(lendOrderExt);
        LoanInfoNewItemFeignV2 loanInfoNewItem = new LoanInfoNewItemFeignV2();
        loanInfoNewItem.setBank("JDJR");
        when(loanCoreDelegator,"tnqBill",uid,orderNo,false).thenReturn(loanInfoNewItem);
        final String json = super.loanCaseJson("contract", "VivoEsignMock.json");
        List<SnapshotResponse> snapshotResponses =  super.parseObject(json, new TypeToken<List<SnapshotResponse>>(){});
        when(esignFeignClient,"snapshotsByScene",any(),any(),any(),any(),any(),any(),any()).thenReturn(snapshotResponses);
        signService.getSceneSigns("VIVO", orderNo);
    }
}
