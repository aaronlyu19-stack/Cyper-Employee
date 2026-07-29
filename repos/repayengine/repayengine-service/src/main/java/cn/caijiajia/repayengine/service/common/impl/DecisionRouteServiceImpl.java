package cn.caijiajia.repayengine.service.common.impl;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.repayengine.common.enums.DecisionReturnTypeEnum;
import cn.caijiajia.repayengine.common.enums.DecisionRouteEnum;
import cn.caijiajia.repayengine.common.enums.DecisionTypeEnum;
import cn.caijiajia.repayengine.common.enums.ErrorResponseConstants;
import cn.caijiajia.repayengine.service.common.DecisionRouteService;
import cn.caijiajia.repayengine.service.common.DecisionTypeService;
import cn.caijiajia.repayengine.service.common.ReturnProcessService;
import cn.caijiajia.repayengine.util.ApplicationContextHelper;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

/**
 * @desc：TODO
 * @date：2019-07-23 10:37
 * @author：lujie
 */
@Service("decisionRouteService")
@Slf4j
public class DecisionRouteServiceImpl implements DecisionRouteService {


    @Override
    public String getDecisionResult(Map<String, Object> map, JSONObject jsonObject) {
        putCommonParams(map);
        if (check(map, jsonObject)) {
            String bank = getDecisionResultByRecursion(map, jsonObject);
            if (bank == null) {
                log.warn("loan-util.util.DecisionRoute.getDecisionResult: " +
                        "默认节点出错");
                throw new CjjServerException(ErrorResponseConstants.DEFAULT_POINT_ERROR_CODE, ErrorResponseConstants.DEFAULT_POINT_ERROR_MESSAGE);
            }
            return bank;
        }
        log.warn("loan-util.util.DecisionRoute.getDecisionResult: 根决策节点出错");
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
            Collections.sort(children, new Comparator<JSONObject>() {
                @Override
                public int compare(JSONObject o1, JSONObject o2) {
                    return o1.getInteger(DecisionRouteEnum.SORT_FLAG.getValue()) - o2.getInteger(DecisionRouteEnum.SORT_FLAG.getValue());
                }
            });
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
        log.error("loan-util.util.DecisionRoute.getDecisionResult: " +
                "children不能为null");
        return null;
    }

    private String processReturnValue(Map<String, Object> map, String value, JSONObject jsonObject) {
        try {
            ReturnProcessService returnProcessUtil =
                    ApplicationContextHelper.getBean(DecisionReturnTypeEnum.valueOf(value).getValue(), ReturnProcessService.class);
            return returnProcessUtil.getResult(map, jsonObject);
        } catch (Exception e) {
            log.error("loan-util.util.DecisionRoute.processReturnValue: type出错"
                    , e);
            return "";
        }

    }

    private boolean check(Map<String, Object> map, JSONObject jsonObject) {
        if (map == null || jsonObject == null) {
            return false;
        }
        String type = jsonObject.getString(DecisionRouteEnum.TYPE.getValue());
        try {
            DecisionTypeService typeUtilImpl =
                    ApplicationContextHelper.getBean(DecisionTypeEnum.valueOf(type).getValue(),
                            DecisionTypeService.class);
            return typeUtilImpl.getResult(map, jsonObject);
        } catch (Exception e) {
            log.error("loan-util.util.DecisionRoute.getDecisionResult: type出错", e);
            return false;
        }
    }
}
