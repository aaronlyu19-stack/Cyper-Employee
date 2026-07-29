package cn.caijiajia.fundcore.service.fundcore.file.analysis;

import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.bo.common.FileTransferBo;
import cn.caijiajia.fundcore.bo.common.SingleAssembleResult;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.util.DateUtils;

import java.util.*;

/**
 * 文件解析
 *
 * @Author wangjingyuan
 * @Date 2019-06-13 14:25
 * @Version 1.0
 **/
public interface IFileAnalysisService {

    /**
     * 解析组装文件内容
     *
     * @param bank     资方名称
     * @param evidence 组装文件内容需要的源数据
     * @return 组装后的文件内容；
     * 标准化为兼容原有逻辑，返回类型仍为String；标准化返回的String为{@link SingleAssembleResult}对应的JSON字符串
     */
    String analysis(String bank, String evidence);

    /**
     * 解析文件内容
     *
     * @param bank
     * @param evidence
     * @param exts
     * @return
     */
    default String analysis(String bank, String evidence, Map<String, Object> exts) {
        throw new CjjServerException(ErrorResponse.NOT_SUPPORTED_CODE, ErrorResponse.NOT_SUPPORTED_MSG);
    }

    /**
     * 为解析组装文件内容获取源数据
     *
     * @param bank        资方 bank
     * @param executeDate 执行时间
     * @return 用于解析组装文件内容的源数据List
     */
    default List<String> getSourceData(String bank, Date executeDate) {
        return new ArrayList<>();
    }

    /**
     * 组装文件头
     *
     * @param fileTransferBo 文件传输信息
     * @return 文件头
     */
    default String assembleFileHead(FileTransferBo fileTransferBo) {
        return "";
    }

    /**
     * 组装文件尾
     *
     * @param fileTransferBo 文件传输信息
     * @return 文件尾
     */
    default String assembleFileTail(FileTransferBo fileTransferBo) {
        return "";
    }

    default String convertDate(Date date, String dataStyle) {
        return Optional.ofNullable(DateUtils.dateToString(date, dataStyle)).orElse("");
    }

    default String convertString(String val, String defaultVal) {
        return Optional.ofNullable(val).orElse(defaultVal);
    }

    default String convertString(String val) {
        return convertString(val, "");
    }
}
