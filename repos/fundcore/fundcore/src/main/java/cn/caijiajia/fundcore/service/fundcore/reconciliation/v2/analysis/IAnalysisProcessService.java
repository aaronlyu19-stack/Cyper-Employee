package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis;

import com.alibaba.fastjson.JSONObject;

public interface IAnalysisProcessService extends IAnalysisService{
    void process(JSONObject jsonObject);
}
