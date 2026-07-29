package cn.caijiajia.feecalculator.controller.jsonrpc;

import cn.caijiajia.feecalculator.common.v2.bo.BankStagePlan;
import com.googlecode.jsonrpc4j.JsonRpcMethod;
import com.googlecode.jsonrpc4j.JsonRpcService;

import java.util.List;
import java.util.Map;

/**
 * jsonrpc接口
 */
@JsonRpcService("/sparkling")
public interface SparklingRpc {

    @JsonRpcMethod("testJsonRpc")
    String testJsonRpc(String a);

    @JsonRpcMethod("fundCoreLendTrial")
    List<BankStagePlan> fundCoreLendTrial(Map<String,Object> map);

}
