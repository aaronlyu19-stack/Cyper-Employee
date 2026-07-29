package cn.caijiajia.payment.util;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.loanutil.enums.DecisionRouteEnum;
import cn.caijiajia.loanutil.enums.DecisionTypeEnum;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.payment.Application;
import cn.caijiajia.payment.util.decisionroute.DecisionRoute;
import com.alibaba.fastjson.JSONObject;
import org.junit.Assert;
import org.junit.Ignore;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import java.util.HashMap;

@Ignore
@SpringBootTest(classes = Application.class,properties = {"application-local.properties","application.properties"})
@RunWith(SpringRunner.class)
public class DecisionRouteTest {
    private static Logger logger = LoggerFactory.getLogger(DecisionRoute.class);
    @Autowired
    private DecisionRoute decisionRoute;

    @Test
    public void getDecisionResultTest(){
        HashMap<String,Object> map = new HashMap<>();
        map.put("os", "os");
        map.put("iv", "iv");
        try {
            decisionRoute.getDecisionResult(map,new JSONObject());
        }catch (Exception e){
            logger.info("异常");
        }

        JSONObject jsonObject = new JSONObject();
        jsonObject.put(DecisionRouteEnum.TYPE.getValue(), DecisionTypeEnum.ALL_IMPL.getValue());
        try {
            decisionRoute.getDecisionResult(map,jsonObject);
        }catch (Exception e){
            logger.info("异常");
        }
    }

}
