package cn.caijiajia.loancore.loancorebatch.datamigrate.bo;

import lombok.*;

import java.util.List;

/**
 * <pre>
 * 文件数据
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/1/4
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class FilesBo {

    /**
     * 总条数
     */
    private Long total;
    /**
     * oss文件列表
     */
    private List<String> files;
    /**
     * 分隔符
     */
    private String delimiter;

}
