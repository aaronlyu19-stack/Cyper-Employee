package cn.caijiajia.hbloandeal.util.decision;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.loanutil.enums.DecisionReturnTypeEnum;
import cn.caijiajia.loanutil.enums.DecisionRouteEnum;
import cn.caijiajia.loanutil.enums.DecisionTypeEnum;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Component;

import javax.annotation.Nullable;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

/**
 * DecisionRoute - DecisionRoute
 *
 * @author: huang_jiangling
 * @date: 2019-08-27
 **/
@Component
public class DecisionRoute implements ApplicationContextAware {
    private static Logger logger = LoggerFactory.getLogger(DecisionRoute.class);


    private ApplicationContext applicationContext;

    public DecisionRoute() {
    }

    public String getDecisionResult(Map<String, Object> map, JSONObject jsonObject) {
        this.putCommonParams(map);
        if (this.check(map, jsonObject)) {
            String bank = this.getDecisionResultByRecursion(map, jsonObject);
            if (bank == null) {
                logger.warn("loan-util.util.DecisionRoute.getDecisionResult: 默认节点出错");
                throw new CjjClientException(1002, "默认节点出错");
            } else {
                return bank;
            }
        } else {
            logger.warn("loan-util.util.DecisionRoute.getDecisionResult: 根决策节点出错");
            throw new CjjClientException(1001, "根节点出错");
        }
    }

    private void putCommonParams(Map<String, Object> map) {
        map.put("os", ParameterThreadLocal.getOs());
        map.put("iv", ParameterThreadLocal.getIv());
        if (null == map.get("cjjId")) {
            map.put("cjjId", ParameterThreadLocal.getCjjId());
        }

        if (null == map.get("uid")) {
            map.put("uid", ParameterThreadLocal.getUid());
        }

        if (null == map.get("hourOfDay")) {
            map.put("hourOfDay", (new DateTime()).getHourOfDay());
        }

    }

    private String getDecisionResultByRecursion(Map<String, Object> map, JSONObject jsonObject) {
        if (jsonObject.get(DecisionRouteEnum.CHILDREN.getValue()) != null) {
            List<JSONObject> children = (List) jsonObject.get(DecisionRouteEnum.CHILDREN.getValue());
            Collections.sort(children, new Comparator<JSONObject>() {
                public int compare(JSONObject o1, JSONObject o2) {
                    return o1.getInteger(DecisionRouteEnum.SORT_FLAG.getValue()) - o2.getInteger(DecisionRouteEnum.SORT_FLAG.getValue());
                }
            });
            if (children.size() <= 0 && jsonObject.getBoolean(DecisionRouteEnum.LEAF.getValue())) {
                return StringUtils.isNotEmpty(jsonObject.getString(DecisionRouteEnum.VALUE_PROCESS.getValue())) ? this.processReturnValue(map, jsonObject.getString(DecisionRouteEnum.VALUE_PROCESS.getValue()), jsonObject) : jsonObject.getString(DecisionRouteEnum.VALUE.getValue());
            } else {
                for (int i = 0; i < children.size(); ++i) {
                    if (this.check(map, (JSONObject) children.get(i))) {
                        String bank = this.getDecisionResultByRecursion(map, (JSONObject) children.get(i));
                        if (bank != null) {
                            return bank;
                        }
                    }
                }

                return null;
            }
        } else {
            logger.error("loan-util.util.DecisionRoute.getDecisionResult: children不能为null");
            return null;
        }
    }

    private String processReturnValue(Map<String, Object> map, String value, JSONObject jsonObject) {
        try {
            ReturnProcessUtil returnProcessUtil = applicationContext.getBean(DecisionReturnTypeEnum.valueOf(value).getValue(), ReturnProcessUtil.class);
            return returnProcessUtil.getResult(map, jsonObject);
        } catch (Exception var6) {
            logger.error("loan-util.util.DecisionRoute.processReturnValue: type出错", var6);
            return "";
        }
    }

    private boolean check(Map<String, Object> map, JSONObject jsonObject) {
        if (map != null && jsonObject != null) {
            String type = jsonObject.getString(DecisionRouteEnum.TYPE.getValue());
            try {
                DecisionTypeUtil typeUtilImpl = applicationContext.getBean(DecisionTypeEnum.valueOf(type).getValue(), DecisionTypeUtil.class);
                return typeUtilImpl.getResult(map, jsonObject);
            } catch (Exception var6) {
                logger.error("loan-util.util.DecisionRoute.getDecisionResult: type出错", var6);
                return false;
            }
        } else {
            return false;
        }
    }

    @Override
    public void setApplicationContext(@Nullable ApplicationContext applicationContext) {
        this.applicationContext = applicationContext;
    }
}

