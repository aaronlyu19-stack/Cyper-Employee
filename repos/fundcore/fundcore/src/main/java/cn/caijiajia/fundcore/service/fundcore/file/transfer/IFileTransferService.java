package cn.caijiajia.fundcore.service.fundcore.file.transfer;

import cn.caijiajia.fundcore.bo.common.FileTransferNode;
import cn.caijiajia.fundcore.bo.common.FileTransferResultBo;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.mvc.exceptions.CjjServerException;

/**
 * 文件传输类
 *
 * @Author wangjingyuan
 * @Date 2019-05-30 17:41
 * @Version 1.0
 **/
public interface IFileTransferService {

    /**
     * 执行文件传输
     *
     * @param bo
     */
    FileTransferResultBo executeFileTransfer(FileTransferNode bo);


    default FileTransferResultBo executeFileTransfer(FileTransferNode bo, BankEnum bank) {
        throw new CjjServerException(ErrorResponse.SYSTEM_ERROR_CODE, "未实现");
    }
}
