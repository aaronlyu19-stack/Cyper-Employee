package cn.caijiajia.fundcore.service.fundcore.obtaindata.impl;

import cn.caijiajia.fundcore.util.ObtaionNullDataException;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.util.Collection;

@Slf4j
public class JavaBeanObtainVerifier extends AbstractObtainVerifier {
    private static String COMMA_ESC="CE";
    public JavaBeanObtainVerifier(JSONObject verifier) {
        super(verifier);
    }

    @Override
    protected VerifierNode analysisExpression(String express) {
        //解析相关表达式
        ChainVerifierNode head = new ChainVerifierNode();
        ChainVerifierNode currentNode=head;
        //解析
        Integer lastIndex=0;
        String currentExpress=express;
        //判断是否符合相关规则 判断()扩展参数是否在表达式末尾 如果不在则表面语法是错误的
        int i = currentExpress.indexOf(")");
        if(i!=-1&&i!=currentExpress.length()-1){
            return value -> null;
        }
        do{
            int index = currentExpress.indexOf(".");
            if(index==-1){
                BaseExecuteVerifierNode baseExecuteVerifierNode = analysisCurrentExpress(express.substring(0, lastIndex), currentExpress);
                if(baseExecuteVerifierNode==null){
                    return value -> null;

                }
                ChainVerifierNode chainVerifierNode = new ChainVerifierNode();
                currentNode.execute=baseExecuteVerifierNode;
                currentNode.nextNode=chainVerifierNode;
                currentNode=chainVerifierNode;
            }else {
                String analysisString = currentExpress.substring(0, index);
                BaseExecuteVerifierNode baseExecuteVerifierNode = analysisCurrentExpress(express.substring(0, lastIndex), analysisString);
                if(baseExecuteVerifierNode==null){
                    return value -> null;

                }
                ChainVerifierNode chainVerifierNode = new ChainVerifierNode();
                currentNode.execute=baseExecuteVerifierNode;
                currentNode.nextNode=chainVerifierNode;
                currentNode=chainVerifierNode;
                currentExpress = currentExpress.substring(index + 1, currentExpress.length());
                lastIndex=index;
            }
        }while (currentExpress.contains("."));
        return head;
    }


    protected BaseExecuteVerifierNode analysisCurrentExpress(String currentPath,String express){
        express = express.replace(COMMA_ESC, ".");
        //解析相关数据内容的值 并且支持默认相关配置值
        try {
            char c = express.charAt(express.length() - 1);
            switch (c){
                case ')':
                    return expendNode(currentPath,express);
                case ']':
                    return aggregateNode(currentPath,express);
                default:
                 return new BaseExecuteVerifierNode(currentPath,express) {};

            }
        } catch (Exception e) {
            log.warn("解析内容错误 该语法跳过 currentPath={},express={}",currentPath,express,e);
            return null;
        }

    }

    public BaseExecuteVerifierNode expendNode(String currentPath,String expend){
        //提取key和 expend
        int i = expend.indexOf("(");
        return new ExtensibleVerifierNode(currentPath,expend.substring(0,i),expend.substring(i+1,expend.length()-1));
    }

    public BaseExecuteVerifierNode aggregateNode(String currentPath,String expend){
        int i = expend.indexOf("[");
        return new AggregateNode(currentPath,expend.substring(0,i),expend.substring(i+1,expend.length()-1));
    }



    class ChainVerifierNode implements VerifierNode{
        private BaseExecuteVerifierNode execute;
        private ChainVerifierNode nextNode;


        @Override
        public String verify(Object value) {
            if(execute==null){
                return "";
            }
            Object verify=null;
            try {
                if(value instanceof Collection){
                    Collection valueColl = (Collection) value;
                    for (Object o : valueColl) {
                        String verify1 = this.verify(o);
                        if(StringUtils.isNotBlank(verify1)){
                            return verify1;
                        }
                    }
                }else {
                    verify = execute.verify(value);
                }

            } catch (ObtaionNullDataException e) {
                return e.getMessage();
            }catch (Exception e){
                //其他异常过滤
                return "";
            }
            if(nextNode!=null&&verify!=null){
                return nextNode.verify(verify);
            }
            return "";
        }
    }






}
