package cn.sunline.cls.own.batch.loanarch.constant;

/**
 * <pre>
 * 归档处理标识枚举
 * </pre>
 *
 * @author wangtaotao
 * @date 2021/2/5
 */
public enum ArchHandlerFlag {

    // 归档处理成功
    Y,
    // 待归档
    N,
    // 归档处理失败
    F,
    // 忽略(不在灰度中)
    I
}
