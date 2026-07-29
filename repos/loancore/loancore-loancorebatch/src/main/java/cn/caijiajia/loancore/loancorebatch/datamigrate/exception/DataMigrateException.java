package cn.caijiajia.loancore.loancorebatch.datamigrate.exception;

import cn.caijiajia.mvc.exceptions.CjjClientException;

/**
 * 数据迁移异常
 *
 *
 * @author wangtaotao
 * @date 2021/1/4
 */
public class DataMigrateException extends CjjClientException {

    public DataMigrateException(int errorCode, String errorMsg) {
        super(errorCode, errorMsg);
    }
}
