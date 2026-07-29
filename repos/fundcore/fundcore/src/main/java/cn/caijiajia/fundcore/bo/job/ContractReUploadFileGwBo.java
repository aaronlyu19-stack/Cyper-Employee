package cn.caijiajia.fundcore.bo.job;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author MJC
 * @create 2022/1/13 
 * @desc 合同重新上传（调用文件网关）
 **/
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class ContractReUploadFileGwBo {

    /**
     * 资方名称
     */
    private String bank;
    /**
     * 业务流bizkey
     */
    private String bsKey;
    /**
     * 模板协议名称
     */
    private List<String> contractNames;
    /**
     * 协议序号
     */
    private List<String> contractSerialList;
    /**
     * 创建日期 yyyyMMdd
     */
    private String createdAt;

    /**
     * 开始id
     */
    private Integer startId;

    /**
     * 每次条数
     */
    private Integer limit = 10000;

    /**
     * 是否启用缓存
     */
    private Integer ifCache = 1;

    /**
     * 总条数
     */
    private Integer count;
}
