package cn.caijiajia.channelcore.test.service;

import cn.caijiajia.channelcore.dal.mybatis.model.ExtendInfo;
import cn.caijiajia.channelcore.service.defaults.IExtendInfoService;
import cn.caijiajia.channelcore.test.BaseSpringTest;
import com.google.common.collect.Maps;
import org.apache.commons.compress.utils.Lists;
import org.junit.Ignore;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * <pre>
 *
 * </pre>
 * Created by wangtaotao on 2022/11/23.
 */
@Ignore
public class ExtendInfoServiceTest extends BaseSpringTest {

    @Autowired
    private IExtendInfoService extendInfoService;

    @Test
    public void saveExtendInfosTest() {
        Map<String, Object> param = Maps.newHashMap();
        param.put("lsb_live_detail_address","上海市浦东新区");
        param.put("device_imsi", UUID.randomUUID().toString());
        param.put("lbs_is_accord", "Y");
        param.put("register_date", "2022-10-30 18:44:23");
        param.put("history_apply_num", 10);

        String order = "223232323";
        String scene = "LEND";
        extendInfoService.saveExtendInfos("TCFQ", order, scene, param);
    }
}
