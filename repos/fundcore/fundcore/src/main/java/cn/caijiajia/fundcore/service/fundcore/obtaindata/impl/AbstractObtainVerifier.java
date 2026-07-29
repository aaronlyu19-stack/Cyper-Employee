package cn.caijiajia.fundcore.service.fundcore.obtaindata.impl;

import com.alibaba.fastjson.JSONObject;
import org.apache.commons.lang3.StringUtils;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public abstract class AbstractObtainVerifier implements ObtainDateVerifier {
    public volatile Map<String,VerifierNode> verifyMap=new HashMap <>();
    public volatile Map<String,Set<String> > quicklyCompareCache=new HashMap <>();

    public AbstractObtainVerifier(JSONObject verifier){
        analysisExpression(verifier);
    }

    @Override
    public String verifyNotThrowException(JSONObject value) {
        Set <String> strings = value.keySet();
        for (String key : strings) {
            if(verifyMap.containsKey(key)){
                String verify = verifyMap.get(key).verify(value.get(key));
                if(StringUtils.isNotBlank(verify)){
                    return verify;
                }
            }
        }
        return null;
    }

    private void analysisExpression(JSONObject verifier){
        Map<String,VerifierNode> verifyMap=new HashMap <>();
        Map<String,Set<String> > quicklyCompareCache=new HashMap <>();
        Set <String> strings = verifier.keySet();
        for (String key : strings) {
            Set<String> expressList = (Set)verifier.get(key);
            verifyMap.put(key,analysisExpression(expressList));
            quicklyCompareCache.put(key,expressList);
        }
        exchange(verifyMap,quicklyCompareCache);
    }

    protected ArrayVerifierNode analysisExpression(Set<String> expressList){
        ArrayVerifierNode arrayVerifierNode = new ArrayVerifierNode();
        expressList.forEach(value->{
            arrayVerifierNode.addNode(analysisExpression(value));

        });
        return arrayVerifierNode;
    }

    @Override
    public ObtainDateVerifier exchangeVerifier(JSONObject verifier) {
        Set <String> strings = verifier.keySet();
        for (String key : strings) {
            Set set = (Set) verifier.get(key);
            if(!set.equals(quicklyCompareCache.get(key))){
                analysisExpression(verifier);
                break;
            }
        }
        return this;
    }

    abstract  protected  VerifierNode analysisExpression(String express);

    private synchronized void exchange(Map<String,VerifierNode> verifyMap,Map<String,Set<String> > quicklyCompareCache){
        this.verifyMap=verifyMap;
        this.quicklyCompareCache=quicklyCompareCache;
    }



}
