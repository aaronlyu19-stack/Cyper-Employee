package cn.caijiajia.fundcore.bo.filetransform;

import cn.caijiajia.fundcore.enums.FileGenTypeEnum;
import lombok.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Created by huangshimin on 2020-12-21.
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class FileContext {

    private static class EmptyFileContextHolder {
        /**
         * 转换失败的返回结果
         */
        private static FileContext EMPTY = new FileContext();
    }

    /**
     * 获取空上下文
     *
     * @return
     */
    public static FileContext empty() {
        return EmptyFileContextHolder.EMPTY;
    }

    /**
     * 资方名称
     */
    private String bank;

    /**
     * 文件类型
     */
    private List<FileGenTypeEnum> fileGenTypeEnums;

    /**
     * 业务执行日期
     */
    private List<LocalDate> fileDts = new ArrayList<>();

    /**
     * assetIdList
     */
    private List<String> assetIdList;

    /**
     * orderNoList
     */
    private List<String> orderNoList;

    /**
     * orderStatus
     */
    private String orderStatus;

    /**
     * limitCount
     */
    private Integer limitCount;
}
