package cn.caijiajia.channelcore.components.common.datamigrate.exception;

import cn.caijiajia.mvc.exceptions.CjjClientException;

/**
 * 数据迁移异常
 *
 * @author wangtaotao
 * @date 2021/1/4
 */
public class DataMigrateException extends CjjClientException {

    private static final long serialVersionUID = -3743184102158077196L;

    /**
     * 构造函数
     *
     * @param errorCode 错误码
     * @param errorMsg  错误信息
     */
    public DataMigrateException(int errorCode, String errorMsg) {
        super(errorCode, errorMsg);
    }
}
