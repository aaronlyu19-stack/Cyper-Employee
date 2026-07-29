package cn.caijiajia.channelcoreapi.common.datafix;


import cn.caijiajia.channelcoreapi.repository.po.DataMigrateDetail;

/**
 * <pre>
 * 数据修复服务
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/3/30
 */
public interface IDataFixService {

    /**
     * 执行数据修复
     *
     * @param dataMigrateDetail dataMigrateDetail
     */
    void doFix(DataMigrateDetail dataMigrateDetail);
}
