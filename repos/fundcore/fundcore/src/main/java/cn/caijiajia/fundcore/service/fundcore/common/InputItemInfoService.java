package cn.caijiajia.fundcore.service.fundcore.common;


import cn.caijiajia.decisionflow.common.req.InputItemReq;
import cn.caijiajia.fundcore.enums.InputItemSupportEnum;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
@Slf4j
public class InputItemInfoService {
    @Autowired
    private InputItemReqResolverService inputItemReqResolverService;

    public Map<String, Object> queryInputItemInfo(String bank, List<InputItemReq> inputItemReqs) {
        Map<String, Object> resultPrams = Maps.newHashMap();
        try {
            for (InputItemReq inputItemReq : inputItemReqs) {
                InputItemSupportEnum supportEnum = InputItemSupportEnum.findInputItem(inputItemReq.getItemKey());
                if (!resultPrams.containsKey(inputItemReq.getItemKey())) {
                    resultPrams.putAll(inputItemReqResolverService.resolver(bank, inputItemReq, supportEnum));
                }
            }
        } catch (Exception e) {
            log.warn("查询输入项异常, 请求参数:{}", JSONObject.toJSON(inputItemReqs), e);
        }
        return resultPrams;
    }
}
