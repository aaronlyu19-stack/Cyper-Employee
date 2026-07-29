package cn.caijiajia.channelcore.components.common.datamigrate.bo;

import java.util.List;

/**
 * <pre>
 * hive2S3文件数据
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/1/4
 */
public class S3FilesBo {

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

    public Long getTotal() {
        return total;
    }

    public void setTotal(Long total) {
        this.total = total;
    }

    public List<String> getFiles() {
        return files;
    }

    public void setFiles(List<String> files) {
        this.files = files;
    }

    public String getDelimiter() {
        return delimiter;
    }

    public void setDelimiter(String delimiter) {
        this.delimiter = delimiter;
    }

}
