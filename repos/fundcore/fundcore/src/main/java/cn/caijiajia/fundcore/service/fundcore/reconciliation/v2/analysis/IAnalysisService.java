package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis;

import com.alibaba.fastjson.JSONObject;

import java.util.List;

/**
 * 对账文件内容解析
 *
 * @Author wangjingyuan
 * @Date 2019-07-03 15:23
 * @Version 1.0
 **/
public interface IAnalysisService {


    List<JSONObject> parseFile(String fileStr, String type);
}
