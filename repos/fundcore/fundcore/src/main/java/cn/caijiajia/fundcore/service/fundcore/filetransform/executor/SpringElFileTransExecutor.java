package cn.caijiajia.fundcore.service.fundcore.filetransform.executor;

import cn.caijiajia.fundcore.bo.filetransform.FileReTransResultBo;
import cn.caijiajia.fundcore.service.fundcore.filetransform.exception.FileReTransParseException;
import cn.caijiajia.fundcore.service.fundcore.obtaindata.SpringHelper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.expression.Expression;
@Slf4j
public class SpringElFileTransExecutor implements  ContextFileTransExecutor{
    @Autowired
    private SpringHelper springHelper;

    private Expression expression;

    /**
     * 这个肯定是要一个el表达式的
     * @param context
     * @throws FileReTransParseException
     */
    @Override
    public void record(String context) throws FileReTransParseException {
        try {
            expression=springHelper.parseExpression(context);
        } catch (Exception e) {
            throw new FileReTransParseException("表达式不正确"+context,e);
        }
    }

    @Override
    public FileReTransResultBo exec(Object e) {
        log.warn("执行内容={},语法内容={}",e,expression.getExpressionString());
        Object request = springHelper.request(expression, e);
        FileReTransResultBo fileTransResultBo=new FileReTransResultBo();
        fileTransResultBo.setExecStatus(true);
        fileTransResultBo.setResult(request);
        return fileTransResultBo;
    }
}
