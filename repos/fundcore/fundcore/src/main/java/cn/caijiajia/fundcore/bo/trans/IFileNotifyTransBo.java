package cn.caijiajia.fundcore.bo.trans;

import cn.caijiajia.fundcore.bo.fundcorebo.enhance.IBankAware;

import java.util.List;

/**
 * 文件通知transBo
 *
 * @Author wangjingyuan
 * @Date 2019-07-18 16:29
 * @Version 1.0
 **/
public interface IFileNotifyTransBo extends IBankAware {

    /**
     * 获取文件传输决策流ID
     *
     * @return
     */
    String getFlowSerial();

    /**
     * 文件传输的请求ID
     *
     * @return
     */
    String getTransferSeq();

    /**
     * 传输文件所属用户证件号码
     *
     * @return
     */
    String getUserIdCardNo();

    /**
     * 文件类型
     *
     * @return
     */
    String getContractType();

    /**
     * 文件传输列表
     *
     * @return
     */
    List<String> getContractNames();

    /**
     * 目标文件夹
     *
     * @return
     */
    String getDstPath();

}
