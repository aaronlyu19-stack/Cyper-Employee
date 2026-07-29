package cn.caijiajia.fundcore.service.fundcore.file.standard;

import cn.caijiajia.fundcore.bo.common.FilePersonalizationResult;
import cn.caijiajia.fundcore.bo.common.FileTransferBo;
import cn.caijiajia.fundcore.enums.StatusEnum;

/**
 * 标准化-文件个性化操作
 *
 * <p>
 * 后续实现可根据各文件处理类型，添加注解去实现:
 * 如:
 *
 * @Component
 * @SupportBank(BankEnum.XXX)
 * @FileGenType(value = FileGenTypeEnum.REPAYDETAIL)
 * public class XXXRepayDetailPersonalizationServiceImpl implements FundStandardFilePersonalizationService {}
 * </p>
 * * @author liuchenglong
 * @date 2022/07/26/13:46
 */
public interface FundStandardFilePersonalizationService {

    /**
     * 调用fileGw传输后的个性操作
     *
     * @param fileTransferBo 文件传输信息
     * @return 个性化处理结果
     */
    default FilePersonalizationResult afterFileGwTransfer(FileTransferBo fileTransferBo) {
        return FilePersonalizationResult.builder().status(StatusEnum.SUCCESS).build();
    }
}
