package cn.caijiajia.hbloandeal.service.lendv2.component.transfer;

import cn.caijiajia.hbloandeal.lend.v2.common.TryLendV2Info;
import cn.caijiajia.hbloandeal.lend.v2.trialscheme.TrialSchemeV2Resp;
import cn.caijiajia.hbloandeal.lend.v2.trialscheme.TrialSchemeV2RespForClient;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;

import java.util.Map;

/**
 * TrialSchemeV2Resp2TrialSchemeV2RespForClientTransfer - TrialSchemeV2Resp->TrialSchemeV2RespForClient
 * <p>
 * TrialSchemeV2Resp中包含/tryLend接口中的响应对象：TryLendV2Info
 * 但是客户端，需要将该参数拍平，将拍平的参数都放置到试算接口的响应中；
 * 该类的作用在于将TryLendV2Info中的属性都作为第一层级，放置到响应对象中；
 *
 * @author: huang_jiangling
 * @date: 2019/11/28
 **/
public class TrialSchemeV2Resp2TrialSchemeV2RespForClientTransfer implements Transfer<TrialSchemeV2Resp, TrialSchemeV2RespForClient> {

    @Override
    public TrialSchemeV2RespForClient transfer(TrialSchemeV2Resp trialSchemeV2Resp) {
        TryLendV2Info tryLendV2Info = trialSchemeV2Resp.getTryLendV2Info();

        Map<String, Object> tryLendV2InfoMap = JSON.parseObject(JSON.toJSONString(tryLendV2Info), new TypeReference<Map<String, Object>>() {
        });

        Map<String, Object> trialSchemeV2RespMap = JSON.parseObject(JSON.toJSONString(trialSchemeV2Resp), new TypeReference<Map<String, Object>>() {
        });

        trialSchemeV2RespMap.remove("tryLendV2Info");
        trialSchemeV2RespMap.putAll(tryLendV2InfoMap);
        return JSON.parseObject(JSON.toJSONString(trialSchemeV2RespMap), TrialSchemeV2RespForClient.class);
    }
}
