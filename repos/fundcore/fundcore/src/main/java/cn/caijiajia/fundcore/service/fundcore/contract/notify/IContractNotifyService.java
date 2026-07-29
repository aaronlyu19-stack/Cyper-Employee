package cn.caijiajia.fundcore.service.fundcore.contract.notify;

import cn.caijiajia.fundcore.bo.common.ContractNotifyResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.bo.trans.IFileNotifyTransBo;

import java.util.List;

/**
 * 合同通知接口
 *
 * @Author wangjingyuan
 * @Date 2019-06-10 14:50
 * @Version 1.0
 **/
public interface IContractNotifyService {

    /**
     * 合同上传完成通知
     *
     * @param lendTransBo
     * @param contractName
     * @return
     */
    ContractNotifyResult notify(LendTransBo lendTransBo, String contractName);

    /**
     * @param lendTransBo
     * @param contractNames
     * @return
     */
    ContractNotifyResult notify(LendTransBo lendTransBo, List<String> contractNames);

    /**
     * 查询文件传输结果
     *
     * @param lendTransBo
     * @return
     */
    ContractNotifyResult notifyQuery(LendTransBo lendTransBo);

    /**
     * 文件传输通知接口
     *
     * @param lendTransBo
     * @return
     */
    ContractNotifyResult notify(IFileNotifyTransBo lendTransBo);
}
