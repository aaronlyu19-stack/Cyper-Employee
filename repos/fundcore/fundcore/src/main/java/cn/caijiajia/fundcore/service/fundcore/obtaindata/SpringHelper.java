package cn.caijiajia.fundcore.service.fundcore.obtaindata;

import groovy.util.logging.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.expression.BeanFactoryResolver;
import org.springframework.core.task.TaskExecutor;
import org.springframework.expression.EvaluationContext;
import org.springframework.expression.Expression;
import org.springframework.expression.ExpressionParser;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.StandardEvaluationContext;
import org.springframework.expression.spel.support.StandardTypeConverter;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
@Slf4j
@Service
public class SpringHelper {
    private ExpressionParser expressionParser = new SpelExpressionParser();
    @Autowired
    private TaskExecutor taskExecutor;
    @Autowired
    private ApplicationContext applicationContext;

    public Object request(String expression, Object root) {
        EvaluationContext evaluationContext = generateEvaluationContext(root);
        Expression expressionSpring = expressionParser.parseExpression(expression);
        return expressionSpring.getValue(evaluationContext);
    }
    public Expression parseExpression(String expression){
       return expressionParser.parseExpression(expression);
    }

    public Object request(Expression expression,Object root){
        EvaluationContext evaluationContext = generateEvaluationContext(root);
        return expression.getValue(evaluationContext);
    }



    private static String[] generateParamNames(Object[] arg) {
        String[] strings = new String[arg.length];
        for (int index = 0; index < arg.length; index++) {
            strings[index] = "#param" + index;
        }
        return strings;
    }

    private EvaluationContext generateEvaluationContext(Object root) {
        StandardEvaluationContext standardEvaluationContext = new StandardEvaluationContext();
        standardEvaluationContext.setBeanResolver(new BeanFactoryResolver(applicationContext));
        standardEvaluationContext.setRootObject(root);
        standardEvaluationContext.setTypeConverter(new StandardTypeConverter());
        return standardEvaluationContext;
    }

    private static Map<String, Object> generateObject(String[] params, Object[] args) {
        Map<String, Object> map = new HashMap();
        for (int index = 0; index < params.length; index++) {
            map.put(StringUtils.substring(params[index], 1), args);
        }

        return map;

    }
}
