package cn.caijiajia.loancore.component.service.income;

import org.springframework.beans.factory.InitializingBean;

/**
 * 文件入账处理抽象类
 *
 * @author wangzhicheng
 **/
public abstract class AbstractFileIncomeHandler implements FileIncomeHandler, InitializingBean {

    @Override
    public void afterPropertiesSet() throws Exception {
        FileIncomeHandlerFactory.register(fileType(),this);
    }

    public abstract String fileType();
}
