package cn.caijiajia.channelcore.difference.tcfq.service.credit;

import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyLog;
import cn.caijiajia.channelcore.difference.tcfq.PowerMockBaseTest;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.integration.http.feign.riskbizcore.RiskBizCoreDelegator;
import cn.caijiajia.channelcore.service.bo.account.UserApiAccountOutBo;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.CreditStatusEnum;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.Date;

import static org.junit.Assert.*;
import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.when;

/**
 * <pre>
 *
 * </pre>
 * Created by wangtaotao on 2022/12/1.
 */
public class CreditApplyNotifyServiceImplTest extends PowerMockBaseTest {

    @InjectMocks
    private CreditApplyNotifyServiceImpl service;
    @Mock
    private ConfigsUtil configsUtil;
    @Mock
    private CommonService commonService;
    @Mock
    private RiskBizCoreDelegator riskBizCoreDelegator;

    @Test
    public void test() throws Exception {
        JSONObject channelParam = new JSONObject();
        final JSONArray array = new JSONArray();
        array.add(2);
        channelParam.put("stageList", array);
        when(configsUtil,"getChannelParam",any()).thenReturn(channelParam);
        when(riskBizCoreDelegator,"riskAvailablePeriod",any(),any(),any()).thenReturn(Lists.newArrayList(2,3));
        service.channel();
        service.serviceId();
        final UserApply userApply = new UserApply();
        userApply.setUpdatedAt(new Date());
        service.notify(CreditStatusEnum.ACCEPTED.name(), new UserApiAccountOutBo(),userApply , new UserApplyLog());
    }
}