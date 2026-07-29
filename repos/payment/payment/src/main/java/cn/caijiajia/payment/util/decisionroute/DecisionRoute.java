package cn.caijiajia.payment.util.decisionroute;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.loanutil.constant.ErrorResponseConstants;
import cn.caijiajia.loanutil.enums.DecisionReturnTypeEnum;
import cn.caijiajia.loanutil.enums.DecisionRouteEnum;
import cn.caijiajia.loanutil.enums.DecisionTypeEnum;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;
import java.util.Map;

/**
 * Created by jianghaibo on 16/11/9.
 */
@Component
public class DecisionRoute implements ApplicationContextAware {

    private static Logger logger = LoggerFactory.getLogger(DecisionRoute.class);
    private ApplicationContext applicationContext;

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        this.applicationContext = applicationContext;
    }

    public String getDecisionResult(Map<String, Object> map, JSONObject jsonObject) {
        putCommonParams(map);
        if (check(map, jsonObject)) {
            String bank = getDecisionResultByRecursion(map, jsonObject);
            if (bank == null) {
                throw new CjjServerException(ErrorResponseConstants.DEFAULT_POINT_ERROR_CODE, ErrorResponseConstants.DEFAULT_POINT_ERROR_MESSAGE);
            }
            return bank;
        }
        throw new CjjServerException(ErrorResponseConstants.ROOT_POINT_ERROR_CODE, ErrorResponseConstants.ROOT_POINT_ERROR_MESSAGE);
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
            map.put("hourOfDay", new DateTime().getHourOfDay());
        }

    }

    private String getDecisionResultByRecursion(Map<String, Object> map, JSONObject jsonObject) {
        if (jsonObject.get(DecisionRouteEnum.CHILDREN.getValue()) != null) {
            List<JSONObject> children = (List<JSONObject>) jsonObject.get(DecisionRouteEnum.CHILDREN.getValue());
            children.sort(Comparator.comparingInt(o -> o.getInteger(DecisionRouteEnum.SORT_FLAG.getValue())));
            if (children.size() > 0 || !jsonObject.getBoolean(DecisionRouteEnum.LEAF.getValue())) {
                for (int i = 0; i < children.size(); i++) {
                    if (check(map, children.get(i))) {
                        String bank = getDecisionResultByRecursion(map, children.get(i));
                        if (bank != null) {
                            return bank;
                        }
                    }
                }
            } else {
                if (StringUtils.isNotEmpty(jsonObject.getString(DecisionRouteEnum.VALUE_PROCESS.getValue()))) {
                    return processReturnValue(map, jsonObject.getString(DecisionRouteEnum.VALUE_PROCESS.getValue()), jsonObject);
                } else {
                    return jsonObject.getString(DecisionRouteEnum.VALUE.getValue());

                }
            }
            return null;
        }
        logger.error("loan-util.util.DecisionRoute.getDecisionResult: children不能为null");
        return null;
    }

    private String processReturnValue(Map<String, Object> map, String value, JSONObject jsonObject) {
        try {
            ReturnProcessUtil returnProcessUtil = (ReturnProcessUtil) applicationContext.getBean(DecisionReturnTypeEnum.valueOf(value).getValue());
            return returnProcessUtil.getResult(map, jsonObject);
        } catch (Exception e) {
            logger.error("loan-util.util.DecisionRoute.processReturnValue: type出错", e);
            return "";
        }
    }

    private boolean check(Map<String, Object> map, JSONObject jsonObject) {
        if (map == null || jsonObject == null) {
            return false;
        }
        String type = jsonObject.getString(DecisionRouteEnum.TYPE.getValue());
        try {
            DecisionTypeUtil typeUtilImpl = (DecisionTypeUtil) applicationContext.getBean(DecisionTypeEnum.valueOf(type).getValue());
            return typeUtilImpl.getResult(map, jsonObject);
        } catch (Exception e) {
            logger.error("loan-util.util.DecisionRoute.getDecisionResult: type出错", e);
            return false;
        }
    }
}
