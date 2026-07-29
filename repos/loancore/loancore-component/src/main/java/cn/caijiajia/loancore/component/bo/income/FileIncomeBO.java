package cn.caijiajia.loancore.component.bo.income;

import lombok.Getter;
import lombok.Setter;

/**
 * 文件入账BO
 *
 * @author wangzhicheng
 **/
@Getter
@Setter
public class FileIncomeBO {

    /**
     * 任务ID
     */
    private Long taskId;

    /**
     * 批次号
     */
    private String batchNo;

    /**
     * 来源
     */
    private String source;

    /**
     * OSS桶名
     */
    private String bucketName;

    /**
     * 文件类型
     */
    private String fileType;

    /**
     * 处理状态
     */
    private String handleStatus;

    /**
     * 总条数
     */
    private Long totalCount;

    public void init(){
        this.handleStatus = "INIT";
    }

}
