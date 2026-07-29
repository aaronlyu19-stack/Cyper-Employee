package cn.caijiajia.fundcore.service.fundcore.contract.upload;

import cn.caijiajia.fundcore.bo.common.ContractUploadInfoBos;

import java.util.Date;

/**
 * 合同文件上传服务接口
 *
 * @Author wangjingyuan
 * @Date 2019-04-26 15:31
 * @Version 1.0
 **/
public interface IContractUploadService {

    /**
     * 创建业务流上传合同
     *
     * @param startDt
     */
    void executeUpload(Date startDt);

    /**
     * 执行文件上传
     *
     * @param bo
     */
    void executeUpload(ContractUploadInfoBos.ContractInfoBo bo);
}
