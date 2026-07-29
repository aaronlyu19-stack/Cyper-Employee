package cn.caijiajia.fundcore.bo.job;

import cn.caijiajia.fundcore.enums.SyncFileComponentType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class ClearingSyncComponentBo {

    /**
     * 资方名称
     */
    private String bank;

    /**
     * 同步日期 yyyyMMdd
     */
    private String syncDate;

    /**
     * 中间的路径
     */
    private String middlePath = "overduefee";
    
    /**
     * 读取类型标志,区分|或者map
     */
    private SyncFileComponentType fileType;

    /**
     * 分隔符
     */
    private String separator;

    /**
     * 桶名
     */
    private String bucket;

    /**
     * 路径
     */
    private String path;

    private Boolean notSyncActual;


}
