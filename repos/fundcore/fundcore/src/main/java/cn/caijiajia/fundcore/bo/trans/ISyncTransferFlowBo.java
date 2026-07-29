package cn.caijiajia.fundcore.bo.trans;

import cn.caijiajia.fundcore.bo.fundcorebo.enhance.IBankAware;
import cn.caijiajia.fundcore.bo.stage.IBizStageBo;

import java.util.List;

/**
 * 文件同步传输流Bo
 *
 * @Author wangjingyuan
 * @Date 2019-07-17 10:45
 * @Version 1.0
 **/
public interface ISyncTransferFlowBo extends IBizStageBo, IBankAware {

    /**
     * 设置传输流的主键
     *
     * @param flowSerial
     */
    void setFlowSerial(String flowSerial);

    /**
     * 获取原始数据信息
     *
     * @return
     */
    String getRawContent();

    /**
     * 传输请求ID
     *
     * @param transferReq
     */
    void setTransferSeq(String transferReq);

    /**
     * 设置传输文件列表
     *
     * @param contractNames
     */
    void setContractNames(List<String> contractNames);

    /**
     * 设置文件传输类型
     *
     * @param contractType
     */
    void setContractType(String contractType);

}
