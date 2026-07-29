package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis;

import cn.caijiajia.framework.exceptions.CjjException;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
public class OrderIAnalysisProcessWarp implements IAnalysisProcessService {


    private IAnalysisProcessService iAnalysisProcessService;

    private Boolean uncheck = false;

    @Override
    public void process(JSONObject jsonObject) {
        try {
            iAnalysisProcessService.process(jsonObject);
        } catch (CjjException e) {
            if (e.getCause() == null && uncheck) {
                log.warn("分期处理失败 分期数据={}", jsonObject.toJSONString());
            } else {
                throw e;
            }
        }
    }

    @Override
    public List<JSONObject> parseFile(String fileStr, String type) {
        return iAnalysisProcessService.parseFile(fileStr, type);
    }

    public IAnalysisProcessService warp(IAnalysisProcessService iAnalysisProcessService, boolean uncheck) {
        if (!(iAnalysisProcessService instanceof OrderIAnalysisProcessWarp)) {
            OrderIAnalysisProcessWarp orderIAnalysisProcessWarp = new OrderIAnalysisProcessWarp();
            orderIAnalysisProcessWarp.uncheck = uncheck;
            orderIAnalysisProcessWarp.iAnalysisProcessService = iAnalysisProcessService;
            return orderIAnalysisProcessWarp;
        } else {
            return iAnalysisProcessService;
        }
    }
}
