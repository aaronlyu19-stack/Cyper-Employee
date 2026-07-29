package cn.caijiajia.loancore.component.mapper;

import cn.caijiajia.loancore.common.req.FileIncomeNoticeReq;
import cn.caijiajia.loancore.common.util.DateMapper;
import cn.caijiajia.loancore.component.bo.income.FileIncomeBO;
import cn.caijiajia.loancore.dal.dao.domain.LoanRechargeTaskDO;
import org.mapstruct.*;
import org.mapstruct.factory.Mappers;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 账务文件入账相关参数转换
 *
 * @author wangzhicheng
 **/
@Mapper(builder = @Builder(disableBuilder = true),
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        uses = DateMapper.class)
public interface LoanFileIncomeMapper {
    LoanFileIncomeMapper INSTANCE = Mappers.getMapper(LoanFileIncomeMapper.class);

    FileIncomeBO toFileIncomeBO(FileIncomeNoticeReq req,
                                FileIncomeNoticeReq.FileIncomeItem item);

    default List<FileIncomeBO> convertFileIncomeBO(FileIncomeNoticeReq noticeReq) {
        if (noticeReq == null || noticeReq.getFileIncomeItems() == null) {
            return Collections.emptyList();
        }

        return noticeReq.getFileIncomeItems().stream()
                .map(item -> {
                    FileIncomeBO bo = toFileIncomeBO(noticeReq, item);
                    bo.init(); // 初始化
                    return bo;
                })
                .collect(Collectors.toList());
    }

    /**
     * 回灌文件DO 转换
     *
     * @param fileIncomeBOList 文件入账BO
     * @return 回灌文件DO
     */
    List<LoanRechargeTaskDO> convertLoanRechargeFileTaskDOList(List<FileIncomeBO> fileIncomeBOList);

    /**
     * 回灌文件DO 转换
     *
     * @param fileIncomeBO 文件入账BO
     * @return 回灌文件DO
     */
    LoanRechargeTaskDO convertLoanRechargeFileTaskDO(FileIncomeBO fileIncomeBO);

    @Mapping(target = "taskId", source = "id")
    FileIncomeBO convertFileIncomeBO(LoanRechargeTaskDO fileTaskDO);

    List<FileIncomeBO> convertFileIncomeBOList(List<LoanRechargeTaskDO> fileTaskDOList);
}
