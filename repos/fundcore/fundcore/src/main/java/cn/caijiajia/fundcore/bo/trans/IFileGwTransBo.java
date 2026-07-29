package cn.caijiajia.fundcore.bo.trans;

import cn.caijiajia.fundcore.bo.fundcorebo.enhance.IBankAware;

import java.util.Map;

/**
 * 文件转移
 *
 * @author 胡彪
 * @date 2020-10-13
 */
public interface IFileGwTransBo extends IBankAware {


    /**
     * 获取传输接口
     *
     * @return string
     */
    String getInterfaceId();

    /**
     * 获取传输序列号
     *
     * @return string
     */
    String getFileTransSerial();

    /**
     * 获取原文件路径
     *
     * @return string
     */
    String getSrcPath();

    /**
     * 获取额外字段
     *
     * @return msp
     */
    Map<String, Object> getExtField();

    /**
     * 保存目标路径
     *
     * @return string
     */
    void setTargetPath(String targetPath);


}
